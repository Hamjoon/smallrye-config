package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

class NameIterator_next_2_Test {

    private NameIterator iterator;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh iterator for each test case.
        iterator = new NameIterator("a.b.c");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the GC and makes the intent explicit.
        iterator = null;
    }

    private static Stream<Arguments> provideNormalOperation() {
        return Stream.of(// Position remains at start
        Arguments.of(0, "a"), // One step forward
        Arguments.of(1, "b"), // Two steps forward
        Arguments.of(2, "c"));
    }

    @Test
    void nextMultipleSegmentsAdvancesCorrectly() {
        // Given: iterator positioned at the start of "a.b.c"
        assertEquals("a", iterator.getNextSegment());
        // When: we advance two segments
        iterator.next(2);
        // Then: the next segment should be "c"
        assertEquals("c", iterator.getNextSegment());
    }

    @Test
    void nextZeroSegmentsLeavesIteratorUnchanged() {
        // Given: iterator positioned at the start of "a.b.c"
        assertEquals("a", iterator.getNextSegment());
        // When: we request zero advancements
        iterator.next(0);
        // Then: the iterator should still be at the first segment
        assertEquals("a", iterator.getNextSegment());
    }

    @Test
    void nextNegativeSegmentsDoesNothing() {
        // Given: iterator positioned at the start of "a.b.c"
        assertEquals("a", iterator.getNextSegment());
        // When: we pass a negative number (loop condition i < segments is never true)
        iterator.next(-5);
        // Then: iterator state must be unchanged
        assertEquals("a", iterator.getNextSegment());
    }

    @Test
    void nextBeyondEndThrowsNoSuchElementException() {
        // Given: iterator positioned at the start of a two‑segment name
        iterator = new NameIterator("x.y");
        assertEquals("x", iterator.getNextSegment());
        // When/Then: advancing more segments than available should eventually throw
        assertThrows(NoSuchElementException.class, () -> iterator.next(3));
    }

    /**
     * Normal operation – advancing within bounds.
     */
    @ParameterizedTest(name = "next({0}) on \"a.b.c\" should leave next segment = \"{1}\"")
    @MethodSource("provideNormalOperation")
    void normalOperation_advancesWithinBounds(int segments, String expectedNextSegment) {
        // When
        iterator.next(segments);
        // Then
        assertEquals(expectedNextSegment, iterator.getNextSegment(), () -> "After next(" + segments + ") the next segment should be \"" + expectedNextSegment + "\"");
    }

    /**
     * Boundary condition – negative segment count (including extreme negative).
     */
    @ParameterizedTest(name = "next({0}) on \"a.b.c\" must be a no‑op")
    @ValueSource(ints = { -1, Integer.MIN_VALUE })
    void negativeSegments_areNoOp(int segments) {
        // Capture state before call
        String before = iterator.getNextSegment();
        int positionBefore = iterator.getPosition();
        // When
        iterator.next(segments);
        // Then – state unchanged
        assertEquals(before, iterator.getNextSegment(), "Iterator must stay on the same segment after next(" + segments + ")");
        assertEquals(positionBefore, iterator.getPosition(), "Iterator position must stay unchanged after next(" + segments + ")");
    }

    /**
     * Advancing exactly to the end of a three‑segment name.
     */
    @Test
    void advancingToEnd_placesCursorAfterLastSegment() {
        // When: consume all three segments
        iterator.next(3);
        // Then: there is no next segment
        assertFalse(iterator.hasNext(), "hasNext() must be false after consuming all segments");
        // getNextSegment() may return null or throw – we only assert hasNext()
    }

    /**
     * No‑op after iterator is already at the end.
     */
    @Test
    void nextZeroAfterEndIsNoOp() {
        // Move to the end first
        iterator.next(3);
        assertFalse(iterator.hasNext());
        // When: request zero advancements
        iterator.next(0);
        // Then: still at end, no exception
        assertFalse(iterator.hasNext(), "Iterator must remain at end after next(0)");
    }

    /**
     * Error handling – advancing beyond available segments.
     */
    @Test
    void nextBeyondAvailableSegments_throwsNoSuchElementException() {
        // When/Then: request four steps on a three‑segment name
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> iterator.next(4), "next(4) must throw NoSuchElementException on the fourth iteration");
        // Verify iterator is left at the end (hasNext == false)
        assertFalse(iterator.hasNext(), "Iterator should be at end after exception");
    }

    /**
     * Error handling – calling next after having already reached the end.
     */
    @Test
    void nextAfterEnd_throwsImmediately() {
        // Reach the end first
        iterator.next(3);
        assertFalse(iterator.hasNext());
        // Then a further call must fail immediately
        assertThrows(NoSuchElementException.class, () -> iterator.next(1), "Calling next(1) after iterator is at end must throw NoSuchElementException");
    }

    /**
     * Large segment count – overflow handling (Integer.MAX_VALUE).
     */
    @Test
    void largeSegmentCount_throwsOnFirstMissingSegment() {
        // When/Then: Integer.MAX_VALUE steps on a three‑segment name
        assertThrows(NoSuchElementException.class, () -> iterator.next(Integer.MAX_VALUE), "Integer.MAX_VALUE should cause NoSuchElementException as soon as the iterator runs out of segments");
        // Iterator must be at the end after the exception
        assertFalse(iterator.hasNext(), "Iterator should be at end after large count exception");
    }

    /**
     * Empty iterator – no segments at all.
     */
    @Test
    void emptyIterator_nextThrowsImmediately() {
        // empty name
        iterator = new NameIterator("");
        // No segment exists, any advancement must fail
        assertThrows(NoSuchElementException.class, () -> iterator.next(1), "Calling next(1) on an empty iterator must throw NoSuchElementException");
    }

    /**
     * Single‑segment name – insufficient advance.
     */
    @Test
    void singleSegmentInsufficientAdvance_throwsOnSecondIteration() {
        // one segment only
        iterator = new NameIterator("alpha");
        // First step succeeds, second should fail
        assertDoesNotThrow(() -> iterator.next(1), "First step on single‑segment name must not throw");
        assertThrows(NoSuchElementException.class, () -> iterator.next(1), "Second step should throw NoSuchElementException");
        // After exception we are at the end
        assertFalse(iterator.hasNext(), "Iterator should be at end after exception");
    }
}
