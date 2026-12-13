package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NoSuchElementException;

// No mocks are actually needed, but kept per template
@ExtendWith(MockitoExtension.class)
class NameIterator_goToStart_Test {

    private static final String SAMPLE_NAME = "alpha.beta.gamma";

    private NameIterator iterator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh iterator for each test
        iterator = new NameIterator(SAMPLE_NAME);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        iterator = null;
    }

    @Test
    void goToStartResetsPosition() {
        // Move the iterator forward two segments
        assertEquals("alpha", iterator.getNextSegment());
        // now positioned after first delimiter
        iterator.next();
        assertEquals("beta", iterator.getNextSegment());
        // Verify that we are not at the start
        assertNotEquals(-1, iterator.getPosition());
        // Reset to start
        iterator.goToStart();
        // Position should be -1 (the state before the first call to getNextSegment)
        assertEquals(-1, iterator.getPosition());
        // Subsequent calls should start from the beginning again
        assertEquals("alpha", iterator.getNextSegment());
        // calling again without moving should return same
        assertEquals("alpha", iterator.getNextSegment());
    }

    @Test
    void goToStartIsIdempotentOnFreshIterator() {
        // Fresh iterator should already be at start (-1)
        assertEquals(-1, iterator.getPosition());
        // Call goToStart – should keep the same state
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition());
        // First segment must be the first name part
        assertEquals("alpha", iterator.getNextSegment());
    }

    @Test
    void goToStartAfterGoingToEnd() {
        // Move iterator to the end
        iterator.goToEnd();
        assertTrue(iterator.getPosition() >= SAMPLE_NAME.length());
        // Now reset to start
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition());
        // Verify normal forward iteration works again
        assertEquals("alpha", iterator.getNextSegment());
        iterator.next();
        assertEquals("beta", iterator.getNextSegment());
    }

    // ---------- goToStart reset behavior ----------
    @Test
    void goToStartResetsAfterSeveralNextCalls() {
        // Advance three segments using next()
        // after "alpha."
        iterator.next();
        // after "beta."
        iterator.next();
        // after "gamma."
        iterator.next();
        assertTrue(iterator.getPosition() > 0);
        // Reset
        iterator.goToStart();
        // Position must be -1 and there must be no previous element
        assertEquals(-1, iterator.getPosition());
        assertFalse(iterator.hasPrevious());
    }

    @Test
    void previousThrowsAfterGoToStart() {
        iterator.goToStart();
        assertThrows(NoSuchElementException.class, () -> iterator.previous(), "previous() should throw NoSuchElementException when iterator is at start");
    }

    @Test
    void hasNextIsTrueAfterGoToStartOnNonEmptyName() {
        iterator.goToStart();
        assertTrue(iterator.hasNext(), "hasNext() must be true after resetting a non‑empty iterator");
    }

    @Test
    void nextAdvancesPositionFromStart() {
        iterator.goToStart();
        // should move to first segment
        iterator.next();
        assertEquals(0, iterator.getPosition(), "After next() from start the position should be 0 (start of first segment)");
    }

    // ---------- goToStart after goToEnd ----------
    @Test
    void goToStartAfterGoToEndHasNoPrevious() {
        iterator.goToEnd();
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition());
        assertFalse(iterator.hasPrevious(), "After goToStart() following goToEnd() there must be no previous element");
    }

    @Test
    void hasNextAfterGoToEndThenGoToStart() {
        iterator.goToEnd();
        iterator.goToStart();
        assertTrue(iterator.hasNext(), "hasNext() must be true after resetting from the end on a non‑empty name");
    }

    // ---------- goToStart on empty name ----------
    @Test
    void goToStartOnEmptyNameHasCorrectState() {
        NameIterator emptyIter = new NameIterator("");
        emptyIter.goToStart();
        assertEquals(-1, emptyIter.getPosition(), "Position should be -1 for empty name after goToStart()");
        assertFalse(emptyIter.hasNext(), "hasNext() must be false for empty name");
    }

    @Test
    void previousOnEmptyNameAfterGoToStartThrows() {
        NameIterator emptyIter = new NameIterator("");
        emptyIter.goToStart();
        assertThrows(NoSuchElementException.class, () -> emptyIter.previous(), "previous() must throw NoSuchElementException for empty name");
    }

    // ---------- goToStart idempotence ----------
    @Test
    void multipleGoToStartCallsDoNotChangeState() {
        iterator.goToStart();
        // second call
        iterator.goToStart();
        // third call
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition(), "Position must stay -1 after repeated goToStart() calls");
        assertFalse(iterator.hasPrevious(), "hasPrevious() must stay false after repeated goToStart() calls");
    }

    // ---------- goToStart effect on previous‑segment queries ----------
    @Test
    void previousSegmentQueriesAfterReset() {
        iterator.goToStart();
        // getPreviousSegment should indicate absence (null or empty)
        String prev = iterator.getPreviousSegment();
        assertTrue(prev == null || prev.isEmpty(), "getPreviousSegment() should return null or empty after reset");
        // previousSegmentEquals must be false for any input
        assertFalse(iterator.previousSegmentEquals("any"), "previousSegmentEquals should be false after reset");
        // getAllPreviousSegments should be empty
        assertEquals("", iterator.getAllPreviousSegments(), "All previous segments string must be empty after reset");
    }

    // ---------- goToStart after next(int) with multiple segments ----------
    @Test
    void goToStartAfterBulkNextResets() {
        // Advance three segments in one call (the sample name has exactly three)
        iterator.next(3);
        assertTrue(iterator.getPosition() > 0, "Position should be > -1 after next(3)");
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition(), "Position must be -1 after reset");
        assertFalse(iterator.hasPrevious(), "hasPrevious() must be false after reset from bulk forward move");
    }

    // ---------- goToStart after previous() ----------
    @Test
    void goToStartAfterMovingBackwards() {
        // move to after first delimiter
        iterator.next();
        // move back to start position (-1)
        iterator.previous();
        // explicit reset
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition(), "Position must be -1 after goToStart() following a previous() call");
        assertTrue(iterator.hasNext(), "hasNext() must be true after resetting from a backward position");
    }

    // ---------- goToStart does not alter name or max length ----------
    @Test
    void nameAndMaxLengthUnaffectedByGoToStart() {
        String originalName = iterator.getName();
        iterator.goToStart();
        assertEquals(originalName, iterator.getName(), "Underlying name must not change after goToStart()");
        assertEquals(2048, NameIterator.MAX_LENGTH, "MAX_LENGTH constant must remain unchanged");
    }

    // ---------- goToStart next on empty name exception ----------
    @Test
    void nextOnEmptyNameAfterGoToStartThrows() {
        NameIterator emptyIter = new NameIterator("");
        emptyIter.goToStart();
        assertThrows(NoSuchElementException.class, () -> emptyIter.next(), "Calling next() on an empty name after goToStart() must throw NoSuchElementException");
    }

    // ---------- Parameterized test for idempotence (optional) ----------
    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 5 })
    void repeatedGoToStartIdempotence(int repetitions) {
        for (int i = 0; i < repetitions; i++) {
            iterator.goToStart();
        }
        assertEquals(-1, iterator.getPosition(), "After " + repetitions + " calls to goToStart(), position must be -1");
        assertFalse(iterator.hasPrevious(), "After " + repetitions + " calls to goToStart(), hasPrevious() must be false");
    }
}
