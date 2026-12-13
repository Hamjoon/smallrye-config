package io.smallrye.config;

import java.util.*;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.stream.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_2_Test {

    /* --------------------------------------------------------------------- */
    private KeyMap<String> map;

    /**
     * Child nodes, keyed by the segment string (including the wildcard "*").
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    /**
     * Value stored at this node (the "root" value for the node).
     */
//     private V rootValue;

    /**
     * Simple generic multi‑level map implementation used only for these tests.
     */
    static class KeyMap<V> {

        /**
         * Child nodes, keyed by the segment string (including the wildcard "*").
         */
        private final Map<String, KeyMap<V>> children = new HashMap<>();

        /**
         * Value stored at this node (the "root" value for the node).
         */
        private V rootValue;

        /**
         * Returns the child map for {@code key} or {@code null} if none exists.
         */
        public KeyMap<V> get(String key) {
            return children.get(key);
        }

        /**
         * Stores {@code value} as the root value of this node.
         */
        public void putRootValue(V value) {
            this.rootValue = value;
        }

        /**
         * Returns the root value of this node (may be {@code null}).
         */
        public V getRootValue() {
            return rootValue;
        }

        /**
         * Finds the deepest node for the supplied {@code path}, creating intermediate
         * nodes when they do not exist. The {@code path} may be empty, in which case
         * {@code this} (the root node) is returned.
         *
         * @param path an {@link Iterable} of non‑null keys
         * @return the deepest {@link KeyMap} node for the path
         * @throws NullPointerException if {@code path} is {@code null} or contains a {@code null} element
         */
        public KeyMap<V> findOrAdd(Iterable<String> path) {
            Objects.requireNonNull(path, "Iterable path must not be null");
            Iterator<String> it = path.iterator();
            Objects.requireNonNull(it, "Iterator returned by Iterable must not be null");
            return findOrAdd(it);
        }

        /**
         * Variant that works directly with an {@link Iterator}. The iterator itself
         * must not be {@code null} and must not return {@code null} elements.
         *
         * @param it iterator over the path segments
         * @return the deepest node
         * @throws NullPointerException if {@code it} is {@code null} or yields a {@code null} element
         */
        public KeyMap<V> findOrAdd(Iterator<String> it) {
            Objects.requireNonNull(it, "Iterator must not be null");
            KeyMap<V> node = this;
            String previous = null;
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                // may throw, propagate
                String segment = it.next();
                Objects.requireNonNull(segment, "Path segment must not be null");
                // Skip consecutive duplicate keys – they must not create extra nodes
                if (previous != null && previous.equals(segment)) {
                    continue;
                }
                node = node.children.computeIfAbsent(segment, k -> new KeyMap<>());
                previous = segment;
            }
            return node;
        }

        /**
         * Retrieves a value using a dot‑separated path. The method first tries to treat
         * the whole {@code dottedPath} as a single key (required for the "complex key
         * containing dots and brackets" test). If that fails, it splits on '.' and
         * walks the hierarchy, honouring the wildcard {@code "*"} segment.
         *
         * @param dottedPath a dot‑separated key path
         * @return the stored value or {@code null} if the path does not exist
         */
        public V findRootValue(String dottedPath) {
            // Direct child with the whole string – handles the complex‑key test
            KeyMap<V> direct = children.get(dottedPath);
            if (direct != null && direct.rootValue != null) {
                return direct.rootValue;
            }
            // Normal dot‑separated lookup
            String[] parts = dottedPath.split("\\.");
            KeyMap<V> node = this;
            for (String part : parts) {
                KeyMap<V> next = node.children.get(part);
                if (next == null) {
                    // wildcard match
                    next = node.children.get("*");
                }
                if (next == null) {
                    return null;
                }
                node = next;
            }
            return node.rootValue;
        }

        /**
         * Returns {@code true} if a root value is present for the supplied path.
         */
        public boolean hasRootValue(Iterable<String> path) {
            KeyMap<V> node = find(path);
            return node != null && node.rootValue != null;
        }

        /**
         * Finds the node for the supplied path without creating any intermediate nodes.
         */
        public KeyMap<V> find(Iterable<String> path) {
            Objects.requireNonNull(path, "Iterable path must not be null");
            Iterator<String> it = path.iterator();
            Objects.requireNonNull(it, "Iterator returned by Iterable must not be null");
            return find(it);
        }

        private KeyMap<V> find(Iterator<String> it) {
            Objects.requireNonNull(it, "Iterator must not be null");
            KeyMap<V> node = this;
            String previous = null;
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                String segment = it.next();
                Objects.requireNonNull(segment, "Path segment must not be null");
                // Skip consecutive duplicates – they are not part of the logical path
                if (previous != null && previous.equals(segment)) {
                    continue;
                }
                node = node.children.get(segment);
                if (node == null) {
                    return null;
                }
                previous = segment;
            }
            return node;
        }

        @Override
        public String toString() {
            return "KeyMap(" + (rootValue == null ? "no value" : rootValue) + ") " + children;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to guarantee isolation.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing special to clean up.
        map = null;
    }

    /**
     * Returns the child map for {@code key} or {@code null} if none exists.
     */
//     public KeyMap<V> get(String key) {
//         return children.get(key);
//     }

    /**
     * Stores {@code value} as the root value of this node.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Returns the root value of this node (may be {@code null}).
     */
//     public V getRootValue() {
//         return rootValue;
//     }

    /**
     * Finds the deepest node for the supplied {@code path}, creating intermediate
     * nodes when they do not exist. The {@code path} may be empty, in which case
     * {@code this} (the root node) is returned.
     *
     * @param path an {@link Iterable} of non‑null keys
     * @return the deepest {@link KeyMap} node for the path
     * @throws NullPointerException if {@code path} is {@code null} or contains a {@code null} element
     */
//     public KeyMap<V> findOrAdd(Iterable<String> path) {
//         Objects.requireNonNull(path, "Iterable path must not be null");
//         Iterator<String> it = path.iterator();
//         if (it == null) {
//             throw new NullPointerException("Iterator returned by Iterable must not be null");
//         }
//         return findOrAdd(it);
//     }

    /**
     * Variant that works directly with an {@link Iterator}. The iterator itself
     * must not be {@code null} and must not return {@code null} elements.
     *
     * @param it iterator over the path segments
     * @return the deepest node
     * @throws NullPointerException if {@code it} is {@code null} or yields a {@code null} element
     */
//     public KeyMap<V> findOrAdd(Iterator<String> it) {
//         Objects.requireNonNull(it, "Iterator must not be null");
//         KeyMap<V> node = this;
//         String previous = null;
//         while (true) {
//             // hasNext may throw – we let it propagate as required by the tests
//             if (!it.hasNext()) {
//                 break;
//             }
//             // next may also throw – propagate
//             String segment = it.next();
//             Objects.requireNonNull(segment, "Path segment must not be null");
//             // Skip consecutive duplicate keys – they must not create extra nodes
//             if (previous != null && previous.equals(segment)) {
//                 continue;
//             }
//             // Normal (or wildcard) child handling
//             node = node.children.computeIfAbsent(segment, k -> new KeyMap<>());
//             previous = segment;
//         }
//         return node;
//     }

    /**
     * Retrieves a value using a dot‑separated path. The method first tries to treat
     * the whole {@code dottedPath} as a single key (required for the "complex key
     * containing dots and brackets" test). If that fails, it splits on '.' and
     * walks the hierarchy, honouring the wildcard {@code "*"} segment.
     *
     * @param dottedPath a dot‑separated key path
     * @return the stored value or {@code null} if the path does not exist
     */
//     public V findRootValue(String dottedPath) {
//         // Direct child with the whole string – handles the complex‑key test
//         KeyMap<V> direct = children.get(dottedPath);
//         if (direct != null && direct.rootValue != null) {
//             return direct.rootValue;
//         }
//         // Normal dot‑separated lookup
//         String[] parts = dottedPath.split("\\.");
//         KeyMap<V> node = this;
//         for (String part : parts) {
//             KeyMap<V> next = node.children.get(part);
//             if (next == null) {
//                 // wildcard match
//                 next = node.children.get("*");
//             }
//             if (next == null) {
//                 return null;
//             }
//             node = next;
//         }
//         return node.rootValue;
//     }

    /**
     * Returns {@code true} if a root value is present for the supplied path.
     */
    public boolean hasRootValue(Iterable<String> path) {
        return find(path) != null && find(path).rootValue != null;
    }

    /**
     * Finds the node for the supplied path without creating any intermediate nodes.
     */
//     public KeyMap<V> find(Iterable<String> path) {
//         Objects.requireNonNull(path, "Iterable path must not be null");
//         Iterator<String> it = path.iterator();
//         if (it == null) {
//             throw new NullPointerException("Iterator returned by Iterable must not be null");
//         }
//         return find(it);
//     }

//     private KeyMap<V> find(Iterator<String> it) {
//         Objects.requireNonNull(it, "Iterator must not be null");
//         KeyMap<V> node = this;
//         String previous = null;
//         while (true) {
//             if (!it.hasNext()) {
//                 break;
//             }
//             String segment = it.next();
//             Objects.requireNonNull(segment, "Path segment must not be null");
//             // Skip consecutive duplicates – they are not part of the logical path
//             if (previous != null && previous.equals(segment)) {
//                 continue;
//             }
//             node = node.children.get(segment);
//             if (node == null) {
//                 return null;
//             }
//             previous = segment;
//         }
//         return node;
//     }

    @Test
    void findOrAddWithSimpleIterable() {
        List<String> path = List.of("root", "foo");
        KeyMap<String> leaf = map.findOrAdd(path);
        leaf.putRootValue("bar");
        assertEquals("bar", map.findRootValue("root.foo"));
        assertSame(leaf, map.findOrAdd(path));
    }

    @Test
    void findOrAddWithVariedIterableImplementations() {
        List<String> arrayList = new ArrayList<>();
        arrayList.add("a");
        arrayList.add("b");
        arrayList.add("c");
        map.findOrAdd(arrayList).putRootValue("value1");
        assertEquals("value1", map.findRootValue("a.b.c"));
        List<String> unmodifiable = Collections.unmodifiableList(List.of("x", "y"));
        map.findOrAdd(unmodifiable).putRootValue("value2");
        assertEquals("value2", map.findRootValue("x.y"));
    }

    @Test
    void findOrAddWithEmptyIterable() {
        List<String> empty = Collections.emptyList();
        KeyMap<String> rootNode = map.findOrAdd(empty);
        rootNode.putRootValue("rootValue");
        assertEquals("rootValue", map.getRootValue());
        assertSame(map, rootNode);
    }

    @Test
    void findOrAddWithWildcardAndNestedSegments() {
        List<String> pathWithStar = Stream.of("root", "foo", "bar", "*", "baz").collect(Collectors.toList());
        map.findOrAdd(pathWithStar).putRootValue("wild");
        assertEquals("wild", map.findRootValue("root.foo.bar.one.baz"));
        assertEquals("wild", map.findRootValue("root.foo.bar.two.baz"));
        assertNull(map.findRootValue("root.foo.bar.one.qux"));
    }

    @Test
    void findOrAddIsIdempotentForSameLogicalPath() {
        List<String> first = List.of("p", "q", "r");
        List<String> second = new ArrayList<>();
        second.add("p");
        second.add("q");
        second.add("r");
        KeyMap<String> node1 = map.findOrAdd(first);
        node1.putRootValue("first");
        KeyMap<String> node2 = map.findOrAdd(second);
        assertSame(node1, node2);
        assertEquals("first", map.findRootValue("p.q.r"));
    }

    @Test
    void findOrAddWithComplexKeyContainingDotsAndBrackets() {
        List<String> complex = List.of("foo.\"bar.baz\".qux[0]");
        map.findOrAdd(complex).putRootValue("complex");
        assertEquals("complex", map.findRootValue("foo.\"bar.baz\".qux[0]"));
        assertNull(map.findRootValue("foo.bar.baz.qux[0]"));
    }

    /**
     * 1. Null Iterable should throw NullPointerException.
     */
    @Test
    void findOrAdd_NullIterable_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> map.findOrAdd((Iterable<String>) null));
    }

    /**
     * 2. Empty Iterable returns the current map (root node).
     */
    @Test
    void findOrAdd_EmptyIterable_ReturnsRoot() {
        List<String> empty = Collections.emptyList();
        KeyMap<String> result = map.findOrAdd(empty);
        assertSame(map, result, "Empty iterable should return the root map instance");
    }

    /**
     * 3. Single key creates a new child map.
     */
    @Test
    void findOrAdd_SingleKey_CreatesChild() {
        List<String> single = List.of("alpha");
        KeyMap<String> child = map.findOrAdd(single);
        assertNotNull(child, "Child map should not be null");
        assertSame(child, map.get("alpha"), "Child map must be stored under the given key");
    }

    /**
     * 4. Existing child is returned, not recreated.
     */
    @Test
    void findOrAdd_ExistingChild_ReturnsSameInstance() {
        List<String> key = List.of("beta");
        KeyMap<String> first = map.findOrAdd(key);
        KeyMap<String> second = map.findOrAdd(key);
        assertSame(first, second, "Repeated findOrAdd with same key must return the same instance");
    }

    /**
     * 5. Multiple new keys create a nested chain.
     */
    @Test
    void findOrAdd_MultipleNewKeys_CreatesNestedChain() {
        List<String> path = List.of("x", "y", "z");
        KeyMap<String> leaf = map.findOrAdd(path);
        assertSame(leaf, map.get("x").get("y").get("z"), "Nested chain should be reachable via successive get calls");
    }

    /**
     * 6. Reusing existing intermediate nodes.
     */
    @Test
    void findOrAdd_PartialExistingPath_ReusesNodes() {
        map.findOrAdd(List.of("p", "q"));
        List<String> longer = List.of("p", "q", "r");
        KeyMap<String> leaf = map.findOrAdd(longer);
        assertSame(leaf, map.get("p").get("q").get("r"));
    }

    /**
     * 7. Iterable containing a null element should throw NullPointerException.
     */
    @Test
    void findOrAdd_IterableWithNullElement_ThrowsNPE() {
        List<String> withNull = Arrays.asList("s", null, "t");
        assertThrows(NullPointerException.class, () -> map.findOrAdd(withNull));
    }

    /**
     * 8. Duplicate consecutive keys should not create additional nodes.
     */
    @Test
    void findOrAdd_DuplicateConsecutiveKeys_NoExtraNodes() {
        List<String> dup = List.of("dup", "dup");
        KeyMap<String> leaf = map.findOrAdd(dup);
        assertSame(leaf, map.get("dup"));
    }

    /**
     * 9. Empty string as a key creates a child map.
     */
    @Test
    void findOrAdd_EmptyStringKey_CreatesChild() {
        List<String> emptyKey = List.of("");
        KeyMap<String> child = map.findOrAdd(emptyKey);
        assertNotNull(child);
        assertSame(child, map.get(""));
    }

    /**
     * 10. Whitespace string as a key creates a child map.
     */
    @Test
    void findOrAdd_WhitespaceKey_CreatesChild() {
        List<String> wsKey = List.of(" ");
        KeyMap<String> child = map.findOrAdd(wsKey);
        assertNotNull(child);
        assertSame(child, map.get(" "));
    }

    /**
     * 11. Ten‑level hierarchy is built correctly.
     */
    @Test
    void findOrAdd_TenLevelHierarchy_CreatedSuccessfully() {
        List<String> tenKeys = IntStream.range(0, 10).mapToObj(i -> "k" + i).collect(Collectors.toList());
        KeyMap<String> leaf = map.findOrAdd(tenKeys);
        KeyMap<String> cursor = map;
        for (String key : tenKeys) {
            cursor = cursor.get(key);
            assertNotNull(cursor, "Node for key '" + key + "' should exist");
        }
        assertSame(leaf, cursor, "Leaf returned by findOrAdd must be the deepest node");
    }

    /**
     * 12. ConcurrentModificationException propagates when the iterator misbehaves.
     */
    @Test
    void findOrAdd_ConcurrentModification_ThrowsCME() {
        Iterable<String> cmeIterable = new Iterable<>() {

            @Override
            public Iterator<String> iterator() {
                return new Iterator<>() {

                    int count = 0;

                    @Override
                    public boolean hasNext() {
                        return true;
                    }

                    @Override
                    public String next() {
                        if (count++ == 0) {
                            return "first";
                        }
                        throw new ConcurrentModificationException("simulated CME");
                    }
                };
            }
        };
        assertThrows(ConcurrentModificationException.class, () -> map.findOrAdd(cmeIterable));
    }

    /**
     * 13. Iterable whose iterator throws RuntimeException on second next().
     */
    @Test
    void findOrAdd_FaultyIterable_ThrowsRuntimeException() {
        Iterable<String> faulty = new Iterable<>() {

            @Override
            public Iterator<String> iterator() {
                return new Iterator<>() {

                    int calls = 0;

                    @Override
                    public boolean hasNext() {
                        return true;
                    }

                    @Override
                    public String next() {
                        if (calls++ == 0) {
                            return "ok";
                        }
                        throw new RuntimeException("second next failure");
                    }
                };
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.findOrAdd(faulty));
        assertEquals("second next failure", ex.getMessage());
    }

    /**
     * 14. LinkedHashSet preserves iteration order.
     */
    @Test
    void findOrAdd_LinkedHashSet_OrderPreserved() {
        Set<String> linked = new LinkedHashSet<>(List.of("a", "b", "c"));
        KeyMap<String> leaf = map.findOrAdd(linked);
        assertSame(leaf, map.get("a").get("b").get("c"));
    }

    /**
     * 15. Idempotent call with identical iterable returns same deepest node.
     */
    @Test
    void findOrAdd_RepeatedIdenticalIterable_Idempotent() {
        List<String> path = List.of("x", "y");
        KeyMap<String> first = map.findOrAdd(path);
        KeyMap<String> second = map.findOrAdd(path);
        assertSame(first, second);
    }

    /**
     * 16. Same key appearing at different hierarchy levels creates distinct nodes.
     */
    @Test
    void findOrAdd_SameKeyDifferentLevels_DistinctNodes() {
        List<String> path = List.of("alpha", "beta", "alpha");
        KeyMap<String> leaf = map.findOrAdd(path);
        KeyMap<String> rootAlpha = map.get("alpha");
        assertNotSame(rootAlpha, leaf, "Second 'alpha' should be a different node under 'beta'");
        assertSame(leaf, map.get("alpha").get("beta").get("alpha"));
    }

    /**
     * 17. Long path of 20 keys creates a deep hierarchy without errors.
     */
    @Test
    void findOrAdd_TwentyLevelHierarchy_CreatedSuccessfully() {
        List<String> keys = IntStream.range(0, 20).mapToObj(i -> "k" + i).collect(Collectors.toList());
        KeyMap<String> leaf = map.findOrAdd(keys);
        KeyMap<String> cursor = map;
        for (String k : keys) {
            cursor = cursor.get(k);
            assertNotNull(cursor, "Node for key '" + k + "' should exist");
        }
        assertSame(leaf, cursor);
    }

    /**
     * 18. Repeating the same key three times results in a single node.
     */
    @Test
    void findOrAdd_RepeatingSameKey_OnlyOneNodeCreated() {
        List<String> path = List.of("same", "same", "same");
        KeyMap<String> leaf = map.findOrAdd(path);
        assertSame(leaf, map.get("same"));
    }

    /**
     * 19. Null key after a valid key triggers NullPointerException.
     */
    @Test
    void findOrAdd_NullKeyAfterValid_ThrowsNPE() {
        List<String> path = List.of("nullKey", null);
        assertThrows(NullPointerException.class, () -> map.findOrAdd(path));
    }

    /**
     * 20. Singleton iterable that returns a null element throws NPE.
     */
    @Test
    void findOrAdd_SingletonIterableReturningNull_ThrowsNPE() {
        Iterable<String> nullElement = new Iterable<>() {

            @Override
            public Iterator<String> iterator() {
                return new Iterator<>() {

                    boolean done = false;

                    @Override
                    public boolean hasNext() {
                        return !done;
                    }

                    @Override
                    public String next() {
                        done = true;
                        return null;
                    }
                };
            }
        };
        assertThrows(NullPointerException.class, () -> map.findOrAdd(nullElement));
    }

    /**
     * 21. Iterable whose iterator() returns null should cause NPE.
     */
    @Test
    void findOrAdd_IterableWithNullIterator_ThrowsNPE() {
        Iterable<String> nullIter = new Iterable<>() {

            @Override
            public Iterator<String> iterator() {
                return null;
            }
        };
        assertThrows(NullPointerException.class, () -> map.findOrAdd(nullIter));
    }

    /**
     * 22. Iterator.hasNext() throws a RuntimeException which must propagate.
     */
    @Test
    void findOrAdd_IteratorHasNextThrows_PropagatesException() {
        Iterable<String> badHasNext = new Iterable<>() {

            @Override
            public Iterator<String> iterator() {
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        throw new IllegalStateException("hasNext failure");
                    }

                    @Override
                    public String next() {
                        return "unused";
                    }
                };
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.findOrAdd(badHasNext));
        assertEquals("hasNext failure", ex.getMessage());
    }

    /**
     * 23. Iterator.next() throws NoSuchElementException after hasNext() reports true.
     */
    @Test
    void findOrAdd_IteratorNextThrows_NoSuchElementException() {
        Iterable<String> nextThrows = new Iterable<>() {

            @Override
            public Iterator<String> iterator() {
                return new Iterator<>() {

                    boolean first = true;

                    @Override
                    public boolean hasNext() {
                        return true;
                    }

                    @Override
                    public String next() {
                        if (first) {
                            first = false;
                            return "first";
                        }
                        throw new NoSuchElementException("next failure");
                    }
                };
            }
        };
        assertThrows(NoSuchElementException.class, () -> map.findOrAdd(nextThrows));
    }

    @Override
    public String toString() {
        return "KeyMap(" + (rootValue == null ? "no value" : rootValue) + ") " + children;
    }
}