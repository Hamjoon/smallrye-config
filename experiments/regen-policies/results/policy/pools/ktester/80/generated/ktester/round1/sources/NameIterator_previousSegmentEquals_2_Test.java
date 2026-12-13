package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NameIterator_previousSegmentEquals_2_Test {

    private NameIterator iterator;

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

    private static Stream<Arguments> matchingPreviousSegmentProvider() {
        return Stream.of(// simple exact match
        Arguments.of("bar", 0, 3), // match when the name ends with "qux" (previous segment is "qux")
        Arguments.of("qux", 0, 3));
    }

    @Test
    void previousSegmentEqualsFullSegmentMatches() {
        // iterator positioned at the end of the name, so the previous segment is "baz"
        iterator = new NameIterator("foo.bar.baz", true);
        assertTrue(iterator.previousSegmentEquals("baz", 0, 3), "The previous segment should match the whole string \"baz\"");
    }

    @Test
    void previousSegmentEqualsFullSegmentDoesNotMatch() {
        iterator = new NameIterator("foo.bar.baz", true);
        assertFalse(iterator.previousSegmentEquals("qux", 0, 3), "The previous segment \"baz\" must not match \"qux\"");
    }

    @Test
    void previousSegmentEqualsWithOffsetAndLength() {
        // The previous segment is "baz". We embed it inside a larger string and use offset/len.
        iterator = new NameIterator("foo.bar.baz", true);
        String other = "xxbazzz";
        // "baz" starts at offset 2 and has length 3
        assertTrue(iterator.previousSegmentEquals(other, 2, 3), "The method should correctly compare using offset/length");
    }

    @Test
    void previousSegmentEqualsFirstSegmentAfterNext() {
        // After calling next() the iterator is positioned after the first segment ("foo").
        iterator = new NameIterator("foo.bar");
        // move to the second segment ("bar")
        iterator.next();
        // Now the previous segment is the first one ("foo")
        assertTrue(iterator.previousSegmentEquals("foo", 0, 3), "After moving to the second segment, the previous segment should be \"foo\"");
    }

    @Test
    void previousSegmentEqualsWhenNoPreviousSegment() {
        // Iterator is at the start of the name; there is no previous segment.
        iterator = new NameIterator("foo.bar");
        assertFalse(iterator.previousSegmentEquals("foo", 0, 3), "When the iterator is at the beginning, there is no previous segment to compare");
    }

    @ParameterizedTest(name = "{index} => other={0}, offs={1}, len={2}")
    @MethodSource("matchingPreviousSegmentProvider")
    void previousSegmentEquals_Matching(String other, int offs, int len) {
        // iterator positioned at the end of the name so the previous segment is "bar"
        iterator = new NameIterator("foo.bar", true);
        assertTrue(iterator.previousSegmentEquals(other, offs, len), () -> "Expected previous segment to match \"" + other.substring(offs, offs + len) + "\"");
    }

    @Test
    void previousSegmentEquals_OtherLongerThanSegment() {
        // iterator positioned at the end of "foo.bar"
        iterator = new NameIterator("foo.bar", true);
        assertFalse(iterator.previousSegmentEquals("foobar", 0, 6), "A longer 'other' string must not match the shorter previous segment \"bar\"");
    }

    @Test
    void previousSegmentEquals_OtherShorterThanSegment() {
        iterator = new NameIterator("foo.bar", true);
        assertFalse(iterator.previousSegmentEquals("ba", 0, 2), "A shorter 'other' string must not match the previous segment \"bar\"");
    }

    @Test
    void previousSegmentEquals_SingleSegmentName() {
        // single‑segment name, iterator positioned at the end
        iterator = new NameIterator("single", true);
        assertTrue(iterator.previousSegmentEquals("single", 0, 6), "When the name consists of a single segment the whole name is considered the previous segment");
    }

    @Test
    void previousSegmentEquals_EmptyOtherString() {
        iterator = new NameIterator("foo.bar", true);
        assertFalse(iterator.previousSegmentEquals("", 0, 0), "An empty 'other' string cannot match a non‑empty previous segment");
    }

    @Test
    void previousSegmentEquals_OffsetInsideLargerString() {
        iterator = new NameIterator("foo.bar", true);
        String other = "xxbarzz";
        // "bar" starts at offset 2, length 3
        assertTrue(iterator.previousSegmentEquals(other, 2, 3), "Method must honour offset/length and correctly compare the substring \"bar\"");
    }

    @Test
    void previousSegmentEquals_OffsetOutOfBounds() {
        iterator = new NameIterator("foo.bar", true);
        String other = "abc";
        // offset 5 is beyond the string length -> StringIndexOutOfBoundsException
        assertThrows(StringIndexOutOfBoundsException.class, () -> iterator.previousSegmentEquals(other, 5, 1), "Accessing other.charAt with an offset beyond the string length must throw");
    }

    @Test
    void previousSegmentEquals_NegativeLength() {
        iterator = new NameIterator("foo.bar", true);
        String other = "abc";
        // The API contract states that a negative length is illegal.
        assertThrows(IllegalArgumentException.class, () -> iterator.previousSegmentEquals(other, 0, -1), "Negative length should cause IllegalArgumentException");
    }

    @Test
    void previousSegmentEquals_NullOtherString() {
        iterator = new NameIterator("foo.bar", true);
        assertThrows(NullPointerException.class, () -> iterator.previousSegmentEquals(null, 0, 0), "Passing a null reference for 'other' must result in NullPointerException");
    }

    @Test
    void previousSegmentEquals_NegativeOffset() {
        iterator = new NameIterator("foo.bar", true);
        String other = "abc";
        // Negative offset leads to a negative index inside charAt -> StringIndexOutOfBoundsException
        assertThrows(StringIndexOutOfBoundsException.class, () -> iterator.previousSegmentEquals(other, -1, 1), "Negative offset should cause StringIndexOutOfBoundsException");
    }

    @Test
    void previousSegmentEquals_NoPreviousSegment() {
        // default constructor positions iterator at the first segment (i.e. no previous segment)
        iterator = new NameIterator("foo.bar");
        assertFalse(iterator.previousSegmentEquals("foo", 0, 3), "When iterator is at the beginning there is no previous segment to compare");
    }

    @Test
    void previousSegmentEquals_FirstSegmentAfterNext() {
        iterator = new NameIterator("foo.bar");
        // move to second segment ("bar")
        iterator.next();
        assertTrue(iterator.previousSegmentEquals("foo", 0, 3), "After moving to the second segment, the previous segment should be \"foo\"");
    }
}
