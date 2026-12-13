package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Iterator;

/**
 * Tests for {@link KeyMap#find(Iterator)}.
 *
 * The original test used {@code KeyMap#put(String, V)} and {@code KeyMap#getValue()},
 * but the current {@code KeyMap} implementation behaves like a hierarchical {@code Map}
 * where child nodes are stored via the standard {@code Map} methods and the value of a
 * node is set with {@code setValue(V)}.  This version builds the hierarchy using
 * {@code computeIfAbsent} and assigns leaf values with {@code setValue}.
 */
public class KeyMap_find_15_STest {

    @Test
    public void testFind() {
        // Build a simple hierarchical map
        KeyMap<String> map = new KeyMap<>();

        // a.b.c = "value1"
        KeyMap<String> aNode = map.computeIfAbsent("a", k -> new KeyMap<>());
        KeyMap<String> bNode = aNode.computeIfAbsent("b", k -> new KeyMap<>());
        KeyMap<String> cNode = bNode.computeIfAbsent("c", k -> new KeyMap<>());
        cNode.setValue("value1");

        // a.b.d = "value2"
        KeyMap<String> dNode = bNode.computeIfAbsent("d", k -> new KeyMap<>());
        dNode.setValue("value2");

        // x.y = "value3"
        KeyMap<String> xNode = map.computeIfAbsent("x", k -> new KeyMap<>());
        KeyMap<String> yNode = xNode.computeIfAbsent("y", k -> new KeyMap<>());
        yNode.setValue("value3");

        // 1. Full path – should locate the leaf node containing the value
        Iterator<String> fullIter = Arrays.asList("a", "b", "c").iterator();
        KeyMap<String> leafNode = map.find(fullIter);
        assertNotNull("Leaf node for a.b.c must not be null", leafNode);
        assertEquals("value1", leafNode.getValue());

        // 2. Partial path – node exists but has no value of its own
        Iterator<String> partialIter = Arrays.asList("a", "b").iterator();
        KeyMap<String> intermediateNode = map.find(partialIter);
        assertNotNull("Intermediate node for a.b must not be null", intermediateNode);
        assertNull("Intermediate node a.b should not hold a value", intermediateNode.getValue());

        // 3. Continue from the intermediate node to reach another leaf
        Iterator<String> nextIter = Arrays.asList("d").iterator();
        KeyMap<String> siblingLeaf = intermediateNode.find(nextIter);
        assertNotNull("Sibling leaf node for a.b.d must not be null", siblingLeaf);
        assertEquals("value2", siblingLeaf.getValue());

        // 4. Non‑existent path – should return null
        Iterator<String> missingIter = Arrays.asList("a", "z").iterator();
        assertNull("Non‑existent path a.z must return null", map.find(missingIter));
    }
}
