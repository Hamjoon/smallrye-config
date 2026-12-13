package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_12_STest {

    @Test
    public void testFind() {
        // Create a KeyMap and populate it with hierarchical keys manually
        KeyMap<Object> map = new KeyMap<>();

        // Build the sub‑map for the prefix "foo"
        KeyMap<Object> fooSubMap = new KeyMap<>();
        fooSubMap.put("bar", "baz");
        fooSubMap.put("qux", "quux");

        // Insert the sub‑map and another top‑level entry
        map.put("foo", fooSubMap);
        map.put("other", "value");

        // Find the sub‑map for the existing prefix "foo"
        KeyMap<Object> sub = map.find("foo");
        assertNotNull("Sub‑map for existing prefix should not be null", sub);
        assertEquals("Sub‑map should contain exactly two entries", 2, sub.size());
        assertEquals("baz", sub.get("bar"));
        assertEquals("quux", sub.get("qux"));

        // Find with a non‑existent prefix should return null (as per the contract of KeyMap#find)
        assertNull("Sub‑map for non‑existent prefix should be null", map.find("nonexistent"));
    }
}
