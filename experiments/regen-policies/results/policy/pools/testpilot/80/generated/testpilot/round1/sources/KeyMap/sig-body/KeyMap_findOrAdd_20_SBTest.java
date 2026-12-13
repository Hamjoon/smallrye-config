package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Tests for {@link KeyMap#findOrAdd(java.util.Iterator)}.
 */
public class KeyMap_findOrAdd_20_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a fresh root map
        KeyMap<Object> root = new KeyMap<>();

        // -------------------------------------------------
        // 1. Empty iterator – the method should return the same instance
        // -------------------------------------------------
        Iterator<String> emptyIter = Collections.emptyIterator();
        KeyMap<Object> resultEmpty = root.findOrAdd(emptyIter);
        assertSame("When the iterator has no elements, findOrAdd must return the original map",
                root, resultEmpty);

        // -------------------------------------------------
        // 2. Non‑empty iterator – the method must walk/create the hierarchy
        // -------------------------------------------------
        List<String> segments = Arrays.asList("first", "second", "third");
        Iterator<String> iter = segments.iterator();

        // The call should create (or reuse) the chain first → second → third
        KeyMap<Object> leaf = root.findOrAdd(iter);

        // Manually walk the same path using getNext to obtain the expected leaf node
        KeyMap<Object> expectedLeaf = root.getNext("first")
                                          .getNext("second")
                                          .getNext("third");

        // The leaf returned by findOrAdd must be exactly the node we obtain via getNext
        assertSame("findOrAdd must return the deepest node created for the supplied iterator",
                expectedLeaf, leaf);

        // The leaf must be a different instance from the root
        assertNotSame("The leaf node must not be the same instance as the root map", root, leaf);
    }
}
