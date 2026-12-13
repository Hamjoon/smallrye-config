package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class KeyMap_findOrAdd_21_STest {

    @Test
    public void testFindOrAdd() {
        // Create a fresh KeyMap instance
        KeyMap<Object> root = new KeyMap<>();

        // First path: ["foo", "bar"]
        List<String> path1 = Arrays.asList("foo", "bar");
        KeyMap<Object> node1 = root.findOrAdd(path1);
        assertNotNull("Node for path1 should not be null", node1);

        // Re‑invoke with the same path – should return the exact same node instance
        KeyMap<Object> node1Again = root.findOrAdd(path1);
        assertSame("Repeated findOrAdd with identical path must return the same instance", node1, node1Again);

        // Different path: ["foo", "baz"]
        List<String> path2 = Arrays.asList("foo", "baz");
        KeyMap<Object> node2 = root.findOrAdd(path2);
        assertNotNull("Node for path2 should not be null", node2);
        assertNotSame("Different paths must yield different node instances", node1, node2);

        // Empty iterable – the contract of KeyMap is to return the current map (root) itself
        KeyMap<Object> rootAgain = root.findOrAdd(Collections.emptyList());
        assertSame("Empty iterable should return the original map instance", root, rootAgain);
    }
}
