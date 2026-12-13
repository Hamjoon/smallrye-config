package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConfigValueMapViewTest {

    private ConfigValue cv(String name, String value) {
        // Use the builder provided by ConfigValue to create an instance.
        // The builder API is not fully documented in the snippet, but typical usage
        // includes withName(..) and withValue(..) followed by build().
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    @Test
    public void testSizeAndIsEmpty() {
        Map<String, ConfigValue> empty = new HashMap<>();
        ConfigValueMapView emptyView = new ConfigValueMapView(empty);
        assertEquals(0, emptyView.size());
        assertTrue(emptyView.isEmpty());

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("a", cv("a", "1"));
        map.put("b", cv("b", "2"));
        ConfigValueMapView view = new ConfigValueMapView(map);
        assertEquals(2, view.size());
        assertFalse(view.isEmpty());
    }

    @Test
    public void testContainsKey() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("key1", cv("key1", "val1"));
        ConfigValueMapView view = new ConfigValueMapView(map);

        assertTrue(view.containsKey("key1"));
        assertFalse(view.containsKey("missing"));
        // also verify that null key handling follows delegate contract
        assertFalse(view.containsKey(null));
    }

    @Test
    public void testContainsValue() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("k1", cv("k1", "v1"));
        map.put("k2", cv("k2", null)); // ConfigValue with null underlying value
        ConfigValueMapView view = new ConfigValueMapView(map);

        assertTrue(view.containsValue("v1"));
        assertTrue(view.containsValue(null)); // because one entry has a null value
        assertFalse(view.containsValue("missing"));
    }

    @Test
    public void testGet() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("present", cv("present", "theValue"));
        map.put("nullValue", cv("nullValue", null));
        ConfigValueMapView view = new ConfigValueMapView(map);

        assertEquals("theValue", view.get("present"));
        assertNull(view.get("nullValue"));
        assertNull(view.get("absent"));
    }

    @Test
    public void testKeySetIsUnmodifiableAndReflectsDelegate() {
        Map<String, ConfigValue> mutable = new HashMap<>();
        mutable.put("x", cv("x", "1"));
        ConfigValueMapView view = new ConfigValueMapView(mutable);

        Set<String> keys = view.keySet();
        assertThat(keys, containsInAnyOrder("x"));

        // The key set returned by an unmodifiable map must throw on modification
        try {
            keys.add("new");
            fail("Expected UnsupportedOperationException when adding to keySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The underlying mutable map can still be changed before view creation,
        // but after view creation the view reflects those changes because it wraps an
        // unmodifiable view of the same map instance.
        mutable.put("y", cv("y", "2"));
        assertThat(view.keySet(), containsInAnyOrder("x", "y"));
    }

    @Test
    public void testEntrySetIterationAndImmutability() {
        Map<String, ConfigValue> map = new LinkedHashMap<>(); // preserve order for iteration test
        map.put("one", cv("one", "1"));
        map.put("two", cv("two", null)); // null underlying value
        ConfigValueMapView view = new ConfigValueMapView(map);

        Set<Map.Entry<String, String>> entrySet = view.entrySet();
        assertEquals(2, entrySet.size());

        Iterator<Map.Entry<String, String>> it = entrySet.iterator();

        Map.Entry<String, String> e1 = it.next();
        assertEquals("one", e1.getKey());
        assertEquals("1", e1.getValue());

        // SimpleImmutableEntry does not support setValue
        try {
            e1.setValue("new");
            fail("Expected UnsupportedOperationException from setValue on immutable entry");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        Map.Entry<String, String> e2 = it.next();
        assertEquals("two", e2.getKey());
        assertNull(e2.getValue());

        // iterator.remove() must throw UnsupportedOperationException
        it = entrySet.iterator();
        it.next(); // move to first
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from iterator.remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // entrySet should be cached – calling twice returns same instance
        assertSame(entrySet, view.entrySet());
    }

    @Test
    public void testValuesIterationAndImmutability() {
        Map<String, ConfigValue> map = new LinkedHashMap<>();
        map.put("a", cv("a", "alpha"));
        map.put("b", cv("b", null));
        ConfigValueMapView view = new ConfigValueMapView(map);

        Collection<String> values = view.values();
        assertEquals(2, values.size());

        Iterator<String> it = values.iterator();

        String v1 = it.next();
        assertEquals("alpha", v1);

        String v2 = it.next();
        assertNull(v2);

        // iterator.remove() must throw UnsupportedOperationException
        it = values.iterator();
        it.next();
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from values iterator remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // values collection should be cached – calling twice returns same instance
        assertSame(values, view.values());
    }

    @Test
    public void testEntrySetAndValuesReflectChangesInUnderlyingMap() {
        Map<String, ConfigValue> mutable = new HashMap<>();
        mutable.put("k", cv("k", "v"));
        ConfigValueMapView view = new ConfigValueMapView(mutable);

        assertEquals(1, view.entrySet().size());
        assertEquals(1, view.values().size());

        // modify underlying map after view creation
        mutable.put("newKey", cv("newKey", "newVal"));
        // The view reflects the change because it wraps an unmodifiable view of the same map
        assertEquals(2, view.entrySet().size());
        assertEquals(2, view.values().size());
        assertTrue(view.containsKey("newKey"));
        assertTrue(view.containsValue("newVal"));
    }
}
