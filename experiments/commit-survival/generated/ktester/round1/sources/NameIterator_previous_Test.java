package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.NoSuchElementException;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class NameIterator_previous_Test {

    // Example of a parameterized source for future extensions
    static Stream<String> emptySegmentNames() {
        return Stream.of(".a.b", "a.b.", "a..b");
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
