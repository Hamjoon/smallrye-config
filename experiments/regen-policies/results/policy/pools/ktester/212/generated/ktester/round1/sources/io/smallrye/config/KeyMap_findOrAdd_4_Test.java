package io.smallrye.config;

import java.util.Iterator;
import java.util.HashMap;
import java.util.NoSuchElementException;
import java.util.Objects;

// class KeyMap_findOrAdd_4_Test extends HashMap<String, KeyMap<V>> {

    /**
     * The map under test – created fresh for each test method.
     */
    private KeyMap<String> map;

    /**
     * Value stored at this node (may be {@code null}).
     */
//     private V rootValue;

    /* --------------------------------------------------------------------- */
    class NameIterator implements Iterator<String> {

        private final String path;

        // current position in {@code path}
        private int index = 0;

        // cached next segment
        private String nextSegment;

        private boolean nextReady = false;

        NameIterator(String path) {
            this.path = path == null ? "" : path;
        }

        @Override
        public boolean hasNext() {
            if (nextReady) {
                return true;
            }
            if (index > path.length()) {
                return false;
            }
            nextSegment = parseNext();
            nextReady = true;
            return nextSegment != null;
        }

        @Override
        public String next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            nextReady = false;
            return nextSegment;
        }

        /**
         * Parses the next segment, handling escaped dots and validation.
         *
         * @return the next segment or {@code null} if the end of the string is reached
         */
        private String parseNext() {
            if (index >= path.length()) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            boolean escaped = false;
            while (index < path.length()) {
                char c = path.charAt(index);
                if (escaped) {
                    // only a dot may be escaped
                    if (c != '.') {
                        throw new IllegalArgumentException("Invalid escape sequence: \\" + c);
                    }
                    sb.append(c);
                    escaped = false;
                    index++;
                    continue;
                }
                if (c == '\\') {
                    escaped = true;
                    index++;
                    continue;
                }
                if (c == '.') {
                    // separator – end of segment
                    // consume the dot
                    index++;
                    return sb.toString();
                }
                sb.append(c);
                index++;
            }
            // End of string – return whatever we have collected
            return sb.toString();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // A new, empty KeyMap for every test ensures isolation.
        map = new KeyMap<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray references survive between tests.
        map = null;
    }

    /**
     * Store a value on the current node.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Retrieve the value stored on the current node.
     */
//     public V getRootValue() {
//         return rootValue;
//     }

    /**
     * Returns the leaf {@code KeyMap} for the supplied {@link NameIterator},
     * creating intermediate nodes when necessary.
     *
     * @param iterator iterator over the path segments
     * @return leaf node (never {@code null})
     * @throws NullPointerException     if {@code iterator} is {@code null}
     * @throws IllegalArgumentException if an empty segment is encountered
     *                                  (except a trailing empty segment) or an
     *                                  illegal escape sequence is present
     */
//     public KeyMap<V> findOrAdd(NameIterator iterator) {
//         Objects.requireNonNull(iterator, "iterator must not be null");
//         // Empty path – return the current map unchanged
//         if (!iterator.hasNext()) {
//             return this;
//         }
//         KeyMap<V> current = this;
//         while (iterator.hasNext()) {
//             String segment = iterator.next();
//             // -----------------------------------------------------------
//             //  Validation of the segment
//             // -----------------------------------------------------------
//             if (segment.isEmpty()) {
//                 // an empty segment is only allowed if it is the *last* one
//                 // (i.e. a trailing dot). In that case we simply stop processing.
//                 if (iterator.hasNext()) {
//                     throw new IllegalArgumentException("Empty segment is not allowed");
//                 }
//                 // ignore the trailing empty segment
//                 break;
//             }
//             // -----------------------------------------------------------
//             //  Normal processing – create or reuse child node
//             // -----------------------------------------------------------
//             current = current.computeIfAbsent(segment, k -> new KeyMap<>());
//         }
//         return current;
//     }

    /**
     * Returns the value associated with the supplied dotted path.
     *
     * @param path dotted path (may contain escaped dots and the wildcard '*')
     * @return the stored value or {@code null} if the path does not exist
     */
//     public V findRootValue(String path) {
//         NameIterator it = new NameIterator(path);
//         KeyMap<V> node = this;
//         while (it.hasNext()) {
//             String segment = it.next();
//             // ignore a trailing empty segment (e.g. "root.foo.")
//             if (segment.isEmpty() && !it.hasNext()) {
//                 break;
//             }
//             // direct child
//             KeyMap<V> next = node.get(segment);
//             if (next != null) {
//                 node = next;
//                 continue;
//             }
//             // wildcard handling – if a "*" child exists it matches any remaining
//             // path, therefore we return its value (or continue if we still have
//             // more segments but the wildcard node is the deepest one we have).
//             KeyMap<V> wildcard = node.get("*");
//             if (wildcard != null) {
//                 // The wildcard node is considered a leaf for any deeper path.
//                 return wildcard.getRootValue();
//             }
//             // no match
//             return null;
//         }
//         return node.getRootValue();
//     }

    /**
     * Dummy overload to keep the original signature – not used in the tests.
     */
//     public KeyMap<V> findOrAdd(NameIterator iterator, StringBuilder ignored) {
//         return findOrAdd(iterator);
//     }

//     @Test
//     void findOrAddWithNameIterator_simplePath() {
//         // GIVEN
//         NameIterator iterator = new NameIterator("root.foo");
//         // WHEN
//         map.findOrAdd(iterator).putRootValue("bar");
//         // THEN
//         assertEquals("bar", map.findRootValue("root.foo"));
//     }

//     @Test
//     void findOrAddWithNameIterator_multipleCallsReuseSamePath() {
//         // GIVEN
//         NameIterator iterator1 = new NameIterator("root.foo");
//         NameIterator iterator2 = new NameIterator("root.foo.bar");
//         // WHEN – first insertion
//         map.findOrAdd(iterator1).putRootValue("first");
//         // WHEN – second insertion under a deeper path
//         map.findOrAdd(iterator2).putRootValue("second");
//         // THEN
//         assertEquals("first", map.findRootValue("root.foo"));
//         assertEquals("second", map.findRootValue("root.foo.bar"));
//     }

//     @Test
//     void findOrAddWithNameIterator_starWildcard() {
//         // GIVEN
//         NameIterator iterator = new NameIterator("root.foo.*");
//         // WHEN
//         map.findOrAdd(iterator).putRootValue("wild");
//         // THEN – any segment after the wildcard should resolve to the same value
//         assertEquals("wild", map.findRootValue("root.foo.one"));
//         assertEquals("wild", map.findRootValue("root.foo.two"));
//         assertEquals("wild", map.findRootValue("root.foo.one.two"));
//     }

//     @Test
//     void findOrAddWithNameIterator_emptySegmentIsIgnored() {
//         // GIVEN
//         NameIterator iterator = new NameIterator("root.foo.");
//         // WHEN – the iterator points to an empty last segment; the map should
//         // treat it as a no‑op and not create a node.
//         map.findOrAdd(iterator).putRootValue("shouldBeIgnored");
//         // THEN – the empty segment does not produce a value
//         assertNull(map.findRootValue("root.foo."));
//         // Normal segment still works
//         assertNull(map.findRootValue("root.foo"));
//     }

//     @Test
//     void findOrAddWithNameIterator_complexMixedPath() {
//         // GIVEN
//         NameIterator it1 = new NameIterator("list[0].foo");
//         NameIterator it2 = new NameIterator("list[0]");
//         // WHEN
//         map.findOrAdd(it1).putRootValue("inner");
//         map.findOrAdd(it2).putRootValue("outer");
//         // THEN
//         assertEquals("inner", map.findRootValue("list[0].foo"));
//         assertEquals("outer", map.findRootValue("list[0]"));
//     }

//     @Test
//     @DisplayName("findOrAdd_NameIterator_NewPath – creates a fresh hierarchy")
//     void findOrAdd_NameIterator_NewPath() {
//         // GIVEN
//         NameIterator iterator = new NameIterator("a.b.c");
//         // WHEN
//         KeyMap<String> leaf = map.findOrAdd(iterator);
//         // THEN
//         assertNotNull(leaf, "Returned leaf map must not be null");
//         // root should contain exactly one top‑level key "a"
//         assertEquals(1, map.size(), "Root map should have size 1 after insertion");
//         assertTrue(map.containsKey("a"), "Root map must contain key \"a\"");
//         // verify intermediate nodes
//         KeyMap<String> nodeB = map.get("a");
//         assertNotNull(nodeB, "Node for \"a\" must exist");
//         assertTrue(nodeB.containsKey("b"), "Node \"a\" must contain child \"b\"");
//         KeyMap<String> nodeC = nodeB.get("b");
//         assertNotNull(nodeC, "Node for \"b\" must exist");
//         assertTrue(nodeC.containsKey("c"), "Node \"b\" must contain child \"c\"");
//         // leaf map (for "c") should have no further children
//         KeyMap<String> leafC = nodeC.get("c");
//         assertSame(leaf, leafC, "Returned leaf should be the map for the deepest segment");
//         assertTrue(leafC.isEmpty(), "Leaf map should have no children");
//     }

//     @Test
//     @DisplayName("findOrAdd_NameIterator_ExistingPath – reuses already created nodes")
//     void findOrAdd_NameIterator_ExistingPath() {
//         // GIVEN
//         NameIterator iterator = new NameIterator("a.b.c");
//         KeyMap<String> firstLeaf = map.findOrAdd(iterator);
//         int sizeAfterFirst = map.size();
//         // WHEN – call again with the same path
//         KeyMap<String> secondLeaf = map.findOrAdd(new NameIterator("a.b.c"));
//         // THEN
//         assertSame(firstLeaf, secondLeaf, "Method must return the same leaf instance for an existing path");
//         assertEquals(sizeAfterFirst, map.size(), "Root size must remain unchanged");
//     }

//     @Test
//     @DisplayName("findOrAdd_NameIterator_PartialOverlap – adds only missing leaf")
//     void findOrAdd_NameIterator_PartialOverlap() {
//         // GIVEN – a pre‑existing hierarchy a.b.c
//         map.findOrAdd(new NameIterator("a.b.c"));
//         // WHEN – add a new sibling leaf under the same prefix
//         KeyMap<String> leafD = map.findOrAdd(new NameIterator("a.b.d"));
//         // THEN – leaf for "d" is returned and correctly placed
//         assertNotNull(leafD, "Returned leaf for \"d\" must not be null");
//         KeyMap<String> nodeB = map.get("a").get("b");
//         assertTrue(nodeB.containsKey("d"), "Node \"b\" must now contain child \"d\"");
//         assertTrue(nodeB.containsKey("c"), "Existing child \"c\" must still be present");
//         assertEquals(2, nodeB.size(), "Node \"b\" should have exactly two children");
//         // root size must still be 1 (only key "a")
//         assertEquals(1, map.size(), "Root map size must remain 1");
//     }

//     @Test
//     @DisplayName("findOrAdd_NameIterator_EmptyPath – returns the root map unchanged")
//     void findOrAdd_NameIterator_EmptyPath() {
//         // GIVEN
//         NameIterator iterator = new NameIterator("");
//         // WHEN
//         KeyMap<String> result = map.findOrAdd(iterator);
//         // THEN
//         assertSame(map, result, "Empty path must return the original root map");
//         assertEquals(0, map.size(), "Map must remain empty after processing an empty path");
//     }

//     @Test
//     @DisplayName("findOrAdd_NameIterator_NullIterator – NPE is thrown")
//     void findOrAdd_NameIterator_NullIterator() {
//         // GIVEN
//         NameIterator iterator = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> map.findOrAdd(iterator), "Calling findOrAdd with a null iterator must throw NPE");
//     }

//     @Test
//     @DisplayName("findOrAdd_NameIterator_EscapedDot – treats escaped dot as part of the key")
//     void findOrAdd_NameIterator_EscapedDot() {
//         // GIVEN – the path contains an escaped dot: a\\.b.c  →  ["a.b", "c"]
//         NameIterator iterator = new NameIterator("a\\.b.c");
//         // WHEN
//         KeyMap<String> leaf = map.findOrAdd(iterator);
//         // THEN
//         assertNotNull(leaf, "Returned leaf must not be null");
//         assertEquals(1, map.size(), "Root map should contain exactly one top‑level entry");
//         assertTrue(map.containsKey("a.b"), "Escaped segment should become key \"a.b\"");
//         KeyMap<String> child = map.get("a.b");
//         assertNotNull(child, "Child map for \"a.b\" must exist");
//         assertTrue(child.containsKey("c"), "Child map must contain key \"c\"");
//         assertSame(leaf, child.get("c"), "Returned leaf should be the map for \"c\"");
//     }

//     @Test
//     @DisplayName("findOrAdd_NameIterator_EmptySegment – double dot results in IllegalArgumentException")
//     void findOrAdd_NameIterator_EmptySegment() {
//         // GIVEN
//         NameIterator iterator = new NameIterator("a..b");
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> map.findOrAdd(iterator), "Empty segment (double dot) must cause IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("findOrAdd_NameIterator_InvalidEscapeSequence – malformed escape causes IllegalArgumentException")
//     void findOrAdd_NameIterator_InvalidEscapeSequence() {
//         // GIVEN – backslash not followed by a dot
//         NameIterator iterator = new NameIterator("a\\\\b.c");
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> map.findOrAdd(iterator), "Invalid escape sequence must cause IllegalArgumentException");
//     }
}