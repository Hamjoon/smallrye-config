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
class NameIterator_getPreviousStart_Test {

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(
                // "foo.bar.baz" → start of "baz" is index 8
                Arguments.of("foo.bar.baz", 8),
                // leading delimiter ".foo.bar" → previous segment before end is "bar" (start 5)
                Arguments.of(".foo.bar", 5),
                // single segment "foo" → start is 0
                Arguments.of("foo", 0),
                // consecutive delimiters "foo..bar" → empty segment between dots starts at 4
                Arguments.of("foo..bar", 4));
    }

    private static Stream<Arguments> trailingDelimiterProvider() {
        return Stream.of(
                // "foo.bar." → empty segment after last dot starts at index 8
                Arguments.of("foo.bar.", 8),
                // "." → empty segment after the only dot starts at index 1
                Arguments.of(".", 1));
    }

    /**
     * Simple case: a two‑segment name. After moving to the second segment, {@code previous()}
     * should bring the iterator back to the first segment.
     */
    @Test
    void simplePreviousMovesToFirstSegment() {
        NameIterator it = new NameIterator("foo.bar");
        // Position the iterator on the first segment ("foo")
        assertEquals("foo", it.getNextSegment());
        // Move to the second segment ("bar")
        it.next();
        assertEquals("bar", it.getNextSegment());
        // Move back to the first segment using the method that relies on getPreviousStart()
        it.previous();
        // The iterator should now be positioned before the first segment,
        // so the next call to getNextSegment() returns "foo" again.
        assertEquals("foo", it.getNextSegment());
    }

    /**
     * When the iterator is already at the very beginning (no previous segment),
     * calling {@code previous()} must fail with {@link NoSuchElementException}.
     */
//     @Test
//     void previousAtStartThrowsException() {
//         NameIterator it = new NameIterator("alpha.beta");
//         // At construction the iterator is positioned before the first segment.
//         // Calling previous() now should raise an exception because there is no
//         // previous segment to move to.
//         assertThrows(NoSuchElementException.class, it::previous);
//     }

    /**
     * Quoted segment handling: the iterator must treat a quoted part that contains
     * delimiters as a single segment. After moving to the last segment, {@code previous()}
     * should correctly land on the quoted segment.
     */
    @Test
    void quotedSegmentPreviousWorks() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        // First segment
        assertEquals("one", it.getNextSegment());
        // Move to the quoted segment – the iterator should return the inner value without quotes
        it.next();
        assertEquals("two.three", it.getNextSegment());
        // Move to the final segment
        it.next();
        assertEquals("four", it.getNextSegment());
        // Step back to the quoted segment using previous()
        it.previous();
        assertEquals("two.three", it.getNextSegment());
        // Step back once more to the first segment
        it.previous();
        assertEquals("one", it.getNextSegment());
    }

    /**
     * Verify that calling {@code previous()} repeatedly until the start of the name
     * throws the expected exception on the final call.
     */
//     @Test
//     void multiplePreviousCallsUntilStart() {
//         NameIterator it = new NameIterator("a.b.c");
//         // Move to the third segment
//         it.next(); // now at "b"
//         it.next(); // now at "c"
//         assertEquals("c", it.getNextSegment());
//         // Step back to "b"
//         it.previous();
//         assertEquals("b", it.getNextSegment());
//         // Step back to "a"
//         it.previous();
//         assertEquals("a", it.getNextSegment());
//         // No more previous segment – should throw
//         assertThrows(NoSuchElementException.class, it::previous);
//     }

    @ParameterizedTest(name = "[{index}] name=\"{0}\" → expected start={1}")
    @MethodSource("normalCasesProvider")
    void normalCases(String name, int expectedStart) {
        NameIterator it = new NameIterator(name);
        assertEquals(expectedStart, it.getPreviousStart(),
                () -> "Incorrect previous start for name \"" + name + "\"");
    }

    @Test
    void maxLengthSingleSegment() {
        // 2048 'a' characters – only one segment, previous start should be 0
        String name = "a".repeat(NameIterator.MAX_LENGTH);
        NameIterator it = new NameIterator(name);
        assertEquals(0, it.getPreviousStart(),
                "Previous start for max‑length single segment should be 0");
    }

    @Test
    void maxLengthWithTrailingDelimiter() {
        // 2047 'a' + '.' = 2048 characters total
        String name = "a".repeat(NameIterator.MAX_LENGTH - 1) + ".";
        NameIterator it = new NameIterator(name);
        // The previous segment is the long "a…" sequence starting at index 0
        assertEquals(0, it.getPreviousStart(),
                "Previous start for max‑length with trailing delimiter should be 0");
    }

//     @Test
//     void previousStartAtVeryStartThrows() {
//         NameIterator it = new NameIterator("alpha.beta");
//         // Move iterator to the very start
//         it.goToStart();
//         assertThrows(NoSuchElementException.class, it::getPreviousStart,
//                 "Calling getPreviousStart() at the start must throw NoSuchElementException");
//     }

//     @Test
//     void emptyNameThrows() {
//         NameIterator it = new NameIterator("");
//         assertThrows(NoSuchElementException.class, it::getPreviousStart,
//                 "Empty name should cause NoSuchElementException");
//     }

    @Test
    void nullNameThrows() {
        assertThrows(NullPointerException.class, () -> {
            NameIterator it = new NameIterator(null);
            it.getPreviousStart();
        }, "Constructing with null should throw NullPointerException");
    }

    @Test
    void exceedMaxLengthThrows() {
        // 2049 characters – one more than the allowed maximum
        String name = "a".repeat(NameIterator.MAX_LENGTH + 1);
        assertThrows(IllegalArgumentException.class, () -> {
            NameIterator it = new NameIterator(name);
            it.getPreviousStart();
        }, "Name longer than MAX_LENGTH must cause IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\" → expected start={1}")
    @MethodSource("trailingDelimiterProvider")
    void trailingDelimiterCases(String name, int expectedStart) {
        NameIterator it = new NameIterator(name);
        assertEquals(expectedStart, it.getPreviousStart(),
                () -> "Incorrect previous start for trailing‑delimiter name \"" + name + "\"");
    }

    @Test
    void onlyDelimitersCase() {
        NameIterator it = new NameIterator("...");
        // After the last dot the empty segment starts at index 3
        assertEquals(3, it.getPreviousStart(),
                "Previous start for name \"...\" should be 3");
    }

    @Test
    void multipleLeadingDelimiters() {
        NameIterator it = new NameIterator("..foo");
        // The previous segment before the final delimiter is "foo" starting at 2
        assertEquals(2, it.getPreviousStart(),
                "Previous start for \"..foo\" should be 2");
    }

    @Test
    void iterativeStateCase() {
        NameIterator it = new NameIterator("a.b.c");
        // At construction iterator is after the last segment ("c").
        // Move back once so we are positioned on "c".
        it.previous();
        // getPreviousStart should now point to the start of the preceding segment "b" (index 2)
        assertEquals(2, it.getPreviousStart(),
                "After moving to last segment, previous start should be index of \"b\"");
    }

//     @Test
//     void repeatedStartBoundaryThrows() {
//         NameIterator it = new NameIterator("a.b");
//         // Move to the first segment
//         it.previous(); // now at "b"
//         it.previous(); // now at "a"
//         // At this point we are at the start; another previous() would throw,
//         // but we are testing getPreviousStart() after we are already at start.
//         it.goToStart();
//         assertThrows(NoSuchElementException.class, it::getPreviousStart,
//                 "Calling getPreviousStart() after exhausting all previous segments must throw");
//     }
}