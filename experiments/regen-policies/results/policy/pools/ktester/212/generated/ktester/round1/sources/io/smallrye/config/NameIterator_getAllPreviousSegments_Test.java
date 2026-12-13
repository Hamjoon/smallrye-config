package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class NameIterator_getAllPreviousSegments_Test {

    /**
     * Simple data holder for the parameterised test cases.
     */
    private static final class TestCase {

        final String name;

        final String expected;

        final String description;

        TestCase(String name, String expected, String description) {
            this.name = name;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Provides test data extracted from the JSON description.
     *
     * Each {@code TestCase} contains:
     * <ul>
     *   <li>the input name</li>
     *   <li>the expected result of {@code getAllPreviousSegments()}</li>
     *   <li>a human‑readable description (used as the test name)</li>
     * </ul>
     */
    private static Stream<TestCase> normalCases() {
        return Stream.of(// No delimiter in name
        new TestCase("simple", "", "When the name contains no segment separator, getPosition() returns -1 and getAllPreviousSegments() should return an empty string."), // Single delimiter
        new TestCase("first.second", "first", "A name with one '.' separator. getPosition() should return the index of the separator (5) and the method should return the substring before it."), // Multiple delimiters
        new TestCase("a.b.c", "a.b", "For a name with several '.' separators, getPosition() is expected to return the index of the last separator before the current segment, resulting in the substring up to that point."), // Delimiter at start
        new TestCase(".leading", "", "When the name starts with a delimiter, getPosition() returns 0, and substring(0,0) yields an empty string."), // Delimiter at end
        new TestCase("trailing.", "trailing", "When the name ends with a delimiter, getPosition() returns the last index (length‑1). The method should return everything before the trailing delimiter."), // Maximum length boundary – lower bound
        new TestCase("x", "", "A name consisting of a single character without any delimiter. Ensures the method works correctly at the lower bound of name length."), // Maximum length boundary – length 1
        new TestCase("a", "", "A name of length 1 (the smallest non‑empty name). getPosition() should still return -1, yielding an empty result."), // Maximum length boundary – no delimiter
        new TestCase("segment", "", "A name of length less than MAX_LENGTH without delimiters; verifies that the length limit does not affect the outcome."));
    }

    /**
     * Counts occurrences of the dot delimiter in the supplied name.
     */
    private static int countDelimiters(String name) {
        if (name == null || name.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (char c : name.toCharArray()) {
            if (c == '.') {
                count++;
            }
        }
        return count;
    }

    @Test
    void whenAtStart_returnsEmptyString() {
        NameIterator iterator = new NameIterator("foo.bar");
        assertEquals("", iterator.getAllPreviousSegments(), "At the initial position the method should return an empty string");
    }

    @Test
    void afterFirstNext_returnsFirstSegment() {
        NameIterator iterator = new NameIterator("foo.bar");
        // moves position to the delimiter after "foo"
        iterator.next();
        assertEquals("foo", iterator.getAllPreviousSegments(), "After moving to the first delimiter the method should return the first segment");
    }

    @Test
    void afterTwoNextCalls_returnsTwoSegmentsJoinedByDot() {
        NameIterator iterator = new NameIterator("foo.bar.baz");
        // after "foo"
        iterator.next();
        // after "bar"
        iterator.next();
        assertEquals("foo.bar", iterator.getAllPreviousSegments(), "After two advances the method should return the prefix up to the second delimiter");
    }

    @Test
    void whenStartedAtEnd_returnsFullName() {
        // startAtEnd = true
        NameIterator iterator = new NameIterator("one.two.three", true);
        assertEquals("one.two.three", iterator.getAllPreviousSegments(), "When the iterator is created positioned at the end, the full name should be returned");
    }

    @Test
    void emptyNameAlwaysReturnsEmptyString() {
        NameIterator iterator = new NameIterator("");
        assertEquals("", iterator.getAllPreviousSegments(), "An empty name should always yield an empty string");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("normalCases")
    void testGetAllPreviousSegments_normalCases(TestCase tc) {
        // Arrange
        NameIterator iterator = new NameIterator(tc.name);
        // Advance the iterator once for each '.' present in the name.
        // This reproduces the behaviour of the original iterator where
        // `next()` moves the cursor to the next delimiter.
        int delimiterCount = countDelimiters(tc.name);
        for (int i = 0; i < delimiterCount; i++) {
            // Guard against calling next() when there is no next element.
            // The iterator's contract guarantees that `hasNext()` is true
            // while we have delimiters left.
            if (iterator.hasNext()) {
                iterator.next();
            }
        }
        // Act
        String result = iterator.getAllPreviousSegments();
        // Assert
        assertEquals(tc.expected, result, tc.description);
    }

    @Test
    void whenNameIsNull_throwsNullPointerException() {
        // Arrange
        NameIterator iterator = new NameIterator(null);
        // Act & Assert
        assertThrows(NullPointerException.class, iterator::getAllPreviousSegments, "When the NameIterator is instantiated with a null name, getAllPreviousSegments() should throw NullPointerException.");
    }
}
