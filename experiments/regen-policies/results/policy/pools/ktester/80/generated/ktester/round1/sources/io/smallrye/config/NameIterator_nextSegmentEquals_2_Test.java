package io.smallrye.config;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_nextSegmentEquals_2_Test {

    /**
     * Provides the data for {@link #nextSegmentEquals_Exceptions(String, int, int, Class)}.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the {@code other} string (may be {@code null})</li>
     *   <li>the offset {@code offs}</li>
     *   <li>the length {@code len}</li>
     *   <li>the expected exception type</li>
     * </ul>
     */
    private static Stream<Arguments> exceptionCases() {
        return Stream.of(
                // null other → NullPointerException
                Arguments.of(null, 0, 0, NullPointerException.class),
                // negative offset → StringIndexOutOfBoundsException (charAt will be called with -1)
                Arguments.of("abc", -1, 1, StringIndexOutOfBoundsException.class),
                // offset + length exceeds string length → StringIndexOutOfBoundsException
                Arguments.of("abc", 2, 2, StringIndexOutOfBoundsException.class),
                // length greater than string length (even with offset 0) → StringIndexOutOfBoundsException
                Arguments.of("abc", 0, 5, StringIndexOutOfBoundsException.class)
        );
    }

    @Test
    void nextSegmentEquals_MatchesFirstSegment() {
        NameIterator it = new NameIterator("foo.bar");
        assertTrue(it.nextSegmentEquals("foo", 0, 3));
    }

    @Test
    void nextSegmentEquals_DoesNotMatchFirstSegment() {
        NameIterator it = new NameIterator("foo.bar");
        assertFalse(it.nextSegmentEquals("baz", 0, 3));
    }

    @Test
    void nextSegmentEquals_PartialMatchIsFalse() {
        NameIterator it = new NameIterator("foo.bar");
        // "fo" is a prefix of the first segment but not the whole segment
        assertFalse(it.nextSegmentEquals("fo", 0, 2));
    }

    @Test
    void nextSegmentEquals_EmptySegmentBetweenDots() {
        NameIterator it = new NameIterator("foo..bar");
        // First call checks the first segment ("foo")
        assertTrue(it.nextSegmentEquals("foo", 0, 3));
        // Advance to the empty segment
        it.next();
        assertTrue(it.nextSegmentEquals("", 0, 0));
        // Advance to the last segment
        it.next();
        assertTrue(it.nextSegmentEquals("bar", 0, 3));
    }

    @Test
    void nextSegmentEquals_MatchesSecondSegmentAfterAdvance() {
        NameIterator it = new NameIterator("foo.bar");
        // move to second segment
        it.next();
        assertTrue(it.nextSegmentEquals("bar", 0, 3));
    }

    @Test
    void nextSegmentEquals_QuotedSegmentIsHandledCorrectly() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        // first segment
        assertTrue(it.nextSegmentEquals("one", 0, 3));
        // move to quoted segment
        it.next();
        assertTrue(it.nextSegmentEquals("two.three", 0, 9));
        // move to last segment
        it.next();
        assertTrue(it.nextSegmentEquals("four", 0, 4));
    }

    @Test
    void nextSegmentEquals_WithOffsetAndLength() {
        NameIterator it = new NameIterator("alpha.beta");
        // other string contains a prefix we want to ignore
        String other = "XXbeta";
        // offset 2 points at "beta", length 4
        assertTrue(it.nextSegmentEquals(other, 2, 4));
    }

    @Test
    void nextSegmentEquals_OffsetBeyondStringThrows() {
        NameIterator it = new NameIterator("single");
        String other = "abc";
        // offset that would cause IndexOutOfBounds if the method accessed beyond the string.
        // The method itself does not validate offsets, so we expect an exception from String.charAt.
        assertThrows(StringIndexOutOfBoundsException.class, () -> it.nextSegmentEquals(other, 5, 1));
    }

    @ParameterizedTest(name = "[{index}] other={0}, offs={1}, len={2} → expect {3}")
    @MethodSource("exceptionCases")
    void nextSegmentEquals_Exceptions(String other, int offs, int len,
                                      Class<? extends Throwable> expectedException) {
        NameIterator it = new NameIterator("any.name");
        // The method under test should propagate the exception that occurs inside
        // String.charAt (or a NullPointerException for a null argument).
        assertThrows(expectedException, () -> it.nextSegmentEquals(other, offs, len));
    }
}