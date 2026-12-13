package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_getPreviousSegment_Test {

    /* --------------------------------------------------------------------- */
    /*  Argument providers for parameterized tests                           */
    /* --------------------------------------------------------------------- */

    static Stream<Arguments> basicDelimiterProvider() {
        return Stream.of(
                Arguments.of("segment", "segment"),
                Arguments.of("first.second", "second"),
                Arguments.of("first.second.third", "third"));
    }

    static Stream<Arguments> consecutiveDelimitersProvider() {
        return Stream.of(
                Arguments.of("a..b", "b"),
                Arguments.of("a..", ""));
    }

    static Stream<Arguments> leadingDelimiterProvider() {
        return Stream.of(
                Arguments.of(".start", "start"),
                Arguments.of(".", ""));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests                                                               */
    /* --------------------------------------------------------------------- */

    @Test
    void getPreviousSegmentAfterNext() {
        NameIterator it = new NameIterator("foo.bar");
        // move to first segment ("foo")
        assertEquals("foo", it.getNextSegment());
        // now the iterator is positioned after the first segment.
        // The previous segment should be "foo".
        assertEquals("foo", it.getPreviousSegment());
        // calling it again must return the same value and must not move the iterator
        assertEquals("foo", it.getPreviousSegment());
        // the next segment is still the second one
        assertEquals("bar", it.getNextSegment());
    }

    @Test
    void getPreviousSegmentWhenStartedAtEnd() {
        NameIterator it = new NameIterator("alpha.beta.gamma", true);
        // iterator is at the end, so previous segment should be the last one
        assertEquals("gamma", it.getPreviousSegment());
        // subsequent calls must be idempotent
        assertEquals("gamma", it.getPreviousSegment());
        // moving backwards once should now point to "beta"
        it.previous();
        assertEquals("beta", it.getPreviousSegment());
    }

    @Test
    void getPreviousSegmentWithQuotedSegment() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        // first segment
        assertEquals("one", it.getNextSegment());
        // move to the quoted segment (the iterator is now positioned after it)
        it.next();
        assertEquals("two.three", it.getPreviousSegment());
        // ensure the iterator state has not changed
        assertEquals("four", it.getNextSegment());
    }

    @Test
    void getPreviousSegmentIdempotentWithoutStateChange() {
        NameIterator it = new NameIterator("a.b.c");
        // now after "a"
        it.next();
        // should be "a"
        String prev = it.getPreviousSegment();
        for (int i = 0; i < 5; i++) {
            assertEquals(prev, it.getPreviousSegment(),
                    "Repeated calls must return the same value");
        }
        // iterator should still be able to move forward correctly
        assertEquals("b", it.getNextSegment());
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'' → expected=''{1}''")
    @MethodSource("basicDelimiterProvider")
    void getPreviousSegmentBasicDelimiter(String name, String expected) {
        NameIterator it = new NameIterator(name);
        // position after the last character
        it.goToEnd();
        assertEquals(expected, it.getPreviousSegment(),
                () -> "Previous segment of '" + name + "' should be '" + expected + "'");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'' → expected=''{1}''")
    @MethodSource("consecutiveDelimitersProvider")
    void getPreviousSegmentConsecutiveDelimiters(String name, String expected) {
        NameIterator it = new NameIterator(name);
        it.goToEnd();
        assertEquals(expected, it.getPreviousSegment(),
                () -> "Previous segment of '" + name + "' should be '" + expected + "'");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'' → expected=''{1}''")
    @MethodSource("leadingDelimiterProvider")
    void getPreviousSegmentLeadingDelimiter(String name, String expected) {
        NameIterator it = new NameIterator(name);
        it.goToEnd();
        assertEquals(expected, it.getPreviousSegment(),
                () -> "Previous segment of '" + name + "' should be '" + expected + "'");
    }

    @Test
    void getPreviousSegmentTrailingDelimiter() {
        NameIterator it = new NameIterator("end.");
        it.goToEnd();
        assertEquals("", it.getPreviousSegment(),
                "Previous segment of a name ending with a delimiter must be empty");
    }

    @Test
    void getPreviousSegmentNoPreviousThrows() {
        NameIterator it = new NameIterator("single");
        // explicitly at the beginning
        it.goToStart();
        assertThrows(NoSuchElementException.class, it::getPreviousSegment,
                "Calling getPreviousSegment() at the start of a single‑segment name must throw NoSuchElementException");
    }

    @Test
    void getPreviousSegmentEmptyNameThrows() {
        NameIterator it = new NameIterator("");
        // end == start for an empty name
        it.goToEnd();
        assertThrows(NoSuchElementException.class, it::getPreviousSegment,
                "Empty name should cause NoSuchElementException when getPreviousSegment() is invoked");
    }

    @Test
    void getPreviousSegmentMaximumLength() {
        // Build a string of exactly MAX_LENGTH 'A's
        String max = "A".repeat(NameIterator.MAX_LENGTH);
        NameIterator it = new NameIterator(max);
        it.goToEnd();
        assertEquals(max, it.getPreviousSegment(),
                "Name of length MAX_LENGTH should be returned unchanged");
    }

    @Test
    void getPreviousSegmentExceedsMaximumLengthThrows() {
        // Build a string of MAX_LENGTH + 1 characters
        String tooLong = "A".repeat(NameIterator.MAX_LENGTH + 1);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            NameIterator it = new NameIterator(tooLong);
            // force any lazy validation
            it.goToEnd();
            it.getPreviousSegment();
        }, "Name longer than MAX_LENGTH must cause IllegalArgumentException");
        // Verify that the message mentions a length constraint
        assertTrue(thrown.getMessage().contains("MAX_LENGTH") || thrown.getMessage().contains("length"),
                "Exception message should indicate a length violation");
    }
}