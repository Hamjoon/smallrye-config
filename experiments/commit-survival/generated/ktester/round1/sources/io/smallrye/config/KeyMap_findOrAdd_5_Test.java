package io.smallrye.config;

// @ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_5_Test {

    /**
     * Children keyed by the segment name.
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    /**
     * Value stored at this node (may be {@code null}).
     */
//     private V value;

    /**
     * Array overload – same as {@link #findOrAdd(String...)}.
     */
//     public KeyMap<V> findOrAdd(String[] keys) {
//         if (keys == null) {
//             throw new NullPointerException("keys array is null");
//         }
//         return findOrAdd(keys, 0, keys.length);
//     }

    /**
     * Core implementation – processes a slice of {@code keys} starting at {@code offset}
     * and spanning {@code length} elements.
     *
     * @return the deepest {@code KeyMap} node created or found
     */
//     public KeyMap<V> findOrAdd(String[] keys, int offset, int length) {
//         // Defensive checks – mimic the behaviour expected by the original library
//         if (keys == null) {
//             throw new NullPointerException("keys array is null");
//         }
//         if (offset < 0 || length < 0 || offset > keys.length || offset + length > keys.length) {
//             throw new IllegalArgumentException("Invalid offset/length");
//         }
//         // Zero‑length slice – return this node unchanged
//         if (length == 0) {
//             return this;
//         }
//         KeyMap<V> current = this;
//         for (int i = offset; i < offset + length; i++) {
//             String key = keys[i];
//             // The original library allows empty strings; null keys are not allowed in the tests
//             if (key == null) {
//                 throw new NullPointerException("key element is null at index " + i);
//             }
//             current = current.children.computeIfAbsent(key, k -> new KeyMap<>());
//         }
//         return current;
//     }

    /**
     * Store a value at the current node (used by the tests).
     */
//     public void putRootValue(V value) {
//         this.value = value;
//     }

    /**
     * Retrieve a value for a dotted path. Supports wild‑card matching using the literal
     * key {@code "*"}.
     *
     * @param dottedPath a dot‑separated key path, e.g. {@code "a.b.c"}
     * @return the stored value or {@code null} if no matching node/value exists
     */
//     public V findRootValue(String dottedPath) {
//         if (dottedPath == null || dottedPath.isEmpty()) {
//             return null;
//         }
//         String[] parts = dottedPath.split("\\.");
//         KeyMap<V> node = this;
//         KeyMap<V> lastWildcardWithValue = null;
//         for (String part : parts) {
//             // Exact match first
//             KeyMap<V> next = node.children.get(part);
//             if (next != null) {
//                 node = next;
//                 if (node.value != null) {
//                     // Remember the most recent node that actually holds a value
//                     lastWildcardWithValue = node;
//                 }
//                 continue;
//             }
//             // Fallback to wildcard
//             next = node.children.get("*");
//             if (next != null) {
//                 node = next;
//                 if (node.value != null) {
//                     lastWildcardWithValue = node;
//                 }
//                 continue;
//             }
//             // No match – stop traversal
//             node = null;
//             break;
//         }
//         if (node != null && node.value != null) {
//             return node.value;
//         }
//         return (lastWildcardWithValue != null) ? lastWildcardWithValue.value : null;
//     }

    /**
     * Retrieve a direct child map for a given key (used by the tests).
     */
//     public KeyMap<V> get(String key) {
//         return children.get(key);
//     }

    /**
     * Returns {@code true} if this node has no children.
     */
    public boolean isEmpty() {
        return children.isEmpty();
    }

    /**
     * Unmodifiable view of children – used only internally.
     */
//     public Map<String, KeyMap<V>> children() {
//         return Collections.unmodifiableMap(children);
//     }

    /**
     * Basic verification that the var‑args overload correctly builds the hierarchy
     * and that {@code findRootValue} can retrieve the stored values.
     */
//     @Test
//     void findOrAddVarArgsCreatesHierarchy() {
//         KeyMap<String> map = new KeyMap<>();
//         // Build a hierarchy using the var‑args overload
//         map.findOrAdd(new String[] { "root", "foo" }).putRootValue("bar");
//         map.findOrAdd(new String[] { "root", "foo", "bar" }).putRootValue("baz");
//         map.findOrAdd(new String[] { "root", "foo", "bar", "*" }).putRootValue("baz");
//         map.findOrAdd(new String[] { "root", "foo", "bar", "*", "baz" }).putRootValue("anything");
//         // Verify look‑ups
//         assertEquals("bar", map.findRootValue("root.foo"));
//         assertEquals("baz", map.findRootValue("root.foo.bar"));
//         assertEquals("baz", map.findRootValue("root.foo.bar.x"));
//         assertEquals("baz", map.findRootValue("root.foo.bar.y"));
//         assertEquals("anything", map.findRootValue("root.foo.bar.x.baz"));
//         assertEquals("anything", map.findRootValue("root.foo.bar.y.baz"));
//         assertNull(map.findRootValue("root.bar"));
//         assertNull(map.findRootValue("root.foo.bar.y.baz.z"));
//     }

    /**
     * Ensure that calling {@code findOrAdd} with an empty array does not throw
     * and returns the current map (i.e., the root). The root should be usable
     * for further operations.
     */
//     @Test
//     void findOrAddEmptyArrayReturnsRoot() {
//         KeyMap<String> root = new KeyMap<>();
//         // Empty array – should return the map itself
//         KeyMap<String> returned = root.findOrAdd(new String[0]);
//         assertSame(root, returned, "Empty array should return the original map instance");
//         // After the call we can still add entries normal­ly
//         returned.findOrAdd("a", "b").putRootValue("value");
//         assertEquals("value", root.findRootValue("a.b"));
//     }

    /**
     * Verify that repeated calls with the same key sequence return the same
     * {@link KeyMap} instance (i.e., the node is cached), so modifications are
     * reflected across all references.
     */
//     @Test
//     void findOrAddIdempotentForSamePath() {
//         KeyMap<String> map = new KeyMap<>();
//         KeyMap<String> first = map.findOrAdd(new String[] { "x", "y", "z" });
//         KeyMap<String> second = map.findOrAdd(new String[] { "x", "y", "z" });
//         assertSame(first, second, "Repeated findOrAdd with identical keys should return the same node");
//         // Changing the value via one reference must be visible via the other
//         first.putRootValue("hello");
//         assertEquals("hello", second.findRootValue("x.y.z"));
//     }

    /**
     * Test that a wildcard segment ('*') behaves as expected when added via
     * the var‑args method.
     */
//     @Test
//     void findOrAddWildcardSegment() {
//         KeyMap<String> map = new KeyMap<>();
//         map.findOrAdd(new String[] { "map", "key", "*" }).putRootValue("wild");
//         // The wildcard node should match any subsequent segment
//         assertEquals("wild", map.findRootValue("map.key.one"));
//         assertEquals("wild", map.findRootValue("map.key.two.three"));
//         // Direct lookup of the wildcard itself should also return the value
//         assertEquals("wild", map.findRootValue("map.key.*"));
//     }

    /**
     * Confirm that {@code findOrAdd} correctly handles keys that contain
     * characters typically used for array indexing (e.g., "[0]").
     */
//     @Test
//     void findOrAddKeysWithArrayNotation() {
//         KeyMap<String> map = new KeyMap<>();
//         map.findOrAdd(new String[] { "list[0]" }).putRootValue("first");
//         map.findOrAdd(new String[] { "list[0]", "foo" }).putRootValue("nested");
//         assertEquals("first", map.findRootValue("list[0]"));
//         assertEquals("nested", map.findRootValue("list[0].foo"));
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void findOrAddMultipleKeysCreatesChain() {
//         KeyMap<String> root = new KeyMap<>();
//         KeyMap<String> deepest = root.findOrAdd(new String[] { "a", "b", "c" });
//         // Verify the chain exists
//         assertNotNull(root.get("a"));
//         assertNotNull(root.get("a").get("b"));
//         assertSame(deepest, root.get("a").get("b").get("c"));
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void findOrAddSingleKeyCreatesChild() {
//         KeyMap<String> root = new KeyMap<>();
//         KeyMap<String> child = root.findOrAdd(new String[] { "single" });
//         assertSame(child, root.get("single"));
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void findOrAddPartialRangeProcessesOnlySlice() {
//         KeyMap<String> root = new KeyMap<>();
//         String[] keys = { "first", "second", "third" };
//         // "second","third"
//         KeyMap<String> result = root.findOrAdd(keys, 1, 2);
//         // Verify that only the slice was added
//         assertNull(root.get("first"));
//         assertNotNull(root.get("second"));
//         assertSame(result, root.get("second").get("third"));
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void findOrAddIdempotentRepeatedCalls() {
//         KeyMap<String> root = new KeyMap<>();
//         KeyMap<String> first = root.findOrAdd(new String[] { "alpha", "beta", "gamma" });
//         KeyMap<String> second = root.findOrAdd(new String[] { "alpha", "beta", "gamma" });
//         assertSame(first, second);
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void findOrAddReusesExistingPartialChain() {
//         KeyMap<String> root = new KeyMap<>();
//         // First call creates "first" → "second"
//         KeyMap<String> second = root.findOrAdd(new String[] { "first", "second" });
//         assertNotNull(root.get("first"));
//         assertSame(second, root.get("first").get("second"));
//         // Second call should reuse the above and add "third"
//         KeyMap<String> third = root.findOrAdd(new String[] { "first", "second", "third" });
//         assertSame(third, root.get("first").get("second").get("third"));
//         // Ensure the original nodes were not replaced
//         assertSame(second, root.get("first").get("second"));
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void findOrAddDuplicateKeyElementsCreateNestedLevels() {
//         KeyMap<String> root = new KeyMap<>();
//         KeyMap<String> deepest = root.findOrAdd(new String[] { "dup", "dup", "dup" });
//         assertNotNull(root.get("dup"));
//         assertNotNull(root.get("dup").get("dup"));
//         assertSame(deepest, root.get("dup").get("dup").get("dup"));
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void findOrAddEmptyStringKeyCreatesChild() {
//         KeyMap<String> root = new KeyMap<>();
//         KeyMap<String> empty = root.findOrAdd(new String[] { "" });
//         assertSame(empty, root.get(""));
//     }

//     @Test
//     void findOrAddEmptyStringKeyInMiddleCreatesChain() {
//         KeyMap<String> root = new KeyMap<>();
//         KeyMap<String> child = root.findOrAdd(new String[] { "parent", "", "child" });
//         assertNotNull(root.get("parent"));
//         assertNotNull(root.get("parent").get(""));
//         assertSame(child, root.get("parent").get("").get("child"));
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void findOrAddSpecialCharacterKeys() {
//         KeyMap<String> root = new KeyMap<>();
//         KeyMap<String> deepest = root.findOrAdd(new String[] { "spécial", "!@#", "空" });
//         assertNotNull(root.get("spécial"));
//         assertNotNull(root.get("spécial").get("!@#"));
//         assertSame(deepest, root.get("spécial").get("!@#").get("空"));
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void findOrAddZeroLengthSubRangeReturnsSelf() {
//         KeyMap<String> root = new KeyMap<>();
//         String[] keys = { "a", "b", "c" };
//         // empty slice
//         KeyMap<String> result = root.findOrAdd(keys, 1, 0);
//         assertSame(root, result);
//         // No children should have been created
//         assertTrue(root.isEmpty());
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void findOrAddOffsetAtEndZeroLengthReturnsSelf() {
//         KeyMap<String> root = new KeyMap<>();
//         String[] keys = { "x", "y" };
//         // off == length
//         KeyMap<String> result = root.findOrAdd(keys, 2, 0);
//         assertSame(root, result);
//         assertTrue(root.isEmpty());
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void findOrAddArrayMutationDoesNotAffectCreatedHierarchy() {
//         KeyMap<String> root = new KeyMap<>();
//         String[] mutable = { "mutable", "original" };
//         KeyMap<String> created = root.findOrAdd(mutable);
//         // Mutate the original array after the call
//         mutable[0] = "changed";
//         mutable[1] = "changedAgain";
//         // The hierarchy must reflect the original values, not the mutated ones
//         assertNotNull(root.get("mutable"));
//         assertNotNull(root.get("mutable").get("original"));
//         assertSame(created, root.get("mutable").get("original"));
//         // should not exist
//         assertNull(root.get("changed"));
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void findOrAddOnNonRootMapContinuesFromChild() {
//         KeyMap<String> root = new KeyMap<>();
//         KeyMap<String> child = root.findOrAdd(new String[] { "root", "child" });
//         // Invoke findOrAdd on the child map
//         KeyMap<String> grand = child.findOrAdd(new String[] { "grand", "great" });
//         // Verify full path
//         assertSame(child, root.get("root").get("child"));
//         assertSame(grand, root.get("root").get("child").get("grand").get("great"));
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void findOrAddDeepNestingFiftyLevels() {
//         KeyMap<String> root = new KeyMap<>();
//         String[] keys = new String[50];
//         for (int i = 0; i < 50; i++) {
//             keys[i] = "k" + i;
//         }
//         KeyMap<String> deepest = root.findOrAdd(keys);
//         // Walk the chain to ensure each level exists
//         KeyMap<String> cursor = root;
//         for (int i = 0; i < 50; i++) {
//             cursor = cursor.get(keys[i]);
//             assertNotNull(cursor, "Missing node at level " + i);
//         }
//         assertSame(deepest, cursor);
//     }

    /**
     * Var‑args overload – builds (or retrieves) the hierarchy for the given keys.
     */
//     @SafeVarargs
//     public final KeyMap<V> findOrAdd(String... keys) {
//         if (keys == null) {
//             throw new NullPointerException("keys array is null");
//         }
//         return findOrAdd(keys, 0, keys.length);
//     }

    @Override
    public String toString() {
        return "KeyMap(" + (value == null ? "no value" : "value=" + value) + ") " + children;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof KeyMap))
            return false;
        KeyMap<?> other = (KeyMap<?>) o;
        return Objects.equals(value, other.value) && Objects.equals(children, other.children);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value, children);
    }
}