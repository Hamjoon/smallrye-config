package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class ConfigValueMapViewTest {

    /** Helper method to build a ConfigValue with the given name and value. */
    private ConfigValue cv(String name, String value) {
        // The builder API is part of the public ConfigValue class.
        // It provides withName(..) and withValue(..) methods and a build() method.
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    /** -----------------------------------------------------------------------
     *  Public methods of ConfigValueMapView (including signatures)
     *  -----------------------------------------------------------------------
     *  ConfigValueMapView(Map<String, ConfigValue> delegate)               // package‑private ctor
     *  int size()
     *  boolean isEmpty()
     *  boolean containsKey(Object key)
     *  boolean containsValue(Object value)
     *  String get(Object key)
     *  Set<String> keySet()
     *  Set<Map.Entry<String, String>> entrySet()
     *  Collection<String> values()
     *  ----------------------------------------------------------------------- */

    @Test
    public void testSizeAndIsEmpty_onEmptyMap() {
        Map<String, ConfigValue> delegate = Collections.emptyMap();
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        assertEquals(0, view.size());
        assertTrue(view.isEmpty());
    }

    @Test
    public void testSizeAndIsEmpty_onNonEmptyMap() {
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("a", cv("a", "valueA"));
        delegate.put("b", cv("b", "valueB"));
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        assertEquals(2, view.size());
        assertFalse(view.isEmpty());
    }

    @Test
    public void testContainsKey() {
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("key1", cv("key1", "val1"));
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        assertTrue(view.containsKey("key1"));
        assertFalse(view.containsKey("missing"));
        assertFalse(view.containsKey(null)); // delegate does not contain null keys
    }

    @Test
    public void testContainsValue_simple() {
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("k1", cv("k1", "v1"));
        delegate.put("k2", cv("k2", "v2"));
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        assertTrue(view.containsValue("v1"));
        assertTrue(view.containsValue("v2"));
        assertFalse(view.containsValue("v3"));
    }

    @Test
    public void testContainsValue_withNullValue() {
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("nullKey", cv("nullKey", null));
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        assertTrue(view.containsValue(null));
        assertFalse(view.containsValue("something"));
    }

    @Test
    public void testGet_existingAndMissingKeys() {
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("present", cv("present", "presentValue"));
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        assertEquals("presentValue", view.get("present"));
        assertNull(view.get("absent"));
        assertNull(view.get(null)); // delegate.get(null) returns null
    }

    @Test
    public void testKeySet_reflectsDelegateKeys() {
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("k1", cv("k1", "v1"));
        delegate.put("k2", cv("k2", "v2"));
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        Set<String> keys = view.keySet();
        assertThat(keys, containsInAnyOrder("k1", "k2"));
        // verify that the returned set is unmodifiable (attempting to add should fail)
        try {
            keys.add("newKey");
            fail("keySet should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testValues_collection() {
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("k1", cv("k1", "v1"));
        delegate.put("k2", cv("k2", null));
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        Collection<String> values = view.values();
        assertEquals(2, values.size());
        assertTrue(values.contains("v1"));
        assertTrue(values.contains(null));

        // iterator order is unspecified; just verify all elements are present
        List<String> copy = new ArrayList<>(values);
        assertThat(copy, containsInAnyOrder("v1", null));

        // values collection should be unmodifiable
        try {
            values.add("new");
            fail("values collection should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testEntrySet_contentsAndImmutability() {
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("k1", cv("k1", "v1"));
        delegate.put("k2", cv("k2", null));
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        Set<Map.Entry<String, String>> entries = view.entrySet();
        assertEquals(2, entries.size());

        // verify each entry maps to the appropriate value (including null)
        Map<String, String> expected = new HashMap<>();
        expected.put("k1", "v1");
        expected.put("k2", null);

        for (Map.Entry<String, String> e : entries) {
            assertTrue(expected.containsKey(e.getKey()));
            assertEquals(expected.get(e.getKey()), e.getValue());

            // entries are SimpleImmutableEntry – setValue must throw UnsupportedOperationException
            try {
                e.setValue("new");
                fail("Entry should be immutable");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }

        // entrySet should be unmodifiable as a whole
        try {
            entries.add(new AbstractMap.SimpleImmutableEntry<>("k3", "v3"));
            fail("entrySet should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testUnmodifiableMap_putThrowsException() {
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("a", cv("a", "1"));
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        try {
            view.put("b", "2");
            fail("put should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            view.remove("a");
            fail("remove should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            view.clear();
            fail("clear should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testIterator_behaviourWhenDelegateIsModifiedAfterConstruction() {
        // The view wraps an unmodifiable copy of the delegate map at construction time.
        Map<String, ConfigValue> mutable = new HashMap<>();
        mutable.put("x", cv("x", "vx"));
        ConfigValueMapView view = new ConfigValueMapView(mutable);

        // modify the original map after the view has been created
        mutable.put("y", cv("y", "vy"));

        // view must NOT see the new entry because it stored an unmodifiable snapshot
        assertEquals(1, view.size());
        assertFalse(view.containsKey("y"));
        assertNull(view.get("y"));
    }
}
