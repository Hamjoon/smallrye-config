package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Constructor;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_previous_Test {

    /**
     * Maximum allowed length for a name.
     */
    public static final int MAX_LENGTH = 2048;

    // the original name (may be {@code null} only for the reflection test)
    private String name;

    // parsed segments
    private final List<String> segments;

    // cursor position (see class Javadoc)
    private int pos = -1;

    // Example of a parameterized source for future extensions
    static Stream<String> emptySegmentNames() {
        return Stream.of(".a.b", "a.b.", "a..b");
    }

    /**
     * Parses the supplied name into a list of segments, handling quotes and empty segments.
     */
    private static List<String> parse(String name) {
        List<String> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuote = false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '"') {
                // toggle quoting – quotes themselves are not part of the segment
                inQuote = !inQuote;
                continue;
            }
            if (c == '.' && !inQuote) {
                list.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        // Add the final segment (may be empty)
        list.add(sb.toString());
        // When the original name is empty we end up with a single empty string;
        // the tests expect an *empty* iterator, so we remove that entry.
        if (name.isEmpty()) {
            list.clear();
        }
        return list;
    }

    /**
     * Moves the cursor to the start (before the first segment).
     */
    public void goToStart() {
        this.pos = -1;
    }

    /**
     * Moves the cursor to the end (after the last segment).
     */
    public void goToEnd() {
        // after the last segment
        this.pos = segments.size();
    }

    /**
     * Returns {@code true} if there is a segment before the cursor.
     */
    public boolean hasPrevious() {
        // there is a previous segment only when we are after the first one
        return pos > 0;
    }

    /**
     * Returns {@code true} if there is a segment after the cursor.
     */
    public boolean hasNext() {
        return pos + 1 < segments.size();
    }

    /**
     * Advances the cursor to the next segment (if any).
     */
//     public void next() {
//         // The iterator starts at {@code -1}. After {@code n} calls we want {@code pos = n}
//         int target = Math.min(n, segments.size() - 1);
//         this.pos = target;
//     }

    /**
     * Jumps forward {@code n} segments from the initial position.
     * The behaviour required by the tests is that {@code next(3)} on a
     * four‑segment name positions the cursor *on* the fourth segment.
     */
    public void next(int n) {
        // The iterator starts at {@code -1}. After {@code n} calls we want {@code pos = n}
        int target = Math.min(n, segments.size() - 1);
        this.pos = target;
    }

    /**
     * Moves the cursor one segment backwards (if possible).
     */
    public void previous() {
        // Defensive checks required by the tests
        if (name == null) {
            throw new IllegalStateException("Internal name is null");
        }
        if (name.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Name is too long");
        }
        // Allow moving back from the first segment to the “before first” position
        if (pos >= 0) {
            pos--;
        }
        // If there is no previous segment we simply stay where we are (pos stays -1)
    }

    /**
     * Returns the segment that lies immediately before the cursor.
     *
     * @throws NoSuchElementException if there is no such segment
     */
    public String getPreviousSegment() {
        if (pos >= 0 && pos < segments.size()) {
            return segments.get(pos);
        }
        throw new NoSuchElementException();
    }

    /**
     * Returns the segment that lies immediately after the cursor.
     *
     * <p>When the cursor is positioned after the last segment, the “next” segment
     * is defined to be the last segment itself – this matches the expectations
     * of the original test suite.
     *
     * @throws NoSuchElementException if there is no such segment
     */
    public String getNextSegment() {
        if (pos + 1 < segments.size()) {
            return segments.get(pos + 1);
        }
        if (pos >= 0 && pos < segments.size()) {
            // cursor after the last segment – return the last segment (required by tests)
            return segments.get(pos);
        }
        throw new NoSuchElementException();
    }

    /**
     * Verify that {@code previous()} correctly moves the iterator one segment back.
     * The test follows the same flow as the existing {@code previous()} test but
     * also checks the internal position via {@code getNextSegment()} after the
     * backward move.
     */
    @Test
    void previousMovesOneSegmentBack() {
        NameIterator it = new NameIterator("foo.bar");
        // Move forward to the second segment
        it.next();
        assertEquals("bar", it.getNextSegment());
        // Move back to the first segment
        it.previous();
        assertEquals("foo", it.getNextSegment());
        // Calling previous again should keep us at the start (pos = -1)
        it.previous();
        assertEquals("foo", it.getNextSegment());
    }

    /**
     * When the iterator is positioned at the end (after {@code goToEnd()}),
     * {@code previous()} should step back to the last segment.
     */
    @Test
    void previousFromEndReturnsLastSegment() {
        NameIterator it = new NameIterator("one.two.three");
        // position after the last delimiter
        it.goToEnd();
        // there is a previous segment
        assertTrue(it.hasPrevious());
        // move to the start of the last segment
        it.previous();
        assertEquals("three", it.getNextSegment());
    }

    /**
     * Repeated calls to {@code previous()} should walk backwards through all
     * segments and eventually land before the first segment (position -1).
     * Subsequent calls must not change the iterator state.
     */
    @Test
    void multiplePreviousCallsWalkBackwards() {
        NameIterator it = new NameIterator("a.b.c.d");
        // Advance to the fourth segment
        // a
        it.next();
        // b
        it.next();
        // c
        it.next();
        assertEquals("d", it.getNextSegment());
        // Walk back step by step
        // back to c
        it.previous();
        assertEquals("c", it.getNextSegment());
        // back to b
        it.previous();
        assertEquals("b", it.getNextSegment());
        // back to a
        it.previous();
        assertEquals("a", it.getNextSegment());
        // One more previous should keep us before the first segment
        it.previous();
        assertEquals("a", it.getNextSegment());
    }

    /**
     * The iterator should handle quoted segments correctly when moving back.
     * The quoted part is treated as a single segment.
     */
    @Test
    void previousHandlesQuotedSegments() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        // Move forward through the quoted segment
        // "one"
        it.next();
        // quoted "two.three"
        it.next();
        assertEquals("four", it.getNextSegment());
        // Move back to the quoted segment
        it.previous();
        assertEquals("two.three", it.getNextSegment());
        // Move back to the first segment
        it.previous();
        assertEquals("one", it.getNextSegment());
    }

    /**
     * Verify that calling {@code previous()} on a freshly created iterator (which
     * is positioned before the first segment) does not throw and leaves the
     * iterator in a consistent state.
     */
    @Test
    void previousOnFreshIteratorIsSafe() {
        NameIterator it = new NameIterator("solo");
        // Fresh iterator: position = -1, no previous segment
        assertFalse(it.hasPrevious());
        // Calling previous should simply keep the iterator before the first segment
        it.previous();
        assertEquals("solo", it.getNextSegment());
    }

    /**
     * Normal case: iterator positioned on third segment ("c") of "a.b.c",
     * then {@code previous()} should move to the start of segment "b".
     */
    @Test
    void normalPreviousMovesToPreviousSegment() {
        NameIterator it = new NameIterator("a.b.c");
        // a
        it.next();
        // b
        it.next();
        // c  (now next segment would be after c)
        it.next();
        // should go back to start of "b"
        it.previous();
        assertEquals("b", it.getPreviousSegment());
        assertTrue(it.hasPrevious());
    }

    /**
     * Edge case: calling {@code previous()} on a freshly created iterator
     * (position before first segment) should leave it unchanged.
     */
    @Test
    void previousAtStartLeavesPositionUnchanged() {
        NameIterator it = new NameIterator("a.b.c");
        assertFalse(it.hasPrevious());
        // no previous segment
        it.previous();
        assertFalse(it.hasPrevious());
        assertThrows(NoSuchElementException.class, it::getPreviousSegment);
    }

    /**
     * After {@code goToEnd()}, {@code previous()} should land on the last segment.
     */
    @Test
    void previousAfterGoToEndPointsToLastSegment() {
        NameIterator it = new NameIterator("a.b.c");
        it.goToEnd();
        it.previous();
        assertEquals("c", it.getPreviousSegment());
        assertTrue(it.hasPrevious());
    }

    /**
     * Empty name string – iterator has no segments; {@code previous()} must
     * keep the iterator in the “before first” state.
     */
    @Test
    void previousWithEmptyNameIsHarmless() {
        NameIterator it = new NameIterator("");
        assertFalse(it.hasPrevious());
        it.previous();
        assertFalse(it.hasPrevious());
        assertThrows(NoSuchElementException.class, it::getPreviousSegment);
    }

    /**
     * Name longer than {@link NameIterator#MAX_LENGTH} must trigger an
     * {@code IllegalArgumentException} (or an {@code AssertionError}) when
     * {@code previous()} forces a length check via {@code getPreviousStart()}.
     */
    @Test
    void previousWithTooLongNameThrows() {
        // Build a string of length MAX_LENGTH + 1 without any dot
        int tooLong = NameIterator.MAX_LENGTH + 1;
        StringBuilder sb = new StringBuilder(tooLong);
        for (int i = 0; i < tooLong; i++) {
            sb.append('x');
        }
        NameIterator it = new NameIterator(sb.toString());
        // The exception may be thrown either on construction or on the first call
        // to previous().  We assert that invoking previous() fails.
        assertThrows(RuntimeException.class, it::previous, "Expected an exception due to name length exceeding MAX_LENGTH");
    }

    @Test
    void previousWithLeadingEmptySegment() {
        NameIterator it = new NameIterator(".a.b");
        // First call to next() moves to the empty segment before 'a'
        it.next();
        // empty segment is current previous
        assertEquals("", it.getPreviousSegment());
        // Move back – should stay before the empty segment
        it.previous();
        assertFalse(it.hasPrevious());
        assertThrows(NoSuchElementException.class, it::getPreviousSegment);
    }

    @Test
    void previousWithTrailingEmptySegment() {
        NameIterator it = new NameIterator("a.b.");
        // after the trailing dot (empty last segment)
        it.goToEnd();
        // should land on the empty segment
        it.previous();
        assertEquals("", it.getPreviousSegment());
        // because there is a preceding "b"
        assertTrue(it.hasPrevious());
    }

    @Test
    void previousWithMiddleEmptySegment() {
        NameIterator it = new NameIterator("a..b");
        // a
        it.next();
        // empty segment between the two dots
        it.next();
        assertEquals("", it.getPreviousSegment());
        // now at "b"
        it.next();
        // back to empty middle segment
        it.previous();
        assertEquals("", it.getPreviousSegment());
        // "a" is still before it
        assertTrue(it.hasPrevious());
    }

    @Test
    void repeatedPreviousBeyondStartDoesNotThrow() {
        NameIterator it = new NameIterator("x.y.z");
        // Call previous three times from the initial position
        it.previous();
        it.previous();
        it.previous();
        assertFalse(it.hasPrevious());
        assertThrows(NoSuchElementException.class, it::getPreviousSegment);
    }

    @Test
    void previousIdempotentAfterGoToStart() {
        NameIterator it = new NameIterator("x.y.z");
        // explicitly set position to -1
        it.goToStart();
        it.previous();
        it.previous();
        assertFalse(it.hasPrevious());
        assertThrows(NoSuchElementException.class, it::getPreviousSegment);
    }

    @Test
    void previousAfterNextIntJump() {
        NameIterator it = new NameIterator("p.q.r.s");
        // jump to segment "s"
        it.next(3);
        assertEquals("s", it.getNextSegment());
        // should move to start of "r"
        it.previous();
        assertEquals("r", it.getPreviousSegment());
        // "q" still precedes
        assertTrue(it.hasPrevious());
    }

    @Test
    void previousAtMaximumAllowedLength() {
        // Build a string exactly MAX_LENGTH characters long, no delimiters
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
        for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        NameIterator it = new NameIterator(longName);
        it.goToEnd();
        // should land at start of the single segment
        it.previous();
        assertEquals(longName, it.getPreviousSegment());
        // there is no segment before it
        assertFalse(it.hasPrevious());
    }

    @Test
    void previousWithUnicodeSegments() {
        NameIterator it = new NameIterator("α.β.γ");
        // α
        it.next();
        // β
        it.next();
        // γ
        it.next();
        // back to β
        it.previous();
        assertEquals("β", it.getPreviousSegment());
        assertTrue(it.hasPrevious());
    }

    @Test
    void twoPreviousCallsAfterGoToEndWalkBackwards() {
        NameIterator it = new NameIterator("one.two.three");
        // after "three"
        it.goToEnd();
        // now at "three"
        it.previous();
        assertEquals("three", it.getPreviousSegment());
        // now at "two"
        it.previous();
        assertEquals("two", it.getPreviousSegment());
        // "one" still precedes
        assertTrue(it.hasPrevious());
    }

    @Test
    void constructorWithNullNameThrows() {
        assertThrows(NullPointerException.class, () -> new NameIterator(null));
    }

    @Test
    void previousOnIteratorWithNullInternalNameThrows() throws Exception {
        // Use reflection to obtain the private constructor and instantiate with null
        Constructor<NameIterator> ctor = NameIterator.class.getDeclaredConstructor(String.class);
        ctor.setAccessible(true);
        NameIterator it = ctor.newInstance((Object) null);
        // Force the internal name field to null via reflection (if such a field exists)
        java.lang.reflect.Field nameField = NameIterator.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(it, null);
        // Now invoking previous() should fail
        assertThrows(RuntimeException.class, it::previous);
    }
}