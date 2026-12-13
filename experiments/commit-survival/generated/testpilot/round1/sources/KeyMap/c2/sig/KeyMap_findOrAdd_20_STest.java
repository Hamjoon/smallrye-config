package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;

/**
 * Tests for {@link KeyMap#findOrAdd(java.util.Iterator)}.
 */
public class KeyMap_findOrAdd_20_STest {

    @Test
    public void testFindOrAdd() {
        // Create a fresh KeyMap instance
        KeyMap<Object> root = new KeyMap<>();

        // First call – the path does not exist yet, so nodes must be created
        Iterator<String> iter = Arrays.asList("a", "b", "c").iterator();
        KeyMap<Object> leaf = root.findOrAdd(iter);
        assertNotNull("Leaf node should be created and not be null", leaf);

        // Second call with the same logical path – the same leaf instance must be returned
        Iterator<String> iter2 = Arrays.asList("a", "b", "c").iterator();
        KeyMap<Object> leaf2 = root.findOrAdd(iter2);
        assertSame("Repeated call with the same path should return the same leaf instance", leaf, leaf2);

        // An empty iterator should return the map on which the method is invoked (the root)
        Iterator<String> emptyIter = Collections.emptyIterator();
        KeyMap<Object> sameRoot = root.findOrAdd(emptyIter);
        assertSame("Empty iterator should return the original map (root)", root, sameRoot);
    }
}
