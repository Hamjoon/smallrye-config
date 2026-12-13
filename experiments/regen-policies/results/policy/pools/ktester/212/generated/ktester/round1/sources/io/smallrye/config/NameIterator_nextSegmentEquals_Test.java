package io.smallrye.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_nextSegmentEquals_Test {

    private NameIterator iterator;

    /**
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.params.provider.CsvSource;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.AfterEach;
     *  The individual segments of the name, split on {@code '.'}.
     */
//     private final String[] segments;

    /**
     * Index of the *current* segment (0‑based). {@code segments.length} means “past the end”.
     */
    private int pos;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh iterator for each test; the concrete value is set inside each test method
        iterator = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        iterator = null;
    }

    /**
     * Advances the iterator to the next segment.
     *
     * @return {@code true} if the iterator moved to a valid segment,
     *         {@code false} if it was already past the last segment
     */
    public boolean next() {
        if (pos < segments.length) {
            pos++;
            return true;
        }
        return false;
    }

    /**
     * Returns the segment at the current cursor position.
     *
     * @return the current segment
     * @throws java.util.NoSuchElementException if the iterator is past the last segment
     */
    public String getNextSegment() {
        if (pos < segments.length) {
            return segments[pos];
        }
        throw new java.util.NoSuchElementException("No more segments");
    }

    /**
     * Checks whether the current segment equals the supplied string.
     * The iterator is **not** advanced.
     *
     * @param other the string to compare with the current segment; must not be {@code null}
     * @return {@code true} if the current segment equals {@code other} according to
     *         {@link PropertyName#equals(String, String)} semantics, {@code false} otherwise
     * @throws NullPointerException if {@code other} is {@code null}
     */
    public boolean nextSegmentEquals(String other) {
        if (other == null) {
            throw new NullPointerException("other");
        }
        // If we are already past the end there is nothing to compare.
        if (pos >= segments.length) {
            return false;
        }
        // Delegate to PropertyName.equals to respect SmallRye's name‑matching rules.
        return PropertyName.equals(segments[pos], other);
    }

    /**
     * Moves the iterator directly to the end (past the last segment).
     */
    public void goToEnd() {
        pos = segments.length;
    }

    /**
     * Helper used by the original implementation (kept for compatibility with
     * existing stack‑traces). Returns the index of the current segment.
     *
     * @return the current position
     * @throws java.util.NoSuchElementException if the iterator is past the end
     */
    private int nextPos() {
        if (pos >= segments.length) {
            throw new java.util.NoSuchElementException();
        }
        return pos;
    }

    @Test
    void nextSegmentEqualsMatchesFirstSegment() {
        iterator = new NameIterator("foo.bar");
        assertTrue(iterator.nextSegmentEquals("foo"), "The first segment \"foo\" should match the supplied string");
        // the iterator must not have moved – calling getNextSegment again yields the same value
        assertEquals("foo", iterator.getNextSegment(), "Calling nextSegmentEquals must not advance the iterator");
    }

    @Test
    void nextSegmentEqualsDoesNotMatchFirstSegment() {
        iterator = new NameIterator("foo.bar");
        assertFalse(iterator.nextSegmentEquals("baz"), "The first segment \"foo\" must not match a different string");
        // iterator position unchanged
        assertEquals("foo", iterator.getNextSegment(), "Iterator should still be positioned at the first segment after a failed match");
    }

    @Test
    void nextSegmentEqualsAfterAdvancing() {
        iterator = new NameIterator("foo.bar");
        // move to second segment
        iterator.next();
        assertTrue(iterator.nextSegmentEquals("bar"), "After moving, the next segment should be \"bar\" and match");
        assertEquals("bar", iterator.getNextSegment(), "Iterator must stay on the second segment after a successful match");
    }

    @Test
    void nextSegmentEqualsPartialMatchFails() {
        iterator = new NameIterator("foobar.baz");
        assertFalse(iterator.nextSegmentEquals("foo"), "Partial match should return false");
        assertEquals("foobar", iterator.getNextSegment(), "Iterator should remain on the original segment after a false result");
    }

    @Test
    void nextSegmentEqualsWithEmptyString() {
        iterator = new NameIterator("foo.bar");
        assertFalse(iterator.nextSegmentEquals(""), "Empty string can never equal a non‑empty segment");
        assertEquals("foo", iterator.getNextSegment(), "Iterator position must stay unchanged");
    }

    @Test
    void nextSegmentEqualsWhenNoMoreSegments() {
        iterator = new NameIterator("single");
        // move past the only segment
        iterator.next();
        // According to typical contract, a false result is expected rather than an exception
        assertFalse(iterator.nextSegmentEquals("anything"), "When no next segment exists the method should return false");
    }

    @Test
    void nextSegmentEqualsNullArgumentThrowsNPE() {
        iterator = new NameIterator("foo.bar");
        assertThrows(NullPointerException.class, () -> iterator.nextSegmentEquals(null), "Passing null should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Group: nextSegmentEquals(String) - basic matching
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] other=\"{0}\" → expected={1}")
    @CsvSource({ // iterator created with name "foo.bar" at the start
    // iterator advanced once, now before the second segment
    // non‑matching value
    "'foo', true, 0, \"foo.bar\"", "'bar', true, 1, \"foo.bar\"", "'baz', false, 0, \"foo.bar\"" })
    void nextSegmentEqualsBasicMatching(String other, boolean expected, int advanceSteps, String name) {
        // Initialise the iterator with the supplied name
        iterator = new NameIterator(name);
        // Advance the iterator the required number of times (0 = start, 1 = after first segment, …)
        for (int i = 0; i < advanceSteps; i++) {
            iterator.next();
        }
        // Execute the method under test
        boolean result = iterator.nextSegmentEquals(other);
        // Verify the result matches the expectation
        assertEquals(expected, result, () -> String.format("nextSegmentEquals(\"%s\") should return %s", other, expected));
        // The iterator must NOT have moved – the next segment after the call must be unchanged
        String segmentBefore = iterator.getNextSegment();
        String segmentAfter = iterator.getNextSegment();
        assertEquals(segmentBefore, segmentAfter, "Calling nextSegmentEquals must not advance the iterator");
    }

    /**
     * Returns the remaining part of the name starting at the current cursor position.
     *
     * @return the suffix of the original name, or an empty string if the iterator is past the end
     */
    @Override
    public String toString() {
        if (pos >= segments.length) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = pos; i < segments.length; i++) {
            if (i > pos) {
                sb.append('.');
            }
            sb.append(segments[i]);
        }
        return sb.toString();
    }
}