package io.smallrye.config;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigValueMapStringViewTest {

    private static final String SOURCE_NAME = "my-source";
    private static final int SOURCE_ORDINAL = 123;

    /**
     * Helper to create a ConfigValueMapStringView with the given delegate map.
     */
    private ConfigValueMapStringView createView(Map<String, String> delegate) {
        return new ConfigValueMapStringView(delegate, SOURCE_NAME, SOURCE_ORDINAL);
    }

    @Test
    public void testSizeAndIsEmpty() {
        Map<String, String> empty = new HashMap<>();
        ConfigValueMapStringView emptyView = createView(empty);
        assertEquals(0, emptyView.size());
        assertTrue(emptyView.isEmpty());

        Map<String, String> data = new HashMap<>();
        data.put("a", "1");
        data.put("b", "2");
        ConfigValueMapStringView view = createView(data);
        assertEquals(2, view.size());
        assertFalse(view.isEmpty());
    }

    @Test
    public void testContainsKey() {
        Map<String, String> data = new HashMap<>();
        data.put("key1", "value1");
        ConfigValueMapStringView view = createView(data);

        assertTrue(view.containsKey("key1"));
        assertFalse(view.containsKey("missing"));
        // null key handling – HashMap allows null keys
        data.put(null, "nullKey");
        assertTrue(view.containsKey(null));
    }

    @Test
    public void testContainsValue_MatchingConfigValue() {
        Map<String, String> data = new HashMap<>();
        data.put("k1", "v1");
        data.put("k2", null); // explicit null value
        ConfigValueMapStringView view = createView(data);

        ConfigValue cv1 = ConfigValue.builder()
                .withName("any") // name is ignored for containsValue
                .withValue("v1")
                .withRawValue("v1")
                .withConfigSourceName(SOURCE_NAME)
                .withConfigSourceOrdinal(SOURCE_ORDINAL)
                .build();

        ConfigValue cvNull = ConfigValue.builder()
                .withName("any")
                .withValue(null)
                .withRawValue(null)
                .withConfigSourceName(SOURCE_NAME)
                .withConfigSourceOrdinal(SOURCE_ORDINAL)
                .build();

        assertTrue(view.containsValue(cv1));
        assertTrue(view.containsValue(cvNull));
        // a ConfigValue with a different value must not be reported as present
        ConfigValue cvDiff = ConfigValue.builder()
                .withName("any")
                .withValue("different")
                .withRawValue("different")
                .withConfigSourceName(SOURCE_NAME)
                .withConfigSourceOrdinal(SOURCE_ORDINAL)
                .build();
        assertFalse(view.containsValue(cvDiff));
    }

    @Test
    public void testContainsValue_NullConfigValue() {
        Map<String, String> data = new HashMap<>();
        data.put("k", null);
        ConfigValueMapStringView view = createView(data);

        // Passing a null ConfigValue should be treated as looking for a null underlying value
        assertTrue(view.containsValue(null));

        // ConfigValue instance that is null (i.e., value == null) should also match
        ConfigValue cv = ConfigValue.builder()
                .withName("k")
                .withValue(null)
                .withRawValue(null)
                .withConfigSourceName(SOURCE_NAME)
                .withConfigSourceOrdinal(SOURCE_ORDINAL)
                .build();
        assertTrue(view.containsValue(cv));
    }

    @Test
    public void testGetExistingKey() {
        Map<String, String> data = new HashMap<>();
        data.put("myKey", "myValue");
        ConfigValueMapStringView view = createView(data);

        ConfigValue result = view.get("myKey");
        assertNotNull(result);
        assertEquals("myKey", result.getName());
        assertEquals("myValue", result.getValue());
        assertEquals("myValue", result.getRawValue());
        assertEquals(SOURCE_NAME, result.getConfigSourceName());
        assertEquals(SOURCE_ORDINAL, result.getConfigSourceOrdinal());
    }

    @Test
    public void testGetMissingKeyReturnsNull() {
        Map<String, String> data = new HashMap<>();
        data.put("present", "yes");
        ConfigValueMapStringView view = createView(data);

        assertNull(view.get("absent"));
    }

    @Test
    public void testKeySetIsUnmodifiable() {
        Map<String, String> data = new HashMap<>();
        data.put("a", "1");
        ConfigValueMapStringView view = createView(data);

        Set<String> keys = view.keySet();
        assertEquals(1, keys.size());
        assertTrue(keys.contains("a"));

        // The underlying set is unmodifiable – attempts to modify should throw
        try {
            keys.remove("a");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testEntrySetIterationAndCaching() {
        Map<String, String> data = new HashMap<>();
        data.put("one", "1");
        data.put("two", null);
        ConfigValueMapStringView view = createView(data);

        Set<Map.Entry<String, ConfigValue>> entrySet1 = view.entrySet();
        Set<Map.Entry<String, ConfigValue>> entrySet2 = view.entrySet();
        // entrySet should be cached – same instance returned
        assertSame(entrySet1, entrySet2);
        assertEquals(2, entrySet1.size());

        // Verify iteration order matches underlying map's iterator (order not guaranteed for HashMap,
        // but we can assert that we see both expected keys and values)
        boolean sawOne = false;
        boolean sawTwo = false;
        for (Map.Entry<String, ConfigValue> e : entrySet1) {
            if ("one".equals(e.getKey())) {
                sawOne = true;
                ConfigValue cv = e.getValue();
                assertNotNull(cv);
                assertEquals("1", cv.getValue());
                assertEquals(SOURCE_NAME, cv.getConfigSourceName());
                assertEquals(SOURCE_ORDINAL, cv.getConfigSourceOrdinal());
            } else if ("two".equals(e.getKey())) {
                sawTwo = true;
                // value stored as null should be reflected as a null ConfigValue
                assertNull(e.getValue());
            } else {
                fail("Unexpected key in entry set: " + e.getKey());
            }
        }
        assertTrue(sawOne);
        assertTrue(sawTwo);

        // Ensure that remove is not supported
        Iterator<Map.Entry<String, ConfigValue>> it = entrySet1.iterator();
        it.next();
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from iterator.remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testValuesIterationAndCaching() {
        Map<String, String> data = new HashMap<>();
        data.put("k1", "v1");
        data.put("k2", null);
        ConfigValueMapStringView view = createView(data);

        Collection<ConfigValue> values1 = view.values();
        Collection<ConfigValue> values2 = view.values();
        // values collection should be cached
        assertSame(values1, values2);
        assertEquals(2, values1.size());

        Iterator<ConfigValue> it = values1.iterator();
        boolean sawV1 = false;
        boolean sawNull = false;
        while (it.hasNext()) {
            ConfigValue cv = it.next();
            if (cv == null) {
                sawNull = true;
            } else {
                sawV1 = true;
                assertEquals("v1", cv.getValue());
                assertEquals(SOURCE_NAME, cv.getConfigSourceName());
                assertEquals(SOURCE_ORDINAL, cv.getConfigSourceOrdinal());
            }
        }
        assertTrue(sawV1);
        assertTrue(sawNull);

        // Ensure collection is unmodifiable – remove should throw
        try {
            values1.remove(values1.iterator().next());
            fail("Expected UnsupportedOperationException from values.remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testEntrySetAndValuesReflectDelegateChangesBeforeConstruction() {
        // The view must reflect the state of the delegate at construction time.
        Map<String, String> mutable = new HashMap<>();
        mutable.put("a", "1");
        ConfigValueMapStringView view = createView(mutable);

        // Change the underlying mutable map after view creation – view should see the change because it wraps the map
        mutable.put("b", "2");
        assertEquals(2, view.size());
        assertTrue(view.containsKey("b"));
        assertNotNull(view.get("b"));
    }

    @Test
    public void testToConfigValueFields() {
        // Directly test that the ConfigValue produced by get() contains the correct source metadata.
        Map<String, String> data = new HashMap<>();
        data.put("prop", "value");
        ConfigValueMapStringView view = createView(data);

        ConfigValue cv = view.get("prop");
        assertEquals("prop", cv.getName());
        assertEquals("value", cv.getValue());
        assertEquals("value", cv.getRawValue());
        assertEquals(SOURCE_NAME, cv.getConfigSourceName());
        assertEquals(SOURCE_ORDINAL, cv.getConfigSourceOrdinal());

        // The other accessor methods (profile, source position, etc.) are not set by the builder used in the view,
        // they should therefore return null / 0 as per the default implementation.
        assertNull(cv.getProfile());
        assertEquals(0, cv.getSourceOrdinal()); // delegated to getConfigSourceOrdinal
        assertEquals(0, cv.getConfigSourceOrdinal()); // actually set, should be SOURCE_ORDINAL
        // Verify that getSourceOrdinal() delegates to getConfigSourceOrdinal()
        assertEquals(cv.getConfigSourceOrdinal(), cv.getSourceOrdinal());
    }
}
