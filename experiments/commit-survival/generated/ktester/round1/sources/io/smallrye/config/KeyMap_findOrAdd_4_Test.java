package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mockito;
import java.util.*;
import java.util.stream.*;

class KeyMap_findOrAdd_4_Test {

    /**
     * The map under test – a fresh instance for each test method.
     */
    private KeyMap<String> map;

    // Not used currently because Mockito mock is sufficient, but kept for reference.
    @SuppressWarnings("unused")
//     private static class FaultyNameIterator extends NameIterator {

        private final List<String> data;

        private int index;

        // zero‑based index at which to throw
        private final int failAt;

        FaultyNameIterator(List<String> data, int failAt) {
//             super(data);
            this.data = data;
            this.failAt = failAt;
        }

        @Override
        public boolean hasNext() {
            return index < data.size();
        }

//         @Override
//         public String next() {
//             if (index == failAt) {
//                 throw new RuntimeException("Injected failure at index " + failAt);
//             }
//             return data.get(index++);
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a new, empty map before each test.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up – the map will be garbage‑collected.
        map = null;
    }

    /**
     * Verify that {@code findOrAdd(NameIterator)} creates a new node when the path does not exist,
     * and that the returned node can be used to store a root value.
     */
    @Test
    void findOrAddCreatesNewNode() {
        // given
        NameIterator iterator = new NameIterator("root.foo");
        // when
        KeyMap<String> node = map.findOrAdd(iterator);
        node.putRootValue("bar");
        // then
        assertEquals("bar", map.findRootValue("root.foo"));
    }

    /**
     * Verify that calling {@code findOrAdd(NameIterator)} on an existing path returns the same node
     * (i.e. it does not create a duplicate sub‑map).
     */
    @Test
    void findOrAddReturnsExistingNode() {
        // given – first insertion
        NameIterator it1 = new NameIterator("root.foo");
        map.findOrAdd(it1).putRootValue("first");
        // when – second call with the same path
        NameIterator it2 = new NameIterator("root.foo");
        KeyMap<String> sameNode = map.findOrAdd(it2);
        sameNode.putRootValue("second");
        // then – the value should be overwritten, proving the same node was returned
        assertEquals("second", map.findRootValue("root.foo"));
    }

    /**
     * Verify that intermediate nodes are created when the supplied iterator contains multiple
     * segments (e.g. {@code "root.foo.bar"}). The deepest node should be returned.
     */
    @Test
    void findOrAddCreatesIntermediateNodes() {
        // given
        NameIterator iterator = new NameIterator("root.foo.bar");
        // when
        KeyMap<String> deepest = map.findOrAdd(iterator);
        deepest.putRootValue("baz");
        // then – all intermediate nodes exist and the deepest node holds the value
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        // intermediate nodes should not have a root value
        assertNull(map.findRootValue("root"));
        assertNull(map.findRootValue("root.foo"));
    }

    /**
     * Verify that the {@code NameIterator} can start at an arbitrary delimiter position
     * (the constructor that accepts a position). This mimics the internal usage where the
     * iterator may be advanced before being passed to {@code findOrAdd}.
     */
    @Test
    void findOrAddWithIteratorStartingAtMiddle() {
        // Create an iterator that points to the second segment ("foo") of "root.foo.bar"
        // position after first '.'
        NameIterator iterator = new NameIterator("root.foo.bar", 4);
        // The iterator will iterate over "foo" and "bar"
        KeyMap<String> node = map.findOrAdd(iterator);
        node.putRootValue("value");
        // The map should now contain the path "foo.bar" (relative to the root)
        assertEquals("value", map.findRootValue("foo.bar"));
        // The original "root" segment should remain absent
        assertNull(map.findRootValue("root.foo.bar"));
    }

    /**
     * Verify that a wildcard segment ('*') works when added via the {@code NameIterator}
     * overload. The wildcard should match any subsequent segment.
     */
    @Test
    void findOrAddWildcardSegment() {
        // given
        NameIterator iterator = new NameIterator("map.key.*");
        // when
        KeyMap<String> wildcardNode = map.findOrAdd(iterator);
        wildcardNode.putRootValue("wild");
        // then – any concrete segment after "map.key." should resolve to the wildcard value
        assertEquals("wild", map.findRootValue("map.key.one"));
        assertEquals("wild", map.findRootValue("map.key.anything"));
        // a non‑matching path should stay null
        assertNull(map.findRootValue("map.other"));
    }

    @Test
    @DisplayName("Empty Path – returns the same map instance")
    void emptyPathReturnsSameInstance() {
        NameIterator emptyIter = new NameIterator("");
        KeyMap<String> result = map.findOrAdd(emptyIter);
        assertSame(map, result, "When the iterator is empty the map itself should be returned");
        assertTrue(map.isEmpty(), "No entries must be created for an empty path");
    }

    @Test
    @DisplayName("Single‑Level New Path – creates a child map")
    void singleLevelNewPathCreatesChild() {
        NameIterator iter = new NameIterator("alpha");
        KeyMap<String> child = map.findOrAdd(iter);
        assertNotNull(child, "A child map must be returned");
        assertTrue(map.containsKey("alpha"), "The key \"alpha\" must be present in the root map");
        assertSame(child, map.get("alpha"), "Returned child should be the same instance stored under the key");
    }

    @Test
    @DisplayName("Single‑Level Existing Path – returns previously created child")
    void singleLevelExistingPathReturnsSameChild() {
        NameIterator first = new NameIterator("beta");
        KeyMap<String> created = map.findOrAdd(first);
        created.putRootValue("first");
        NameIterator second = new NameIterator("beta");
        KeyMap<String> returned = map.findOrAdd(second);
        assertSame(created, returned, "The same child map instance must be returned for an existing path");
        assertEquals("first", map.findRootValue("beta"), "Root value stored earlier must still be reachable");
    }

    @Test
    @DisplayName("Multi‑Level New Path – creates full hierarchy")
    void multiLevelNewPathCreatesHierarchy() {
        NameIterator iter = new NameIterator("x.y.z");
        KeyMap<String> leaf = map.findOrAdd(iter);
        assertNotNull(leaf, "Leaf node must be returned");
        // Verify hierarchy via direct map access
        assertTrue(map.containsKey("x"));
        KeyMap<String> levelY = map.get("x");
        assertTrue(levelY.containsKey("y"));
        KeyMap<String> levelZ = levelY.get("y");
        assertTrue(levelZ.containsKey("z"));
        assertSame(leaf, levelZ.get("z"));
    }

    @Test
    @DisplayName("Multi‑Level Mixed Existing/New Path – re‑uses prefix, adds leaf")
    void mixedExistingNewPathCreatesMissingLeaf() {
        // Build the prefix x → y first
        map.findOrAdd(new NameIterator("x.y"));
        // Now add a new leaf under the existing prefix
        NameIterator iter = new NameIterator("x.y.newLeaf");
        KeyMap<String> leaf = map.findOrAdd(iter);
        assertNotNull(leaf);
        assertTrue(map.get("x").get("y").containsKey("newLeaf"));
        assertSame(leaf, map.get("x").get("y").get("newLeaf"));
    }

    @Test
    @DisplayName("Null Path Argument – throws NullPointerException")
    void nullPathArgumentThrowsNPE() {
        // Cast null to NameIterator to select the correct overload
        assertThrows(NullPointerException.class, () -> map.findOrAdd((NameIterator) null), "Passing a null NameIterator must result in NPE");
    }

    @Test
    @DisplayName("Iterator with Empty Segment – creates entries for empty key")
    void iteratorWithEmptySegmentCreatesEmptyKey() {
        // Path ".nonEmpty" yields an empty segment followed by "nonEmpty"
        NameIterator iter = new NameIterator(".nonEmpty");
        KeyMap<String> leaf = map.findOrAdd(iter);
        assertTrue(map.containsKey(""), "Map must contain an entry for the empty string key");
        assertTrue(map.get("").containsKey("nonEmpty"));
        assertSame(leaf, map.get("").get("nonEmpty"));
    }

//     @Test
//     @DisplayName("Iterator Throws Exception During Traversal – exception propagates")
//     void iteratorThrowsExceptionDuringTraversal() {
//         // Mock a NameIterator that throws after the first element
//         NameIterator faulty = mock(NameIterator.class);
//         when(faulty.hasNext()).thenReturn(true, true, false);
//         // first call does nothing
//         doNothing().when(faulty).next();
//         // second call throws
//         doThrow(new RuntimeException("boom")).when(faulty).next();
//         // getSegment() returns the current segment; after the exception it will not be used
//         when(faulty.getSegment()).thenReturn("a", null);
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> map.findOrAdd(faulty), "The RuntimeException from the iterator must propagate");
//         assertEquals("boom", thrown.getMessage());
//     }

    @Test
    @DisplayName("Multi‑Level Existing Path – returns same leaf without creating new nodes")
    void multiLevelExistingPathReturnsSameLeaf() {
        // Build the hierarchy first
        NameIterator build = new NameIterator("x.y.z");
        KeyMap<String> firstLeaf = map.findOrAdd(build);
        firstLeaf.putRootValue("value");
        // Second call with the same path
        NameIterator repeat = new NameIterator("x.y.z");
        KeyMap<String> secondLeaf = map.findOrAdd(repeat);
        assertSame(firstLeaf, secondLeaf, "Existing leaf must be returned");
        assertEquals("value", map.findRootValue("x.y.z"));
    }

    @Test
    @DisplayName("Duplicate Segment Path – creates nested maps with identical keys")
    void duplicateSegmentPathCreatesNestedDupes() {
        NameIterator iter = new NameIterator("dup.dup");
        KeyMap<String> leaf = map.findOrAdd(iter);
        assertTrue(map.containsKey("dup"));
        KeyMap<String> inner = map.get("dup");
        assertTrue(inner.containsKey("dup"));
        assertSame(leaf, inner.get("dup"));
    }

//     @Test
//     @DisplayName("Null Segment In Iterator – throws NullPointerException")
//     void nullSegmentInIteratorThrowsNPE() {
//         // Mock an iterator that yields a null segment in the middle
//         NameIterator iter = mock(NameIterator.class);
//         when(iter.hasNext()).thenReturn(true, true, true, false);
//         // next() is void – we just let it run
//         doNothing().when(iter).next();
//         when(iter.getSegment()).thenReturn("valid", null, "alsoValid");
//         assertThrows(NullPointerException.class, () -> map.findOrAdd(iter), "A null element inside the iterator must cause NPE");
//     }

    @Test
    @DisplayName("Exhausted Iterator Passed – behaves like empty path")
    void exhaustedIteratorReturnsSameInstance() {
        // An iterator that has already been consumed – represented by an empty string
        NameIterator exhausted = new NameIterator("");
        KeyMap<String> result = map.findOrAdd(exhausted);
        assertSame(map, result, "Exhausted iterator should return the original map");
        assertTrue(map.isEmpty(), "No entries must be added");
    }

    @Test
    @DisplayName("Path With Special Characters – stores keys verbatim")
    void pathWithSpecialCharacters() {
        String path = String.join(".", "sp ace", "!@#", "µñïçødë");
        NameIterator iter = new NameIterator(path);
        KeyMap<String> leaf = map.findOrAdd(iter);
        assertTrue(map.containsKey("sp ace"));
        KeyMap<String> level1 = map.get("sp ace");
        assertTrue(level1.containsKey("!@#"));
        KeyMap<String> level2 = level1.get("!@#");
        assertTrue(level2.containsKey("µñïçødë"));
        assertSame(leaf, level2.get("µñïçødë"));
    }

    @Test
    @DisplayName("Very Long Path (Boundary Test) – creates 1000‑level hierarchy")
    void veryLongPathCreatesDeepHierarchy() {
        List<String> keys = IntStream.range(0, 1000).mapToObj(i -> "k" + i).collect(Collectors.toList());
        String path = String.join(".", keys);
        NameIterator iter = new NameIterator(path);
        KeyMap<String> leaf = map.findOrAdd(iter);
        assertNotNull(leaf, "Leaf of a very long path must be returned");
        // Verify depth by walking down a few steps
        KeyMap<String> cursor = map;
        for (int i = 0; i < 5; i++) {
            cursor = cursor.get("k" + i);
            assertNotNull(cursor, "Intermediate node k" + i + " must exist");
        }
        // The deepest node should be reachable via successive gets
        cursor = map;
        for (String key : keys) {
            cursor = cursor.get(key);
        }
        assertSame(leaf, cursor, "The leaf returned by findOrAdd must be the deepest node");
    }

    @Test
    @DisplayName("Path With Leading/Trailing Spaces – keys are not trimmed")
    void pathWithLeadingTrailingSpaces() {
        String path = "  leading.trailing  ";
        NameIterator iter = new NameIterator(path);
        KeyMap<String> leaf = map.findOrAdd(iter);
        assertTrue(map.containsKey("  leading"));
        KeyMap<String> inner = map.get("  leading");
        assertTrue(inner.containsKey("trailing  "));
        assertSame(leaf, inner.get("trailing  "));
    }

    @Test
    @DisplayName("Exhausted Iterator Passed – behaves like empty path")
    void exhaustedIteratorReturnSameInstance() {
        // An iterator that has already been consumed – represented by an empty string
        NameIterator exhausted = new NameIterator("");
        KeyMap<String> result = map.findOrAdd(exhausted);
        assertSame(map, result, "Exhausted iterator should return the original map");
        assertTrue(map.isEmpty(), "No entries must be added");
    }
}