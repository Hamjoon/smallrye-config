package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigValueMapViewTest {

    /** -----------------------------------------------------------------------
     *  Helper methods
     * ----------------------------------------------------------------------- */
    private ConfigValue cv(String name, String value) {
        // The builder API is part of the public contract of ConfigValue.
        // It is expected to provide a fluent way to set the name and value and then build the instance.
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    private ConfigValue cvNull(String name) {
        // ConfigValue whose getValue() returns null (value not set)
        return ConfigValue.builder()
                .withName(name)
                .withValue(null)
                .build();
    }

    /** -----------------------------------------------------------------------
     *  1. size() / isEmpty()
     * ----------------------------------------------------------------------- */
    @Test
    public void testSizeAndIsEmpty() {
        Map<String, ConfigValue> map = new HashMap<>();
        ConfigValueMapView view = new ConfigValueMapView(map);
        assertEquals(0, view.size());
        assertTrue(view.isEmpty());

        map.put("a", cv("a", "A"));
        assertEquals(1, view.size());
        assertFalse(view.isEmpty());

        map.put("b", cv("b", "B"));
        assertEquals(2, view.size());
    }

    /** -----------------------------------------------------------------------
     *  2. containsKey(Object)
     * ----------------------------------------------------------------------- */
    @Test
    public void testContainsKey() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("key1", cv("key1", "value1"));
        ConfigValueMapView view = new ConfigValueMapView(map);

        assertTrue(view.containsKey("key1"));
        assertFalse(view.containsKey("missing"));
        // null key – delegate map does not contain null, should return false
        assertFalse(view.containsKey(null));
    }

    /** -----------------------------------------------------------------------
     *  3. containsValue(Object)
     * ----------------------------------------------------------------------- */
    @Test
    public void testContainsValue() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("k1", cv("k1", "v1"));
        map.put("k2", cv("k2", null)); // ConfigValue whose value is null
        ConfigValueMapView view = new ConfigValueMapView(map);

        assertTrue(view.containsValue("v1"));
        assertTrue(view.containsValue(null)); // because one entry has a null value
        assertFalse(view.containsValue("non‑existent"));
    }

    /** -----------------------------------------------------------------------
     *  4. get(Object)
     * ----------------------------------------------------------------------- */
    @Test
    public void testGet() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("x", cv("x", "X"));
        map.put("nullVal", cvNull("nullVal"));
        ConfigValueMapView view = new ConfigValueMapView(map);

        assertEquals("X", view.get("x"));
        assertNull(view.get("nullVal")); // value inside ConfigValue is null
        assertNull(view.get("missing")); // key not present
        assertNull(view.get(null));      // null key – delegate returns null
    }

    /** -----------------------------------------------------------------------
     *  5. keySet()
     * ----------------------------------------------------------------------- */
    @Test
    public void testKeySet() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("a", cv("a", "A"));
        map.put("b", cv("b", "B"));
        ConfigValueMapView view = new ConfigValueMapView(map);

        Set<String> ks = view.keySet();
        assertEquals(2, ks.size());
        assertTrue(ks.containsAll(Arrays.asList("a", "b")));

        // keySet should reflect changes to the underlying mutable map
        map.put("c", cv("c", "C"));
        assertTrue(view.keySet().contains("c"));
    }

    /** -----------------------------------------------------------------------
     *  6. entrySet() – basic contract
     * ----------------------------------------------------------------------- */
    @Test
    public void testEntrySetBasic() {
        Map<String, ConfigValue> map = new LinkedHashMap<>(); // preserve order for deterministic iteration
        map.put("k1", cv("k1", "v1"));
        map.put("k2", cvNull("k2")); // value null
        ConfigValueMapView view = new ConfigValueMapView(map);

        Set<Map.Entry<String, String>> entries = view.entrySet();
        assertEquals(2, entries.size());

        Iterator<Map.Entry<String, String>> it = entries.iterator();

        Map.Entry<String, String> e1 = it.next();
        assertEquals("k1", e1.getKey());
        assertEquals("v1", e1.getValue());

        Map.Entry<String, String> e2 = it.next();
        assertEquals("k2", e2.getKey());
        assertNull(e2.getValue());

        assertFalse(it.hasNext());

        // entrySet should be cached – subsequent calls return the same instance
        assertSame(entries, view.entrySet());
    }

    /** -----------------------------------------------------------------------
     *  7. entrySet() – reflects live changes in the underlying map
     * ----------------------------------------------------------------------- */
    @Test
    public void testEntrySetReflectsUnderlyingChanges() {
        Map<String, ConfigValue> mutable = new HashMap<>();
        mutable.put("first", cv("first", "1"));
        ConfigValueMapView view = new ConfigValueMapView(mutable);

        Set<Map.Entry<String, String>> entries1 = view.entrySet();
        assertEquals(1, entries1.size());

        // modify original map after view creation
        mutable.put("second", cv("second", "2"));

        Set<Map.Entry<String, String>> entries2 = view.entrySet();
        // Same cached Set instance, but its size must reflect the updated map
        assertSame(entries1, entries2);
        assertEquals(2, entries2.size());

        // Verify new entry appears
        boolean found = false;
        for (Map.Entry<String, String> e : entries2) {
            if ("second".equals(e.getKey())) {
                assertEquals("2", e.getValue());
                found = true;
            }
        }
        assertTrue(found);
    }

    /** -----------------------------------------------------------------------
     *  8. values() – basic contract
     * ----------------------------------------------------------------------- */
    @Test
    public void testValuesBasic() {
        Map<String, ConfigValue> map = new LinkedHashMap<>();
        map.put("a", cv("a", "A"));
        map.put("b", cvNull("b")); // null value
        ConfigValueMapView view = new ConfigValueMapView(map);

        Collection<String> vals = view.values();
        assertEquals(2, vals.size());

        Iterator<String> it = vals.iterator();
        assertEquals("A", it.next());
        assertNull(it.next());
        assertFalse(it.hasNext());

        // values collection should be cached
        assertSame(vals, view.values());
    }

    /** -----------------------------------------------------------------------
     *  9. values() – reflects live changes
     * ----------------------------------------------------------------------- */
    @Test
    public void testValuesReflectsUnderlyingChanges() {
        Map<String, ConfigValue> mutable = new HashMap<>();
        mutable.put("k", cv("k", "v"));
        ConfigValueMapView view = new ConfigValueMapView(mutable);

        Collection<String> vals1 = view.values();
        assertEquals(1, vals1.size());

        mutable.put("k2", cv("k2", "v2"));
        Collection<String> vals2 = view.values();
        assertSame(vals1, vals2);
        assertEquals(2, vals2.size());

        // Ensure new value appears
        assertTrue(vals2.contains("v2"));
    }

    /** -----------------------------------------------------------------------
     *  10. Immutability – attempts to modify the view must fail
     * ----------------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testPutThrows() {
        Map<String, ConfigValue> map = new HashMap<>();
        ConfigValueMapView view = new ConfigValueMapView(map);
        // AbstractMap implements put() delegating to entrySet – which is immutable.
        view.put("newKey", "newValue");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testEntrySetRemoveThrows() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("x", cv("x", "X"));
        ConfigValueMapView view = new ConfigValueMapView(map);
        Iterator<Map.Entry<String, String>> it = view.entrySet().iterator();
        it.next();
        it.remove(); // should throw because underlying entrySet is immutable
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testValuesRemoveThrows() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("y", cv("y", "Y"));
        ConfigValueMapView view = new ConfigValueMapView(map);
        Iterator<String> it = view.values().iterator();
        it.next();
        it.remove(); // Unsupported
    }

    /** -----------------------------------------------------------------------
     *  11. Null handling in constructor – passing a null delegate should NPE
     * ----------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullDelegate() {
        new ConfigValueMapView(null);
    }

    /** -----------------------------------------------------------------------
     *  12. Equality of entries – ensure SimpleImmutableEntry equals contract works
     * ----------------------------------------------------------------------- */
    @Test
    public void testEntryEquality() {
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("k", cv("k", "v"));
        ConfigValueMapView view = new ConfigValueMapView(map);

        Map.Entry<String, String> entry = view.entrySet().iterator().next();
        Map.Entry<String, String> expected = new AbstractMap.SimpleImmutableEntry<>("k", "v");
        assertEquals(expected, entry);
        assertEquals(expected.hashCode(), entry.hashCode());
    }
}
