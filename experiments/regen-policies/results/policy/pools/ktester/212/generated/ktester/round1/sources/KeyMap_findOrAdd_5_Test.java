package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_5_Test {

    @Nested
    @DisplayName("Edge‑case handling")
    class EdgeCases {

        /**
         * Empty keys array should return the current map instance (the root) without creating children.
         */
        @Test
        void emptyKeysArrayReturnsRoot() {
            KeyMap<String> map = new KeyMap<>();
            // var‑args with no elements
            KeyMap<String> result = map.findOrAdd();
            assertSame(map, result, "Result should be the original map when no keys are supplied");
            assertTrue(map.isEmpty(), "Map must remain empty");
        }

        /**
         * Passing a {@code null} array reference must throw {@link NullPointerException}.
         */
        @Test
        void nullKeysArrayThrowsNPE() {
            KeyMap<String> map = new KeyMap<>();
            assertThrows(NullPointerException.class, () -> map.findOrAdd((String[]) null), "Calling findOrAdd with a null array should throw NPE");
        }

        /**
         * Any {@code null} element inside the keys array must cause a {@link NullPointerException}.
         */
        @Test
        void nullKeyElementThrowsNPE() {
            KeyMap<String> map = new KeyMap<>();
            String[] keys = new String[] { "first", null, "third" };
            assertThrows(NullPointerException.class, () -> map.findOrAdd(keys), "Null element inside keys array should trigger NPE");
        }
    }

    @Nested
    @DisplayName("Creation and reuse of nodes")
    class CreationAndReuse {

        /**
         * Adding a single new key creates a child map and returns it.
         */
        @Test
        void singleNewKeyCreatesChild() {
            KeyMap<String> map = new KeyMap<>();
            KeyMap<String> child = map.findOrAdd("alpha");
            assertNotNull(child, "Returned child must not be null");
            assertTrue(map.containsKey("alpha"), "Root map must contain the new key");
            assertSame(child, map.get("alpha"), "Returned child should be the same instance stored in the map");
        }

        /**
         * Adding a key that already exists returns the existing child (no new node).
         */
        @Test
        void singleExistingKeyReturnsSameInstance() {
            KeyMap<String> map = new KeyMap<>();
            KeyMap<String> first = map.findOrAdd("beta");
            KeyMap<String> second = map.findOrAdd("beta");
            assertSame(first, second, "Subsequent calls with the same key must return the same instance");
        }

        /**
         * Adding a full chain of new keys creates a nested hierarchy and returns the leaf.
         */
        @Test
        void multipleNewKeysCreateFullChain() {
            KeyMap<String> map = new KeyMap<>();
            KeyMap<String> leaf = map.findOrAdd("x", "y", "z");
            // Verify the chain exists
            assertTrue(map.containsKey("x"));
            assertTrue(map.get("x").containsKey("y"));
            assertTrue(map.get("x").get("y").containsKey("z"));
            // Verify the returned leaf is the deepest node
            assertSame(leaf, map.get("x").get("y").get("z"));
        }

        /**
         * When part of the chain already exists, only the missing segment is created.
         */
        @Test
        void partialExistingChainCreatesOnlyMissingNode() {
            KeyMap<String> map = new KeyMap<>();
            // Pre‑create a chain x → y → z
            map.findOrAdd("x", "y", "z");
            // Now add a new leaf under the existing prefix x → y
            KeyMap<String> newLeaf = map.findOrAdd("x", "y", "new");
            // Existing nodes must be reused
            assertSame(map.get("x"), map.findOrAdd("x"));
            assertSame(map.get("x").get("y"), map.findOrAdd("x", "y"));
            // New node must be present and be the returned instance
            assertTrue(map.get("x").get("y").containsKey("new"));
            assertSame(newLeaf, map.get("x").get("y").get("new"));
        }

        /**
         * After a full chain has been created, calling {@code findOrAdd} with the same
         * sequence must reuse the entire chain and return the original leaf.
         */
        @Test
        void fullExistingChainReuseReturnsSameLeaf() {
            KeyMap<String> map = new KeyMap<>();
            KeyMap<String> firstLeaf = map.findOrAdd("x", "y", "z");
            KeyMap<String> secondLeaf = map.findOrAdd("x", "y", "z");
            assertSame(firstLeaf, secondLeaf, "Repeated findOrAdd on an existing chain must return the same leaf instance");
        }

        /**
         * An empty string is a valid key; it should be stored like any other key.
         */
        @Test
        void keyWithEmptyStringIsAccepted() {
            KeyMap<String> map = new KeyMap<>();
            KeyMap<String> emptyKeyNode = map.findOrAdd("");
            assertTrue(map.containsKey(""), "Map must contain the empty string key");
            assertSame(emptyKeyNode, map.get(""), "Returned node must be the same instance stored under the empty key");
        }
    }

    /**
     * Supplies the different invalid inputs that must result in {@link NullPointerException}.
     */
    static Stream<String[]> nullInputProvider() {
        return Stream.of(// null array
        null, // single null element
        new String[] { null }, // null among other elements
        new String[] { "valid", null });
    }

    /**
     * Verify that a single var‑arg string containing dot‑separated keys is split correctly.
     */
    @Test
    void findOrAddSingleStringWithDots() {
        KeyMap<String> map = new KeyMap<>();
        // The var‑arg overload receives one element: "root.foo.bar"
        map.findOrAdd("root.foo.bar").putRootValue("value");
        assertEquals("value", map.findRootValue("root.foo.bar"));
        // Wildcard should not affect the direct path
        assertNull(map.findRootValue("root.foo.bar.baz"));
    }

    /**
     * Verify that multiple var‑arg strings are treated as separate path segments.
     */
    @Test
    void findOrAddMultipleSegments() {
        KeyMap<String> map = new KeyMap<>();
        // Equivalent to map.findOrAdd("root", "foo", "bar")
        map.findOrAdd("root", "foo", "bar").putRootValue("baz");
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        // Wildcard handling – not set, so should be null
        assertNull(map.findRootValue("root.foo.bar.qux"));
    }

    /**
     * Verify that a wildcard segment ('*') works for any subsequent key.
     */
    @Test
    void findOrAddWithWildcard() {
        KeyMap<String> map = new KeyMap<>();
        // Path ends with a wildcard
        map.findOrAdd("root", "foo", "*").putRootValue("wild");
        assertEquals("wild", map.findRootValue("root.foo.any"));
        assertEquals("wild", map.findRootValue("root.foo.another"));
        // Direct path without wildcard should not match
        assertNull(map.findRootValue("root.foo"));
    }

    /**
     * Verify that a wildcard followed by additional segments still matches correctly.
     */
    @Test
    void findOrAddWildcardWithSuffix() {
        KeyMap<String> map = new KeyMap<>();
        // Path: root.foo.*.baz
        map.findOrAdd("root", "foo", "*", "baz").putRootValue("final");
        assertEquals("final", map.findRootValue("root.foo.x.baz"));
        assertEquals("final", map.findRootValue("root.foo.y.baz"));
        // Missing the final segment should not match
        assertNull(map.findRootValue("root.foo.x"));
    }

    /**
     * Verify that empty segments (e.g., a trailing dot) are ignored and do not create entries.
     */
    @Test
    void findOrAddEmptySegment() {
        KeyMap<String> map = new KeyMap<>();
        // This creates the path "root.foo" and then an empty segment after the trailing dot.
        map.findOrAdd("root.foo.").putRootValue("value");
        // The value is associated with "root.foo" because the empty segment is discarded.
        assertEquals("value", map.findRootValue("root.foo"));
        // The empty segment itself should not be searchable.
        assertNull(map.findRootValue("root.foo."));
    }

    /**
     * Verify that the var‑args overload works correctly when the arguments are supplied
     * via a collection converted to an array.
     */
    @Test
    void findOrAddFromListConvertedToArray() {
        KeyMap<String> map = new KeyMap<>();
        List<String> parts = Stream.of("root", "list", "0", "item").collect(java.util.stream.Collectors.toList());
        // Convert list to array and pass to var‑args method
        map.findOrAdd(parts.toArray(new String[0])).putRootValue("elem");
        assertEquals("elem", map.findRootValue("root.list.0.item"));
        assertNull(map.findRootValue("root.list.1.item"));
    }

    @ParameterizedTest(name = "findOrAdd throws NPE for input: {0}")
    @MethodSource("nullInputProvider")
    void findOrAddThrowsNPEForInvalidInputs(String[] keys) {
        KeyMap<String> map = new KeyMap<>();
        assertThrows(NullPointerException.class, () -> map.findOrAdd(keys));
    }
}
