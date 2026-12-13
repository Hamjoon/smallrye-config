package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_17_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<Object> root = new KeyMap<>();

        // First call creates the nested map for the path "foo.bar"
        KeyMap<Object> first = root.findOrAdd("foo.bar");
        assertNotNull("findOrAdd should never return null for a new path", first);

        // Subsequent call with the same path must return the *same* instance
        KeyMap<Object> second = root.findOrAdd("foo.bar");
        assertSame("findOrAdd must return the same instance for an existing path", first, second);

        // A different path must yield a different nested map
        KeyMap<Object> third = root.findOrAdd("foo.baz");
        assertNotSame("Different paths must produce different nested maps", first, third);

        // Verify that the returned map behaves like a normal map
        first.put("myKey", "myValue");
        assertEquals("Value stored in the nested map should be retrievable", "myValue", first.get("myKey"));
        // The same value must be visible through the second reference (same instance)
        assertEquals("Second reference should see the same data", "myValue", second.get("myKey"));
    }
}
