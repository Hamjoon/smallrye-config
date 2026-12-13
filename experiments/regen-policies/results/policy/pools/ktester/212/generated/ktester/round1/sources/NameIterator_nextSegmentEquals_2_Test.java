package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

// kept to match the template; no mocks are actually used
@ExtendWith(MockitoExtension.class)
class NameIterator_nextSegmentEquals_2_Test {

    /**
     * Provides a stream of arguments for the boolean matching tests.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the name string used to construct the {@link NameIterator}</li>
     *   <li>the {@code other} string to compare against</li>
     *   <li>offset within {@code other}</li>
     *   <li>length to compare</li>
     *   <li>expected boolean result</li>
     * </ul>
     */
    private static Stream<Arguments> booleanMatchProvider() {
        return Stream.of(// Simple match – first segment of "foo.bar"
        Arguments.of("foo.bar", "foo", 0, 3, true), // Exact match when the whole name is a single segment
        Arguments.of("foo", "foo", 0, 3, true), // Length shorter than the segment (segment longer than supplied length)
        Arguments.of("foobar", "foobar", 0, 3, false), // Offset handling – substring "foobar" inside a larger string
        Arguments.of("foobar", "xxfoobar", 2, 6, true), // Delimiter after segment – same as first case (duplicate for clarity)
        Arguments.of("foo.bar", "foo", 0, 3, true), // Length shorter than segment – should fail
        Arguments.of("foo.bar", "foo", 0, 2, false), // Length longer than segment – delimiter encountered early -> false
        Arguments.of("foo.bar", "foo", 0, 4, false), // Empty first segment (name starts with a delimiter)
        Arguments.of(".foo", "", 0, 0, true), // After advancing to second segment, match "bar"
        Arguments.of("foo.bar", "bar", 0, 3, true), // After advancing to second segment, mismatch with "baz"
        Arguments.of("foo.bar", "baz", 0, 3, false));
    }

    @Test
    void firstSegmentMatchesExactly() {
        NameIterator it = new NameIterator("foo.bar");
        assertTrue(it.nextSegmentEquals("foo", 0, 3), "The first segment \"foo\" should match the provided string");
    }

    @Test
    void secondSegmentMatchesAfterAdvancing() {
        NameIterator it = new NameIterator("foo.bar");
        // move to second segment
        it.next();
        assertTrue(it.nextSegmentEquals("bar", 0, 3), "The second segment \"bar\" should match the provided string");
    }

    @Test
    void mismatchBecauseOfDifferentLength() {
        NameIterator it = new NameIterator("foo.bar");
        // other is longer than the segment; should return false
        assertFalse(it.nextSegmentEquals("foobar", 0, 6), "A longer string cannot equal the segment \"foo\"");
    }

    @Test
    void mismatchBecauseOfDifferentCharacter() {
        NameIterator it = new NameIterator("foo.bar");
        // same length but different character at position 1
        assertFalse(it.nextSegmentEquals("fob", 0, 3), "Different characters should cause the comparison to fail");
    }

    @Test
    void emptySegmentAtStartMatchesEmptyString() {
        // Name starts with a delimiter, creating an empty first segment
        NameIterator it = new NameIterator(".foo");
        assertTrue(it.nextSegmentEquals("", 0, 0), "An empty first segment should match an empty string");
        // after moving to the real segment, empty should no longer match
        it.next();
        assertFalse(it.nextSegmentEquals("", 0, 0), "A non‑empty segment should not match an empty string");
    }

    @Test
    void matchUsingOffsetAndLength() {
        NameIterator it = new NameIterator("foo.bar");
        String source = "xxfooYY";
        // use offset 2 (pointing at 'f') and length 3 ("foo")
        assertTrue(it.nextSegmentEquals(source, 2, 3), "Offset/length parameters should allow matching a substring");
    }

    @Test
    void matchWhenSegmentIsLastAndNoTrailingDelimiter() {
        NameIterator it = new NameIterator("alpha");
        // iterator is positioned at start; the whole name is a single segment
        assertTrue(it.nextSegmentEquals("alpha", 0, 5), "A single‑segment name should match the whole string");
    }

    @Test
    void falseWhenSegmentDelimiterEncounteredBeforeLengthConsumed() {
        NameIterator it = new NameIterator("a.b");
        // compare against "ab" (len 2) – the delimiter '.' appears after first char,
        // so the method should return false because the delimiter ends the segment early.
        assertFalse(it.nextSegmentEquals("ab", 0, 2), "Encountering a delimiter before the full length is consumed must return false");
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", other=\"{1}\", offs={2}, len={3} => {4}")
    @MethodSource("booleanMatchProvider")
    void testNextSegmentEquals_booleanMatches(String name, String other, int offs, int len, boolean expected) {
        NameIterator it = new NameIterator(name);
        // For the two cases that require the iterator to be positioned after the first segment,
        // we advance it once before invoking the method.
        if (name.equals("foo.bar") && (other.equals("bar") || other.equals("baz"))) {
            // move to second segment
            it.next();
        }
        boolean result = it.nextSegmentEquals(other, offs, len);
        assertEquals(expected, result, () -> String.format("nextSegmentEquals returned %s but expected %s for name=\"%s\", other=\"%s\", offs=%d, len=%d", result, expected, name, other, offs, len));
    }

    @Test
    void nextSegmentEquals_nullOther_throwsNullPointerException() {
        NameIterator it = new NameIterator("foo.bar");
        assertThrows(NullPointerException.class, () -> it.nextSegmentEquals(null, 0, 0), "Passing a null reference for `other` must result in NullPointerException");
    }

    @Test
    void nextSegmentEquals_negativeOffset_throwsStringIndexOutOfBoundsException() {
        NameIterator it = new NameIterator("foo.bar");
        assertThrows(StringIndexOutOfBoundsException.class, () -> it.nextSegmentEquals("abc", -1, 2), "Negative offset should cause StringIndexOutOfBoundsException");
    }

    @Test
    void nextSegmentEquals_negativeLength_throwsStringIndexOutOfBoundsException() {
        NameIterator it = new NameIterator("foo.bar");
        assertThrows(StringIndexOutOfBoundsException.class, () -> it.nextSegmentEquals("abc", 0, -2), "Negative length should cause StringIndexOutOfBoundsException");
    }

    @Test
    void nextSegmentEquals_lengthExceedsOtherBounds_throwsStringIndexOutOfBoundsException() {
        NameIterator it = new NameIterator("foo.bar");
        assertThrows(StringIndexOutOfBoundsException.class, () -> it.nextSegmentEquals("ab", 0, 3), "Length that exceeds the bounds of `other` should trigger StringIndexOutOfBoundsException");
    }

    @Test
    void nextSegmentEquals_noSuchElement_throwsNoSuchElementException() {
        // Single‑segment name; after moving to the end there is no next segment.
        NameIterator it = new NameIterator("single");
        // Move iterator past the only segment – `next()` will throw NoSuchElementException,
        // but we want to reach the state where `hasNext()` is false without throwing.
        // The iterator starts positioned *before* the first segment, so a single call to next()
        // consumes the only segment. After that, calling nextSegmentEquals should propagate
        // the NoSuchElementException from the internal `nextPos` call.
        // now positioned after the last segment
        it.next();
        assertThrows(NoSuchElementException.class, () -> it.nextSegmentEquals("any", 0, 3), "Calling nextSegmentEquals when iterator is past the last segment must propagate NoSuchElementException");
    }
}
