package io.smallrye.config;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class KeyMap_findOrAdd_20_SBTest {

    @Test
    public void testFindOrAdd() {
        // ----- case 1: empty iterator returns the same instance -----
        Iterator<String> emptyIter = Collections.emptyIterator();
        KeyMap<Object> rootEmpty = new KeyMap<>();
        // real method should return 'this' when iterator is empty
        assertSame("Empty iterator should return the same KeyMap instance",
                rootEmpty, rootEmpty.findOrAdd(emptyIter));

        // ----- case 2: non‑empty iterator traverses/creates the map correctly -----
        List<String> segments = Arrays.asList("first", "second");
        Iterator<String> iter = segments.iterator();

        KeyMap<Object> root = new KeyMap<>();

        // first traversal creates the nested structure and returns the deepest node
        KeyMap<Object> deepest = root.findOrAdd(iter);
        assertNotNull("The deepest node should not be null", deepest);
        assertNotSame("The deepest node should be a different instance from the root", root, deepest);

        // a second traversal with the same path must return the exact same deepest node
        Iterator<String> iter2 = segments.iterator();
        KeyMap<Object> deepestAgain = root.findOrAdd(iter2);
        assertSame("Repeated traversal should return the same deepest node instance",
                deepest, deepestAgain);
    }
}
