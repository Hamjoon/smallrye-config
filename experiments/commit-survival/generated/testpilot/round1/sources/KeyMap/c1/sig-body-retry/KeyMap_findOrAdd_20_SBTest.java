package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Iterator;

/**
 * Tests for {@link KeyMap#findOrAdd(java.util.Iterator)}.
 */
public class KeyMap_findOrAdd_20_SBTest {

    @Test
    public void testFindOrAddCreatesNestedMaps() {
        // Use a real KeyMap instance – no mocking required.
        KeyMap<Object> root = new KeyMap<>();

        // Prepare an iterator that supplies the two path segments.
        Iterator<String> iter = Arrays.asList("a", "b").iterator();

        // Invoke the method under test.
        KeyMap<Object> deepest = root.findOrAdd(iter);

        // The result should be a non‑null map.
        assertNotNull("findOrAdd should never return null", deepest);
        assertTrue("Result should be a KeyMap", deepest instanceof KeyMap);

        // Verify that the nested structure was created:
        // root -> "a" -> intermediate map -> "b" -> deepest map
        @SuppressWarnings("unchecked")
        KeyMap<Object> intermediate = (KeyMap<Object>) root.get("a");
        assertNotNull("Root map should contain an entry for key \"a\"", intermediate);
        assertSame("The map stored under \"a\" should be the intermediate map", intermediate, root.get("a"));

        @SuppressWarnings("unchecked")
        KeyMap<Object> retrievedDeepest = (KeyMap<Object>) intermediate.get("b");
        assertNotNull("Intermediate map should contain an entry for key \"b\"", retrievedDeepest);
        assertSame("The map stored under \"b\" should be the deepest map returned by findOrAdd",
                deepest, retrievedDeepest);
    }
}
