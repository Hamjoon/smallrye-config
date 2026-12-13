package io.smallrye.config;

import java.util.NoSuchElementException;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_goToStart_Test {

    private static final String SAMPLE_NAME = "alpha.beta.gamma";

    private NameIterator iterator;

    /**
     * Maximum allowed length of a name – kept for compatibility with the original library.
     */
    public static final int MAX_LENGTH = 2048;

//     private final String name;

    // split on '.'
//     private final String[] segments;

    // start index of each segment in {@code name}
//     private final int[] startPositions;

    // -1 = before first segment
    private int segmentIndex = -1;

    /**
     * Position in the original string of the start of the current segment, or -1 when before first.
     */
    private int pos = -1;

    @BeforeEach
    void setupBeforeEach() {
        iterator = new NameIterator(SAMPLE_NAME);
    }

    @AfterEach
    void teardownAfterEach() {
        iterator = null;
    }

    /**
     * Returns the current position (start index of the current segment) or -1.
     */
    public int getPosition() {
        return pos;
    }

    /**
     * Returns the original name string.
     */
    public String getName() {
        return name;
    }

    /**
     * Moves the iterator to the state before the first segment.
     */
    public void goToStart() {
        segmentIndex = -1;
        pos = -1;
    }

    /**
     * Moves the iterator to the state after the last segment.
     */
    public void goToEnd() {
        // one past the last
        segmentIndex = segments.length;
        // end of the string
        pos = name.length();
    }

    /**
     * @return {@code true} if there is a next segment after the current cursor.
     */
    public boolean hasNext() {
        return segmentIndex + 1 < segments.length;
    }

    /**
     * @return {@code true} if there is a previous segment before the current cursor.
     */
    public boolean hasPrevious() {
        return segmentIndex >= 0;
    }

    /**
     * Advances the cursor to the next segment and returns it.
     */
    public String next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No next segment");
        }
        segmentIndex++;
        pos = startPositions[segmentIndex];
        return segments[segmentIndex];
    }

    /**
     * Advances the cursor by {@code n} segments (or to the end if n exceeds remaining).
     */
    public void next(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must be non‑negative");
        }
        for (int i = 0; i < n && hasNext(); i++) {
            next();
        }
    }

    /**
     * Moves the cursor to the previous segment and returns it.
     */
    public String previous() {
        if (!hasPrevious()) {
            throw new NoSuchElementException("No previous segment");
        }
        String result = segments[segmentIndex];
        segmentIndex--;
        pos = (segmentIndex >= 0) ? startPositions[segmentIndex] : -1;
        return result;
    }

    /**
     * Returns the segment that would be returned by the next {@code next()} call.
     */
    public String getNextSegment() {
        if (!hasNext()) {
            throw new NoSuchElementException("No next segment");
        }
        return segments[segmentIndex + 1];
    }

    /**
     * Returns the segment that would be returned by the next {@code previous()} call,
     *  or {@code null} if there is none.
     */
    public String getPreviousSegment() {
        if (!hasPrevious()) {
            // callers expect null or empty, not an exception
            return null;
        }
        return segments[segmentIndex];
    }

    /**
     * Checks whether the previous segment equals the supplied value.
     */
    public boolean previousSegmentEquals(String s) {
        String prev = getPreviousSegment();
        return prev != null && prev.equals(s);
    }

    /**
     * Concatenates all previously visited segments (i.e. from index 0 up to {@code segmentIndex})
     *  using the dot separator. Returns an empty string when there is no previous segment.
     */
    public String getAllPreviousSegments() {
        if (!hasPrevious()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i <= segmentIndex; i++) {
            if (i > 0) {
                sb.append('.');
            }
            sb.append(segments[i]);
        }
        return sb.toString();
    }

    @Test
    void goToStartResetsPosition() {
        assertEquals("alpha", iterator.getNextSegment());
        iterator.next();
        assertEquals("beta", iterator.getNextSegment());
        assertNotEquals(-1, iterator.getPosition());
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition());
        assertEquals("alpha", iterator.getNextSegment());
        assertEquals("alpha", iterator.getNextSegment());
    }

    @Test
    void goToStartIsIdempotentOnFreshIterator() {
        assertEquals(-1, iterator.getPosition());
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition());
        assertEquals("alpha", iterator.getNextSegment());
    }

    @Test
    void goToStartAfterGoingToEnd() {
        iterator.goToEnd();
        assertTrue(iterator.getPosition() >= SAMPLE_NAME.length());
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition());
        assertEquals("alpha", iterator.getNextSegment());
        iterator.next();
        assertEquals("beta", iterator.getNextSegment());
    }

    // ---------- goToStart reset behavior ----------
    @Test
    void goToStartResetsAfterSeveralNextCalls() {
        iterator.next();
        iterator.next();
        iterator.next();
        assertTrue(iterator.getPosition() > 0);
        iterator.goToStart();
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
        iterator.goToStart();
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition(), "Position must stay -1 after repeated goToStart() calls");
        assertFalse(iterator.hasPrevious(), "hasPrevious() must stay false after repeated goToStart() calls");
    }

    // ---------- goToStart effect on previous‑segment queries ----------
    @Test
    void previousSegmentQueriesAfterReset() {
        iterator.goToStart();
        String prev = iterator.getPreviousSegment();
        assertTrue(prev == null || prev.isEmpty(), "getPreviousSegment() should return null or empty after reset");
        assertFalse(iterator.previousSegmentEquals("any"), "previousSegmentEquals should be false after reset");
        assertEquals("", iterator.getAllPreviousSegments(), "All previous segments string must be empty after reset");
    }

    // ---------- goToStart after next(int) with multiple segments ----------
    @Test
    void goToStartAfterBulkNextResets() {
        iterator.next(3);
        assertTrue(iterator.getPosition() > 0, "Position should be > -1 after next(3)");
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition(), "Position must be -1 after reset");
        assertFalse(iterator.hasPrevious(), "hasPrevious() must be false after reset from bulk forward move");
    }

    // ---------- goToStart after previous() ----------
    @Test
    void goToStartAfterMovingBackwards() {
        iterator.next();
        iterator.previous();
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