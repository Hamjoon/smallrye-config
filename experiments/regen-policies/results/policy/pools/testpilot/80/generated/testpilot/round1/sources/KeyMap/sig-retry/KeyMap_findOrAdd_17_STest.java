package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_17_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap with a generic type that can hold any value (including leaf values)
        KeyMap<Object> root = new KeyMap<>();

        // First call should create the nested structure foo -> bar -> (empty map)
        KeyMap<Object> barMap = root.findOrAdd("foo.bar");
        assertNotNull("findOrAdd should never return null", barMap);

        // The root map must now contain the key "foo"
        assertTrue("Root map should contain key 'foo'", root.containsKey("foo"));
        Object fooObj = root.get("foo");
        assertTrue("Value for 'foo' should be a KeyMap", fooObj instanceof KeyMap);
        @SuppressWarnings("unchecked")
        KeyMap<Object> fooMap = (KeyMap<Object>) fooObj;

        // The foo map must contain the key "bar"
        assertTrue("Foo map should contain key 'bar'", fooMap.containsKey("bar"));
        Object barObj = fooMap.get("bar");
        assertTrue("Value for 'bar' should be a KeyMap", barObj instanceof KeyMap);
        @SuppressWarnings("unchecked")
        KeyMap<Object> innerBarMap = (KeyMap<Object>) barObj;

        // The map returned by findOrAdd must be the same instance as the inner "bar" map
        assertSame("findOrAdd should return the existing inner map", innerBarMap, barMap);

        // A second call with the same path must return the exact same instance (no new map created)
        KeyMap<Object> barMapSecond = root.findOrAdd("foo.bar");
        assertSame("Repeated findOrAdd should return the same instance", barMap, barMapSecond);

        // Adding a leaf value to the deepest map should be reflected in the hierarchy
        barMap.put("baz", "qux");
        assertTrue("Bar map should now contain key 'baz'", barMap.containsKey("baz"));
        assertEquals("Value for 'baz' should be 'qux'", "qux", barMap.get("baz"));

        // Verify that the value is reachable through the full path using successive get calls
        assertTrue("Root should still contain 'foo'", root.containsKey("foo"));
        assertTrue("Foo map should still contain 'bar'", fooMap.containsKey("bar"));
        assertTrue("Bar map should contain 'baz'", ((KeyMap<Object>) fooMap.get("bar")).containsKey("baz"));
        assertEquals("qux", ((KeyMap<Object>) fooMap.get("bar")).get("baz"));
    }
}
