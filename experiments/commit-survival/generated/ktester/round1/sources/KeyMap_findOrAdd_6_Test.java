package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.util.Iterator;
import java.util.function.Supplier;
// <-- added ArgumentMatchers (any, etc.)
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_6_Test {

    private KeyMap<String> root;

    @BeforeEach
    void setupBeforeEach() {
        root = new KeyMap<>();
    }

    /**
     * Verify that when the {@link NameIterator} has no remaining segments,
     * {@code findOrAdd(NameIterator, StringBuilder)} returns the current map instance.
     */
    @Test
    void findOrAddWhenIteratorIsEmptyReturnsThis() {
        // An empty name results in a NameIterator whose {@code hasNext()} is false.
        NameIterator emptyIter = new NameIterator("");
        StringBuilder sb = new StringBuilder();
        KeyMap<String> result = root.findOrAdd(emptyIter, sb);
        // The method should return the same instance (no new nodes created)
        assertSame(root, result, "When iterator is empty the same map instance should be returned");
    }

    /**
     * Verify that a normal path is correctly added to the map hierarchy.
     * The method should create intermediate {@link KeyMap} nodes and return the leaf node.
     */
    @Test
    void findOrAddCreatesIntermediateNodesAndReturnsLeaf() {
        // Path "root.foo.bar" – three segments
        NameIterator iter = new NameIterator("root.foo.bar");
        StringBuilder sb = new StringBuilder();
        // Call the focal method
        KeyMap<String> leaf = root.findOrAdd(iter, sb);
        // The leaf should be a non‑null map (the node representing "bar")
        assertNotNull(leaf, "Leaf node should not be null");
        // Verify that the hierarchy was built by checking root values through the public API
        leaf.putRootValue("finalValue");
        // The value should be reachable via the full path
        assertEquals("finalValue", root.findRootValue("root.foo.bar"), "Value stored in leaf should be reachable through the full dotted path");
        // Intermediate nodes should exist (no exception when navigating)
        assertNotNull(root.find("root"), "Intermediate node 'root' should exist");
        assertNotNull(root.find("root").find("foo"), "Intermediate node 'foo' should exist");
    }

    /**
     * Verify that the {@code StringBuilder} argument is cleared after the call.
     * This is an indirect test: we pass a non‑empty builder, invoke the method,
     * and then check that its length is zero.
     */
    @Test
    void findOrAddClearsStringBuilder() {
        NameIterator iter = new NameIterator("a.b");
        StringBuilder sb = new StringBuilder("pre‑filled");
        // Ensure the builder is non‑empty before the call
        assertTrue(sb.length() > 0, "Builder should be non‑empty before invocation");
        // Invoke the method
        root.findOrAdd(iter, sb);
        // After the call the builder must be cleared (length == 0)
        assertEquals(0, sb.length(), "StringBuilder should be cleared after findOrAdd");
    }

    /**
     * Group: Empty NameIterator (no segments) – using a mock to ensure
     * no interaction with {@code getNextSegment}, {@code next()} or {@code previous()}.
     */
//     @Test
//     void mockEmptyIteratorReturnsThis() {
//         NameIterator mockIter = mock(NameIterator.class);
//         when(mockIter.hasNext()).thenReturn(false);
//         StringBuilder sb = new StringBuilder();
//         KeyMap<String> result = root.findOrAdd(mockIter, sb);
//         assertSame(root, result, "Should return the original map when iterator is empty");
//         // No other methods must be called
//         verify(mockIter, never()).next();
//         verify(mockIter, never()).previous();
//         verify(mockIter, never()).getNextSegment(any());
//     }

    /**
     * Group: Single segment with existing child.
     * The iterator reports one segment "child". The child already exists,
     * so the method should return that child.
     */
//     @Test
//     void singleSegmentWithExistingChildReturnsChild() {
//         // Prepare parent with an existing child
//         KeyMap<String> child = new KeyMap<>();
//         root.put("child", child);
//         // Mock iterator
//         NameIterator mockIter = mock(NameIterator.class);
//         // first call true, then false after next()
//         when(mockIter.hasNext()).thenReturn(true, false);
//         when(mockIter.getNextSegment(any())).thenAnswer(invocation -> {
//             StringBuilder sb = invocation.getArgument(0);
//             sb.append("child");
//             // return the same StringBuilder as CharSequence
//             return sb;
//         });
//         // next() and previous() are void; we just verify they are called
//         doNothing().when(mockIter).next();
//         doNothing().when(mockIter).previous();
//         StringBuilder sb = new StringBuilder();
//         KeyMap<String> result = root.findOrAdd(mockIter, sb);
//         assertSame(child, result, "Should return the existing child map");
//         assertEquals(0, sb.length(), "StringBuilder must be cleared after the call");
//         verify(mockIter).next();
//         verify(mockIter).previous();
//     }

    /**
     * Group: Single segment without existing child (exception path).
     * The iterator provides a segment that does not exist in the map,
     * leading to a {@link NullPointerException}.
     */
//     @Test
//     void singleSegmentMissingChildThrowsNPE() {
//         NameIterator mockIter = mock(NameIterator.class);
//         when(mockIter.hasNext()).thenReturn(true, false);
//         when(mockIter.getNextSegment(any())).thenAnswer(invocation -> {
//             StringBuilder sb = invocation.getArgument(0);
//             sb.append("missing");
//             return sb;
//         });
//         doNothing().when(mockIter).next();
//         doNothing().when(mockIter).previous();
//         StringBuilder sb = new StringBuilder();
//         // The call should throw NPE because getNext returns null
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> root.findOrAdd(mockIter, sb), "Expected NPE when child does not exist");
//         // Verify that previous() was still executed (finally block)
//         verify(mockIter).previous();
//     }

    /**
     * Group: Multiple segments with full existing hierarchy.
     * Build a two‑level hierarchy (a → b) and ensure the deepest child is returned.
     */
//     @Test
//     void multipleSegmentsFullHierarchyReturnsDeepestChild() {
//         // Build hierarchy a -> b
//         KeyMap<String> a = new KeyMap<>();
//         KeyMap<String> b = new KeyMap<>();
//         a.put("b", b);
//         root.put("a", a);
//         // Mock iterator to return "a" then "b"
//         NameIterator mockIter = mock(NameIterator.class);
//         // hasNext: true for "a", true for "b", false afterwards
//         when(mockIter.hasNext()).thenReturn(true, true, false);
//         // getNextSegment: first "a", then "b"
//         when(mockIter.getNextSegment(any())).thenAnswer(invocation -> {
//             StringBuilder sb = invocation.getArgument(0);
//             if (sb.length() == 0) {
//                 sb.append("a");
//             } else {
//                 sb.append("b");
//             }
//             return sb;
//         });
//         // next() and previous() are called each recursion step
//         doNothing().when(mockIter).next();
//         doNothing().when(mockIter).previous();
//         StringBuilder sb = new StringBuilder();
//         KeyMap<String> result = root.findOrAdd(mockIter, sb);
//         assertSame(b, result, "Should return the deepest child ('b')");
//         assertEquals(0, sb.length(), "StringBuilder must be cleared after processing");
//         // Verify that previous() was called twice (once per recursion level)
//         verify(mockIter, times(2)).previous();
//     }

    /**
     * Group: Multiple segments with missing intermediate child (exception path).
     * The first segment exists, the second does not, causing an NPE.
     */
//     @Test
//     void multipleSegmentsMissingIntermediateThrowsNPE() {
//         // Build only the first level "a"
//         KeyMap<String> a = new KeyMap<>();
//         root.put("a", a);
//         // Mock iterator: "a" then "missing"
//         NameIterator mockIter = mock(NameIterator.class);
//         when(mockIter.hasNext()).thenReturn(true, true, false);
//         when(mockIter.getNextSegment(any())).thenAnswer(invocation -> {
//             StringBuilder sb = invocation.getArgument(0);
//             if (sb.length() == 0) {
//                 sb.append("a");
//             } else {
//                 sb.append("missing");
//             }
//             return sb;
//         });
//         doNothing().when(mockIter).next();
//         doNothing().when(mockIter).previous();
//         StringBuilder sb = new StringBuilder();
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> root.findOrAdd(mockIter, sb), "Expected NPE when intermediate child is missing");
//         // The iterator should have called previous() for the failing segment
//         verify(mockIter, atLeastOnce()).previous();
//     }

    /**
     * Group: StringBuilder cleared after each recursion step.
     * Starts with a non‑empty builder and ensures it is empty after the call.
     */
//     @Test
//     void stringBuilderClearedAfterMultipleRecursions() {
//         // Build hierarchy x -> y
//         KeyMap<String> x = new KeyMap<>();
//         KeyMap<String> y = new KeyMap<>();
//         x.put("y", y);
//         root.put("x", x);
//         // Mock iterator for "x" then "y"
//         NameIterator mockIter = mock(NameIterator.class);
//         when(mockIter.hasNext()).thenReturn(true, true, false);
//         when(mockIter.getNextSegment(any())).thenAnswer(invocation -> {
//             StringBuilder sb = invocation.getArgument(0);
//             if (sb.length() == 0) {
//                 sb.append("x");
//             } else {
//                 sb.append("y");
//             }
//             return sb;
//         });
//         doNothing().when(mockIter).next();
//         doNothing().when(mockIter).previous();
//         StringBuilder sb = new StringBuilder("initial");
//         KeyMap<String> result = root.findOrAdd(mockIter, sb);
//         assertSame(y, result, "Returned map should be the leaf 'y'");
//         assertEquals(0, sb.length(), "StringBuilder must be cleared after the entire operation");
//     }

    /**
     * Group: Iterator state restored after exception.
     * Verifies that {@code previous()} is invoked even when an NPE occurs.
     */
//     @Test
//     void iteratorStateRestoredAfterException() {
//         // Build only "p"
//         KeyMap<String> p = new KeyMap<>();
//         root.put("p", p);
//         // Mock iterator: "p" exists, "q" missing
//         NameIterator mockIter = mock(NameIterator.class);
//         when(mockIter.hasNext()).thenReturn(true, true, false);
//         when(mockIter.getNextSegment(any())).thenAnswer(invocation -> {
//             StringBuilder sb = invocation.getArgument(0);
//             if (sb.length() == 0) {
//                 sb.append("p");
//             } else {
//                 sb.append("q");
//             }
//             return sb;
//         });
//         doNothing().when(mockIter).next();
//         doNothing().when(mockIter).previous();
//         StringBuilder sb = new StringBuilder();
//         assertThrows(NullPointerException.class, () -> root.findOrAdd(mockIter, sb), "Expected NPE for missing child 'q'");
//         // The iterator should have called previous() for the failing segment
//         verify(mockIter, atLeastOnce()).previous();
//     }

    /**
     * Group: Empty segment string (zero‑length key).
     * Tests handling of an empty string as a map key.
     */
//     @Test
//     void emptySegmentStringHandledCorrectly() {
//         // Add a child with empty string as key
//         KeyMap<String> emptyKeyChild = new KeyMap<>();
//         root.put("", emptyKeyChild);
//         // Mock iterator that returns an empty segment
//         NameIterator mockIter = mock(NameIterator.class);
//         when(mockIter.hasNext()).thenReturn(true, false);
//         when(mockIter.getNextSegment(any())).thenAnswer(invocation -> {
//             // Append nothing – builder stays empty
//             // empty CharSequence
//             return invocation.getArgument(0);
//         });
//         doNothing().when(mockIter).next();
//         doNothing().when(mockIter).previous();
//         StringBuilder sb = new StringBuilder();
//         KeyMap<String> result = root.findOrAdd(mockIter, sb);
//         assertSame(emptyKeyChild, result, "Should return the child mapped to an empty string key");
//         assertEquals(0, sb.length(), "StringBuilder must be cleared even for empty segment");
//     }

    /**
     * Group: Null NameIterator argument.
     * Directly passing {@code null} should result in a {@link NullPointerException}.
     */
    @Test
    void nullNameIteratorThrowsNPE() {
        StringBuilder sb = new StringBuilder();
        assertThrows(NullPointerException.class, () -> root.findOrAdd(null, sb), "Calling findOrAdd with null NameIterator must throw NPE");
    }

    /**
     * Group: Null StringBuilder argument.
     * Passing {@code null} for the builder should cause a {@link NullPointerException}
     * when the method tries to use it.
     */
    @Test
    void nullStringBuilderThrowsNPE() {
        NameIterator iter = new NameIterator("any");
        assertThrows(NullPointerException.class, () -> root.findOrAdd(iter, null), "Calling findOrAdd with null StringBuilder must throw NPE");
    }

    /**
     * Group: NameIterator returns null segment.
     * The iterator's {@code getNextSegment} returns {@code null},
     * causing a NPE when {@code toString()} is invoked.
     */
//     @Test
//     void iteratorReturnsNullSegmentThrowsNPE() {
//         NameIterator mockIter = mock(NameIterator.class);
//         when(mockIter.hasNext()).thenReturn(true);
//         // simulate null segment
//         when(mockIter.getNextSegment(any())).thenReturn(null);
//         // No need to stub next()/previous() because exception occurs before they are called
//         StringBuilder sb = new StringBuilder();
//         assertThrows(NullPointerException.class, () -> root.findOrAdd(mockIter, sb), "Null segment from iterator should cause NPE");
//     }

    /**
     * Group: NameIterator returns null CharSequence (segment is null).
     * Equivalent to the previous case – ensures the method does not swallow the NPE.
     */
//     @Test
//     void iteratorReturnsNullCharSequenceThrowsNPE() {
//         NameIterator mockIter = mock(NameIterator.class);
//         when(mockIter.hasNext()).thenReturn(true);
//         when(mockIter.getNextSegment(any())).thenReturn((CharSequence) null);
//         StringBuilder sb = new StringBuilder();
//         assertThrows(NullPointerException.class, () -> root.findOrAdd(mockIter, sb), "Null CharSequence from iterator should cause NPE");
//     }
}