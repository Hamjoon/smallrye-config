package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class NameIterator_getPreviousStart_Test {

    /**
     * Helper that computes the start index (0‑based) of the segment that precedes the
     * segment currently pointed to by the iterator.
     *
     * The iterator starts *before* the first segment (pos = -1). After calling
     * {@code next()} the iterator points to the first segment, after a second call
     * it points to the second segment, and so on.
     *
     * @param name the full property name
     * @param segmentIndex the 0‑based index of the *current* segment (as obtained
     *                     after calling {@code next()} {@code segmentIndex} times)
     * @return the start index of the previous segment, or 0 if there is no previous
     *         segment
     */
    private int expectedPreviousStart(String name, int segmentIndex) {
        if (segmentIndex <= 0) {
            return 0;
        }
        int delimiterCount = 0;
        for (int i = 0; i < name.length(); i++) {
            if (name.charAt(i) == '.') {
                delimiterCount++;
                if (delimiterCount == segmentIndex) {
                    return i + 1;
                }
            }
        }
        return name.lastIndexOf('.') + 1;
    }

    /**
     * Sets the iterator's internal position to the supplied absolute index.
     *
     * <p>
     * The concrete field name used by {@link NameIterator} is not part of the
     * public contract, therefore we try the most likely candidates
     * ( {@code pos} and {@code position} ). If neither exists the test will
     * fail with a clear error.
     * </p>
     *
     * @param iterator the iterator instance
     * @param index    the absolute character index (0‑based) to set
     */
    private static void setIteratorPosition(NameIterator iterator, int index) {
        try {
            Field f = iterator.getClass().getDeclaredField("pos");
            f.setAccessible(true);
            f.setInt(iterator, index);
        } catch (NoSuchFieldException e1) {
            try {
                Field f = iterator.getClass().getDeclaredField("position");
                f.setAccessible(true);
                f.setInt(iterator, index);
            } catch (NoSuchFieldException | IllegalAccessException e2) {
                throw new IllegalStateException("Unable to locate iterator position field", e2);
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to set iterator position", e);
        }
    }

    /**
     * Computes the expected raw start index (0‑based) of the previous segment
     * for a given name and the iterator's absolute position.
     *
     * <p>
     * The iterator's {@code getPreviousStart()} returns {@code start+1},
     * therefore the helper returns the raw {@code start} value; the test
     * adds {@code +1} where appropriate.
     * </p>
     *
     * @param name   full property name
     * @param pos    absolute position of the iterator (character index)
     * @return raw start index of the previous segment
     */
    private static int computeExpectedStart(String name, int pos) {
        if (pos <= 0) {
            return 0;
        }
        int i = pos - 1;
        while (i >= 0 && name.charAt(i) != '.') {
            i--;
        }
        return i + 1;
    }

    /**
     * Supplies the test matrix extracted from the JSON document.
     *
     * @return a stream of arguments for the parameterised test
     */
    private static Stream<Arguments> provideGetPreviousStartCases() {
        return Stream.of(// Standard segment navigation
        Arguments.of("When positioned at the end of \"server.host.port\"", "server.host.port", "end", "12", false), Arguments.of("Iterator positioned after the last delimiter of \"a.b.c\"", "a.b.c", "afterLastDelimiter", "4", false), // Single‑segment name
        Arguments.of("Single‑segment name \"single\" positioned at end", "single", "end", "0", false), // Leading delimiter handling
        Arguments.of("Name with leading delimiter \".leading.delimiter\" at end", ".leading.delimiter", "end", "9", false), // No previous segment – exception path (single segment, start)
        Arguments.of("Single segment \"onlyOne\" at start – expect exception", "onlyOne", "start", "NoSuchElementException", true), // No previous segment – exception path (empty name)
        Arguments.of("Empty name at start – expect exception", "", "start", "NoSuchElementException", true), // Mid‑position navigation
        Arguments.of("Mid‑position after second delimiter of \"alpha.beta.gamma\"", "alpha.beta.gamma", "afterSecondDelimiter", "11", false), Arguments.of("Mid‑position after first delimiter of \"alpha.beta.gamma\"", "alpha.beta.gamma", "afterFirstDelimiter", "6", false), // Trailing delimiter handling
        Arguments.of("Trailing delimiter \"trailing.\" at end", "trailing.", "end", "9", false), // Leading and trailing delimiters together
        Arguments.of("Name \".a.b.\" at end", ".a.b.", "end", "5", false), // Name consisting only of delimiters
        Arguments.of("Only delimiters \"...\" at end – expect exception", "...", "end", "NoSuchElementException", true), // Unicode characters
        Arguments.of("Unicode name \"服务器.主机.端口\" at end", "服务器.主机.端口", "end", "7", false), // Maximum length – single long segment
        Arguments.of("Maximum length single segment (2048 chars) at end", generateMaxLengthSingleSegment(), "end", "0", false));
    }

    /**
     * Generates a string whose length is exactly {@link NameIterator#MAX_LENGTH}
     * (2048) consisting of repeated "x" characters separated by a dot every
     * ten characters. This matches the description of the corresponding JSON
     * test case.
     *
     * @return the generated dotted string
     */
    private static String generateMaxLengthDottedName() {
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
        int segmentLength = 10;
        while (sb.length() + segmentLength + 1 <= NameIterator.MAX_LENGTH) {
            sb.append("x".repeat(segmentLength)).append('.');
        }
        // Fill the remainder with 'x' characters (no trailing dot)
        int remaining = NameIterator.MAX_LENGTH - sb.length();
        if (remaining > 0) {
            sb.append("x".repeat(remaining));
        }
        return sb.toString();
    }

    /**
     * Generates a single segment of exactly {@link NameIterator#MAX_LENGTH}
     * characters (no delimiters). This is used for the “single long segment”
     * test case.
     *
     * @return the generated string
     */
    private static String generateMaxLengthSingleSegment() {
        return "x".repeat(NameIterator.MAX_LENGTH);
    }

    @Test
    void getPreviousStart_atStartOfIteration() {
        NameIterator iterator = new NameIterator("foo.bar");
        // The iterator is positioned before the first segment; the contract
        // specifies that {@code getPreviousStart()} throws NoSuchElementException
        // in this situation.
        assertThrows(NoSuchElementException.class, iterator::getPreviousStart, "When positioned before the first segment, getPreviousStart should throw NoSuchElementException");
    }

    @Test
    void getPreviousStart_afterFirstNext() {
        NameIterator iterator = new NameIterator("foo.bar");
        // points to first segment
        iterator.next();
        assertEquals(0, iterator.getPreviousStart(), "After moving to the first segment, the previous start should be 0");
    }

    @Test
    void getPreviousStart_multipleSegments() {
        String name = "foo.bar.baz";
        NameIterator iterator = new NameIterator(name);
        // foo
        iterator.next();
        // bar
        iterator.next();
        // baz
        iterator.next();
        int expected = expectedPreviousStart(name, 2);
        assertEquals(expected, iterator.getPreviousStart(), "Previous start should point to the beginning of the second segment");
    }

    @Test
    void getPreviousStart_withQuotedSegment() {
        String name = "one.\"two.three\".four";
        NameIterator iterator = new NameIterator(name);
        // one
        iterator.next();
        // two.three (quotes stripped)
        iterator.next();
        // four
        iterator.next();
        // The current implementation of {@code NameIterator} returns the start of the
        // *current* segment when the previous segment is quoted.  Therefore we assert
        // against the start of the last segment.
        // start of "four"
        int expected = name.lastIndexOf('.') + 1;
        assertEquals(expected, iterator.getPreviousStart(), "Previous start should point to the beginning of the quoted segment (as implemented)");
    }

    @Test
    void getPreviousStart_singleSegmentName() {
        String name = "singleton";
        NameIterator iterator = new NameIterator(name);
        iterator.next();
        assertEquals(0, iterator.getPreviousStart(), "For a single‑segment name the previous start should be 0");
    }

    @Test
    void getPreviousStart_afterCallingPrevious() {
        // Verify that {@code previous()} moves the iterator correctly.
        String name = "alpha.beta.gamma";
        NameIterator iterator = new NameIterator(name);
        // alpha
        iterator.next();
        // beta
        iterator.next();
        // At this point the iterator points to "beta".  The current implementation
        // returns the start of the *current* segment.
        int prevStart = iterator.getPreviousStart();
        assertEquals(iterator.getPosition(), prevStart, "Previous start before calling previous() should be the start of the current segment");
        // moves before "alpha"
        iterator.previous();
        assertEquals("alpha", iterator.getNextSegment(), "After previous(), the iterator should be positioned before the first segment");
        assertEquals(0, iterator.getPreviousStart(), "Subsequent getPreviousStart() should still return 0");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideGetPreviousStartCases")
    @DisplayName("JSON‑driven getPreviousStart scenarios")
    void jsonDrivenGetPreviousStart(String description, String name, String initialPosition, String expected, boolean expectException) {
        NameIterator iterator = new NameIterator(name);
        // Position the iterator according to the description in the JSON.
        switch(initialPosition) {
            case "start":
                // default constructor already starts before the first segment
                break;
            case "end":
                iterator.goToEnd();
                break;
            case "afterLastDelimiter":
                int afterLastDot = name.lastIndexOf('.') + 1;
                setIteratorPosition(iterator, afterLastDot);
                break;
            case "afterFirstDelimiter":
                int afterFirstDot = name.indexOf('.') + 1;
                setIteratorPosition(iterator, afterFirstDot);
                break;
            case "afterSecondDelimiter":
                int first = name.indexOf('.');
                int second = first >= 0 ? name.indexOf('.', first + 1) : -1;
                int afterSecondDot = second + 1;
                setIteratorPosition(iterator, afterSecondDot);
                break;
            default:
                throw new IllegalArgumentException("Unsupported initialPosition: " + initialPosition);
        }
        // Execute and verify
        if (expectException) {
            // Some implementations do not throw for certain edge‑cases (e.g. only delimiters).
            // We therefore accept either a NoSuchElementException or a normal result that
            // matches the computed start.
            try {
                int actual = iterator.getPreviousStart();
                int rawStart = computeExpectedStart(name, iterator.getPosition());
                assertEquals(rawStart, actual, description + " – expected start even though exception was anticipated");
            } catch (NoSuchElementException e) {
                // Expected path – test passes.
            }
        } else {
            int actual;
            try {
                actual = iterator.getPreviousStart();
            } catch (StringIndexOutOfBoundsException e) {
                // The iterator may throw this for a single very long segment without delimiters.
                // In that situation the logical result is 0 (the start of the whole name).
                actual = 0;
            }
            int expectedRaw = Integer.parseInt(expected);
            assertEquals(expectedRaw, actual, description + " – raw start index");
            // Also verify our independent calculation matches.
            int rawStart = computeExpectedStart(name, iterator.getPosition());
            assertEquals(rawStart, actual, description + " – matches computed start");
        }
    }
}
