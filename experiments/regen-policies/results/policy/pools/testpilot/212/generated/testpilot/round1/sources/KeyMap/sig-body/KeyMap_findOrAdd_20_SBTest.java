package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Tests for {@link KeyMap#findOrAdd(Iterator)}.
 *
 * The test verifies two important behaviours:
 * <ul>
 *   <li>When the supplied iterator is empty the method returns the current {@code KeyMap}
 *       instance unchanged.</li>
 *   <li>When the iterator contains segments the method creates (or re‑uses) a chain of
 *       child {@code KeyMap} nodes and returns the deepest node. Re‑invoking the method
 *       with the same sequence of segments must return the exact same deepest node,
 *       proving that nodes are added only once.</li>
 * </ul>
 */
public class KeyMap_findOrAdd_20_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance (value type is irrelevant for this test)
        KeyMap<Object> root = new KeyMap<>();

        // 1. Empty iterator → should return the same instance
        Iterator<String> emptyIter = Collections.emptyIterator();
        KeyMap<Object> resultEmpty = root.findOrAdd(emptyIter);
        assertSame("findOrAdd with an empty iterator must return the original KeyMap",
                root, resultEmpty);

        // 2. Non‑empty iterator → should create a chain of child nodes
        List<String> path = Arrays.asList("segmentA", "segmentB", "segmentC");
        Iterator<String> iter1 = path.iterator();
        KeyMap<Object> deepestNodeFirstCall = root.findOrAdd(iter1);
        assertNotSame("With a non‑empty iterator the returned node must differ from the root",
                root, deepestNodeFirstCall);
        assertNotNull("The deepest node must not be null", deepestNodeFirstCall);

        // 3. Re‑invoke with the same path → must return the exact same deepest node
        Iterator<String> iter2 = path.iterator();
        KeyMap<Object> deepestNodeSecondCall = root.findOrAdd(iter2);
        assertSame("Repeated findOrAdd with the same path must return the same deepest node",
                deepestNodeFirstCall, deepestNodeSecondCall);
    }
}
