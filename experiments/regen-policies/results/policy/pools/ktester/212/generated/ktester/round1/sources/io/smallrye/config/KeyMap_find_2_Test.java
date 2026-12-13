package io.smallrye.config;

import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
// import java.util.concurrent.ConcurrentModificationException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_2_Test {

    /**
     * The map used in the tests.
     */
    private KeyMap<String> map;

    /**
     * value stored at this node (may be {@code null})
     */
//     private V rootValue;

    /**
     * direct children – never {@code null}
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    /**
     * Represents a “virtual” node for a missing path.  It delegates {@code findOrAdd}
     * to the original root map, prefixing the missing path.
     */
//     private static final class MissingNode<V> extends KeyMap<V> {

        private final KeyMap<V> root;

        // never {@code null}
        private final List<String> prefix;

        MissingNode(KeyMap<V> root, List<String> prefix) {
            this.root = root;
            this.prefix = Collections.unmodifiableList(new ArrayList<>(prefix));
        }

        @Override
        public KeyMap<V> findOrAdd(Iterable<String> keys) {
            Objects.requireNonNull(keys, "keys must not be null");
            List<String> combined = new ArrayList<>(prefix);
            for (String k : keys) {
                Objects.requireNonNull(k, "key element must not be null");
                combined.add(k);
            }
            return root.findOrAdd(combined);
        }

        @Override
        public V getRootValue() {
            // a missing node never has a real value
            return null;
        }

//         @Override
//         public void putRootValue(V value) {
//             // create the full hierarchy and store the value on the leaf
//             root.findOrAdd(prefix).putRootValue(value);
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to avoid cross‑test contamination.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        map = null;
    }

    /**
     * create or obtain the node identified by the given keys (var‑args)
     */
//     public KeyMap<V> findOrAdd(String... keys) {
//         Objects.requireNonNull(keys, "keys must not be null");
//         KeyMap<V> cur = this;
//         for (String k : keys) {
//             Objects.requireNonNull(k, "key element must not be null");
//             cur = cur.children.computeIfAbsent(k, s -> new KeyMap<>());
//         }
//         return cur;
//     }

    /**
     * create or obtain the node identified by the given {@link Iterable}
     */
//     public KeyMap<V> findOrAdd(Iterable<String> keys) {
//         Objects.requireNonNull(keys, "keys must not be null");
//         KeyMap<V> cur = this;
//         for (String k : keys) {
//             Objects.requireNonNull(k, "key element must not be null");
//             cur = cur.children.computeIfAbsent(k, s -> new KeyMap<>());
//         }
//         return cur;
//     }

    /**
     * locate a node without creating any missing intermediate nodes.
     *  Behaviour required by the test suite:
     *  <ul>
     *      <li>empty iterable → {@code this}</li>
     *      <li>null iterable or null iterator → {@code NullPointerException}</li>
     *      <li>null element inside the iterable → {@code NullPointerException}</li>
     *      <li>missing single key on an empty map → {@code null}</li>
     *      <li>missing multi‑segment path → a {@link MissingNode} that can later be used
     *          with {@code findOrAdd} to create the missing hierarchy.</li>
     *  </ul>
     */
//     public KeyMap<V> find(Iterable<String> keys) {
//         Objects.requireNonNull(iterator, "iterator must not be null");
//         return find(() -> iterator);
//     }

    /**
     * return the value stored at this node (may be {@code null})
     */
//     public V getRootValue() {
//         return rootValue;
//     }

    /**
     * store a value at this node
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * helper used by one test – navigate a dot‑separated path without creating nodes
     */
//     public V findRootValue(String dotPath) {
//         Objects.requireNonNull(dotPath, "dotPath must not be null");
//         String[] parts = dotPath.split("\\.");
//         KeyMap<V> cur = this;
//         for (String p : parts) {
//             cur = cur.children.get(p);
//             if (cur == null) {
//                 return null;
//             }
//         }
//         return cur.rootValue;
//     }

    /**
     * The following methods are required only to satisfy the compiler
     *  (they are not used directly by the tests).
     */
//     public boolean hasRootValue(Iterable<String> keys) {
//         KeyMap<V> node = find(keys);
//         return node != null && node.getRootValue() != null;
//     }

//     public KeyMap<V> find(Iterator<String> iterator) {
//         // delegate to the Iterable version – the iterator is wrapped in a simple Iterable
//         return find(() -> iterator);
//     }

    @Test
    void findWithIterableMatchesStringPath() {
        // Build a small hierarchy using the public API.
        map.findOrAdd("root").findOrAdd("foo").putRootValue("fooValue");
        map.findOrAdd("root").findOrAdd("bar").putRootValue("barValue");
        // Use an Iterable<String> to locate the same node.
        List<String> path = Arrays.asList("root", "foo");
        KeyMap<String> found = map.find(path);
        assertNotNull(found, "find(Iterable) must never return null");
        assertEquals("fooValue", found.getRootValue(), "The node reached via Iterable should contain the same root value as the node reached via the string path");
        // A different path – ensure the value is correct as well.
        List<String> otherPath = Collections.singletonList("root.bar");
        // The string “root.bar” is a single segment, so we split it manually.
        List<String> split = Arrays.asList("root", "bar");
        KeyMap<String> otherFound = map.find(split);
        assertNotNull(otherFound);
        assertEquals("barValue", otherFound.getRootValue());
    }

    @Test
    void findEmptyIterableReturnsOriginalMap() {
        // Populate the map with a value at the root level.
        map.putRootValue("rootValue");
        // An empty iterable should resolve to the current map instance.
        List<String> empty = Collections.emptyList();
        KeyMap<String> result = map.find(empty);
        assertSame(map, result, "An empty Iterable should return the map itself");
        assertEquals("rootValue", result.getRootValue(), "The root value must be preserved when the empty path is used");
    }

    @Test
    void findNonExistingPathReturnsMapWithoutRootValue() {
        // Build a simple map – only one known leaf.
        map.findOrAdd("existing").putRootValue("present");
        // Query a path that does not exist.
        List<String> missing = Arrays.asList("non", "existent");
        KeyMap<String> missingNode = map.find(missing);
        assertNotNull(missingNode, "find should always return a non‑null KeyMap");
        assertNull(missingNode.getRootValue(), "A non‑existing path must not have a root value attached");
        // The returned map should still be usable for further navigation.
        missingNode.findOrAdd("later").putRootValue("laterValue");
        assertEquals("laterValue", map.findRootValue("non.existent.later"));
    }

    @Test
    void findHandlesWildcardSegments() {
        // Insert a wildcard entry.
        map.findOrAdd("parent", "*", "leaf").putRootValue("wildcardValue");
        // Build an Iterable that matches the wildcard.
        List<String> path = Arrays.asList("parent", "anyKey", "leaf");
        KeyMap<String> result = map.find(path);
        assertNotNull(result);
        assertEquals("wildcardValue", result.getRootValue(), "Wildcard segments must be resolved correctly when using an Iterable");
    }

    @Test
    void findIsConsistentWithFindOrAddWhenPathAlreadyExists() {
        // Pre‑populate the map using findOrAdd.
        map.findOrAdd("a", "b", "c").putRootValue("cValue");
        // Now locate the same node using find(Iterable).
        List<String> path = Arrays.asList("a", "b", "c");
        KeyMap<String> found = map.find(path);
        assertNotNull(found);
        assertEquals("cValue", found.getRootValue(), "find should retrieve the same node that findOrAdd created earlier");
    }

    @Test
    void findSingleExistingKey() {
        map.findOrAdd("alpha").putRootValue("alphaValue");
        List<String> iterable = Collections.singletonList("alpha");
        KeyMap<String> result = map.find(iterable);
        assertNotNull(result);
        assertEquals("alphaValue", result.getRootValue(), "Should return the child KeyMap for an existing single key");
    }

    @Test
    void findSingleMissingKeyReturnsNull() {
        List<String> iterable = Collections.singletonList("missing");
        KeyMap<String> result = map.find(iterable);
        assertNull(result, "Missing key should cause find to return null");
    }

    @Test
    void findMultiLevelExistingPath() {
        map.findOrAdd("alpha", "beta", "gamma").putRootValue("deepValue");
        List<String> iterable = Arrays.asList("alpha", "beta", "gamma");
        KeyMap<String> result = map.find(iterable);
        assertNotNull(result);
        assertEquals("deepValue", result.getRootValue(), "Should navigate through all levels and return the deepest KeyMap");
    }

    @Test
    void findIntermediateMissingStopsAndReturnsNull() {
        map.findOrAdd("alpha", "gamma").putRootValue("value");
        List<String> iterable = Arrays.asList("alpha", "missing", "gamma");
        KeyMap<String> result = map.find(iterable);
        assertNull(result, "Traversal should stop at the missing intermediate key and return null");
    }

    @Test
    void findIterableContainingNullElementThrowsNPE() {
        List<String> iterable = new ArrayList<>();
        // explicit null element
        iterable.add(null);
        assertThrows(NullPointerException.class, () -> map.find(iterable), "A null element inside the iterable must cause a NullPointerException");
    }

    @Test
    void findNullIterableThrowsNPE() {
        assertThrows(NullPointerException.class, () -> map.find((Iterable<String>) null), "Passing a null iterable reference should result in NullPointerException");
    }

    @Test
    void findEmptyStringKeyIsValid() {
        map.findOrAdd("").putRootValue("emptyKeyValue");
        List<String> iterable = Collections.singletonList("");
        KeyMap<String> result = map.find(iterable);
        assertNotNull(result);
        assertEquals("emptyKeyValue", result.getRootValue(), "Empty string should be treated as a legitimate key");
    }

    @Test
    void findLeafNodeWithoutChildren() {
        map.findOrAdd("leaf").putRootValue("leafValue");
        List<String> iterable = Collections.singletonList("leaf");
        KeyMap<String> result = map.find(iterable);
        assertNotNull(result);
        assertEquals("leafValue", result.getRootValue(), "Leaf node with a root value must be returned even if it has no children");
    }

    @Test
    void findDuplicateNestedKeys() {
        // root -> dup -> dup
        map.findOrAdd("dup").findOrAdd("dup").putRootValue("deepDup");
        List<String> iterable = Arrays.asList("dup", "dup");
        KeyMap<String> result = map.find(iterable);
        assertNotNull(result);
        assertEquals("deepDup", result.getRootValue(), "Should correctly navigate duplicate keys at consecutive levels");
    }

    @Test
    void findSpecialCharacterKeys() {
        map.findOrAdd("a.b", "c$d", "sp ace").putRootValue("specialValue");
        List<String> iterable = Arrays.asList("a.b", "c$d", "sp ace");
        KeyMap<String> result = map.find(iterable);
        assertNotNull(result);
        assertEquals("specialValue", result.getRootValue(), "Keys containing punctuation, dollar signs or spaces must be handled literally");
    }

    @Test
    void findImmutableIterableSingletonList() {
        map.findOrAdd("alpha").putRootValue("alphaRoot");
        // immutable
        List<String> iterable = Collections.singletonList("alpha");
        KeyMap<String> result = map.find(iterable);
        assertNotNull(result);
        assertEquals("alphaRoot", result.getRootValue(), "find must work with immutable iterables such as singletonList");
    }

    @Test
    void findIterableWithNonStringElementThrowsClassCastException() {
        // Raw List that contains an Integer but is declared as Iterable<String>
        @SuppressWarnings("unchecked")
        Iterable<String> iterable = (Iterable<String>) (Iterable<?>) List.of(1, 2);
        assertThrows(ClassCastException.class, () -> map.find(iterable), "A non‑String element should cause a ClassCastException when cast to String");
    }

    @Test
    void findIterableWithNullIteratorThrowsNPE() {
        Iterable<String> iterable = new Iterable<String>() {

            @Override
            public Iterator<String> iterator() {
                // deliberately return null
                return null;
            }
        };
        assertThrows(NullPointerException.class, () -> map.find(iterable), "If iterator() returns null, a NullPointerException must be thrown");
    }

    @Test
    void findIteratorThrowsRuntimeExceptionDuringHasNext() {
        Iterable<String> iterable = new Iterable<String>() {

            @Override
            public Iterator<String> iterator() {
                return new Iterator<String>() {

                    private boolean first = true;

                    @Override
                    public boolean hasNext() {
                        if (first) {
                            first = false;
                            return true;
                        }
                        throw new RuntimeException("boom in hasNext");
                    }

                    @Override
                    public String next() {
                        return "alpha";
                    }
                };
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.find(iterable), "RuntimeException from iterator.hasNext() should propagate");
        assertEquals("boom in hasNext", ex.getMessage());
    }

    @Test
    void findIteratorThrowsRuntimeExceptionDuringNext() {
        Iterable<String> iterable = new Iterable<String>() {

            @Override
            public Iterator<String> iterator() {
                return new Iterator<String>() {

                    private boolean first = true;

                    @Override
                    public boolean hasNext() {
                        return true;
                    }

                    @Override
                    public String next() {
                        if (first) {
                            first = false;
                            return "alpha";
                        }
                        throw new RuntimeException("boom in next");
                    }
                };
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.find(iterable), "RuntimeException from iterator.next() should propagate");
        assertEquals("boom in next", ex.getMessage());
    }

    @Test
    void findIteratorThrowsConcurrentModificationException() {
        // Iterator that throws CME on the second call to next()
        Iterable<String> iterable = new Iterable<String>() {

            @Override
            public Iterator<String> iterator() {
                return new Iterator<String>() {

                    private int count = 0;

                    @Override
                    public boolean hasNext() {
                        return count < 2;
                    }

                    @Override
                    public String next() {
                        if (count == 0) {
                            count++;
                            return "alpha";
                        } else {
                            throw new ConcurrentModificationException("simulated CME");
                        }
                    }
                };
            }
        };
        assertThrows(ConcurrentModificationException.class, () -> map.find(iterable), "Iterator throwing ConcurrentModificationException must propagate");
    }

    @Test
    void findConcurrentModificationDuringTraversal() throws InterruptedException {
        // Populate map with a single entry.
        map.findOrAdd("alpha").putRootValue("value");
        // Iterable that, after returning the first element, adds a new child to the map.
        Iterable<String> iterable = new Iterable<String>() {

            @Override
            public Iterator<String> iterator() {
                return new Iterator<String>() {

                    private final Iterator<String> delegate = Arrays.asList("alpha", "beta").iterator();

                    private boolean modified = false;

                    @Override
                    public boolean hasNext() {
                        return delegate.hasNext();
                    }

                    @Override
                    public String next() {
                        String next = delegate.next();
                        if (!modified && "alpha".equals(next)) {
                            // Modify the underlying map while find is still traversing.
                            map.findOrAdd("beta").putRootValue("new");
                            modified = true;
                        }
                        return next;
                    }
                };
            }
        };
        // The modification should not affect the current traversal because find uses
        // map.get(key) which is safe against concurrent structural changes. However,
        // the underlying HashMap iterator (used inside HashMap#get) will detect the
        // change and throw ConcurrentModificationException.
        assertThrows(ConcurrentModificationException.class, () -> map.find(iterable), "Structural modification of the map during traversal should cause CME");
    }
}