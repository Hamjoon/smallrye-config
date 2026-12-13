package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConfigValueMapViewTest {

    /** Helper to create a ConfigValue with the given name and value. */
    private ConfigValue cv(final String name, final String value) {
        // The builder API of ConfigValue is not fully detailed in the prompt,
        // but the public static builder() method returns a ConfigValueBuilder
        // that provides withName(String) and withValue(String) (as typical for such builders).
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    /** Creates a map with a few entries and optionally a null ConfigValue. */
    private Map<String, ConfigValue> createDelegate(boolean includeNull) {
        Map<String, ConfigValue> map = new LinkedHashMap<>();
        map.put("alpha", cv("alpha", "A"));
        map.put("beta", cv("beta", "B"));
        map.put("gamma", cv("gamma", "C"));
        if (includeNull) {
            map.put("nullKey", null);
        }
        return map;
    }

    @Test
    public void sizeAndIsEmpty_behaveAsDelegate() {
        ConfigValueMapView emptyView = new ConfigValueMapView(Collections.emptyMap());
        assertEquals(0, emptyView.size());
        assertTrue(emptyView.isEmpty());

        ConfigValueMapView view = new ConfigValueMapView(createDelegate(false));
        assertEquals(3, view.size());
        assertFalse(view.isEmpty());
    }

    @Test
    public void containsKey_reflectsDelegateContents() {
        ConfigValueMapView view = new ConfigValueMapView(createDelegate(false));
        assertTrue(view.containsKey("alpha"));
        assertTrue(view.containsKey("beta"));
        assertFalse(view.containsKey("delta"));
        // null key is not present (delegate does not contain it)
        assertFalse(view.containsKey(null));
    }

    @Test
    public void containsValue_usesValuesCollection() {
        ConfigValueMapView view = new ConfigValueMapView(createDelegate(false));
        assertTrue(view.containsValue("A"));
        assertTrue(view.containsValue("B"));
        assertFalse(view.containsValue("Z"));
        // null value is not present unless we add a null ConfigValue
        assertFalse(view.containsValue(null));

        ConfigValueMapView viewWithNull = new ConfigValueMapView(createDelegate(true));
        assertTrue(viewWithNull.containsValue(null));
    }

    @Test
    public void get_returnsUnderlyingConfigValueOrNull() {
        ConfigValueMapView view = new ConfigValueMapView(createDelegate(false));
        assertEquals("A", view.get("alpha"));
        assertEquals("B", view.get("beta"));
        assertNull(view.get("nonexistent"));
        assertNull(view.get(null));

        ConfigValueMapView viewWithNull = new ConfigValueMapView(createDelegate(true));
        assertNull(viewWithNull.get("nullKey"));
    }

    @Test
    public void keySet_isDelegateKeySet() {
        Map<String, ConfigValue> delegate = createDelegate(false);
        ConfigValueMapView view = new ConfigValueMapView(delegate);
        Set<String> keys = view.keySet();

        // keySet should be equal to the delegate's keySet (order preserved because we used LinkedHashMap)
        assertEquals(delegate.keySet(), keys);
        // The returned set is unmodifiable because delegate was wrapped with Collections.unmodifiableMap
        try {
            keys.remove("alpha");
            fail("Expected UnsupportedOperationException when modifying keySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void entrySet_iteratesCorrectlyAndIsImmutable() {
        ConfigValueMapView view = new ConfigValueMapView(createDelegate(false));
        Set<Map.Entry<String, String>> entries = view.entrySet();

        // Verify size matches delegate
        assertEquals(3, entries.size());

        // Verify iteration order and values
        Iterator<Map.Entry<String, String>> it = entries.iterator();
        Map.Entry<String, String> e1 = it.next();
        assertEquals("alpha", e1.getKey());
        assertEquals("A", e1.getValue());

        Map.Entry<String, String> e2 = it.next();
        assertEquals("beta", e2.getKey());
        assertEquals("B", e2.getValue());

        Map.Entry<String, String> e3 = it.next();
        assertEquals("gamma", e3.getKey());
        assertEquals("C", e3.getValue());

        assertFalse(it.hasNext());

        // Entries should be immutable (SimpleImmutableEntry)
        try {
            e1.setValue("X");
            fail("Expected UnsupportedOperationException when trying to modify entry value");
        } catch (UnsupportedOperationException expected) {
            // SimpleImmutableEntry throws UnsupportedOperationException on setValue
        }

        // The entrySet itself should not support removal
        try {
            entries.remove(e1);
            fail("Expected UnsupportedOperationException when removing from entrySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void entrySet_handlesNullConfigValue() {
        ConfigValueMapView view = new ConfigValueMapView(createDelegate(true));
        Set<Map.Entry<String, String>> entries = view.entrySet();

        // Find the entry with key "nullKey"
        Map.Entry<String, String> nullEntry = null;
        for (Map.Entry<String, String> e : entries) {
            if ("nullKey".equals(e.getKey())) {
                nullEntry = e;
                break;
            }
        }
        assertNotNull("Entry for nullKey should exist", nullEntry);
        assertNull("Value for a null ConfigValue should be null", nullEntry.getValue());
    }

    @Test
    public void values_iteratesCorrectlyAndHandlesNulls() {
        ConfigValueMapView view = new ConfigValueMapView(createDelegate(true));
        Collection<String> values = view.values();

        // Expected values in insertion order (LinkedHashMap preserves order)
        List<String> expected = Arrays.asList("A", "B", "C", null);
        assertThat(values, contains(expected.toArray()));

        // Verify iterator behavior
        Iterator<String> it = values.iterator();
        assertEquals("A", it.next());
        assertEquals("B", it.next());
        assertEquals("C", it.next());
        assertNull(it.next());
        assertFalse(it.hasNext());

        // values collection should be unmodifiable (remove unsupported)
        try {
            values.remove("A");
            fail("Expected UnsupportedOperationException when removing from values collection");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void values_collectionSizeMatchesDelegate() {
        ConfigValueMapView view = new ConfigValueMapView(createDelegate(false));
        assertEquals(3, view.values().size());

        ConfigValueMapView viewWithNull = new ConfigValueMapView(createDelegate(true));
        assertEquals(4, viewWithNull.values().size());
    }
}
