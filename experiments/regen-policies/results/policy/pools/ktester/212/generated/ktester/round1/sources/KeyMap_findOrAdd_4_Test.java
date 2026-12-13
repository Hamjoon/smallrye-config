package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mockito;
import java.util.Iterator;

class KeyMap_findOrAdd_4_Test {

    /**
     * The map under test – created fresh for each test method.
     */
    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // A new, empty KeyMap for every test ensures isolation.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray references survive between tests.
        map = null;
    }

    @Test
    void findOrAddWithNameIterator_simplePath() {
        // GIVEN
        NameIterator iterator = new NameIterator("root.foo");
        // WHEN
        map.findOrAdd(iterator).putRootValue("bar");
        // THEN
        assertEquals("bar", map.findRootValue("root.foo"));
    }

    @Test
    void findOrAddWithNameIterator_multipleCallsReuseSamePath() {
        // GIVEN
        NameIterator iterator1 = new NameIterator("root.foo");
        NameIterator iterator2 = new NameIterator("root.foo.bar");
        // WHEN – first insertion
        map.findOrAdd(iterator1).putRootValue("first");
        // WHEN – second insertion under a deeper path
        map.findOrAdd(iterator2).putRootValue("second");
        // THEN
        assertEquals("first", map.findRootValue("root.foo"));
        assertEquals("second", map.findRootValue("root.foo.bar"));
    }

    @Test
    void findOrAddWithNameIterator_starWildcard() {
        // GIVEN
        NameIterator iterator = new NameIterator("root.foo.*");
        // WHEN
        map.findOrAdd(iterator).putRootValue("wild");
        // THEN – any segment after the wildcard should resolve to the same value
        assertEquals("wild", map.findRootValue("root.foo.one"));
        assertEquals("wild", map.findRootValue("root.foo.two"));
        assertEquals("wild", map.findRootValue("root.foo.one.two"));
    }

    @Test
    void findOrAddWithNameIterator_emptySegmentIsIgnored() {
        // GIVEN
        NameIterator iterator = new NameIterator("root.foo.");
        // WHEN – the iterator points to an empty last segment; the map should
        // treat it as a no‑op and not create a node.
        map.findOrAdd(iterator).putRootValue("shouldBeIgnored");
        // THEN – the empty segment does not produce a value
        assertNull(map.findRootValue("root.foo."));
        // Normal segment still works
        assertNull(map.findRootValue("root.foo"));
    }

    @Test
    void findOrAddWithNameIterator_complexMixedPath() {
        // GIVEN
        NameIterator it1 = new NameIterator("list[0].foo");
        NameIterator it2 = new NameIterator("list[0]");
        // WHEN
        map.findOrAdd(it1).putRootValue("inner");
        map.findOrAdd(it2).putRootValue("outer");
        // THEN
        assertEquals("inner", map.findRootValue("list[0].foo"));
        assertEquals("outer", map.findRootValue("list[0]"));
    }

    @Test
    @DisplayName("findOrAdd_NameIterator_NewPath – creates a fresh hierarchy")
    void findOrAdd_NameIterator_NewPath() {
        // GIVEN
        NameIterator iterator = new NameIterator("a.b.c");
        // WHEN
        KeyMap<String> leaf = map.findOrAdd(iterator);
        // THEN
        assertNotNull(leaf, "Returned leaf map must not be null");
        // root should contain exactly one top‑level key "a"
        assertEquals(1, map.size(), "Root map should have size 1 after insertion");
        assertTrue(map.containsKey("a"), "Root map must contain key \"a\"");
        // verify intermediate nodes
        KeyMap<String> nodeB = map.get("a");
        assertNotNull(nodeB, "Node for \"a\" must exist");
        assertTrue(nodeB.containsKey("b"), "Node \"a\" must contain child \"b\"");
        KeyMap<String> nodeC = nodeB.get("b");
        assertNotNull(nodeC, "Node for \"b\" must exist");
        assertTrue(nodeC.containsKey("c"), "Node \"b\" must contain child \"c\"");
        // leaf map (for "c") should have no further children
        KeyMap<String> leafC = nodeC.get("c");
        assertSame(leaf, leafC, "Returned leaf should be the map for the deepest segment");
        assertTrue(leafC.isEmpty(), "Leaf map should have no children");
    }

    @Test
    @DisplayName("findOrAdd_NameIterator_ExistingPath – reuses already created nodes")
    void findOrAdd_NameIterator_ExistingPath() {
        // GIVEN
        NameIterator iterator = new NameIterator("a.b.c");
        KeyMap<String> firstLeaf = map.findOrAdd(iterator);
        int sizeAfterFirst = map.size();
        // WHEN – call again with the same path
        KeyMap<String> secondLeaf = map.findOrAdd(new NameIterator("a.b.c"));
        // THEN
        assertSame(firstLeaf, secondLeaf, "Method must return the same leaf instance for an existing path");
        assertEquals(sizeAfterFirst, map.size(), "Root size must remain unchanged");
    }

    @Test
    @DisplayName("findOrAdd_NameIterator_PartialOverlap – adds only missing leaf")
    void findOrAdd_NameIterator_PartialOverlap() {
        // GIVEN – a pre‑existing hierarchy a.b.c
        map.findOrAdd(new NameIterator("a.b.c"));
        // WHEN – add a new sibling leaf under the same prefix
        KeyMap<String> leafD = map.findOrAdd(new NameIterator("a.b.d"));
        // THEN – leaf for "d" is returned and correctly placed
        assertNotNull(leafD, "Returned leaf for \"d\" must not be null");
        KeyMap<String> nodeB = map.get("a").get("b");
        assertTrue(nodeB.containsKey("d"), "Node \"b\" must now contain child \"d\"");
        assertTrue(nodeB.containsKey("c"), "Existing child \"c\" must still be present");
        assertEquals(2, nodeB.size(), "Node \"b\" should have exactly two children");
        // root size must still be 1 (only key "a")
        assertEquals(1, map.size(), "Root map size must remain 1");
    }

    @Test
    @DisplayName("findOrAdd_NameIterator_EmptyPath – returns the root map unchanged")
    void findOrAdd_NameIterator_EmptyPath() {
        // GIVEN
        NameIterator iterator = new NameIterator("");
        // WHEN
        KeyMap<String> result = map.findOrAdd(iterator);
        // THEN
        assertSame(map, result, "Empty path must return the original root map");
        assertEquals(0, map.size(), "Map must remain empty after processing an empty path");
    }

    @Test
    @DisplayName("findOrAdd_NameIterator_NullIterator – NPE is thrown")
    void findOrAdd_NameIterator_NullIterator() {
        // GIVEN
        NameIterator iterator = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> map.findOrAdd(iterator), "Calling findOrAdd with a null iterator must throw NPE");
    }

    @Test
    @DisplayName("findOrAdd_NameIterator_EscapedDot – treats escaped dot as part of the key")
    void findOrAdd_NameIterator_EscapedDot() {
        // GIVEN – the path contains an escaped dot: a\\.b.c  →  ["a.b", "c"]
        NameIterator iterator = new NameIterator("a\\.b.c");
        // WHEN
        KeyMap<String> leaf = map.findOrAdd(iterator);
        // THEN
        assertNotNull(leaf, "Returned leaf must not be null");
        assertEquals(1, map.size(), "Root map should contain exactly one top‑level entry");
        assertTrue(map.containsKey("a.b"), "Escaped segment should become key \"a.b\"");
        KeyMap<String> child = map.get("a.b");
        assertNotNull(child, "Child map for \"a.b\" must exist");
        assertTrue(child.containsKey("c"), "Child map must contain key \"c\"");
        assertSame(leaf, child.get("c"), "Returned leaf should be the map for \"c\"");
    }

//     @Test
//     @DisplayName("findOrAdd_NameIterator_NullSegment – iterator yields a null segment")
//     void findOrAdd_NameIterator_NullSegment() {
//         // GIVEN – a mock NameIterator that returns null as the first element
//         NameIterator iterator = mock(NameIterator.class);
//         when(iterator.hasNext()).thenReturn(true, false);
//         when(iterator.next()).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> map.findOrAdd(iterator), "A null segment supplied by the iterator must cause NPE");
//     }

    @Test
    @DisplayName("findOrAdd_NameIterator_EmptySegment – double dot results in IllegalArgumentException")
    void findOrAdd_NameIterator_EmptySegment() {
        // GIVEN
        NameIterator iterator = new NameIterator("a..b");
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> map.findOrAdd(iterator), "Empty segment (double dot) must cause IllegalArgumentException");
    }

    @Test
    @DisplayName("findOrAdd_NameIterator_InvalidEscapeSequence – malformed escape causes IllegalArgumentException")
    void findOrAdd_NameIterator_InvalidEscapeSequence() {
        // GIVEN – backslash not followed by a dot
        NameIterator iterator = new NameIterator("a\\\\b.c");
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> map.findOrAdd(iterator), "Invalid escape sequence must cause IllegalArgumentException");
    }

//     @Test
//     @DisplayName("findOrAdd_NameIterator_IteratorThrows – propagates iterator runtime exception")
//     void findOrAdd_NameIterator_IteratorThrows() {
//         // GIVEN – a mock iterator that throws IllegalStateException on next()
//         NameIterator iterator = mock(NameIterator.class);
//         when(iterator.hasNext()).thenReturn(true);
//         when(iterator.next()).thenThrow(new IllegalStateException("boom"));
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.findOrAdd(iterator), "Exception thrown by the iterator must be propagated");
//         assertEquals("boom", ex.getMessage());
//     }
}