package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import java.util.StringTokenizer;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_5_Test {

    private KeyMap<String> root;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test.
        root = new KeyMap<>();
        // Build a small hierarchy:
        // root -> foo -> bar (leaf)
        root.findOrAdd("root").findOrAdd("foo").findOrAdd("bar").putRootValue("leaf");
        // Also add a sibling under root for negative tests.
        root.findOrAdd("root").findOrAdd("baz").putRootValue("sibling");
    }

    /**
     * When the {@link NameIterator} has no remaining segments, the method should
     * return the map it was invoked on (i.e. {@code this}).
     */
    @Test
    void findReturnsSelfWhenNoNext() {
        NameIterator emptyIter = new NameIterator("");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(emptyIter, sb);
        assertSame(root, result, "Expected the same map instance when iterator is empty");
    }

    /**
     * A trailing dot creates an empty segment; the method must return {@code null}
     * for such a path.
     */
    @Test
    void findReturnsNullOnEmptySegment() {
        NameIterator iter = new NameIterator("root.");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "Expected null when an empty segment is encountered");
    }

    /**
     * If a segment cannot be resolved in the map hierarchy the method should
     * return {@code null}.
     */
    @Test
    void findReturnsNullWhenSegmentMissing() {
        NameIterator iter = new NameIterator("root.missing");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "Expected null when a segment does not exist");
    }

    /**
     * When all segments are present the method should recursively navigate
     * and return the leaf {@code KeyMap} that corresponds to the last segment.
     */
    @Test
    void findRecursesAndReturnsLeaf() {
        // Path exists: root -> foo -> bar
        NameIterator iter = new NameIterator("root.foo.bar");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> leaf = root.findOrAdd("root").findOrAdd("foo").findOrAdd("bar");
        KeyMap<String> result = root.find(iter, sb);
        assertSame(leaf, result, "Expected the leaf map for a fully resolved path");
        // Verify that the leaf indeed holds the value we set up.
        assertEquals("leaf", result.getRootValue(), "Leaf map should contain the expected root value");
    }

    /**
     * A single segment that exists should be resolved to its child map.
     */
    @Test
    void find_whenSingleSegmentExists() {
        // arrange – add a child "a" under the root map
        KeyMap<String> child = root.findOrAdd("a");
        child.putRootValue("valueA");
        NameIterator iter = new NameIterator("a");
        StringBuilder sb = new StringBuilder();
        // act
        KeyMap<String> result = root.find(iter, sb);
        // assert
        assertSame(child, result, "The method should return the child map for key \"a\"");
        assertEquals("valueA", result.getRootValue(), "Child map should contain the expected value");
    }

    /**
     * A single segment that does not exist must result in {@code null}.
     */
    @Test
    void find_whenSingleSegmentDoesNotExist() {
        NameIterator iter = new NameIterator("x");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "When the segment is missing the method should return null");
    }

    /**
     * All segments exist – the deepest child should be returned.
     */
    @Test
    void find_whenMultipleSegmentsAllExist() {
        // build a → b → c hierarchy under root
        KeyMap<String> c = root.findOrAdd("a").findOrAdd("b").findOrAdd("c");
        c.putRootValue("cVal");
        NameIterator iter = new NameIterator("a.b.c");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertSame(c, result, "Should return the deepest child (key \"c\")");
        assertEquals("cVal", result.getRootValue());
    }

    /**
     * The second segment does not exist – the method should stop and return {@code null}.
     */
    @Test
    void find_whenIntermediateSegmentMissing() {
        // a exists, but a.x does not
        root.findOrAdd("a").putRootValue("aVal");
        NameIterator iter = new NameIterator("a.x.c");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "Missing intermediate segment should cause a null result");
    }

    /**
     * Path containing an empty segment (two consecutive dots) must yield {@code null}.
     */
    @Test
    void find_whenSegmentIsEmpty() {
        NameIterator iter = new NameIterator("a..b");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "Empty segment in the middle of the path should cause null");
    }

    /**
     * Leading empty segment (path starts with a dot) must yield {@code null}.
     */
    @Test
    void find_whenLeadingEmptySegment() {
        NameIterator iter = new NameIterator(".a");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "Leading empty segment should cause null");
    }

    /**
     * Trailing empty segment (path ends with a dot) must yield {@code null}.
     */
    @Test
    void find_whenTrailingEmptySegment() {
        NameIterator iter = new NameIterator("a.");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(iter, sb);
        assertNull(result, "Trailing empty segment should cause null");
    }

    /**
     * After a successful recursive lookup the {@link StringBuilder} must be cleared.
     */
    @Test
    void find_stringBuilderIsClearedAfterRecursiveCall() {
        // arrange – create a → b hierarchy
        root.findOrAdd("a").findOrAdd("b").putRootValue("bVal");
        NameIterator iter = new NameIterator("a.b");
        StringBuilder sb = new StringBuilder("initial-content");
        // act
        KeyMap<String> result = root.find(iter, sb);
        // assert
        assertNotNull(result, "Result should not be null for a valid path");
        assertEquals(0, sb.length(), "StringBuilder must be cleared (length == 0) after recursion");
    }

    /**
     * Passing a {@code null} {@link NameIterator} must throw {@link NullPointerException}.
     */
    @Test
    void find_whenNameIteratorIsNull() {
        StringBuilder sb = new StringBuilder();
        assertThrows(NullPointerException.class, () -> root.find(null, sb), "Calling find with a null NameIterator should throw NPE");
    }

    /**
     * Passing a {@code null} {@link StringBuilder} must throw {@link NullPointerException}.
     */
    @Test
    void find_whenStringBuilderIsNull() {
        NameIterator iter = new NameIterator("a.b");
        assertThrows(NullPointerException.class, () -> root.find(iter, null), "Calling find with a null StringBuilder should throw NPE");
    }

    /**
     * If {@link NameIterator#getNextSegment(StringBuilder)} returns {@code null},
     * the method will attempt to call {@code toString()} on it and therefore throw
     * a {@link NullPointerException}.
     */
    @Test
    void find_whenNameIteratorReturnsNullSegment(@Mock NameIterator mockIter) {
        // stub the iterator to behave as if it has a next segment but returns null for it
        when(mockIter.hasNext()).thenReturn(true);
        when(mockIter.getNextSegment(any())).thenReturn(null);
        // The recursive call will never be reached, but we need to avoid NPE from next()
        // by not invoking it.
        StringBuilder sb = new StringBuilder();
        assertThrows(NullPointerException.class, () -> root.find(mockIter, sb), "A null segment from NameIterator should cause NPE");
    }
}
