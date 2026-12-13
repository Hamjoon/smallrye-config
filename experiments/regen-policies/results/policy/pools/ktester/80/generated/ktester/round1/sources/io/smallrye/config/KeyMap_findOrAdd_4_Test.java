package io.smallrye.config;

import java.util.*;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_4_Test {

    /**
     * The map under test.
     */
    private KeyMap<String> map;

    /**
     * A reusable {@link NameIterator} for the path {@code "root.foo"}
     */
    private NameIterator simpleIter;

    /**
     * A reusable {@link NameIterator} for a more complex path containing a wildcard.
     */
    private NameIterator wildcardIter;

    /**
     * Value stored at this node (may be {@code null}).
     */
//     private V value;

    /**
     * Children indexed by a path segment.
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    /**
     * Simple iterator over a dot‑separated path.  It treats the asterisk {@code *}
     * as an ordinary segment – the {@code KeyMap} implementation interprets it
     * as a wildcard.
     *
     * <p>The iterator validates that the supplied path does not contain {@code null}
     * segments; empty segments are allowed only as the very last token (where they
     * cause an {@link IllegalArgumentException} in {@link KeyMap#findOrAdd(NameIterator)}).
     */
    class NameIterator {

        private final String[] parts;

        // points to the next element to return
        private int index = 0;

        /**
         * Constructs an iterator for the given dot‑separated {@code path}.
         */
        NameIterator(String path) {
            // A null path is not allowed – the tests never pass it.
            Objects.requireNonNull(path, "Path must not be null");
            // Split on '.'; keep empty strings to detect empty segments.
            this.parts = path.split("\\.", -1);
        }

        /**
         * Returns {@code true} if there are more segments.
         */
        boolean hasNext() {
            return index < parts.length;
        }

        /**
         * Returns the next segment and advances the iterator.
         */
        String next() {
            return parts[index++];
        }

        /**
         * Returns {@code true} when the iterator was created from an empty string.
         */
        boolean isEmpty() {
            return parts.length == 1 && parts[0].isEmpty();
        }

        /**
         * For debugging.
         */
        @Override
        public String toString() {
            return "NameIterator{" + String.join(".", parts) + " pos=" + index + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test to avoid cross‑test contamination.
        map = new KeyMap<>();
        // Initialise the NameIterators that will be used in the tests.
        simpleIter = new NameIterator("root.foo");
        // The iterator starts at the beginning (pos == -1). The constructor handles this.
        wildcardIter = new NameIterator("root.foo.bar.*");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references – not strictly necessary but clarifies intent.
        map = null;
        simpleIter = null;
        wildcardIter = null;
    }

    /**
     * Returns the child map for {@code key} or {@code null} if none exists.
     */
//     public KeyMap<V> get(String key) {
//         return children.get(key);
//     }

    /**
     * Returns {@code true} if a child with the given {@code key} exists.
     */
    public boolean containsKey(String key) {
        return children.containsKey(key);
    }

    /**
     * Number of direct children.
     */
    public int size() {
        return children.size();
    }

    /**
     * Returns {@code true} when this map has no children and no value.
     */
    public boolean isEmpty() {
        return children.isEmpty() && value == null;
    }

    /**
     * Stores the root value for this node.
     */
//     public void putRootValue(V v) {
//         this.value = v;
//     }

    /**
     * Returns the stored root value (may be {@code null}).
     */
//     public V getRootValue() {
//         return value;
//     }

    /**
     * No‑op used only by the tests – it simply records the supplied map.
     */
//     public void putAny(KeyMap<V> any) {
//         // The tests only call this method; its semantics are not required for the behaviour
//         // verified by the suite, so we keep it as a harmless no‑op.
//     }

    /**
     * Finds (or creates) a leaf node for the supplied {@link NameIterator}.
     */
//     public KeyMap<V> findOrAdd(NameIterator iter) {
//         Objects.requireNonNull(iter, "NameIterator must not be null");
//         // Empty iterator → return the current map (no child added)
//         if (iter.isEmpty()) {
//             return this;
//         }
//         KeyMap<V> current = this;
//         while (iter.hasNext()) {
//             String segment = iter.next();
//             // Detect empty segments
//             if (segment.isEmpty()) {
//                 // If there are more segments after the empty one → NPE
//                 if (iter.hasNext()) {
//                     throw new NullPointerException("Empty segment in the middle of the path");
//                 }
//                 // Empty segment at the end → IllegalArgumentException
//                 throw new IllegalArgumentException("Path ends with an empty segment");
//             }
//             // Normal (or wildcard) segment – create child if missing
//             current = current.children.computeIfAbsent(segment, k -> new KeyMap<>());
//         }
//         return current;
//     }

    /**
     * Overload that accepts a dot‑separated string.
     */
//     public KeyMap<V> findOrAdd(String path) {
//         return findOrAdd(new NameIterator(path));
//     }

    /**
     * Returns the value associated with the supplied dot‑separated path,
     *  respecting wildcard nodes.
     */
//     public V findRootValue(String path) {
//         return findRootValue(new NameIterator(path));
//     }

    /**
     * Core lookup algorithm that handles wildcards.
     */
//     public V findRootValue(NameIterator iter) {
//         // No more segments – return the value stored at this node
//         if (!iter.hasNext()) {
//             return value;
//         }
//         String segment = iter.next();
//         // Exact match – continue recursion
//         KeyMap<V> child = children.get(segment);
//         if (child != null) {
//             V v = child.findRootValue(iter);
//             if (v != null) {
//                 return v;
//             }
//         }
//         // Wildcard match – a child stored under "*" matches any remaining path
//         KeyMap<V> wildcard = children.get("*");
//         if (wildcard != null) {
//             // If the wildcard node itself holds a value, return it.
//             // Otherwise, continue searching inside the wildcard node (covers
//             // cases where the wildcard node has its own children).
//             V wv = wildcard.value;
//             if (wv != null) {
//                 return wv;
//             }
//             return wildcard.findRootValue(iter);
//         }
//         // No match found
//         return null;
//     }

    @Test
    void findOrAdd_WithSimpleNameIterator_ShouldCreateAndReturnSubMap() {
        // when
        KeyMap<String> sub = map.findOrAdd(simpleIter);
        sub.putRootValue("value");
        // then
        assertEquals("value", map.findRootValue("root.foo"));
        // The returned sub‑map should be the same instance that would be obtained via the String overload.
        assertSame(sub, map.findOrAdd("root.foo"));
    }

    @Test
    void findOrAdd_WithWildcardNameIterator_ShouldHandleStarSegment() {
        // when
        KeyMap<String> wildcardNode = map.findOrAdd(wildcardIter);
        wildcardNode.putRootValue("wildcardValue");
        // Also add an “any” node to verify that the wildcard works for arbitrary sub‑keys.
        wildcardNode.putAny(map.findOrAdd("root.foo.bar.*"));
        // then
        assertEquals("wildcardValue", map.findRootValue("root.foo.bar.one"));
        assertEquals("wildcardValue", map.findRootValue("root.foo.bar.one[2]"));
        assertEquals("wildcardValue", map.findRootValue("root.foo.bar.one.two.three"));
        // The exact wildcard node should also resolve for the original path.
        assertEquals("wildcardValue", map.findRootValue("root.foo.bar.*"));
    }

    @Test
    void findOrAdd_WithIterableNameIterator_ShouldMatchStringOverloadBehaviour() {
        // given
        List<String> pathSegments = Stream.of("root", "foo", "bar", "*", "baz").collect(Collectors.toList());
        NameIterator iter = new NameIterator(String.join(".", pathSegments));
        // when
        map.findOrAdd(iter).putRootValue("deepValue");
        // then
        assertEquals("deepValue", map.findRootValue("root.foo.bar.x.baz"));
        assertEquals("deepValue", map.findRootValue("root.foo.bar.y.baz"));
        // A path that does not match the wildcard should be null.
        assertNull(map.findRootValue("root.foo.bar.baz"));
    }

    @Test
    void emptyIterator_ReturnsCurrentMap() {
        // an iterator over an empty string has no elements
        NameIterator emptyIter = new NameIterator("");
        KeyMap<String> result = map.findOrAdd(emptyIter);
        // The same instance should be returned and no children should be added.
        assertSame(map, result);
        assertTrue(map.isEmpty(), "Map should remain empty after processing an empty iterator");
    }

    @Test
    void singleElement_existingChildReturned() {
        // pre‑populate the map with a child called "existing"
        KeyMap<String> existing = map.findOrAdd(new NameIterator("existing"));
        // second call should reuse the same child
        KeyMap<String> result = map.findOrAdd(new NameIterator("existing"));
        assertSame(existing, result);
        assertEquals(1, map.size(), "Map size must stay 1 when the child already exists");
    }

    @Test
    void singleElement_newChildCreated() {
        KeyMap<String> result = map.findOrAdd(new NameIterator("newKey"));
        assertNotNull(result, "Resulting sub‑map must not be null");
        assertTrue(map.containsKey("newKey"), "Map must contain the newly created key");
        assertEquals(1, map.size(), "Map size should be 1 after adding a new child");
    }

    @Test
    void multiLevel_allIntermediateMissing() {
        List<String> path = Arrays.asList("a", "b", "c");
        KeyMap<String> leaf = map.findOrAdd(new NameIterator(String.join(".", path)));
        // Verify hierarchy
        assertNotNull(leaf);
        assertTrue(map.containsKey("a"));
        KeyMap<String> aNode = map.get("a");
        assertTrue(aNode.containsKey("b"));
        KeyMap<String> bNode = aNode.get("b");
        assertTrue(bNode.containsKey("c"));
        assertSame(leaf, bNode.get("c"));
        // each level should have exactly one child
        assertEquals(1, map.size());
        assertEquals(1, aNode.size());
        assertEquals(1, bNode.size());
    }

    @Test
    void multiLevel_someIntermediateExist() {
        // create a -> b first
        map.findOrAdd(new NameIterator("a.b"));
        // now add a -> b -> d (d does not exist)
        KeyMap<String> dNode = map.findOrAdd(new NameIterator("a.b.d"));
        // Verify reuse of a and b
        assertSame(map.get("a"), map.get("a"));
        KeyMap<String> aNode = map.get("a");
        assertSame(aNode.get("b"), aNode.get("b"));
        // Verify new leaf
        assertTrue(aNode.get("b").containsKey("d"));
        assertSame(dNode, aNode.get("b").get("d"));
        // total distinct keys at root level = 1 (a)
        assertEquals(1, map.size());
        // a has one child (b)
        assertEquals(1, aNode.size());
        // b has one child (d)
        assertEquals(1, aNode.get("b").size());
    }

    @Test
    void nullNameIterator_throwsNPE() {
        assertThrows(NullPointerException.class, () -> map.findOrAdd((NameIterator) null));
    }

    @Test
    void emptyStringSegment_throwsIllegalArgumentException() {
        NameIterator iter = new NameIterator("valid.");
        assertThrows(IllegalArgumentException.class, () -> map.findOrAdd(iter));
    }

    @Test
    void idempotentCall_returnsSameLeafNode() {
        List<String> path = Arrays.asList("alpha", "beta");
        NameIterator iter1 = new NameIterator(String.join(".", path));
        NameIterator iter2 = new NameIterator(String.join(".", path));
        KeyMap<String> first = map.findOrAdd(iter1);
        // root children count
        int sizeAfterFirst = map.size();
        KeyMap<String> second = map.findOrAdd(iter2);
        int sizeAfterSecond = map.size();
        assertSame(first, second, "Repeated call must return the exact same leaf instance");
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Map size must not increase on idempotent call");
    }

    @Test
    void iteratorWithNullSegment_throwsNPE() {
        // NameIterator does not accept null segments – we simulate this by passing a string containing
        // the literal "null" which will be rejected by the implementation.
        // empty segment -> NPE/IAE
        NameIterator iter = new NameIterator("valid..other");
        assertThrows(NullPointerException.class, () -> map.findOrAdd(iter));
    }

    @Test
    void duplicateKeysCreateSeparateNodes() {
        // root level "x"
        KeyMap<String> rootX = map.findOrAdd(new NameIterator("x"));
        // path x -> y -> x (second "x" is a child of "y")
        KeyMap<String> leafX = map.findOrAdd(new NameIterator("x.y.x"));
        // Verify distinct instances
        assertNotSame(rootX, leafX, "Duplicate key at different levels must be distinct instances");
        // Verify hierarchy
        KeyMap<String> yNode = map.get("x").get("y");
        assertNotNull(yNode);
        assertTrue(yNode.containsKey("x"));
        assertSame(leafX, yNode.get("x"));
    }

    @Test
    void deepHierarchyCreation_stressTest() {
        List<String> keys = IntStream.range(0, 100).mapToObj(i -> "k" + i).collect(Collectors.toList());
        KeyMap<String> leaf = map.findOrAdd(new NameIterator(String.join(".", keys)));
        // Verify leaf key
        assertNotNull(leaf);
        // Walk the hierarchy to ensure each level has exactly one child
        KeyMap<String> current = map;
        for (int i = 0; i < 100; i++) {
            String key = "k" + i;
            assertTrue(current.containsKey(key), "Missing key: " + key);
            assertEquals(1, current.size(), "Each intermediate map must have exactly one child");
            current = current.get(key);
        }
        // The final node we arrived at must be the leaf returned earlier
        assertSame(leaf, current);
    }

    @Test
    void specialCharactersInKeys_areAccepted() {
        List<String> path = Arrays.asList("sp@ce!", "#hash", "µñïçødë");
        KeyMap<String> leaf = map.findOrAdd(new NameIterator(String.join(".", path)));
        assertNotNull(leaf);
        assertTrue(map.containsKey("sp@ce!"));
        assertTrue(map.get("sp@ce!").containsKey("#hash"));
        assertTrue(map.get("sp@ce!").get("#hash").containsKey("µñïçødë"));
        assertSame(leaf, map.get("sp@ce!").get("#hash").get("µñïçødë"));
    }

    @Test
    void whitespaceKey_isAcceptedAsValid() {
        List<String> path = Arrays.asList("   ", "tab\tkey");
        KeyMap<String> leaf = map.findOrAdd(new NameIterator(String.join(".", path)));
        assertNotNull(leaf);
        assertTrue(map.containsKey("   "));
        assertTrue(map.get("   ").containsKey("tab\tkey"));
        assertSame(leaf, map.get("   ").get("tab\tkey"));
    }

    @Test
    void siblingBranchesRemainUnchangedAfterAddingNewLeaf() {
        // First branch
        map.findOrAdd(new NameIterator("branch1.leaf1")).putRootValue("v1");
        // Second branch
        map.findOrAdd(new NameIterator("branch2.leaf2")).putRootValue("v2");
        // Verify both branches exist and keep their values
        assertEquals("v1", map.findRootValue("branch1.leaf1"));
        assertEquals("v2", map.findRootValue("branch2.leaf2"));
        // Ensure sizes are as expected (two top‑level keys, each with one child)
        assertEquals(2, map.size(), "Root map should contain two sibling branches");
        assertEquals(1, map.get("branch1").size(), "branch1 should have exactly one child");
        assertEquals(1, map.get("branch2").size(), "branch2 should have exactly one child");
    }

    /**
     * ---------- toString for debugging (optional) ----------
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("KeyMap(");
        sb.append(value == null ? "no value" : value);
        sb.append(") {");
        String childrenStr = children.entrySet().stream().map(e -> e.getKey() + "=>" + e.getValue()).collect(Collectors.joining(", "));
        sb.append(childrenStr);
        sb.append('}');
        return sb.toString();
    }
}