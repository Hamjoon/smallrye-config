package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_19_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root map for String values
        KeyMap<String> root = new KeyMap<>();

        // First insertion: key "a.b"
        KeyMap.NameIterator it1 = new KeyMap.NameIterator("a.b");
        StringBuilder sb1 = new StringBuilder();
        KeyMap<String> nodeAB = root.findOrAdd(it1, sb1);
        assertNotNull("Node for key a.b should be created", nodeAB);

        // The same key should return the *same* node (no new node created)
        KeyMap.NameIterator it2 = new KeyMap.NameIterator("a.b");
        StringBuilder sb2 = new StringBuilder();
        KeyMap<String> nodeAB2 = root.findOrAdd(it2, sb2);
        assertSame("Repeated lookup for a.b must return the same node", nodeAB, nodeAB2);

        // A different key that shares a prefix should create a distinct leaf node
        KeyMap.NameIterator it3 = new KeyMap.NameIterator("a.c");
        StringBuilder sb3 = new StringBuilder();
        KeyMap<String> nodeAC = root.findOrAdd(it3, sb3);
        assertNotNull("Node for key a.c should be created", nodeAC);
        assertNotSame("Node for a.c must be different from node for a.b", nodeAB, nodeAC);

        // Verify that the common prefix node (for "a") is shared internally.
        // We obtain the child map for the prefix "a" by walking one level manually.
        // Since the internal structure is not public, we use reflection.
        try {
            java.lang.reflect.Field childrenField = KeyMap.class.getDeclaredField("children");
            childrenField.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Map<String, KeyMap<String>> rootChildren = (java.util.Map<String, KeyMap<String>>) childrenField.get(root);
            KeyMap<String> nodeA = rootChildren.get("a");
            assertNotNull("Intermediate node for prefix 'a' must exist", nodeA);
            // The children of nodeA should contain both "b" and "c"
            @SuppressWarnings("unchecked")
            java.util.Map<String, KeyMap<String>> aChildren = (java.util.Map<String, KeyMap<String>>) childrenField.get(nodeA);
            assertTrue("Node 'a' should have child 'b'", aChildren.containsKey("b"));
            assertTrue("Node 'a' should have child 'c'", aChildren.containsKey("c"));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while inspecting internal map structure: " + e);
        }

        // Edge case: empty iterator should return the root itself
        KeyMap.NameIterator emptyIt = new KeyMap.NameIterator("");
        StringBuilder emptySb = new StringBuilder();
        KeyMap<String> resultForEmpty = root.findOrAdd(emptyIt, emptySb);
        assertSame("Empty key should resolve to the root node", root, resultForEmpty);
    }
}
