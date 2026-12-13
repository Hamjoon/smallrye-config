package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Fixed test for {@code KeyMap#findOrAdd}.
 * <p>
 * The original test used the inner class {@code KeyMap.NameIterator} directly,
 * but that class is package‑private in the SmallRye Config library.  To keep the
 * test compiling without changing the library, we create and use the iterator
 * via reflection.  All other logic of the test remains unchanged.
 */
public class KeyMap_findOrAdd_19_STest {

    /**
     * Helper that creates a {@code KeyMap.NameIterator} instance via reflection
     * and invokes {@code KeyMap.findOrAdd(NameIterator, StringBuilder)}.
     *
     * @param root the map on which to call {@code findOrAdd}
     * @param key  the key string (e.g. {@code "a.b"})
     * @param sb   a {@code StringBuilder} that will receive the remainder of the key
     * @return the {@code KeyMap} node that corresponds to the supplied key
     */
    @SuppressWarnings("unchecked")
    private static <T> KeyMap<T> findOrAddReflectively(KeyMap<T> root, String key, StringBuilder sb) {
        try {
            // Obtain the (package‑private) inner class KeyMap$NameIterator
            Class<?> iteratorClass = Class.forName("io.smallrye.config.KeyMap$NameIterator");

            // The constructor takes a single String argument (the full key)
            Constructor<?> ctor = iteratorClass.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            Object iteratorInstance = ctor.newInstance(key);

            // Locate the findOrAdd method that expects (NameIterator, StringBuilder)
            Method findOrAddMethod = KeyMap.class.getDeclaredMethod("findOrAdd", iteratorClass, StringBuilder.class);
            findOrAddMethod.setAccessible(true);

            // Invoke the method and cast the result back to KeyMap<T>
            Object result = findOrAddMethod.invoke(root, iteratorInstance, sb);
            return (KeyMap<T>) result;
        } catch (Exception e) {
            throw new RuntimeException("Reflection failed while invoking findOrAdd", e);
        }
    }

    @Test
    public void testFindOrAdd() {
        // Create a root map for String values
        KeyMap<String> root = new KeyMap<>();

        // First insertion: key "a.b"
        StringBuilder sb1 = new StringBuilder();
        KeyMap<String> nodeAB = findOrAddReflectively(root, "a.b", sb1);
        assertNotNull("Node for key a.b should be created", nodeAB);

        // The same key should return the *same* node (no new node created)
        StringBuilder sb2 = new StringBuilder();
        KeyMap<String> nodeAB2 = findOrAddReflectively(root, "a.b", sb2);
        assertSame("Repeated lookup for a.b must return the same node", nodeAB, nodeAB2);

        // A different key that shares a prefix should create a distinct leaf node
        StringBuilder sb3 = new StringBuilder();
        KeyMap<String> nodeAC = findOrAddReflectively(root, "a.c", sb3);
        assertNotNull("Node for key a.c should be created", nodeAC);
        assertNotSame("Node for a.c must be different from node for a.b", nodeAB, nodeAC);

        // Verify that the common prefix node (for "a") is shared internally.
        // Since the internal structure is not public, we use reflection.
        try {
            Field childrenField = KeyMap.class.getDeclaredField("children");
            childrenField.setAccessible(true);

            @SuppressWarnings("unchecked")
            Map<String, KeyMap<String>> rootChildren = (Map<String, KeyMap<String>>) childrenField.get(root);
            KeyMap<String> nodeA = rootChildren.get("a");
            assertNotNull("Intermediate node for prefix 'a' must exist", nodeA);

            @SuppressWarnings("unchecked")
            Map<String, KeyMap<String>> aChildren = (Map<String, KeyMap<String>>) childrenField.get(nodeA);
            assertTrue("Node 'a' should have child 'b'", aChildren.containsKey("b"));
            assertTrue("Node 'a' should have child 'c'", aChildren.containsKey("c"));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while inspecting internal map structure: " + e);
        }

        // Edge case: empty iterator should return the root itself
        StringBuilder emptySb = new StringBuilder();
        KeyMap<String> resultForEmpty = findOrAddReflectively(root, "", emptySb);
        assertSame("Empty key should resolve to the root node", root, resultForEmpty);
    }
}
