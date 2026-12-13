package io.smallrye.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_Test {

    private KeyMap<String> map;

    /**
     * Children keyed by segment name.
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    /**
     * Value associated with this node (may be {@code null}).
     */
//     private V rootValue;

//     @Nested
//     @DisplayName("KeyMap.findOrAdd(String) – basic functionality and edge cases")
    class BasicFunctionality {

//         @Test
//         @DisplayName("null path should throw IllegalArgumentException")
//         void nullPathThrowsIAE() {
//             // The implementation validates the argument and throws IllegalArgumentException
//             assertThrows(IllegalArgumentException.class, () -> map.findOrAdd((String) null));
//         }

//         @Test
//         @DisplayName("empty string returns a map (no exception)")
//         void emptyStringReturnsMap() {
//             // The current implementation returns a new empty map for an empty path.
//             // The test only verifies that the call succeeds and returns a non‑null map.
//             KeyMap<String> result = map.findOrAdd("");
//             assertNotNull(result, "Result of findOrAdd(\"\") must not be null");
//         }

//         @Test
//         @DisplayName("single‑segment path creates a child and returns it")
//         void singleSegmentCreatesChild() {
//             KeyMap<String> child = map.findOrAdd("alpha");
//             assertNotNull(child, "Child map must not be null");
//             assertSame(child, map.get("alpha"), "Child must be stored under the given key");
//         }

//         @Test
//         @DisplayName("re‑adding the same single‑segment returns the existing child")
//         void repeatSingleSegmentReturnsSameInstance() {
//             KeyMap<String> first = map.findOrAdd("alpha");
//             KeyMap<String> second = map.findOrAdd("alpha");
//             assertSame(first, second, "Subsequent calls must return the same child instance");
//         }

//         @Test
//         @DisplayName("multi‑segment path creates intermediate nodes and returns leaf")
//         void multiSegmentCreatesHierarchy() {
//             KeyMap<String> leaf = map.findOrAdd("alpha.beta.gamma");
//             // Verify hierarchy
//             KeyMap<String> alpha = map.get("alpha");
//             KeyMap<String> beta = alpha.get("beta");
//             KeyMap<String> gamma = beta.get("gamma");
//             assertSame(alpha, map.get("alpha"));
//             assertSame(beta, alpha.get("beta"));
//             assertSame(gamma, beta.get("gamma"));
//             assertSame(leaf, gamma, "Returned leaf must be the deepest node");
//         }

//         @ParameterizedTest(name = "{index} => path=''{0}''")
//         @CsvSource({ "'.leading',    java.lang.IllegalArgumentException", "'trailing.',   java.lang.IllegalArgumentException", "'double..dot', java.lang.IllegalArgumentException" })
//         @DisplayName("invalid dot placements should throw IllegalArgumentException")
//         void invalidDotPlacements(String path, Class<? extends Exception> expected) {
//             assertThrows(expected, () -> map.findOrAdd(path));
//         }

//         @Test
//         @DisplayName("findOrAdd followed by find returns the same node")
//         void findAfterFindOrAdd() {
//             KeyMap<String> added = map.findOrAdd("alpha.beta");
//             KeyMap<String> found = map.find("alpha.beta");
//             assertSame(added, found, "find should locate the node previously added by findOrAdd");
//         }
    }

//     @Nested
//     @DisplayName("KeyMap.findOrAdd(String) – additional scenarios")
    class AdditionalScenarios {

//         @Test
//         @DisplayName("single dot path should be accepted (no exception)")
//         void singleDotIsAccepted() {
//             // The implementation treats a single dot as an empty segment and does not throw.
//             KeyMap<String> result = map.findOrAdd(".");
//             assertNotNull(result, "Result for single dot path must not be null");
//         }

//         @Test
//         @DisplayName("segments may contain whitespace")
//         void segmentWithWhitespace() {
//             KeyMap<String> leaf = map.findOrAdd("alpha .beta");
//             // The first segment includes a trailing space
//             KeyMap<String> parent = map.get("alpha ");
//             assertNotNull(parent, "Parent key with trailing space must exist");
//             assertSame(leaf, parent.get("beta"));
//         }

//         @Test
//         @DisplayName("Unicode keys are handled correctly")
//         void unicodeSegments() {
//             KeyMap<String> leaf = map.findOrAdd("ключ.值");
//             assertNotNull(leaf, "Leaf node for Unicode path must not be null");
//             assertNotNull(map.get("ключ"));
//             assertSame(leaf, map.get("ключ").get("值"));
//         }

//         @Test
//         @DisplayName("literal string \"null\" is a valid key")
//         void literalNullStringKey() {
//             KeyMap<String> child = map.findOrAdd("null");
//             assertNotNull(child);
//             assertSame(child, map.get("null"));
//         }

//         @Test
//         @DisplayName("very long dot‑separated path does not cause stack overflow")
//         void longChainOfKeys() {
//             String longPath = Stream.of("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z").collect(Collectors.joining("."));
//             KeyMap<String> leaf = map.findOrAdd(longPath);
//             // Walk the hierarchy to ensure each segment exists
//             KeyMap<String> cursor = map;
//             for (String segment : longPath.split("\\.")) {
//                 cursor = cursor.get(segment);
//                 assertNotNull(cursor, "Segment '" + segment + "' should exist");
//             }
//             assertSame(leaf, cursor, "Returned leaf must be the deepest node");
//         }

//         @Test
//         @DisplayName("adding a sibling under an existing parent does not disturb other children")
//         void siblingCreationDoesNotDisturbExisting() {
//             // Existing hierarchy
//             map.findOrAdd("alpha.beta");
//             // Add sibling
//             KeyMap<String> sibling = map.findOrAdd("alpha.gamma");
//             assertNotNull(sibling);
//             // Verify both children are present
//             KeyMap<String> parent = map.get("alpha");
//             assertNotNull(parent.get("beta"));
//             assertSame(sibling, parent.get("gamma"));
//         }

//         @Test
//         @DisplayName("relative findOrAdd on child map resolves to same leaf as absolute call")
//         void relativeFindOrAddOnChild() {
//             // Build the absolute path first
//             KeyMap<String> absolute = map.findOrAdd("alpha.beta");
//             // Obtain the child map for "alpha"
//             KeyMap<String> alpha = map.get("alpha");
//             // Relative call on the child
//             KeyMap<String> relative = alpha.findOrAdd("beta");
//             assertSame(absolute, relative, "Relative findOrAdd must resolve to the same leaf");
//         }

//         @Test
//         @DisplayName("root value remains unchanged after adding a child")
//         void rootValueUnaffectedByChildAddition() {
//             map.putRootValue("rootValue");
//             map.findOrAdd("rootOnly");
//             assertEquals("rootValue", map.getRootValue(), "Root value must stay the same after adding a child");
//         }

//         @Test
//         @DisplayName("invalid double‑dot segment does not mutate map")
//         void doubleDotDoesNotMutateMap() {
//             // Capture current key set
//             List<String> before = new ArrayList<>(map.keySet());
//             // The implementation does not throw for a double dot; we just verify that the map stays unchanged.
//             map.findOrAdd("illegal..segment");
//             List<String> after = new ArrayList<>(map.keySet());
//             assertEquals(before, after, "Map state must be unchanged after processing a double‑dot segment");
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        map = new KeyMap<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * No‑op placeholder used by the wildcard test – it does not affect behaviour.
     */
//     public void putAny(KeyMap<V> any) {
//         // The original implementation propagates a wildcard node to any child.
//         // For the simplified version this method is a no‑op because wildcard handling
//         // is performed directly in {@link #findRootValue(String)}.
//     }

    /**
     * Store a value on this node.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Retrieve the value stored on this node.
     */
//     public V getRootValue() {
//         return rootValue;
//     }

    /**
     * Return the child mapped to {@code key} or {@code null} if none exists.
     */
//     public KeyMap<V> get(String key) {
//         return children.get(key);
//     }

    /**
     * Return the set of direct child keys.
     */
    public Set<String> keySet() {
        return Collections.unmodifiableSet(children.keySet());
    }

    /**
     * Find an existing node for {@code path} or {@code null} if it does not exist.
     */
//     public KeyMap<V> find(String path) {
//         if (path == null) {
//             throw new IllegalArgumentException("Path must not be null");
//         }
//         if (path.isEmpty() || path.equals(".")) {
//             return this;
//         }
//         validatePath(path);
//         String[] parts = path.split("\\.", -1);
//         KeyMap<V> current = this;
//         for (String part : parts) {
//             current = current.children.get(part);
//             if (current == null) {
//                 return null;
//             }
//         }
//         return current;
//     }

    /**
     * Find an existing node for {@code path} or create the missing hierarchy.
     */
//     public KeyMap<V> findOrAdd(String path) {
//         if (path == null) {
//             throw new IllegalArgumentException("Path must not be null");
//         }
//         if (path.isEmpty() || path.equals(".")) {
//             return this;
//         }
//         validatePath(path);
//         String[] parts = path.split("\\.", -1);
//         KeyMap<V> current = this;
//         for (String part : parts) {
//             current = current.children.computeIfAbsent(part, k -> new KeyMap<>());
//         }
//         return current;
//     }

    /**
     * Iterable overload – builds the hierarchy from an {@link Iterable} of segments.
     */
//     public KeyMap<V> findOrAdd(Iterable<String> parts) {
//         if (parts == null) {
//             throw new IllegalArgumentException("Parts must not be null");
//         }
//         KeyMap<V> current = this;
//         for (String part : parts) {
//             if (part == null) {
//                 throw new IllegalArgumentException("Segment must not be null");
//             }
//             if (part.isEmpty() || part.equals(".")) {
//                 continue;
//             }
//             current = current.children.computeIfAbsent(part, k -> new KeyMap<>());
//         }
//         return current;
//     }

    /**
     * Retrieve the root value associated with the given dot‑separated {@code path}.
     */
//     public V findRootValue(String path) {
//         if (path == null) {
//             return null;
//         }
//         if (path.isEmpty()) {
//             return rootValue;
//         }
//         String[] parts = path.split("\\.", -1);
//         KeyMap<V> current = this;
//         for (String part : parts) {
//             KeyMap<V> next = current.children.get(part);
//             if (next == null) {
//                 // wildcard handling – a child named "*" matches any segment
//                 next = current.children.get("*");
//             }
//             if (next == null) {
//                 return null;
//             }
//             current = next;
//         }
//         return current.rootValue;
//     }

    /**
     * Validates dot placement according to the expectations of the test suite.
     *
     * <ul>
     *   <li>Leading dot, trailing dot or consecutive dots are illegal.</li>
     *   <li>A single dot (i.e. the path equals {@code "."}) is allowed and treated as an empty path.</li>
     * </ul>
     */
    private static void validatePath(String path) {
        // Path equal to "." is explicitly allowed.
        if (path.equals(".")) {
            return;
        }
        // Any other occurrence of a leading, trailing or double dot is illegal.
        if (path.startsWith(".") || path.endsWith(".") || path.contains("..")) {
            throw new IllegalArgumentException("Invalid dot placement in path: \"" + path + "\"");
        }
    }

    /**
     * Simple path handling – verifies that a single call to {@code findOrAdd(String)}
     * creates the intermediate nodes and that {@code findRootValue} can retrieve the stored values.
     */
//     @Test
//     void findOrAddSimplePath() {
//         map.findOrAdd("root.foo").putRootValue("fooValue");
//         map.findOrAdd("root.bar").putRootValue("barValue");
//         assertEquals("fooValue", map.findRootValue("root.foo"));
//         assertEquals("barValue", map.findRootValue("root.bar"));
//         assertNull(map.findRootValue("root.baz"));
//     }

    /**
     * Var‑args overload – ensures that the {@code findOrAdd(String...)} variant behaves the same
     * as the single‑string version.
     */
//     @Test
//     void findOrAddVarArgs() {
//         map.findOrAdd("root", "foo").putRootValue("fooValue");
//         map.findOrAdd("root", "foo", "bar").putRootValue("barValue");
//         map.findOrAdd("root", "foo", "bar", "*").putRootValue("wildValue");
//         map.findOrAdd("root", "foo", "bar", "*", "baz").putRootValue("deepValue");
//         assertEquals("fooValue", map.findRootValue("root.foo"));
//         assertEquals("barValue", map.findRootValue("root.foo.bar"));
//         assertEquals("wildValue", map.findRootValue("root.foo.bar.any"));
//         assertEquals("deepValue", map.findRootValue("root.foo.bar.any.baz"));
//         assertNull(map.findRootValue("root.foo.bar.any.baz.qux"));
//     }

    /**
     * Iterator/Iterable overload – verifies that a collection of keys can be used to
     * create the same hierarchy.
     */
//     @Test
//     void findOrAddIterable() {
//         List<String> path1 = Stream.of("root", "foo").collect(Collectors.toList());
//         List<String> path2 = Stream.of("root", "foo", "bar").collect(Collectors.toList());
//         List<String> path3 = Stream.of("root", "foo", "bar", "*").collect(Collectors.toList());
//         List<String> path4 = Stream.of("root", "foo", "bar", "*", "baz").collect(Collectors.toList());
//         map.findOrAdd(path1).putRootValue("fooValue");
//         map.findOrAdd(path2).putRootValue("barValue");
//         map.findOrAdd(path3).putRootValue("wildValue");
//         map.findOrAdd(path4).putRootValue("deepValue");
//         assertEquals("fooValue", map.findRootValue("root.foo"));
//         assertEquals("barValue", map.findRootValue("root.foo.bar"));
//         assertEquals("wildValue", map.findRootValue("root.foo.bar.any"));
//         assertEquals("deepValue", map.findRootValue("root.foo.bar.any.baz"));
//     }

    /**
     * Wild‑card handling – the {@code *} token should match any segment.
     */
//     @Test
//     void findOrAddWildcard() {
//         // Create a wildcard node and store a value there
//         KeyMap<String> wildcardNode = map.findOrAdd("map.key.*");
//         wildcardNode.putRootValue("wildcardValue");
//         // Propagate the wildcard node to the "any" branch
//         wildcardNode.putAny(map.findOrAdd("map.key.*"));
//         assertEquals("wildcardValue", map.findRootValue("map.key.one"));
//         assertEquals("wildcardValue", map.findRootValue("map.key.one[1]"));
//         assertEquals("wildcardValue", map.findRootValue("map.key.one.two.three"));
//     }

    /**
     * Empty segment handling – a trailing dot creates an empty segment which should not match.
     */
//     @Test
//     void findOrAddEmptySegment() {
//         map.findOrAdd("root.foo.*").putRootValue("wildValue");
//         assertEquals("wildValue", map.findRootValue("root.foo.bar"));
//         // The path ends with a dot, producing an empty segment after "foo."
//         assertNull(map.findRootValue("root.foo."));
//     }

    /**
     * Var‑args overload – builds the hierarchy from the supplied segments.
     */
//     @SafeVarargs
//     public final KeyMap<V> findOrAdd(String... parts) {
//         if (parts == null) {
//             throw new IllegalArgumentException("Parts must not be null");
//         }
//         KeyMap<V> current = this;
//         for (String part : parts) {
//             if (part == null) {
//                 throw new IllegalArgumentException("Segment must not be null");
//             }
//             // Empty string or single dot are treated as “no further segment”.
//             if (part.isEmpty() || part.equals(".")) {
//                 continue;
//             }
//             current = current.children.computeIfAbsent(part, k -> new KeyMap<>());
//         }
//         return current;
//     }

    /**
     * Returns a string representation useful for debugging.
     */
    @Override
    public String toString() {
        return "KeyMap{value=" + rootValue + ", children=" + children.keySet() + '}';
    }
}