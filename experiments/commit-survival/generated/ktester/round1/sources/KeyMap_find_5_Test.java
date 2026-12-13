package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import java.util.function.Supplier;
import org.mockito.Mockito;

class KeyMap_find_5_Test {

    private KeyMap<String> root;

    @BeforeEach
    void setupBeforeEach() {
        root = new KeyMap<>();
    }

    @Test
    void findReturnsSelfWhenIteratorHasNoNext() {
        // An empty name results in an iterator with no elements
        NameIterator ni = new NameIterator("");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(ni, sb);
        assertSame(root, result, "When the NameIterator has no next segment the method should return the current map");
    }

    @Test
    void findReturnsNullWhenSegmentIsEmpty() {
        // Build a simple hierarchy: root -> foo (with a value)
        root.findOrAdd("root").findOrAdd("foo").putRootValue("foo");
        // The trailing dot creates an empty segment after "foo."
        NameIterator ni = new NameIterator("root.foo.");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(ni, sb);
        assertNull(result, "An empty segment should cause the method to return null");
    }

    @Test
    void findRecursivelyFindsExistingPath() {
        // Build hierarchy: root -> foo (value = "foo")
        root.findOrAdd("root").findOrAdd("foo").putRootValue("foo");
        NameIterator ni = new NameIterator("root.foo");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(ni, sb);
        assertNotNull(result, "The path exists, so a non‑null KeyMap should be returned");
        assertEquals("foo", result.getRootValue(), "The returned KeyMap should contain the expected root value");
    }

    @Test
    void findReturnsNullWhenPathDoesNotExist() {
        // Only root -> foo is present
        root.findOrAdd("root").findOrAdd("foo").putRootValue("foo");
        NameIterator ni = new NameIterator("root.bar");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(ni, sb);
        assertNull(result, "A non‑existent segment should cause the method to return null");
    }

    @Test
    void findReturnsSelfWhenIteratorHasNoNextAndStringBuilderIsUnchanged() {
        NameIterator ni = new NameIterator("");
        StringBuilder sb = new StringBuilder("junk");
        KeyMap<String> result = root.find(ni, sb);
        assertSame(root, result, "Should return the original map when iterator is empty");
        assertEquals("junk", sb.toString(), "StringBuilder must stay untouched when the method returns early");
    }

    @Test
    void findClearsStringBuilderAfterConsumingSegment() {
        // root -> a -> b
        root.findOrAdd("a").findOrAdd("b").putRootValue("leaf");
        NameIterator ni = new NameIterator("a.b");
        StringBuilder sb = new StringBuilder("pre");
        KeyMap<String> result = root.find(ni, sb);
        assertNotNull(result, "Resulting map must not be null");
        assertEquals("leaf", result.getRootValue(), "Leaf value should be reachable");
        assertEquals(0, sb.length(), "StringBuilder must be cleared after each segment");
    }

    @Test
    void findHandlesSegmentContainingDotLiterally() {
        // a map entry whose key itself contains a dot
        root.findOrAdd("a.b").putRootValue("dotKey");
        // Mock a NameIterator that returns a single segment "a.b"
        NameIterator mockNi = Mockito.mock(NameIterator.class);
        // first call to hasNext() -> true, second call (after next()) -> false
        Mockito.when(mockNi.hasNext()).thenReturn(true, false);
        // getNextSegment should return a CharSequence containing "a.b"
        Mockito.when(mockNi.getNextSegment(Mockito.any(StringBuilder.class))).thenAnswer(invocation -> new StringBuilder("a.b"));
        // next() does nothing (just advances internal state)
        Mockito.doNothing().when(mockNi).next();
        StringBuilder sb = new StringBuilder("ignored");
        KeyMap<String> result = root.find(mockNi, sb);
        assertNotNull(result, "Should resolve the key containing a dot");
        assertEquals("dotKey", result.getRootValue(), "Returned map must hold the value associated with the dotted key");
        assertEquals(0, sb.length(), "StringBuilder must be cleared after processing the segment");
    }

    @Test
    void findReturnsNullWhenFirstSegmentExistsButSecondDoesNot() {
        // root -> a (but no child "c")
        root.findOrAdd("a");
        NameIterator ni = new NameIterator("a.c");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.find(ni, sb);
        assertNull(result, "Missing second segment should cause a null result");
    }

    @Test
    void findThrowsNPEWhenNameIteratorIsNull() {
        StringBuilder sb = new StringBuilder();
        assertThrows(NullPointerException.class, () -> root.find(null, sb), "Passing a null NameIterator must result in NPE");
    }

    @Test
    void findThrowsNPEWhenStringBuilderIsNull() {
        NameIterator ni = new NameIterator("");
        assertThrows(NullPointerException.class, () -> root.find(ni, null), "Passing a null StringBuilder must result in NPE");
    }

    @Test
    void findPropagatesExceptionFromHasNext() {
        NameIterator mockNi = Mockito.mock(NameIterator.class);
        Mockito.doThrow(new IllegalStateException("boom")).when(mockNi).hasNext();
        StringBuilder sb = new StringBuilder();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> root.find(mockNi, sb), "Exception from hasNext() must be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void findPropagatesExceptionFromGetNextSegment() {
        NameIterator mockNi = Mockito.mock(NameIterator.class);
        Mockito.when(mockNi.hasNext()).thenReturn(true);
        Mockito.doThrow(new NullPointerException("segment NPE")).when(mockNi).getNextSegment(Mockito.any(StringBuilder.class));
        StringBuilder sb = new StringBuilder();
        NullPointerException ex = assertThrows(NullPointerException.class, () -> root.find(mockNi, sb), "Exception from getNextSegment() must be propagated");
        assertEquals("segment NPE", ex.getMessage());
    }

    @Test
    void findThrowsNPEWhenGetNextSegmentReturnsNull() {
        NameIterator mockNi = Mockito.mock(NameIterator.class);
        Mockito.when(mockNi.hasNext()).thenReturn(true);
        // Return null instead of a CharSequence – the subsequent toString() call will NPE
        Mockito.when(mockNi.getNextSegment(Mockito.any(StringBuilder.class))).thenReturn(null);
        StringBuilder sb = new StringBuilder();
        assertThrows(NullPointerException.class, () -> root.find(mockNi, sb), "A null return from getNextSegment should lead to NPE");
    }
}
