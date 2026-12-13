package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConfigValueMapViewTest {

    /**
     * Helper to create a {@link ConfigValue} with the supplied name and value.
     * The {@code ConfigValue.builder()} API is part of the public API of this
     * library – we assume it follows the typical builder pattern with
     * {@code withName}, {@code withValue} and {@code build()} methods.
     */
    private static ConfigValue cv(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    @Test
    public void emptyMapBehaviour() {
        Map<String, ConfigValue> empty = Collections.emptyMap();
        ConfigValueMapView view = new ConfigValueMapView(empty);

        assertEquals(0, view.size());
        assertTrue(view.isEmpty());

        assertFalse(view.containsKey("any"));
        assertFalse(view.containsValue("any"));

        assertNull(view.get("any"));
        assertTrue(view.keySet().isEmpty());
        assertTrue(view.entrySet().isEmpty());
        assertTrue(view.values().isEmpty());
    }

    @Test
    public void basicOperationsWithNonNullValues() {
        // Preserve insertion order to make iterator assertions deterministic
        Map<String, ConfigValue> source = new LinkedHashMap<>();
        source.put("alpha", cv("alpha", "A"));
        source.put("beta", cv("beta", "B"));
        source.put("gamma", cv("gamma", "C"));

        ConfigValueMapView view = new ConfigValueMapView(source);

        // size / emptiness
        assertEquals(3, view.size());
        assertFalse(view.isEmpty());

        // containsKey
        assertTrue(view.containsKey("alpha"));
        assertTrue(view.containsKey("beta"));
        assertFalse(view.containsKey("delta"));

        // get
        assertEquals("A", view.get("alpha"));
        assertEquals("B", view.get("beta"));
        assertNull(view.get("delta"));

        // containsValue – uses values() collection
        assertTrue(view.containsValue("A"));
        assertTrue(view.containsValue("C"));
        assertFalse(view.containsValue("Z"));

        // keySet – should be the same set instance as the delegate's keySet
        Set<String> keySet = view.keySet();
        assertEquals(new LinkedHashSet<>(Arrays.asList("alpha", "beta", "gamma")), keySet);
        // keySet is unmodifiable because the delegate map is wrapped with Collections.unmodifiableMap
        try {
            keySet.remove("alpha");
            fail("keySet should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // entrySet – iterator order must follow the delegate map order
        Iterator<Map.Entry<String, String>> entryIt = view.entrySet().iterator();
        Map.Entry<String, String> e1 = entryIt.next();
        assertEquals("alpha", e1.getKey());
        assertEquals("A", e1.getValue());

        Map.Entry<String, String> e2 = entryIt.next();
        assertEquals("beta", e2.getKey());
        assertEquals("B", e2.getValue());

        Map.Entry<String, String> e3 = entryIt.next();
        assertEquals("gamma", e3.getKey());
        assertEquals("C", e3.getValue());

        assertFalse(entryIt.hasNext());

        // entries must be immutable – attempting to modify throws UnsupportedOperationException
        try {
            e1.setValue("new");
            fail("Entry should be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // values collection – iterator order matches the map order
        Iterator<String> valIt = view.values().iterator();
        assertEquals("A", valIt.next());
        assertEquals("B", valIt.next());
        assertEquals("C", valIt.next());
        assertFalse(valIt.hasNext());

        // values collection is also unmodifiable (remove not supported)
        try {
            view.values().remove("A");
            fail("values collection should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void handlingOfNullConfigValueAndNullValue() {
        Map<String, ConfigValue> source = new LinkedHashMap<>();
        // Normal entry
        source.put("present", cv("present", "value"));
        // Entry with a ConfigValue that holds a null value
        source.put("nullValue", ConfigValue.builder()
                .withName("nullValue")
                .withValue(null)
                .build());
        // Entry whose ConfigValue itself is null
        source.put("nullConfig", null);

        ConfigValueMapView view = new ConfigValueMapView(source);

        // size reflects all keys, even those mapping to null
        assertEquals(3, view.size());

        // containsKey works for all keys
        assertTrue(view.containsKey("nullValue"));
        assertTrue(view.containsKey("nullConfig"));

        // get – null value when ConfigValue is null or when its getValue() returns null
        assertEquals("value", view.get("present"));
        assertNull(view.get("nullValue"));
        assertNull(view.get("nullConfig"));
        assertNull(view.get("missing"));

        // containsValue – must correctly detect null values
        assertTrue(view.containsValue(null));
        assertTrue(view.containsValue("value"));
        assertFalse(view.containsValue("somethingElse"));

        // entrySet – verify that entries for null ConfigValue and null value are present
        Set<Map.Entry<String, String>> entries = view.entrySet();
        Map<String, String> asMap = new HashMap<>();
        for (Map.Entry<String, String> e : entries) {
            asMap.put(e.getKey(), e.getValue());
        }
        assertEquals(3, asMap.size());
        assertEquals("value", asMap.get("present"));
        assertNull(asMap.get("nullValue"));
        assertNull(asMap.get("nullConfig"));

        // values collection – must contain the three values (including two nulls)
        Collection<String> values = view.values();
        List<String> valueList = new ArrayList<>(values);
        assertEquals(3, valueList.size());
        // Order is deterministic because we used LinkedHashMap
        assertEquals("value", valueList.get(0));
        assertNull(valueList.get(1));
        assertNull(valueList.get(2));
    }

    @Test
    public void entrySetSizeReflectsDelegateSizeAfterConstruction() {
        Map<String, ConfigValue> source = new HashMap<>();
        source.put("k1", cv("k1", "v1"));
        source.put("k2", cv("k2", "v2"));
        ConfigValueMapView view = new ConfigValueMapView(source);

        // entrySet is lazily created – after first call it must stay consistent
        Set<Map.Entry<String, String>> first = view.entrySet();
        assertEquals(2, first.size());

        // The underlying map is wrapped as unmodifiable, so further modifications are impossible.
        // Attempting to modify the original map after view creation should not affect the view.
        source.put("k3", cv("k3", "v3"));
        assertEquals(2, view.entrySet().size()); // unchanged
    }

    @Test
    public void valuesSizeReflectsDelegateSizeAndIsConsistent() {
        Map<String, ConfigValue> source = new HashMap<>();
        source.put("x", cv("x", "X"));
        ConfigValueMapView view = new ConfigValueMapView(source);

        Collection<String> vals1 = view.values();
        assertEquals(1, vals1.size());

        // Adding to the original map after view creation must not change the view
        source.put("y", cv("y", "Y"));
        assertEquals(1, view.values().size());
    }
}
