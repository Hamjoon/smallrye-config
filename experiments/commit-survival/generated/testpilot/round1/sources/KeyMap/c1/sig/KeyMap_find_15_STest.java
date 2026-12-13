package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Iterator;
import java.util.Arrays;

/**
 * Tests for {@link KeyMap#find(Iterator)}.
 *
 * The test verifies two important behaviours:
 * <ul>
 *   <li>When the iterator is empty, {@code find} should return the map itself (the root node).</li>
 *   <li>When the iterator points to a path that does not exist in the map, {@code find} should return {@code null}.</li>
 * </ul>
 */
public class KeyMap_find_15_STest {

    @Test
    public void testFind() {
        // Create a KeyMap and populate it with a simple hierarchical key.
        KeyMap<String> root = new KeyMap<>();
        // The public API of KeyMap allows putting a dotted key which creates nested nodes.
        // For the purpose of this test we only need the structure to exist; the actual value is irrelevant.
        root.put("foo.bar", "someValue");

        // 1. Empty iterator – should return the root map itself.
        Iterator<String> emptyIter = Collections.emptyIterator();
        KeyMap<String> resultForEmpty = root.find(emptyIter);
        assertSame("find(empty iterator) should return the original map", root, resultForEmpty);

        // 2. Non‑existent path – should return null.
        Iterator<String> nonExistentIter = Arrays.asList("does", "not", "exist").iterator();
        KeyMap<String> resultForMissing = root.find(nonExistentIter);
        assertNull("find(non‑existent path) should return null", resultForMissing);
    }
}
