package io.smallrye.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_nextSegmentEquals_Test {

    /**
     * Provides basic matching test data.
     */
    private static Stream<Arguments> basicMatchingProvider() {
        return Stream.of(
                Arguments.of("foo", true),   // matches first segment
                Arguments.of("baz", false)   // does not match first segment
        );
    }

    /**
     * Provides test data after the iterator has been advanced once.
     */
    private static Stream<Arguments> afterAdvanceProvider() {
        return Stream.of(
                Arguments.of("bar", true),   // matches second segment
                Arguments.of("foo", false)   // does not match second segment
        );
    }

    @Test
    void simpleMatchAtStart() {
        NameIterator it = new NameIterator("foo.bar");
        assertTrue(it.nextSegmentEquals("foo"), "The first segment should match \"foo\"");
        // the iterator must not have moved
        assertEquals("foo", it.getNextSegment(),
                "Calling nextSegmentEquals must not advance the iterator");
    }

    @Test
    void simpleMatchAfterAdvance() {
        NameIterator it = new NameIterator("foo.bar");
        // move to the second segment
        it.next();
        assertTrue(it.nextSegmentEquals("bar"),
                "After advancing, the next segment should match \"bar\"");
    }

    @Test
    void mismatchReturnsFalse() {
        NameIterator it = new NameIterator("alpha.beta");
        assertFalse(it.nextSegmentEquals("gamma"),
                "The first segment does not equal \"gamma\"");
        // advance to second segment
        it.next();
        assertFalse(it.nextSegmentEquals("delta"),
                "The second segment does not equal \"delta\"");
    }

    @Test
    void singleSegmentName() {
        NameIterator it = new NameIterator("lonely");
        assertTrue(it.nextSegmentEquals("lonely"),
                "A single‑segment name should match the whole string");
        // after calling next() there is no further segment
        it.next();
        assertFalse(it.hasNext(),
                "There should be no further segment after the only one");
        assertFalse(it.nextSegmentEquals("anything"),
                "When no segment is available the method must return false");
    }

    @Test
    void quotedSegmentIsHandledCorrectly() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        // first segment
        assertTrue(it.nextSegmentEquals("one"));
        // second segment (quoted, dot inside quotes)
        it.next();
        assertTrue(it.nextSegmentEquals("two.three"),
                "Quoted segment should be returned without the surrounding quotes");
        // third segment
        it.next();
        assertTrue(it.nextSegmentEquals("four"));
    }

    @Test
    void nullArgumentThrowsNPE() {
        NameIterator it = new NameIterator("any.name");
        assertThrows(NullPointerException.class,
                () -> it.nextSegmentEquals(null),
                "Passing null should result in a NullPointerException");
    }

    @Test
    void emptyStringArgument() {
        NameIterator it = new NameIterator("empty..segment");
        // first segment is "empty"
        assertTrue(it.nextSegmentEquals("empty"));
        // advance to the empty segment between the two dots
        it.next();
        assertTrue(it.nextSegmentEquals(""),
                "An empty segment (two consecutive delimiters) should match an empty string");
    }

    // ---------- basic matching ----------
    @ParameterizedTest(name = "[{index}] other=''{0}'' → expected={1}")
    @MethodSource("basicMatchingProvider")
    void nextSegmentEquals_basicMatching(String other, boolean expected) {
        NameIterator it = new NameIterator("foo.bar");
        assertEquals(expected, it.nextSegmentEquals(other),
                "Basic matching failed for other='" + other + "'");
        // Ensure iterator state is unchanged
        assertEquals("foo", it.getNextSegment(),
                "Iterator must not advance after nextSegmentEquals");
    }

    // ---------- null argument ----------
    @Test
    void nextSegmentEquals_nullArgument() {
        NameIterator it = new NameIterator("any.name");
        assertThrows(NullPointerException.class,
                () -> it.nextSegmentEquals(null),
                "Calling with null must throw NullPointerException");
    }

    // ---------- empty string does not match non‑empty segment ----------
    @Test
    void nextSegmentEquals_emptyStringDoesNotMatchNonEmpty() {
        NameIterator it = new NameIterator("foo.bar");
        assertFalse(it.nextSegmentEquals(""),
                "Empty string should not match a non‑empty segment");
    }

    // ---------- empty string matches empty segment ----------
    @Test
    void nextSegmentEquals_emptyStringMatchesEmptySegment() {
        // leading dot -> empty first segment
        NameIterator it = new NameIterator(".bar");
        assertTrue(it.nextSegmentEquals(""),
                "Empty string must match the leading empty segment");
    }

    // ---------- after advancing iterator ----------
    @ParameterizedTest(name = "[{index}] after next() other=''{0}'' → expected={1}")
    @MethodSource("afterAdvanceProvider")
    void nextSegmentEquals_afterAdvance(String other, boolean expected) {
        NameIterator it = new NameIterator("foo.bar");
        // move to second segment
        it.next();
        assertEquals(expected, it.nextSegmentEquals(other),
                "After advancing, comparison failed for other='" + other + "'");
    }

    // ---------- at end of name ----------
    @Test
    void nextSegmentEquals_atEndOfName() {
        NameIterator it = new NameIterator("foo.bar");
        // position after the last segment
        it.goToEnd();
        assertFalse(it.nextSegmentEquals("anything"),
                "When iterator is at the end, method must return false");
    }

    // ---------- segment with special characters ----------
    @Test
    void nextSegmentEquals_specialCharacters() {
        NameIterator it = new NameIterator("foo-bar_123.baz");
        assertTrue(it.nextSegmentEquals("foo-bar_123"),
                "Segment containing hyphen and underscore must match exactly");
    }

    // ---------- case sensitivity ----------
    @Test
    void nextSegmentEquals_caseSensitivity() {
        NameIterator it = new NameIterator("foo.bar");
        assertFalse(it.nextSegmentEquals("Foo"),
                "Comparison must be case‑sensitive");
    }

    // ---------- segment length exceeds MAX_LENGTH ----------
    @Test
    void nextSegmentEquals_exceedsMaxLength() {
        // Build a string longer than the allowed maximum
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        String tooLong = sb.toString();
        NameIterator it = new NameIterator("dummy");
        // The contract expects an IllegalArgumentException
        assertThrows(IllegalArgumentException.class,
                () -> it.nextSegmentEquals(tooLong),
                "String longer than MAX_LENGTH must cause IllegalArgumentException");
    }
}