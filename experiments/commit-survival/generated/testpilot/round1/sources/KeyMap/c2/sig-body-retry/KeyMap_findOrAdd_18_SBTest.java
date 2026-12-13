package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class KeyMap_findOrAdd_18_SBTest {

    @Test
    public void testFindOrAdd() throws Exception {
        // Create an empty root map
        KeyMap<String> root = new KeyMap<>();

        // First insertion: a.b
        NameIterator itAB = new NameIterator("a.b");
        KeyMap<String> nodeAB = root.findOrAdd(itAB);
        assertNotNull("Node for a.b must not be null", nodeAB);

        // The same path must return the *same* node instance
        NameIterator itAB2 = new NameIterator("a.b");
        KeyMap<String> nodeAB2 = root.findOrAdd(itAB2);
        assertSame("Repeated findOrAdd on the same path must return the same instance", nodeAB, nodeAB2);

        // A different leaf under the same prefix must be a different node
        NameIterator itAC = new NameIterator("a.c");
        KeyMap<String> nodeAC = root.findOrAdd(itAC);
        assertNotNull("Node for a.c must not be null", nodeAC);
        assertNotSame("Different leaf nodes must not be the same instance", nodeAB, nodeAC);

        // Verify the internal structure using reflection (children map is package‑private)
        Field childrenField = KeyMap.class.getDeclaredField("children");
        childrenField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, KeyMap<String>> rootChildren = (Map<String, KeyMap<String>>) childrenField.get(root);
        assertTrue("Root must contain child 'a'", rootChildren.containsKey("a"));

        KeyMap<String> childA = rootChildren.get("a");
        @SuppressWarnings("unchecked")
        Map<String, KeyMap<String>> aChildren = (Map<String, KeyMap<String>>) childrenField.get(childA);
        assertTrue("Child 'a' must contain leaf 'b'", aChildren.containsKey("b"));
        assertTrue("Child 'a' must contain leaf 'c'", aChildren.containsKey("c"));

        // Adding a deeper path should create intermediate nodes automatically
        NameIterator itABC = new NameIterator("a.b.c");
        KeyMap<String> nodeABC = root.findOrAdd(itABC);
        assertNotNull("Node for a.b.c must not be null", nodeABC);

        // Verify that the intermediate node for 'a.b' is the same as previously created
        @SuppressWarnings("unchecked")
        Map<String, KeyMap<String>> bChildren = (Map<String, KeyMap<String>>) childrenField.get(nodeAB);
        assertTrue("Node a.b must now have child 'c'", bChildren.containsKey("c"));
    }
}
