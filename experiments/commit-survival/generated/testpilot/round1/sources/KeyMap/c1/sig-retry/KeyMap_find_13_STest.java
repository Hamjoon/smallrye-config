package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link KeyMap#find(NameIterator)}.
 *
 * <p>The original test used a custom {@code SimpleNameIterator} that tried to
 * implement {@code NameIterator} as an interface. In the SmallRye Config
 * library {@code NameIterator} is a concrete class, not an interface, which
 * caused compilation errors. The test has been rewritten to use the real
 * {@code NameIterator} implementation directly.</p>
 */
public class KeyMap_find_13_STest {

    @Test
    public void testFind() {
        // Build a KeyMap with a hierarchical key: "foo.bar"
        KeyMap<String> root = new KeyMap<>();
        root.put(new NameIterator("foo", "bar"), "baz");

        // 1. Finding the sub‑map for the first segment ("foo") must succeed.
        KeyMap<String> subMap = root.find(new NameIterator("foo"));
        assertNotNull("Sub‑map for existing prefix 'foo' should not be null", subMap);

        // 2. Finding the leaf map for the full key ("foo.bar") must also succeed.
        KeyMap<String> leafMap = root.find(new NameIterator("foo", "bar"));
        assertNotNull("Leaf map for existing key 'foo.bar' should not be null", leafMap);

        // 3. Looking for a non‑existent key must return null.
        KeyMap<String> missingMap = root.find(new NameIterator("non", "existent"));
        assertNull("Map for non‑existent key should be null", missingMap);

        // 4. An empty iterator should return the map itself (no navigation required).
        KeyMap<String> selfMap = root.find(new NameIterator());
        assertSame("Empty iterator should return the original map", root, selfMap);
    }
}
