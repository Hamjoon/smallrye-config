package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;

/**
 * Tests for {@link KeyMap#findOrAdd(Iterator)}.
 */
public class KeyMap_findOrAdd_20_STest {

    @Test
    public void testFindOrAdd() {
        // Create a fresh root map
        KeyMap<String> root = new KeyMap<>();

        // 1. Empty iterator – should return the map itself
        Iterator<String> emptyIter = Collections.emptyIterator();
        KeyMap<String> emptyResult = root.findOrAdd(emptyIter);
        assertSame("Empty iterator must return the original map", root, emptyResult);

        // 2. Add a new hierarchical key: a -> b -> c
        Iterator<String> iter1 = Arrays.asList("a", "b", "c").iterator();
        KeyMap<String> nodeC = root.findOrAdd(iter1);
        assertNotNull("Node for path a.b.c must not be null", nodeC);
        assertNotSame("Node for a.b.c must be a different instance from root", root, nodeC);

        // 3. Re‑invoke with the same path – should retrieve the same node instance
        Iterator<String> iter2 = Arrays.asList("a", "b", "c").iterator();
        KeyMap<String> nodeC2 = root.findOrAdd(iter2);
        assertSame("Repeated findOrAdd on the same path must return the same node", nodeC, nodeC2);

        // 4. Add a sibling leaf under the same prefix: a -> b -> d
        Iterator<String> iter3 = Arrays.asList("a", "b", "d").iterator();
        KeyMap<String> nodeD = root.findOrAdd(iter3);
        assertNotNull("Node for path a.b.d must not be null", nodeD);
        assertNotSame("Node for a.b.d must be a different instance from node a.b.c", nodeC, nodeD);
    }
}
