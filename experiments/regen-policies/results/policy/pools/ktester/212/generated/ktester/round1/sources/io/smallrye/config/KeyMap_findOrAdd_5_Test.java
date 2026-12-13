package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_5_Test {

    /**
     * Children maps indexed by the segment name.
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    /**
     * Value stored at this node (may be {@code null}).
     */
//     private V rootValue;

//     @Nested
//     @DisplayName("Edge‑case handling")
    class EdgeCases {

        /**
         * Empty keys array should return the current map instance (the root) without creating children.
         */
//         @Test
//         void emptyKeysArrayReturnsRoot() {
//             KeyMap<String> map = new KeyMap<>();
//             // var‑args with no elements
//             KeyMap<String> result = map.findOrAdd();
//             assertSame(map, result, "Result should be the original map when no keys are supplied");
//             assertTrue(map.isEmpty(), "Map must remain empty");
//         }

        /**
         * Passing a {@code null} array reference must throw {@link NullPointerException}.
         */
//         @Test
//         void nullKeysArrayThrowsNPE() {
//             KeyMap<String> map = new KeyMap<>();
//             assertThrows(NullPointerException.class, () -> map.findOrAdd((String[]) null), "Calling findOrAdd with a null array should throw NPE");
//         }

        /**
         * Any {@code null} element inside the keys array must cause a {@link NullPointerException}.
         */
//         @Test
//         void nullKeyElementThrowsNPE() {
//             KeyMap<String> map = new KeyMap<>();
//             String[] keys = new String[] { "first", null, "third" };
//             assertThrows(NullPointerException.class, () -> map.findOrAdd(keys), "Null element inside keys array should trigger NPE");
//         }
    }

//     @Nested
//     @DisplayName("Creation and reuse of nodes")
    class CreationAndReuse {

        /**
         * Adding a single new key creates a child map and returns it.
         */
//         @Test
//         void singleNewKeyCreatesChild() {
//             KeyMap<String> map = new KeyMap<>();
//             KeyMap<String> child = map.findOrAdd("alpha");
//             assertNotNull(child, "Returned child must not be null");
//             assertTrue(map.containsKey("alpha"), "Root map must contain the new key");
//             assertSame(child, map.get("alpha"), "Returned child should be the same instance stored in the map");
//         }

        /**
         * Adding a key that already exists returns the existing child (no new node).
         */
//         @Test
//         void singleExistingKeyReturnsSameInstance() {
//             KeyMap<String> map = new KeyMap<>();
//             KeyMap<String> first = map.findOrAdd("beta");
//             KeyMap<String> second = map.findOrAdd("beta");
//             assertSame(first, second, "Subsequent calls with the same key must return the same instance");
//         }

        /**
         * Adding a full chain of new keys creates a nested hierarchy and returns the leaf.
         */
//         @Test
//         void multipleNewKeysCreateFullChain() {
//             KeyMap<String> map = new KeyMap<>();
//             KeyMap<String> leaf = map.findOrAdd("x", "y", "z");
//             // Verify the chain exists
//             assertTrue(map.containsKey("x"));
//             assertTrue(map.get("x").containsKey("y"));
//             assertTrue(map.get("x").get("y").containsKey("z"));
//             // Verify the returned leaf is the deepest node
//             assertSame(leaf, map.get("x").get("y").get("z"));
//         }

        /**
         * When part of the chain already exists, only the missing segment is created.
         */
//         @Test
//         void partialExistingChainCreatesOnlyMissingNode() {
//             KeyMap<String> map = new KeyMap<>();
//             // Pre‑create a chain x → y → z
//             map.findOrAdd("x", "y", "z");
//             // Now add a new leaf under the existing prefix x → y
//             KeyMap<String> newLeaf = map.findOrAdd("x", "y", "new");
//             // Existing nodes must be reused
//             assertSame(map.get("x"), map.findOrAdd("x"));
//             assertSame(map.get("x").get("y"), map.findOrAdd("x", "y"));
//             // New node must be present and be the returned instance
//             assertTrue(map.get("x").get("y").containsKey("new"));
//             assertSame(newLeaf, map.get("x").get("y").get("new"));
//         }

        /**
         * After a full chain has been created, calling {@code findOrAdd} with the same
         * sequence must reuse the entire chain and return the original leaf.
         */
//         @Test
//         void fullExistingChainReuseReturnsSameLeaf() {
//             KeyMap<String> map = new KeyMap<>();
//             KeyMap<String> firstLeaf = map.findOrAdd("x", "y", "z");
//             KeyMap<String> secondLeaf = map.findOrAdd("x", "y", "z");
//             assertSame(firstLeaf, secondLeaf, "Repeated findOrAdd on an existing chain must return the same leaf instance");
//         }

        /**
         * An empty string is a valid key; it should be stored like any other key.
         */
//         @Test
//         void keyWithEmptyStringIsAccepted() {
//             KeyMap<String> map = new KeyMap<>();
//             KeyMap<String> emptyKeyNode = map.findOrAdd("");
//             assertTrue(map.containsKey(""), "Map must contain the empty string key");
//             assertSame(emptyKeyNode, map.get(""), "Returned node must be the same instance stored under the empty key");
//         }
    }

    /**
     * Supplies the different invalid inputs that must result in {@link NullPointerException}.
     */
//     static Stream<String[]> nullInputProvider() {
//         return Stream.of(null, new String[] { null }, new String[] { "valid", null });
//     }

    /**
     * Returns the child map associated with {@code key}, or {@code null}
     * if no such child exists.
     */
//     public KeyMap<V> get(String key) {
//         return children.get(key);
//     }

    /**
     * Returns {@code true} if this map contains a child for {@code key}.
     */
    public boolean containsKey(String key) {
        return children.containsKey(key);
    }

    /**
     * Returns {@code true} if this map has no children (the root value is ignored).
     */
    public boolean isEmpty() {
        return children.isEmpty();
    }

    /**
     * Stores {@code value} as the value of the current node and returns {@code this}.
     */
//     public KeyMap<V> putRootValue(V value) {
//         this.rootValue = value;
//         return this;
//     }

    /**
     * Retrieves the value stored at the node identified by {@code path}.
     */
//     public V findRootValue(String path) {
//         Objects.requireNonNull(path, "path must not be null");
//         // split keeping trailing empty strings – they will be ignored later
//         String[] parts = path.split("\\.", -1);
//         KeyMap<V> node = this;
//         for (String part : parts) {
//             if (part.isEmpty()) {
//                 // empty segments (e.g. caused by a trailing dot) are ignored
//                 continue;
//             }
//             KeyMap<V> next = node.children.get(part);
//             if (next == null) {
//                 // try wildcard
//                 next = node.children.get("*");
//                 if (next == null) {
//                     return null;
//                 }
//             }
//             node = next;
//         }
//         return node.rootValue;
//     }

    /**
     * Overload that receives a pre‑built array (used by the parameterised test).
     */
//     public KeyMap<V> findOrAdd(String[] keys) {
//         return findOrAdd(keys);
//     }

    /**
     * Core implementation – walks/creates the hierarchy.
     */
//     private KeyMap<V> findOrAddInternal(KeyMap<V> start, String[] keys, int offset, int length) {
//         KeyMap<V> current = start;
//         for (int i = offset; i < offset + length; i++) {
//             String raw = keys[i];
//             if (raw == null) {
//                 throw new NullPointerException("null key element at index " + i);
//             }
//             // Special case: an explicitly empty string is a valid key.
//             // Otherwise we split on '.' and ignore empty fragments that come from
//             // consecutive dots or a trailing dot.
//             if (raw.isEmpty()) {
//                 current = current.computeIfAbsent("");
//                 continue;
//             }
//             String[] parts = raw.split("\\.", -1);
//             for (String part : parts) {
//                 if (part.isEmpty()) {
//                     // ignore empty segment produced by a trailing dot or ".."
//                     continue;
//                 }
//                 current = current.computeIfAbsent(part);
//             }
//         }
//         return current;
//     }

    /**
     * Helper that creates a child if absent and returns it.
     */
//     private KeyMap<V> computeIfAbsent(String segment) {
//         return children.computeIfAbsent(segment, k -> new KeyMap<>());
//     }

    /**
     * Recursive variant used by the original library – not needed here.
     */
//     public KeyMap<V> findOrAdd(String[] keys, int start, int end) {
//         Objects.checkFromToIndex(start, end, keys.length);
//         return findOrAddInternal(this, keys, start, end - start);
//     }

//     @Test
//     void findOrAddSingleStringWithDots() {
//         KeyMap<String> map = new KeyMap<>();
//         // The var‑arg overload receives one element: "root.foo.bar"
//         map.findOrAdd("root.foo.bar").putRootValue("value");
//         assertEquals("value", map.findRootValue("root.foo.bar"));
//         // Wildcard should not affect the direct path
//         assertNull(map.findRootValue("root.foo.bar.baz"));
//     }

//     @Test
//     void findOrAddMultipleSegments() {
//         KeyMap<String> map = new KeyMap<>();
//         // Equivalent to map.findOrAdd("root", "foo", "bar")
//         map.findOrAdd("root", "foo", "bar").putRootValue("baz");
//         assertEquals("baz", map.findRootValue("root.foo.bar"));
//         // Wildcard handling – not set, so should be null
//         assertNull(map.findRootValue("root.foo.bar.qux"));
//     }

//     @Test
//     void findOrAddWithWildcard() {
//         KeyMap<String> map = new KeyMap<>();
//         // Path ends with a wildcard
//         map.findOrAdd("root", "foo", "*").putRootValue("wild");
//         assertEquals("wild", map.findRootValue("root.foo.any"));
//         assertEquals("wild", map.findRootValue("root.foo.another"));
//         // Direct path without wildcard should not match
//         assertNull(map.findRootValue("root.foo"));
//     }

//     @Test
//     void findOrAddWildcardWithSuffix() {
//         KeyMap<String> map = new KeyMap<>();
//         // Path: root.foo.*.baz
//         map.findOrAdd("root", "foo", "*", "baz").putRootValue("final");
//         assertEquals("final", map.findRootValue("root.foo.x.baz"));
//         assertEquals("final", map.findRootValue("root.foo.y.baz"));
//         // Missing the final segment should not match
//         assertNull(map.findRootValue("root.foo.x"));
//     }

//     @Test
//     void findOrAddEmptySegment() {
//         KeyMap<String> map = new KeyMap<>();
//         // This creates the path "root.foo" and then an empty segment after the trailing dot.
//         map.findOrAdd("root.foo.").putRootValue("value");
//         // The value is associated with "root.foo" because the empty segment is discarded.
//         assertEquals("value", map.findRootValue("root.foo"));
//         // The empty segment itself should not be searchable.
//         assertNull(map.findRootValue("root.foo."));
//     }

//     @Test
//     void findOrAddFromListConvertedToArray() {
//         KeyMap<String> map = new KeyMap<>();
//         List<String> parts = Stream.of("root", "list", "0", "item").collect(Collectors.toList());
//         // Convert list to array and pass to var‑args method
//         map.findOrAdd(parts.toArray(new String[0])).putRootValue("elem");
//         assertEquals("elem", map.findRootValue("root.list.0.item"));
//         assertNull(map.findRootValue("root.list.1.item"));
//     }

//     @ParameterizedTest(name = "findOrAdd throws NPE for input: {0}")
//     @MethodSource("nullInputProvider")
//     void findOrAddThrowsNPEForInvalidInputs(String[] keys) {
//         KeyMap<String> map = new KeyMap<>();
//         assertThrows(NullPointerException.class, () -> map.findOrAdd(keys));
//     }

    /**
     * Var‑args entry point used by the tests.
     */
//     @SafeVarargs
//     public final KeyMap<V> findOrAdd(String... keys) {
//         if (keys == null) {
//             throw new NullPointerException("keys array is null");
//         }
//         // An empty var‑args array must return the current map (the root)
//         if (keys.length == 0) {
//             return this;
//         }
//         return findOrAddInternal(this, keys, 0, keys.length);
//     }
}