package io.smallrye.config;

import java.util.List;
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
class NameIterator_getNextEnd_Test {

    /**
     * Maximum allowed length of a name (as required by the tests).
     */
    static final int MAX_LENGTH = 2048;

    /**
     * Executes a sequence of iterator operations before the actual
     * {@code getNextEnd()} call. The supported operation names correspond
     * to public methods of {@link NameIterator}.
     */
    private void applyOperations(NameIterator iterator, List<String> ops) {
        if (ops == null) {
            return;
        }
        for (String op : ops) {
            switch (op) {
                case "next":
                    iterator.next();
                    break;
                case "previous":
                    iterator.previous();
                    break;
                case "goToStart":
                    iterator.goToStart();
                    break;
                case "goToEnd":
                    iterator.goToEnd();
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported operation: " + op);
            }
        }
    }

    static Stream<Arguments> standardCases() {
        return Stream.of(
                Arguments.of("First delimiter after \"segment1\" (index 8)", "segment1.segment2.segment3", null, 8),
                Arguments.of("Single segment name returns length as delimiter", "singleSegment", null, 12),
                Arguments.of("Name starts with a delimiter, should return 0", ".leading.segment", null, 0),
                Arguments.of("Consecutive delimiters, first delimiter at index 9", "segment1..segment2", null, 9)
        );
    }

    static Stream<Arguments> emptyAndSingleDelimiterCases() {
        return Stream.of(
                Arguments.of("Empty name should return 0", "", 0),
                Arguments.of("Single delimiter '.' should return 0", ".", 0),
                Arguments.of("Trailing delimiter \"segment.\" should return 7", "segment.", 7)
        );
    }

    static Stream<Arguments> midIterationCases() {
        return Stream.of(
                Arguments.of("After one next() on \"a.b.c\", next delimiter at index 3", "a.b.c", List.of("next"), 3),
                Arguments.of("Consecutive delimiters \"x..y\" after one next() -> delimiter at index 2", "x..y", List.of("next"), 2),
                Arguments.of("Two next() calls on \"segment1.segment2.segment3\" -> third delimiter at index 16", "segment1.segment2.segment3", List.of("next", "next"), 16)
        );
    }

    @Test
    void getNextEnd_simpleName() {
        NameIterator iterator = new NameIterator("foo.bar");
        int nextEnd = iterator.getNextEnd();
        assertEquals(3, nextEnd, "The next end position should be the index of the first '.'");
    }

    @Test
    void getNextEnd_withQuotes() {
        NameIterator iterator = new NameIterator("one.\"two.three\".four");
        int firstEnd = iterator.getNextEnd();
        assertEquals(3, firstEnd, "First delimiter after \"one\" should be at index 3");
        iterator.next();
        int secondEnd = iterator.getNextEnd();
        assertEquals(16, secondEnd, "Delimiter after quoted segment should be at index 16");
    }

    @Test
    void getNextEnd_noFurtherDelimiter() {
        NameIterator iterator = new NameIterator("single");
        assertThrows(NoSuchElementException.class, iterator::getNextEnd,
                "Calling getNextEnd on a name without delimiters must throw NoSuchElementException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("standardCases")
    void getNextEnd_standardCases(String description, String name, List<String> ops, Object expected) {
        NameIterator iterator = new NameIterator(name);
        applyOperations(iterator, ops);
        if (expected instanceof Integer) {
            int actual = iterator.getNextEnd();
            assertEquals(expected, actual, description);
        } else {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, iterator::getNextEnd, description);
        }
    }

    @Test
    void getNextEnd_maxLengthNoDelimiter() {
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
        for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
            sb.append('a');
        }
        NameIterator iterator = new NameIterator(sb.toString());
        int end = iterator.getNextEnd();
        assertEquals(NameIterator.MAX_LENGTH, end,
                "When no delimiter exists, getNextEnd() should return the string length (MAX_LENGTH).");
    }

    @Test
    void getNextEnd_noFurtherDelimiterAfterEnd() {
        NameIterator iterator = new NameIterator("one.two");
        iterator.goToEnd();
        assertThrows(NoSuchElementException.class, iterator::getNextEnd,
                "Calling getNextEnd() after goToEnd() must throw NoSuchElementException.");
    }

    @Test
    void getNextEnd_nameLongerThanMaxLength() {
        StringBuilder sb = new StringBuilder(2100);
        for (int i = 0; i < 2100; i++) {
            sb.append('x');
        }
        assertThrows(IllegalArgumentException.class, () -> new NameIterator(sb.toString()),
                "Constructor should reject names longer than MAX_LENGTH.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emptyAndSingleDelimiterCases")
    void getNextEnd_emptyAndSingleDelimiter(String description, String name, Object expected) {
        NameIterator iterator = new NameIterator(name);
        if (expected instanceof Integer) {
            int actual = iterator.getNextEnd();
            assertEquals(expected, actual, description);
        } else {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expected;
            assertThrows(ex, iterator::getNextEnd, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("midIterationCases")
    void getNextEnd_midIteration(String description, String name, List<String> ops, int expected) {
        NameIterator iterator = new NameIterator(name);
        applyOperations(iterator, ops);
        int actual = iterator.getNextEnd();
        assertEquals(expected, actual, description);
    }

    @Test
    void getNextEnd_maxLengthEarlyDelimiter() {
        StringBuilder sb = new StringBuilder();
        sb.append("aaaaaaaaaa."); // delimiter at index 10
        for (int i = 0; i < 2037; i++) {
            sb.append('b');
        }
        NameIterator iterator = new NameIterator(sb.toString());
        int pos = iterator.getNextEnd();
        assertEquals(10, pos, "Early delimiter should be found correctly even at max length.");
    }

    @Test
    void getNextEnd_maxLengthDelimiterAtEnd() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2047; i++) {
            sb.append('a');
        }
        sb.append('.'); // delimiter at the very end (index 2047)
        NameIterator iterator = new NameIterator(sb.toString());
        int pos = iterator.getNextEnd();
        assertEquals(2047, pos, "Delimiter at the very end of a max‑length name should be returned.");
    }

    @Test
    void getNextEnd_nullName() {
        assertThrows(NullPointerException.class, () -> new NameIterator(null),
                "Constructing NameIterator with null should throw NullPointerException.");
    }

    @Test
    void getNextEnd_previousBeyondStart() {
        NameIterator iterator = new NameIterator("segment1.segment2");
        iterator.goToStart();
        iterator.previous();
        assertThrows(NoSuchElementException.class, iterator::getNextEnd,
                "Calling getNextEnd() after moving before start must throw NoSuchElementException.");
    }

    @Test
    void getNextEnd_afterGoToEnd() {
        NameIterator iterator = new NameIterator("a.b.c");
        iterator.goToEnd();
        assertThrows(NoSuchElementException.class, iterator::getNextEnd,
                "Calling getNextEnd() after goToEnd() must throw NoSuchElementException.");
    }
}