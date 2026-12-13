package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

// No mocks are actually required, but kept as per template
@ExtendWith(MockitoExtension.class)
class NameIterator_previousSegmentEquals_Test {

    /**
     * Provides basic true/false scenarios for {@code previousSegmentEquals(String)}.
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// iterator positioned after the first segment "segment"
        Arguments.of("segment", true, "The previous segment is \"segment\" – should return true"), Arguments.of("different", false, "The previous segment is \"segment\" – different string should return false"), Arguments.of("", false, "Empty string can never equal a non‑empty previous segment"));
    }

    /**
     * Successful comparisons using the overload with offset and length.
     */
    private static Stream<Arguments> offsetLengthSuccessProvider() {
        return Stream.of(// previous segment will be "first"
        Arguments.of("first.segment2", 0, 5, true, "Substring \"first\" (offs=0,len=5) matches previous segment \"first\""), // mismatch case – previous segment is "first", substring is "segment"
        Arguments.of("first.segment2", 6, 7, false, "Substring \"segment\" (offs=6,len=7) does not match previous segment \"first\""));
    }

    /**
     * Cases that must throw {@link IllegalArgumentException} because the offset/length
     * parameters are illegal.
     */
    private static Stream<Arguments> offsetLengthExceptionProvider() {
        return Stream.of(// length exceeds string length
        Arguments.of("abc", 1, 5, IllegalArgumentException.class, "Length 5 exceeds the end of \"abc\" – should throw IAE"), // negative offset
        Arguments.of("abc", -1, 2, IllegalArgumentException.class, "Negative offset – should throw IAE"), // negative length
        Arguments.of("abc", 0, -2, IllegalArgumentException.class, "Negative length – should throw IAE"));
    }

    @Test
    void previousSegmentEqualsWhenAtStartShouldReturnFalse() {
        NameIterator it = new NameIterator("foo.bar");
        // iterator is positioned before the first segment (pos == -1)
        assertFalse(it.previousSegmentEquals("foo"), "There is no previous segment at the start, so the method should return false");
    }

    @Test
    void previousSegmentEqualsAfterOneNextShouldMatchFirstSegment() {
        NameIterator it = new NameIterator("foo.bar");
        // move past first segment ("foo")
        it.next();
        assertTrue(it.previousSegmentEquals("foo"), "After moving once, the previous segment should be \"foo\"");
    }

    @Test
    void previousSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        // now previous segment is "alpha"
        it.next();
        // compare only the first three characters of "alphabet"
        assertTrue(it.previousSegmentEquals("alphabet", 0, 3), "Only the first three characters of the supplied string should be compared");
    }

    @Test
    void previousSegmentEqualsWhenNotMatchingShouldReturnFalse() {
        NameIterator it = new NameIterator("foo.bar");
        // previous segment = "foo"
        it.next();
        assertFalse(it.previousSegmentEquals("bar"), "The previous segment is \"foo\", not \"bar\"");
    }

    @Test
    void previousSegmentEqualsWithQuotedSegment() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        // Move to the quoted segment
        // now at dot after "one"
        it.next();
        // now at dot after "\"two.three\""
        it.next();
        // The previous segment should be the quoted value without the surrounding quotes
        assertTrue(it.previousSegmentEquals("two.three"), "The quoted segment should be returned without the surrounding quotes");
    }

    @Test
    void previousSegmentEqualsWithNullArgumentShouldThrowNPE() {
        NameIterator it = new NameIterator("foo.bar");
        // make sure there is a previous segment
        it.next();
        assertThrows(NullPointerException.class, () -> it.previousSegmentEquals(null), "Passing a null argument should result in a NullPointerException");
    }

    @Test
    void previousSegmentEqualsWhenNoPreviousSegmentAndOffsetShouldReturnFalse() {
        NameIterator it = new NameIterator("single");
        // No call to next(), therefore no previous segment exists
        assertFalse(it.previousSegmentEquals("single", 0, 6), "With no previous segment, the method must return false even when offsets are supplied");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicFunctionalityProvider")
    void testPreviousSegmentEqualsBasic(String other, boolean expected, String description) {
        // Name contains two segments; after one {@code next()} the previous segment is "segment".
        NameIterator it = new NameIterator("segment.other");
        // move past the first segment
        it.next();
        assertEquals(expected, it.previousSegmentEquals(other), description);
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("offsetLengthSuccessProvider")
    void testPreviousSegmentEqualsOffsetLengthSuccess(String other, int offs, int len, boolean expected, String description) {
        NameIterator it = new NameIterator("first.segment2");
        // now previous segment = "first"
        it.next();
        assertEquals(expected, it.previousSegmentEquals(other, offs, len), description);
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("offsetLengthExceptionProvider")
    void testPreviousSegmentEqualsOffsetLengthExceptions(String other, int offs, int len, Class<? extends Throwable> expectedException, String description) {
        // Use a name where a previous segment definitely exists (e.g., "segment.rest")
        NameIterator it = new NameIterator("segment.rest");
        // previous segment = "segment"
        it.next();
        assertThrows(expectedException, () -> it.previousSegmentEquals(other, offs, len), description);
    }

    @Test
    void testPreviousSegmentEqualsNullArgumentThrowsNPE() {
        NameIterator it = new NameIterator("any.name");
        // ensure a previous segment exists
        it.next();
        assertThrows(NullPointerException.class, () -> it.previousSegmentEquals(null), "Calling previousSegmentEquals(null) must throw NullPointerException");
    }
}
