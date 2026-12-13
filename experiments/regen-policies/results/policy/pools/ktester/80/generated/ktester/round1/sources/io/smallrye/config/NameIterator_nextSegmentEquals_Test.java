package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
// <-- added import
import java.util.NoSuchElementException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NameIterator_nextSegmentEquals_Test {

    static Stream<Arguments> equalityCases() {
        return Stream.of(Arguments.of("first segment matches", "foo.bar", "foo", true), Arguments.of("first segment matches with quotes", "\"a.b\".c", "a.b", true));
    }

    static Stream<Arguments> inequalityCases() {
        return Stream.of(Arguments.of("different first segment", "foo.bar", "baz", false), Arguments.of("other longer than segment", "short.longer", "shorter", false));
    }

    static Stream<Arguments> exceptionCases() {
        return Stream.of(// No next segment – iterator over empty string
        Arguments.of("no segment", "", "anything", NoSuchElementException.class));
    }

    static Stream<Arguments> argumentValidationCases() {
        return Stream.of(// negative offset
        Arguments.of("negative offset", "foo.bar", "foo", -1, 2, IndexOutOfBoundsException.class), // length exceeds string
        Arguments.of("length too large", "foo.bar", "foo", 0, 10, IndexOutOfBoundsException.class));
    }

    @Test
    void nextSegmentEqualsMatchesFirstSegment() {
        NameIterator it = new NameIterator("foo.bar");
        assertTrue(it.nextSegmentEquals("foo"));
        // iterator state must stay at the start
        assertEquals("foo", it.getNextSegment());
    }

    @Test
    void nextSegmentEqualsMatchesSecondSegmentAfterAdvance() {
        NameIterator it = new NameIterator("foo.bar");
        // move to second segment
        it.next();
        assertTrue(it.nextSegmentEquals("bar"));
        // iterator should still be positioned before "bar"
        assertEquals("bar", it.getNextSegment());
    }

    @Test
    void nextSegmentEqualsReturnsFalseWhenDifferent() {
        NameIterator it = new NameIterator("alpha.beta");
        assertFalse(it.nextSegmentEquals("gamma"));
        // state unchanged
        assertEquals("alpha", it.getNextSegment());
    }

    @Test
    void nextSegmentEqualsReturnsFalseWhenOtherIsLongerThanSegment() {
        NameIterator it = new NameIterator("short.longer");
        // first segment is "short", other is "shorter" (longer)
        assertFalse(it.nextSegmentEquals("shorter"));
        // iterator still points to the first segment
        assertEquals("short", it.getNextSegment());
    }

    @Test
    void nextSegmentEqualsReturnsFalseWhenOtherIsEmpty() {
        NameIterator it = new NameIterator("nonempty");
        assertFalse(it.nextSegmentEquals(""));
        assertEquals("nonempty", it.getNextSegment());
    }

    @Test
    void nextSegmentEqualsThrowsNPEWhenOtherIsNull() {
        NameIterator it = new NameIterator("any");
        assertThrows(NullPointerException.class, () -> it.nextSegmentEquals(null));
    }

    @Test
    void nextSegmentEqualsDoesNotAdvanceIterator() {
        NameIterator it = new NameIterator("a.b.c");
        // assuming getPosition() exists
        int initialPos = it.getPosition();
        it.nextSegmentEquals("a");
        assertEquals(initialPos, it.getPosition(), "Iterator position must not change after nextSegmentEquals");
        assertEquals("a", it.getNextSegment());
    }

    @Test
    void nextSegmentEqualsWorksWithQuotedSegment() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        assertTrue(it.nextSegmentEquals("one"));
        // move to quoted segment
        it.next();
        assertTrue(it.nextSegmentEquals("two.three"));
        // move to last segment
        it.next();
        assertTrue(it.nextSegmentEquals("four"));
    }

    // ---------- Equality Cases ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("equalityCases")
    void equalityCases(String description, String iteratorName, String other, boolean expected) {
        NameIterator it = new NameIterator(iteratorName);
        assertEquals(expected, it.nextSegmentEquals(other), () -> "Failed equality case: " + description);
        // verify iterator did not move
        assertEquals(iteratorName.split("\\.")[0], it.getNextSegment(), "Iterator must stay on the original segment after nextSegmentEquals");
    }

    // ---------- Inequality Cases ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("inequalityCases")
    void inequalityCases(String description, String iteratorName, String other, boolean expected) {
        NameIterator it = new NameIterator(iteratorName);
        assertEquals(expected, it.nextSegmentEquals(other), () -> "Failed inequality case: " + description);
        // iterator must stay on the original segment
        assertEquals(iteratorName.split("\\.")[0], it.getNextSegment(), "Iterator must stay on the original segment after nextSegmentEquals");
    }

    // ---------- Exception Cases ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionCases")
    void exceptionCases(String description, String iteratorName, String other, Class<? extends Throwable> expectedException) {
        NameIterator it = new NameIterator(iteratorName);
        Throwable thrown = assertThrows(expectedException, () -> it.nextSegmentEquals(other), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
        // For NoSuchElementException we also verify that the iterator really has no next segment
        if (expectedException == NoSuchElementException.class) {
            assertFalse(it.hasNext(), "Iterator should report no next segment");
        }
    }

    // ---------- Argument Validation Cases (Overloaded Method) ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("argumentValidationCases")
    void argumentValidationCases(String description, String iteratorName, String other, int offs, int len, Class<? extends Throwable> expectedException) {
        NameIterator it = new NameIterator(iteratorName);
        assertThrows(expectedException, () -> it.nextSegmentEquals(other, offs, len), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}
