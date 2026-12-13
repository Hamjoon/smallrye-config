package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link KeyMap#keySet()}.
 */
public class KeyMap_keySet_34_SBTest {

    /**
     * A concrete subclass of {@link KeyMap} that allows us to control the behaviour of
     * {@code find(String)} and {@code hasRootValue(String)} for the purpose of the test.
     */
    private static class TestKeyMap extends KeyMap<Object> {
        private final Map<String, TestKeyMap> children = new HashMap<>();

        TestKeyMap() {
            super();
        }

        /** Register a child map for a given key. */
        void addChild(String key, TestKeyMap child) {
            children.put(key, child);
        }

        /** Convenience method to add a root value (stored in the underlying map). */
        void addRootValue(String key, Object value) {
            super.put(key, value);
        }

        @Override
        protected KeyMap<Object> find(String key) {
            return children.get(key);
        }

        @Override
        protected boolean hasRootValue(String key) {
            return super.containsKey(key);
        }
    }

    @Test
    public void testKeySet() {
        // Build the root map
        TestKeyMap root = new TestKeyMap();
        root.addRootValue("a", "valueA");
        root.addRootValue("c", "valueC"); // a simple root key without children

        // Child map for key "a"
        TestKeyMap childA = new TestKeyMap();
        childA.addRootValue("x", "valueX");
        childA.addRootValue("y", "valueY");

        // Nested child under "a.x"
        TestKeyMap childAX = new TestKeyMap();
        childAX.addRootValue("z", "valueZ");
        childA.addChild("x", childAX);

        root.addChild("a", childA);

        // Child map for key "b["
        TestKeyMap childB = new TestKeyMap();
        childB.addRootValue("[0]", "value0");
        childB.addRootValue("]1", "value1");
        root.addChild("b[", childB);
        // Note: no root value for "b[" itself

        // Expected keys according to the algorithm in KeyMap#keySet()
        Set<String> expected = new HashSet<>();
        // keys from root
        expected.add("a");          // root value for "a"
        expected.add("c");          // root value for "c"
        // keys from childA (concatenated with ".")
        expected.add("a.x");
        expected.add("a.y");
        expected.add("a.x.z");
        // keys from childB (concatenated without ".")
        expected.add("b[[0]");
        expected.add("b[]1");

        Set<String> actual = root.keySet();

        assertEquals("The keySet does not match the expected set of keys", expected, actual);
    }
}
