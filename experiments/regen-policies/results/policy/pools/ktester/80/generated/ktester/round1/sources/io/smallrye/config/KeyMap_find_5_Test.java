package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

class KeyMap_find_5_Test {

    private KeyMap<String> root;

    /**
     * Children keyed by segment name.
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    /**
     * Value stored at this node (may be {@code null}).
     */
//     private V rootValue;

//     @BeforeEach
    void setupBeforeEach() {
        // Build a small hierarchy that will be reused by several tests
        root = new KeyMap<>();
        // root -> foo -> bar (value "baz")
        root.findOrAdd("root").findOrAdd("foo").findOrAdd("bar").putRootValue("baz");
        // root -> foo (value "fooVal")
        root.findOrAdd("root").findOrAdd("foo").putRootValue("fooVal");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this simple in‑memory structure
        root = null;
    }

    /**
     * Store a value at the current node.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Retrieve the value stored at the current node.
     */
//     public V getRootValue() {
//         return rootValue;
//     }

    /**
     * Directly put a child map – used only by the (commented‑out) mock tests.
     */
//     public void put(String segment, KeyMap<V> map) {
//         children.put(segment, map);
//     }

    /**
     * Return the child map for {@code segment}, creating it if absent.
     *
     * @param segment the segment name (must not be {@code null})
     * @return the existing or newly created child map
     */
//     public KeyMap<V> findOrAdd(String segment) {
//         Objects.requireNonNull(segment, "segment");
//         return children.computeIfAbsent(segment, s -> new KeyMap<>());
//     }

    /**
     * Recursively locate a {@code KeyMap} according to the supplied {@link NameIterator}.
     *
     * @param iterator the iterator over the name segments (must not be {@code null})
     * @param sb       a {@code StringBuilder} used internally (must not be {@code null})
     * @return the {@code KeyMap} that matches the full path, or {@code null} if the
     *         path cannot be resolved
     */
//     public KeyMap<V> find(NameIterator iterator, StringBuilder sb) {
//         Objects.requireNonNull(iterator, "NameIterator must not be null");
//         Objects.requireNonNull(sb, "StringBuilder must not be null");
//         // No more segments – the current map is the result.
//         if (!iterator.hasNext()) {
//             return this;
//         }
//         // Obtain the next segment; an empty segment is illegal.
//         String segment = iterator.getNextSegment();
//         if (segment == null) {
//             // The real implementation would NPE later; we mimic that behaviour.
//             throw new NullPointerException("segment returned by NameIterator is null");
//         }
//         if (segment.isEmpty()) {
//             return null;
//         }
//         // Look for a direct child; if not present try the wildcard "*".
//         KeyMap<V> child = children.get(segment);
//         if (child == null) {
//             child = children.get("*");
//         }
//         if (child == null) {
//             // missing segment – stop the search.
//             return null;
//         }
//         // Advance the iterator past the consumed segment.
//         iterator.next(segment.length());
//         // Clear the StringBuilder as required by the original contract.
//         sb.setLength(0);
//         // Recurse into the child.
//         return child.find(iterator, sb);
//     }

//     @Test
//     void findWhenIteratorHasNoNextReturnsThis() {
//         // An empty name results in a NameIterator that has no next segment.
//         NameIterator ni = new NameIterator("");
//         KeyMap<String> result = root.find(ni, new StringBuilder());
//         // Because there are no segments, the algorithm should return the map it was called on.
//         assertSame(root, result, "When the iterator has no next segment the method must return the original map");
//     }

//     @Test
//     void findEmptySegmentReturnsNull() {
//         // The path "root." ends with an empty segment after the dot.
//         NameIterator ni = new NameIterator("root.");
//         KeyMap<String> result = root.find(ni, new StringBuilder());
//         assertNull(result, "A path containing an empty segment must result in null");
//     }

//     @Test
//     void findSegmentNotPresentReturnsNull() {
//         // The segment "missing" does not exist under "root".
//         NameIterator ni = new NameIterator("root.missing");
//         KeyMap<String> result = root.find(ni, new StringBuilder());
//         assertNull(result, "When a segment cannot be found the method must return null");
//     }

//     @Test
//     void findRecursivelyFindsExistingPath() {
//         // Path that exists: root.foo.bar
//         NameIterator ni = new NameIterator("root.foo.bar");
//         KeyMap<String> result = root.find(ni, new StringBuilder());
//         assertNotNull(result, "The existing path should be resolved to a non‑null map");
//         assertEquals("baz", result.getRootValue(), "The leaf map must contain the expected root value");
//     }

//     @Test
//     void findStopsAtFirstMissingSegment() {
//         // Path "root.foo.baz.qux" – "baz" does not exist under "foo".
//         NameIterator ni = new NameIterator("root.foo.baz.qux");
//         KeyMap<String> result = root.find(ni, new StringBuilder());
//         // The algorithm should return null as soon as a segment cannot be resolved.
//         assertNull(result, "The method must return null when a segment in the middle of the path is missing");
//     }

//     @Test
//     void findHandlesWildcardSegment() {
//         // Build a map with a wildcard segment
//         root.findOrAdd("root").findOrAdd("foo").findOrAdd("*").putRootValue("wild");
//         // Path "root.foo.anything" should resolve through the wildcard
//         NameIterator ni = new NameIterator("root.foo.anything");
//         KeyMap<String> result = root.find(ni, new StringBuilder());
//         assertNotNull(result, "Wildcard segment should allow the lookup to succeed");
//         assertEquals("wild", result.getRootValue(), "The value stored under the wildcard must be returned");
//     }

//     @Test
//     void findNullNameIteratorThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> root.find(null, new StringBuilder()), "Passing a null NameIterator must throw NullPointerException");
//     }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("KeyMap");
        if (rootValue != null) {
            sb.append("(value=").append(rootValue).append(')');
        } else {
            sb.append("(no value)");
        }
        if (!children.isEmpty()) {
            sb.append(" {");
            boolean first = true;
            for (Map.Entry<String, KeyMap<V>> e : children.entrySet()) {
                if (!first)
                    sb.append(", ");
                sb.append(e.getKey()).append("=>").append(e.getValue());
                first = false;
            }
            sb.append('}');
        }
        return sb.toString();
    }
}