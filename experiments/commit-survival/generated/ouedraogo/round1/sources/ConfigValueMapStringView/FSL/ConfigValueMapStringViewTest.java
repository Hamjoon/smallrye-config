package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;
import java.util.Iterator;

/**
 * Unit tests for {@link ConfigValueMapStringView}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic Map contract methods (size, isEmpty, containsKey, keySet)</li>
 *   <li>containsValue handling of {@link ConfigValue} instances, including null values</li>
 *   <li>get – conversion of a String entry to a {@link ConfigValue}</li>
 *   <li>entrySet – lazy creation, correct entry values and handling of null delegate values</li>
 *   <li>values – collection view that mirrors the entrySet values</li>
 *   <li>that the {@code toConfigValue} method populates the expected fields</li>
 *   <li>caching of entrySet and values collection objects</li>
 * </ul>
 */
public class ConfigValueMapStringViewTest {

    private static final String SOURCE_NAME = "mySource";
    private static final int SOURCE_ORDINAL = 123;

    /**
     * Helper to create a {@link ConfigValueMapStringView} backed by a mutable {@link HashMap}
     * (the view itself will wrap it with {@code Collections.unmodifiableMap}).
     */
    private ConfigValueMapStringView createView(Map<String, String> backing) {
        return new ConfigValueMapStringView(backing, SOURCE_NAME, SOURCE_ORDINAL);
    }

    @Test
    public void testSizeAndIsEmpty() {
        Map<String, String> map = new HashMap<>();
        ConfigValueMapStringView view = createView(map);
        assertEquals(0, view.size());
        assertTrue(view.isEmpty());

        map.put("a", "1");
        map.put("b", "2");
        // The view sees the updated size because it holds a reference to the original map.
        assertEquals(2, view.size());
        assertFalse(view.isEmpty());
    }

    @Test
    public void testContainsKey() {
        Map<String, String> map = new HashMap<>();
        map.put("key1", "value1");
        ConfigValueMapStringView view = createView(map);

        assertTrue(view.containsKey("key1"));
        assertFalse(view.containsKey("missing"));
        assertFalse(view.containsKey(null));
    }

    @Test
    public void testContainsValue() {
        Map<String, String> map = new HashMap<>();
        map.put("k1", "v1");
        map.put("k2", null);
        ConfigValueMapStringView view = createView(map);

        // Value that exists
        ConfigValue cv1 = ConfigValue.builder()
                .withName("ignored")
                .withValue("v1")
                .withRawValue("ignored")
                .withConfigSourceName(SOURCE_NAME)
                .withConfigSourceOrdinal(SOURCE_ORDINAL)
                .build();
        assertTrue(view.containsValue(cv1));

        // Value that does NOT exist
        ConfigValue cv2 = ConfigValue.builder()
                .withName("ignored")
                .withValue("nope")
                .withRawValue("ignored")
                .withConfigSourceName(SOURCE_NAME)
                .withConfigSourceOrdinal(SOURCE_ORDINAL)
                .build();
        assertFalse(view.containsValue(cv2));

        // ConfigValue with null underlying value – should match delegate null entry
        ConfigValue cvNull = ConfigValue.builder()
                .withName("ignored")
                .withValue(null)
                .withRawValue(null)
                .withConfigSourceName(SOURCE_NAME)
                .withConfigSourceOrdinal(SOURCE_ORDINAL)
                .build();
        assertTrue(view.containsValue(cvNull));

        // Passing a plain null to containsValue – should behave like delegate.containsValue(null)
        assertTrue(view.containsValue(null));
    }

    @Test
    public void testGetExistingAndMissingAndNullValue() {
        Map<String, String> map = new HashMap<>();
        map.put("present", "value");
        map.put("nullValue", null);
        ConfigValueMapStringView view = createView(map);

        ConfigValue result = view.get("present");
        assertNotNull(result);
        assertEquals("present", result.getName());
        assertEquals("value", result.getValue());
        assertEquals("value", result.getRawValue());
        assertEquals(SOURCE_NAME, result.getConfigSourceName());
        assertEquals(SOURCE_ORDINAL, result.getConfigSourceOrdinal());

        // Missing key
        assertNull(view.get("absent"));

        // Key with a null delegated value – should return null (no ConfigValue)
        assertNull(view.get("nullValue"));
    }

    @Test
    public void testKeySetReflectsDelegate() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "1");
        map.put("b", "2");
        ConfigValueMapStringView view = createView(map);

        Set<String> keys = view.keySet();
        assertThat(keys, containsInAnyOrder("a", "b"));

        // Mutate the backing map and verify the view reflects the change
        map.put("c", "3");
        assertTrue(keys.contains("c"));
        assertEquals(3, keys.size());
    }

    @Test
    public void testEntrySetValuesAndNullHandling() {
        Map<String, String> map = new HashMap<>();
        map.put("alpha", "A");
        map.put("beta", null);
        ConfigValueMapStringView view = createView(map);

        Set<Map.Entry<String, ConfigValue>> entrySet = view.entrySet();
        assertEquals(2, entrySet.size());

        // Verify each entry
        for (Map.Entry<String, ConfigValue> entry : entrySet) {
            String key = entry.getKey();
            ConfigValue value = entry.getValue();
            if ("alpha".equals(key)) {
                assertNotNull(value);
                assertEquals("alpha", value.getName());
                assertEquals("A", value.getValue());
                assertEquals(SOURCE_NAME, value.getConfigSourceName());
                assertEquals(SOURCE_ORDINAL, value.getConfigSourceOrdinal());
            } else if ("beta".equals(key)) {
                // Underlying null value should produce a null ConfigValue
                assertNull(value);
            } else {
                fail("Unexpected key in entrySet: " + key);
            }
        }

        // Ensure entrySet is cached – repeated calls return the same instance
        assertSame(entrySet, view.entrySet());
    }

    @Test
    public void testValuesCollection() {
        Map<String, String> map = new HashMap<>();
        map.put("x", "X");
        map.put("y", null);
        ConfigValueMapStringView view = createView(map);

        Collection<ConfigValue> values = view.values();
        assertEquals(2, values.size());

        // The collection should contain the ConfigValue for "x" and a null for "y"
        Iterator<ConfigValue> it = values.iterator();

        ConfigValue first = it.next();
        ConfigValue second = it.next();

        // Order is not guaranteed – identify which is which
        if (first != null) {
            assertEquals("x", first.getName());
            assertEquals("X", first.getValue());
            assertNull(second);
        } else {
            assertEquals("x", second.getName());
            assertEquals("X", second.getValue());
            assertNull(first);
        }

        // Verify caching of the values collection
        assertSame(values, view.values());
    }

    @Test
    public void testToConfigValuePopulatesAllFields() {
        Map<String, String> map = new HashMap<>();
        map.put("myKey", "myVal");
        ConfigValueMapStringView view = createView(map);

        ConfigValue cv = view.get("myKey");
        assertNotNull(cv);
        assertEquals("myKey", cv.getName());
        assertEquals("myVal", cv.getValue());
        assertEquals("myVal", cv.getRawValue());
        assertEquals(SOURCE_NAME, cv.getConfigSourceName());
        assertEquals(SOURCE_ORDINAL, cv.getConfigSourceOrdinal());

        // The other getters from ConfigValue are not set by the builder in this class;
        // they should return their default values (null or 0). We check a couple.
        assertNull(cv.getProfile());
        assertEquals(0, cv.getSourceOrdinal()); // source ordinal is different from config source ordinal
    }
}
