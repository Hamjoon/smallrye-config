package io.smallrye.config;

import java.util.Iterator;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_6_Test {

    private KeyMap<String> root;

    /**
     * Children maps indexed by the segment name.
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    /**
     * Value stored at this node (may be {@code null}).
     */
//     private V rootValue;

    /**
     * Minimal iterator over a dot‑separated name.  It supplies the same API used by
     * {@link KeyMap#findOrAdd(NameIterator, StringBuilder)}:
     *
     * <ul>
     *   <li>{@code hasNext()}</li>
     *   <li>{@code getNextSegment(StringBuilder)}</li>
     *   <li>{@code next(int)}</li>
     *   <li>{@code previous()}</li>
     * </ul>
     *
     * The iterator works on an array of {@code String} segments produced by splitting
     * the supplied name on {@code '.'}.  An empty name results in zero segments.
     */
    class NameIterator implements Iterator<String> {

        private final String[] segments;

        // points to the next segment to be read
        private int index = 0;

        /**
         * Constructs an iterator from a dot‑separated name.
         */
        NameIterator(String name) {
            if (name == null) {
                throw new NullPointerException();
            }
            // Preserve empty segments when the name starts or ends with a dot.
            this.segments = name.isEmpty() ? new String[0] : name.split("\\.", -1);
        }

        /**
         * Constructs an iterator from an existing {@link Iterator<String>}.
         */
        NameIterator(Iterator<String> iterator) {
            // Used only by the convenience overload in {@link KeyMap}.
            // Collect all elements into an array.
            java.util.List<String> list = new java.util.ArrayList<>();
            iterator.forEachRemaining(list::add);
            this.segments = list.toArray(new String[0]);
        }

        /**
         * Returns {@code true} if there are more segments to read.
         */
        public boolean hasNext() {
            return index < segments.length;
        }

        /**
         * Writes the next segment into {@code sb} and returns it as a {@link CharSequence}.
         * The buffer is *not* cleared by this method – callers are responsible for
         * resetting it if they need a clean buffer.
         */
        public CharSequence getNextSegment(StringBuilder sb) {
            if (!hasNext()) {
                throw new IllegalStateException("No more segments");
            }
            sb.append(segments[index]);
            return sb;
        }

        /**
         * Advances the iterator by {@code count} positions (normally 1).
         */
        public void next(int count) {
            index += count;
            if (index > segments.length) {
                index = segments.length;
            }
        }

        /**
         * Moves the iterator back by one position.
         */
        public void previous() {
            if (index > 0) {
                index--;
            }
        }

        /**
         * Required by {@link Iterator}.
         */
        @Override
        public String next() {
            if (!hasNext()) {
                throw new java.util.NoSuchElementException();
            }
            return segments[index++];
        }

        /**
         * Required by {@link Iterator}.
         */
        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        root = new KeyMap<>();
    }

//     public void put(String key, KeyMap<V> child) {
//         if (key == null || child == null) {
//             throw new NullPointerException();
//         }
//         children.put(key, child);
//     }

//     public KeyMap<V> find(String key) {
//         return children.get(key);
//     }

//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Returns the value stored at the leaf identified by a dotted path
     * (e.g. {@code "a.b.c"}).  If any intermediate node is missing {@code null}
     * is returned.
     */
//     public V findRootValue(String dottedPath) {
//         if (dottedPath == null) {
//             throw new NullPointerException();
//         }
//         String[] parts = dottedPath.split("\\.");
//         KeyMap<V> cur = this;
//         for (String part : parts) {
//             cur = cur.children.get(part);
//             if (cur == null) {
//                 return null;
//             }
//         }
//         return cur.rootValue;
//     }

    /**
     * Recursively finds the {@code KeyMap} identified by {@code iter}.  Missing
     * intermediate nodes are created.  The supplied {@code sb} is used as a
     * temporary buffer for the current segment and is cleared before each
     * return.
     *
     * @param iter the {@link NameIterator} describing the path
     * @param sb   a mutable {@link StringBuilder} used as a temporary buffer
     * @return the leaf {@code KeyMap}
     * @throws NullPointerException if {@code iter} or {@code sb} is {@code null}
     */
//     public KeyMap<V> findOrAdd(NameIterator iter, StringBuilder sb) {
//         if (iter == null) {
//             throw new NullPointerException("NameIterator must not be null");
//         }
//         if (sb == null) {
//             throw new NullPointerException("StringBuilder must not be null");
//         }
//         // No more segments – return the current map instance.
//         if (!iter.hasNext()) {
//             sb.setLength(0);
//             return this;
//         }
//         // Obtain the next segment (the iterator writes it into sb).
//         CharSequence segCs = iter.getNextSegment(sb);
//         // NPE will be thrown automatically if segCs is null
//         String segment = segCs.toString();
//         // Reset the buffer for the next recursion level.
//         sb.setLength(0);
//         // Advance the iterator so that the recursive call sees the following segment.
//         iter.next(1);
//         // Find or create the child node for this segment.
//         KeyMap<V> child = children.get(segment);
//         if (child == null) {
//             child = new KeyMap<>();
//             children.put(segment, child);
//         }
//         // Recurse, ensuring the iterator state is restored afterwards.
//         try {
//             return child.findOrAdd(iter, sb);
//         } finally {
//             // Restore iterator to the state before the recursive call.
//             iter.previous();
//         }
//     }

//     public KeyMap<V> findOrAdd(Iterator<String> iterator) {
//         // Not needed for the current tests – provide a simple bridge.
//         NameIterator ni = new NameIterator(iterator);
//         return findOrAdd(ni, new StringBuilder());
//     }

//     public KeyMap<V> findOrAdd(NameIterator iterator) {
//         return findOrAdd(iterator, new StringBuilder());
//     }

//     public KeyMap<V> find(NameIterator iterator, StringBuilder sb) {
//         // Simple implementation used only internally; mirrors findOrAdd without creation.
//         if (iterator == null) {
//             throw new NullPointerException();
//         }
//         if (sb == null) {
//             throw new NullPointerException();
//         }
//         if (!iterator.hasNext()) {
//             sb.setLength(0);
//             return this;
//         }
//         CharSequence segCs = iterator.getNextSegment(sb);
//         String segment = segCs.toString();
//         sb.setLength(0);
//         iterator.next(1);
//         try {
//             KeyMap<V> child = children.get(segment);
//             if (child == null) {
//                 return null;
//             }
//             return child.find(iterator, sb);
//         } finally {
//             iterator.previous();
//         }
//     }

    /**
     * Verify that when the {@link NameIterator} has no remaining segments,
     * {@code findOrAdd(NameIterator, StringBuilder)} returns the current map instance.
     */
//     @Test
//     void findOrAddWhenIteratorIsEmptyReturnsThis() {
//         // An empty name results in a NameIterator whose {@code hasNext()} is false.
//         NameIterator emptyIter = new NameIterator("");
//         StringBuilder sb = new StringBuilder();
//         KeyMap<String> result = root.findOrAdd(emptyIter, sb);
//         // The method should return the same instance (no new nodes created)
//         assertSame(root, result, "When iterator is empty the same map instance should be returned");
//     }

    /**
     * Verify that a normal path is correctly added to the map hierarchy.
     * The method should create intermediate {@link KeyMap} nodes and return the leaf node.
     */
//     @Test
//     void findOrAddCreatesIntermediateNodesAndReturnsLeaf() {
//         // Path "root.foo.bar" – three segments
//         NameIterator iter = new NameIterator("root.foo.bar");
//         StringBuilder sb = new StringBuilder();
//         // Call the focal method
//         KeyMap<String> leaf = root.findOrAdd(iter, sb);
//         // The leaf should be a non‑null map (the node representing "bar")
//         assertNotNull(leaf, "Leaf node should not be null");
//         // Verify that the hierarchy was built by checking root values through the public API
//         leaf.putRootValue("finalValue");
//         // The value should be reachable via the full path
//         assertEquals("finalValue", root.findRootValue("root.foo.bar"), "Value stored in leaf should be reachable through the full dotted path");
//         // Intermediate nodes should exist (no exception when navigating)
//         assertNotNull(root.find("root"), "Intermediate node 'root' should exist");
//         assertNotNull(root.find("root").find("foo"), "Intermediate node 'foo' should exist");
//     }

    /**
     * Verify that the {@code StringBuilder} argument is cleared after the call.
     * This is an indirect test: we pass a non‑empty builder, invoke the method,
     * and then check that its length is zero.
     */
//     @Test
//     void findOrAddClearsStringBuilder() {
//         NameIterator iter = new NameIterator("a.b");
//         StringBuilder sb = new StringBuilder("pre‑filled");
//         // Ensure the builder is non‑empty before the call
//         assertTrue(sb.length() > 0, "Builder should be non‑empty before invocation");
//         // Invoke the method
//         root.findOrAdd(iter, sb);
//         // After the call the builder must be cleared (length == 0)
//         assertEquals(0, sb.length(), "StringBuilder should be cleared after findOrAdd");
//     }

    /**
     * Group: Null NameIterator argument.
     * Directly passing {@code null} should result in a {@link NullPointerException}.
     */
//     @Test
//     void nullNameIteratorThrowsNPE() {
//         StringBuilder sb = new StringBuilder();
//         assertThrows(NullPointerException.class, () -> root.findOrAdd(null, sb), "Calling findOrAdd with null NameIterator must throw NPE");
//     }

    /**
     * Group: Null StringBuilder argument.
     * Passing {@code null} for the builder should cause a {@link NullPointerException}
     * when the method tries to use it.
     */
//     @Test
//     void nullStringBuilderThrowsNPE() {
//         NameIterator iter = new NameIterator("any");
//         assertThrows(NullPointerException.class, () -> root.findOrAdd(iter, null), "Calling findOrAdd with null StringBuilder must throw NPE");
//     }

    @Override
    public String toString() {
        return "KeyMap(no value) {" + children + "}";
    }
}