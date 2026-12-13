package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

class KeyMap_find_5_Test {

    private KeyMap<String> root;

    @BeforeEach
    void setupBeforeEach() {
        // Build a small hierarchy that will be reused by several tests
        root = new KeyMap<>();
        // root -> foo -> bar (value "baz")
        root.findOrAdd("root").findOrAdd("foo").findOrAdd("bar").putRootValue("baz");
        // root -> foo (value "fooVal")
        root.findOrAdd("root").findOrAdd("foo").putRootValue("fooVal");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this simple in‑memory structure
        root = null;
    }

    @Test
    void findWhenIteratorHasNoNextReturnsThis() {
        // An empty name results in a NameIterator that has no next segment.
        NameIterator ni = new NameIterator("");
        KeyMap<String> result = root.find(ni, new StringBuilder());
        // Because there are no segments, the algorithm should return the map it was called on.
        assertSame(root, result, "When the iterator has no next segment the method must return the original map");
    }

    @Test
    void findEmptySegmentReturnsNull() {
        // The path "root." ends with an empty segment after the dot.
        NameIterator ni = new NameIterator("root.");
        KeyMap<String> result = root.find(ni, new StringBuilder());
        assertNull(result, "A path containing an empty segment must result in null");
    }

    @Test
    void findSegmentNotPresentReturnsNull() {
        // The segment "missing" does not exist under "root".
        NameIterator ni = new NameIterator("root.missing");
        KeyMap<String> result = root.find(ni, new StringBuilder());
        assertNull(result, "When a segment cannot be found the method must return null");
    }

    @Test
    void findRecursivelyFindsExistingPath() {
        // Path that exists: root.foo.bar
        NameIterator ni = new NameIterator("root.foo.bar");
        KeyMap<String> result = root.find(ni, new StringBuilder());
        assertNotNull(result, "The existing path should be resolved to a non‑null map");
        assertEquals("baz", result.getRootValue(), "The leaf map must contain the expected root value");
    }

    @Test
    void findStopsAtFirstMissingSegment() {
        // Path "root.foo.baz.qux" – "baz" does not exist under "foo".
        NameIterator ni = new NameIterator("root.foo.baz.qux");
        KeyMap<String> result = root.find(ni, new StringBuilder());
        // The algorithm should return null as soon as a segment cannot be resolved.
        assertNull(result, "The method must return null when a segment in the middle of the path is missing");
    }

    @Test
    void findHandlesWildcardSegment() {
        // Build a map with a wildcard segment
        root.findOrAdd("root").findOrAdd("foo").findOrAdd("*").putRootValue("wild");
        // Path "root.foo.anything" should resolve through the wildcard
        NameIterator ni = new NameIterator("root.foo.anything");
        KeyMap<String> result = root.find(ni, new StringBuilder());
        assertNotNull(result, "Wildcard segment should allow the lookup to succeed");
        assertEquals("wild", result.getRootValue(), "The value stored under the wildcard must be returned");
    }

//     @Test
//     void findWhenIteratorHasNoNextReturnsThis_Mocked() {
//         // Mock iterator: hasNext() -> false
//         NameIterator mockNi = mock(NameIterator.class);
//         when(mockNi.hasNext()).thenReturn(false);
//         KeyMap<String> result = root.find(mockNi, new StringBuilder());
//         assertSame(root, result, "Should return the original map when iterator has no next");
//     }

//     @Test
//     void findWhenIteratorHasNoNextDoesNotTouchStringBuilder_Mocked() {
//         NameIterator mockNi = mock(NameIterator.class);
//         when(mockNi.hasNext()).thenReturn(false);
//         StringBuilder sb = new StringBuilder("pre‑existing");
//         KeyMap<String> result = root.find(mockNi, sb);
//         assertSame(root, result);
//         assertEquals(13, sb.length(), "StringBuilder must remain unchanged when iterator has no next");
//     }

//     @Test
//     void findEmptySegmentReturnsNull_Mocked() {
//         NameIterator mockNi = mock(NameIterator.class);
//         when(mockNi.hasNext()).thenReturn(true);
//         // getNextSegment returns an empty string
//         when(mockNi.getNextSegment()).thenReturn("");
//         KeyMap<String> result = root.find(mockNi, new StringBuilder());
//         assertNull(result, "Empty segment should cause the method to return null");
//     }

//     @Test
//     void findNonEmptySegmentButNoChildReturnsNull_Mocked() {
//         NameIterator mockNi = mock(NameIterator.class);
//         when(mockNi.hasNext()).thenReturn(true);
//         when(mockNi.getNextSegment()).thenReturn("missing");
//         KeyMap<String> result = root.find(mockNi, new StringBuilder());
//         assertNull(result, "Missing child should result in null");
//     }

//     @Test
//     void findNonEmptySegmentWithChildReturnsChild_Mocked() {
//         // The hierarchy already contains "root"
//         NameIterator mockNi = mock(NameIterator.class);
//         // first call: hasNext true, second call: false (after recursion)
//         when(mockNi.hasNext()).thenReturn(true, false);
//         when(mockNi.getNextSegment()).thenReturn("root");
//         // next() just advances – no side‑effects needed
//         doNothing().when(mockNi).next(anyInt());
//         KeyMap<String> result = root.find(mockNi, new StringBuilder());
//         KeyMap<String> expectedChild = root.findOrAdd("root");
//         assertSame(expectedChild, result, "Should return the child map for existing segment");
//     }

//     @Test
//     void findTwoSegmentsReturnsGrandChild_Mocked() {
//         // Path: root -> foo
//         NameIterator mockNi = mock(NameIterator.class);
//         when(mockNi.hasNext()).thenReturn(true, true, false);
//         // First segment "root", second segment "foo"
//         when(mockNi.getNextSegment()).thenReturn("root").thenReturn("foo");
//         doNothing().when(mockNi).next(anyInt());
//         KeyMap<String> result = root.find(mockNi, new StringBuilder());
//         KeyMap<String> expectedGrandChild = root.findOrAdd("root").findOrAdd("foo");
//         assertSame(expectedGrandChild, result, "Should resolve two‑level path to the grand‑child map");
//     }

//     @Test
//     void findClearsStringBuilderAfterSuccessfulStep_Mocked() {
//         NameIterator mockNi = mock(NameIterator.class);
//         when(mockNi.hasNext()).thenReturn(true, false);
//         when(mockNi.getNextSegment()).thenReturn("root");
//         doNothing().when(mockNi).next(anyInt());
//         StringBuilder sb = new StringBuilder("pre‑existing");
//         KeyMap<String> result = root.find(mockNi, sb);
//         assertEquals(0, sb.length(), "StringBuilder must be cleared after a successful child lookup");
//         assertSame(root.findOrAdd("root"), result);
//     }

//     @Test
//     void findEmptySegmentAfterFirstLevelReturnsNull_Mocked() {
//         // First segment resolves, second segment empty
//         NameIterator mockNi = mock(NameIterator.class);
//         when(mockNi.hasNext()).thenReturn(true, true, false);
//         when(mockNi.getNextSegment()).thenReturn("root").thenReturn("");
//         doNothing().when(mockNi).next(anyInt());
//         KeyMap<String> result = root.find(mockNi, new StringBuilder());
//         assertNull(result, "Empty segment on second level must cause null return");
//     }

//     @Test
//     void findMissingChildOnSecondLevelReturnsNull_Mocked() {
//         // First segment exists, second does not
//         NameIterator mockNi = mock(NameIterator.class);
//         when(mockNi.hasNext()).thenReturn(true, true, false);
//         when(mockNi.getNextSegment()).thenReturn("root").thenReturn("missing");
//         doNothing().when(mockNi).next(anyInt());
//         KeyMap<String> result = root.find(mockNi, new StringBuilder());
//         assertNull(result, "Missing child on second level must result in null");
//     }

    @Test
    void findNullNameIteratorThrowsNPE() {
        assertThrows(NullPointerException.class, () -> root.find(null, new StringBuilder()), "Passing a null NameIterator must throw NullPointerException");
    }

//     @Test
//     void findNullStringBuilderThrowsNPE() {
//         NameIterator mockNi = mock(NameIterator.class);
//         when(mockNi.hasNext()).thenReturn(false);
//         assertThrows(NullPointerException.class, () -> root.find(mockNi, null), "Passing a null StringBuilder must throw NullPointerException");
//     }

//     @Test
//     void findPropagatesExceptionFromChildFind_Mocked() {
//         // Prepare a child map that throws when its find(NameIterator, StringBuilder) is called
//         KeyMap<String> child = root.findOrAdd("root");
//         KeyMap<String> spyChild = Mockito.spy(child);
//         doThrow(new RuntimeException("child failure")).when(spyChild).find(any(NameIterator.class), any(StringBuilder.class));
//         // Replace the real child with the spy in the root map
//         root.put("root", spyChild);
//         NameIterator mockNi = mock(NameIterator.class);
//         when(mockNi.hasNext()).thenReturn(true, false);
//         when(mockNi.getNextSegment()).thenReturn("root");
//         doNothing().when(mockNi).next(anyInt());
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> root.find(mockNi, new StringBuilder()), "Exception from child find must propagate");
//         assertEquals("child failure", ex.getMessage());
//     }

//     @Test
//     void findPropagatesRuntimeExceptionFromGetNextSegment_Mocked() {
//         NameIterator mockNi = mock(NameIterator.class);
//         when(mockNi.hasNext()).thenReturn(true);
//         when(mockNi.getNextSegment()).thenThrow(new RuntimeException("segment failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> root.find(mockNi, new StringBuilder()), "Exception from getNextSegment must propagate");
//         assertEquals("segment failure", ex.getMessage());
//     }

//     @Test
//     void findGetNextSegmentReturnsNullCausesNPE_Mocked() {
//         NameIterator mockNi = mock(NameIterator.class);
//         when(mockNi.hasNext()).thenReturn(true);
//         when(mockNi.getNextSegment()).thenReturn(null);
//         // The implementation will call toString() on the returned value, causing NPE
//         assertThrows(NullPointerException.class, () -> root.find(mockNi, new StringBuilder()), "Null from getNextSegment should lead to NullPointerException");
//     }

//     @Test
//     void findIteratorNextThrowsRuntimeException_Mocked() {
//         NameIterator mockNi = mock(NameIterator.class);
//         when(mockNi.hasNext()).thenReturn(true);
//         when(mockNi.getNextSegment()).thenReturn("root");
//         // next() throws
//         doThrow(new RuntimeException("next failure")).when(mockNi).next(anyInt());
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> root.find(mockNi, new StringBuilder()), "Exception from iterator.next() must propagate");
//         assertEquals("next failure", ex.getMessage());
//     }
}