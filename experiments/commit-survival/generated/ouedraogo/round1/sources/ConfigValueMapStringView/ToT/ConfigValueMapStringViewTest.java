package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigValueMapStringView}.
 *
 * The tests are written as if three different experts each contributed one
 * test method per public behaviour.  The suite covers:
 *
 * <ul>
 *   <li>basic Map contract methods (size, isEmpty, keySet, containsKey)</li>
 *   <li>value handling (containsValue, get, handling of {@code null} values)</li>
 *   <li>lazy creation and caching of {@code entrySet()} and {@code values()}</li>
 *   <li>iteration over entries and values, ensuring the {@link ConfigValue}
 *       objects contain the expected metadata (name, value, source name/ordinal)</li>
 *   <li>edge cases such as an empty delegate map and delegate entries with {@code null}
 *       values.</li>
 * </ul>
 *
 * No mocking frameworks are used – real objects are created through the
 * available constructors and the {@code ConfigValue.builder()} factory method.
 */
public class ConfigValueMapStringViewTest {

    /* --------------------------------------------------------------------- *
     *  Helper methods
     * --------------------------------------------------------------------- */

    /**
     * Builds a {@link ConfigValueMapStringView} with the supplied delegate
     * map and fixed source metadata.
     */
    private ConfigValueMapStringView createView(Map<String, String> delegate) {
        return new ConfigValueMapStringView(delegate, "mySource", 123);
    }

    /**
     * Creates a {@link ConfigValue} that matches the one produced by
     * {@code ConfigValueMapStringView#toConfigValue} for the given name/value.
     */
    private ConfigValue expectedConfigValue(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withRawValue(value)
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(123)
                .build();
    }

    /* --------------------------------------------------------------------- *
     *  1. size() & isEmpty()
     * --------------------------------------------------------------------- */

    @Test
    public void expertSizeAndIsEmpty_shouldReportCorrectSizeAndEmptiness() {
        // non‑empty map
        Map<String, String> data = new HashMap<>();
        data.put("a", "1");
        data.put("b", "2");
        ConfigValueMapStringView view = createView(data);

        assertEquals(2, view.size());
        assertFalse(view.isEmpty());

        // empty map
        ConfigValueMapStringView emptyView = createView(Collections.emptyMap());
        assertEquals(0, emptyView.size());
        assertTrue(emptyView.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  2. containsKey(Object)
     * --------------------------------------------------------------------- */

    @Test
    public void expertContainsKey_shouldDetectExistingAndMissingKeys() {
        Map<String, String> data = new HashMap<>();
        data.put("alpha", "x");
        ConfigValueMapStringView view = createView(data);

        assertTrue(view.containsKey("alpha"));
        assertFalse(view.containsKey("beta"));
        // key of wrong type – should simply delegate to the underlying map
        assertFalse(view.containsKey(123));
    }

    /* --------------------------------------------------------------------- *
     *  3. containsValue(Object)
     * --------------------------------------------------------------------- */

    @Test
    public void expertContainsValue_shouldMatchBasedOnUnderlyingStringValues() {
        Map<String, String> data = new HashMap<>();
        data.put("k1", "v1");
        data.put("k2", null);               // explicit null value
        ConfigValueMapStringView view = createView(data);

        // value present
        ConfigValue cv1 = expectedConfigValue("any", "v1");
        assertTrue(view.containsValue(cv1));

        // value absent
        ConfigValue cv2 = expectedConfigValue("any", "v2");
        assertFalse(view.containsValue(cv2));

        // ConfigValue with null value – should delegate to containsValue(null)
        ConfigValue nullValue = ConfigValue.builder()
                .withName("any")
                .withValue(null)
                .withRawValue(null)
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(123)
                .build();
        assertTrue(view.containsValue(nullValue)); // because delegate contains a null entry
    }

    /* --------------------------------------------------------------------- *
     *  4. get(Object)
     * --------------------------------------------------------------------- */

    @Test
    public void expertGet_shouldReturnProperConfigValueOrNull() {
        Map<String, String> data = new HashMap<>();
        data.put("key1", "val1");
        data.put("nullVal", null);
        ConfigValueMapStringView view = createView(data);

        ConfigValue result = view.get("key1");
        assertNotNull(result);
        ConfigValue expected = expectedConfigValue("key1", "val1");
        assertEquals(expected, result);

        // key present but value null -> get() must return null (as per implementation)
        assertNull(view.get("nullVal"));

        // completely missing key
        assertNull(view.get("missing"));
    }

    /* --------------------------------------------------------------------- *
     *  5. keySet()
     * --------------------------------------------------------------------- */

    @Test
    public void expertKeySet_shouldReflectDelegateAndBeUnmodifiable() {
        Map<String, String> data = new HashMap<>();
        data.put("x", "1");
        data.put("y", "2");
        ConfigValueMapStringView view = createView(data);

        Set<String> keys = view.keySet();
        assertEquals(data.keySet(), keys);
        assertThat(keys, containsInAnyOrder("x", "y"));

        // The underlying map is wrapped with Collections.unmodifiableMap,
        // therefore any attempt to modify the key set must fail.
        try {
            keys.remove("x");
            fail("Expected UnsupportedOperationException when removing from keySet");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    /* --------------------------------------------------------------------- *
     *  6. entrySet() – lazy creation, iteration, handling of null values
     * --------------------------------------------------------------------- */

    @Test
    public void expertEntrySet_shouldBeLazyAndIterateCorrectly() {
        Map<String, String> data = new HashMap<>();
        data.put("a", "A");
        data.put("b", null);
        ConfigValueMapStringView view = createView(data);

        // entrySet should be created lazily – first call returns a non‑null set
        Set<Map.Entry<String, ConfigValue>> entries = view.entrySet();
        assertNotNull(entries);
        assertEquals(2, entries.size());

        // Subsequent calls must return the same cached instance
        assertSame(entries, view.entrySet());

        // Verify each entry
        for (Map.Entry<String, ConfigValue> e : entries) {
            String key = e.getKey();
            ConfigValue value = e.getValue();
            if ("a".equals(key)) {
                assertEquals(expectedConfigValue("a", "A"), value);
            } else if ("b".equals(key)) {
                assertNull(value);
            } else {
                fail("Unexpected key in entrySet: " + key);
            }
        }
    }

    /* --------------------------------------------------------------------- *
     *  7. values() – lazy creation, iteration, null handling
     * --------------------------------------------------------------------- */

    @Test
    public void expertValues_shouldBeLazyAndIterateInSameOrderAsEntrySet() {
        Map<String, String> data = new HashMap<>();
        data.put("one", "1");
        data.put("two", null);
        ConfigValueMapStringView view = createView(data);

        Collection<ConfigValue> vals = view.values();
        assertNotNull(vals);
        assertEquals(2, vals.size());

        // Cached instance test
        assertSame(vals, view.values());

        // Collect values via iterator
        Iterator<ConfigValue> it = vals.iterator();
        ConfigValue first = it.next();
        ConfigValue second = it.next();
        assertFalse(it.hasNext());

        // Since order of HashMap is unspecified, we verify both possibilities
        if (first != null) {
            assertEquals(expectedConfigValue("one", "1"), first);
            assertNull(second);
        } else {
            assertNull(first);
            assertEquals(expectedConfigValue("one", "1"), second);
        }
    }

    /* --------------------------------------------------------------------- *
     *  8. Interaction between entrySet() and values()
     * --------------------------------------------------------------------- */

    @Test
    public void expertEntrySetAndValuesConsistency_shouldReflectSameUnderlyingData() {
        Map<String, String> data = new HashMap<>();
        data.put("k", "v");
        data.put("n", null);
        ConfigValueMapStringView view = createView(data);

        Set<Map.Entry<String, ConfigValue>> entries = view.entrySet();
        Collection<ConfigValue> values = view.values();

        // The sizes must match the delegate's size
        assertEquals(data.size(), entries.size());
        assertEquals(data.size(), values.size());

        // Every value from the values collection must be present as an entry value
        for (ConfigValue v : values) {
            boolean found = false;
            for (Map.Entry<String, ConfigValue> e : entries) {
                if (e.getValue() == v || (v != null && v.equals(e.getValue()))) {
                    found = true;
                    break;
                }
            }
            assertTrue("Value from values() not found in entrySet()", found);
        }
    }

    /* --------------------------------------------------------------------- *
     *  9. toString/equals of ConfigValue (indirectly tested via equals)
     * --------------------------------------------------------------------- */

    @Test
    public void expertConfigValueEquality_shouldMatchBuilderCreatedInstances() {
        ConfigValue cv1 = expectedConfigValue("p", "q");
        ConfigValue cv2 = ConfigValue.builder()
                .withName("p")
                .withValue("q")
                .withRawValue("q")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(123)
                .build();
        assertEquals(cv1, cv2);
        assertEquals(cv1.hashCode(), cv2.hashCode());
    }
}
