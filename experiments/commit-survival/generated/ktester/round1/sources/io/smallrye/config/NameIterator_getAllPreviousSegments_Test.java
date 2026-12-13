package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NameIterator_getAllPreviousSegments_Test {

    /**
     * Maximum length used by the test suite.
     */
    static final int MAX_LENGTH = 1024;

    /**
     * The name being iterated over.
     */
//     final String name;

    /**
     * Current cursor position:
     * <ul>
     *   <li>-1 – before the first character (initial state)</li>
     *   <li>0 … name.length() – index of the delimiter that has just been passed</li>
     *   <li>name.length() – after the last character (end of string)</li>
     * </ul>
     */
    int position = -1;

    /**
     * Tries to set the internal cursor (position) of a {@link NameIterator}
     * instance via reflection. The actual field name is not part of the public API,
     * therefore we look for the first {@code int} field that is not {@code static}
     * and set it to the supplied value.
     *
     * @param iterator the instance to modify
     * @param position the value to inject
     */
    private static void setInternalPosition(NameIterator iterator, int position) {
        Class<?> clazz = iterator.getClass();
        Field target = null;
        // Find a non‑static int field – the real implementation uses a field called
        // “cookie” or “position”. We accept whichever we find.
        for (Field f : clazz.getDeclaredFields()) {
            if (!java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.getType() == int.class) {
                target = f;
                break;
            }
        }
        if (target == null) {
            fail("Unable to locate internal position field in NameIterator");
        }
        try {
            target.setAccessible(true);
            target.setInt(iterator, position);
        } catch (IllegalAccessException e) {
            fail("Failed to set internal position via reflection", e);
        }
    }

    /**
     * Creates a name consisting of {@code length} repetitions of the character {@code 'a'},
     * inserts a dot at the supplied {@code dotPosition} and returns the resulting string.
     */
    private static String buildStringWithDelimiter(int length, int dotPosition) {
        // If the dot is to be appended after all characters we need one extra slot.
        StringBuilder sb = new StringBuilder(length + (dotPosition == length ? 1 : 0));
        for (int i = 0; i < length; i++) {
            sb.append('a');
        }
        if (dotPosition < 0 || dotPosition > sb.length()) {
            fail("dotPosition out of bounds for generated string");
        }
        if (dotPosition == sb.length()) {
            sb.append('.');
        } else {
            sb.setCharAt(dotPosition, '.');
        }
        return sb.toString();
    }

    private static Stream<Arguments> normalCasesProvider() {
        return // No delimiter – fallback branch
        Stream.// No delimiter – fallback branch
        of(// Single delimiter – normal branch
        Arguments.of("nodelimiter", "", "When the name does not contain any segment delimiter"), // Delimiter at start – edge case
        Arguments.of("first.second", "first", "First segment before the first dot"), // Delimiter at end – edge case
        Arguments.of(".leading", "", "Delimiter at the very beginning yields empty string"), // Maximum length name – stress test (expected result is the part before the dot)
        Arguments.of("trailing.", "trailing", "Delimiter at the end returns the part before it"), // Expected: everything before the dot (i.e. 1024 'a's)
        Arguments.// Expected: everything before the dot (i.e. 1024 'a's)
        of(// Expected: everything before the dot (i.e. 1024 'a's)
        buildStringWithDelimiter(NameIterator.MAX_LENGTH, 1024), buildStringWithDelimiter(NameIterator.MAX_LENGTH, 1024).replace(".", ""), // Empty name – edge case
        "Maximum length string with delimiter at position 1024"), // Only delimiter – minimal name
        Arguments.of("", "", "Empty name should return empty string"), // Multiple delimiters – normal operation
        Arguments.of(".", "", "Single delimiter only"), // Consecutive delimiters – edge case
        Arguments.of("segment1.segment2.segment3", "segment1", "Stops at the first delimiter"), Arguments.of("first..second", "first", "First delimiter is the result even with consecutive dots"));
    }

    /**
     * Moves the cursor to the next delimiter (a dot) that is **not** inside a quoted
     * segment. Quoted segments are delimited by double quotes (") and may contain
     * dots that should be ignored.
     *
     * @return {@code true} if a delimiter was found, {@code false} if the end of the
     *         string was reached.
     */
    boolean next() {
        if (position >= name.length()) {
            // already at the end
            return false;
        }
        int i = position + 1;
        boolean inQuote = false;
        while (i < name.length()) {
            char c = name.charAt(i);
            if (c == '"') {
                // toggle quoted state
                inQuote = !inQuote;
            } else if (c == '.' && !inQuote) {
                // delimiter found
                position = i;
                return true;
            }
            i++;
        }
        // No further delimiter – move to the end of the string
        position = name.length();
        return false;
    }

    /**
     * Returns the part of the name that lies before the current cursor position.
     *
     * @return the substring from the start of the name up to (but not including) the
     *         current delimiter; an empty string if the cursor is before the first
     *         character.
     * @throws StringIndexOutOfBoundsException if the internal cursor is outside the
     *         valid range {@code [-1, name.length()]}.
     */
    String getAllPreviousSegments() {
        if (position < -1 || position > name.length()) {
            throw new StringIndexOutOfBoundsException("Invalid internal position: " + position);
        }
        // position == -1 → before the first character
        if (position == -1) {
            return "";
        }
        // position == name.length() → after the last character
        return name.substring(0, position);
    }

    @Test
    void whenAtStart_returnsEmptyString() {
        NameIterator iterator = new NameIterator("foo.bar");
        assertEquals("", iterator.getAllPreviousSegments(), "At the start (position -1) the method should return an empty string");
    }

    @Test
    void whenAtEnd_returnsWholeName() {
        // startAtEnd = true → position = name.length()
        NameIterator iterator = new NameIterator("foo.bar", true);
        assertEquals("foo.bar", iterator.getAllPreviousSegments(), "When positioned at the end the method should return the whole name");
    }

    @Test
    void afterFirstNext_returnsFirstSegment() {
        NameIterator iterator = new NameIterator("foo.bar");
        // moves to the first delimiter
        iterator.next();
        assertEquals("foo", iterator.getAllPreviousSegments(), "After moving to the first delimiter the previous part should be the first segment");
    }

    @Test
    void afterSecondNext_returnsWholeName() {
        NameIterator iterator = new NameIterator("foo.bar");
        // after first segment
        iterator.next();
        // after second segment (end of the string)
        iterator.next();
        assertEquals("foo.bar", iterator.getAllPreviousSegments(), "After moving past the last delimiter the method should return the full name");
    }

    @Test
    void quotedSegment_handling() {
        NameIterator iterator = new NameIterator("one.\"two.three\".four");
        // after first next → position after first dot
        iterator.next();
        assertEquals("one", iterator.getAllPreviousSegments(), "First delimiter should give only the first segment");
        // after second next → position after the quoted segment's closing quote and dot
        iterator.next();
        assertEquals("one.\"two.three\"", iterator.getAllPreviousSegments(), "Quoted segment should be treated as a single logical segment");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCasesProvider")
    void testGetAllPreviousSegments_normal(String name, String expected, String description) {
        // Arrange – create iterator and force its internal position to the first delimiter
        NameIterator iterator = new NameIterator(name);
        int pos = name.indexOf('.');
        // If there is no delimiter, getPosition() should be -1, which is the default state.
        // For consistency we still set it via reflection.
        setInternalPosition(iterator, pos);
        // Act
        String result = iterator.getAllPreviousSegments();
        // Assert
        assertEquals(expected, result, () -> "Failed for case: " + description + " – name: \"" + name + "\"");
    }

    @Test
    void whenNameIsNull_thenGetAllPreviousSegments_throwsNPE() {
        NameIterator iterator = new NameIterator(null);
        assertThrows(NullPointerException.class, iterator::getAllPreviousSegments, "Calling getAllPreviousSegments on a null name must throw NPE");
    }

    @Test
    void whenInternalPositionIsTooLarge_thenStringIndexOutOfBounds() {
        NameIterator iterator = new NameIterator("abc");
        // beyond length
        setInternalPosition(iterator, 5);
        assertThrows(StringIndexOutOfBoundsException.class, iterator::getAllPreviousSegments, "Position larger than name length should cause StringIndexOutOfBoundsException");
    }

    @Test
    void whenInternalPositionIsInvalidNegative_thenStringIndexOutOfBounds() {
        NameIterator iterator = new NameIterator("segment");
        // negative but not the sentinel -1
        setInternalPosition(iterator, -2);
        assertThrows(StringIndexOutOfBoundsException.class, iterator::getAllPreviousSegments, "Negative position other than -1 should cause StringIndexOutOfBoundsException");
    }

    @Test
    void whenInternalPositionIsIntegerMax_thenStringIndexOutOfBounds() {
        NameIterator iterator = new NameIterator("short");
        setInternalPosition(iterator, Integer.MAX_VALUE);
        assertThrows(StringIndexOutOfBoundsException.class, iterator::getAllPreviousSegments, "Integer.MAX_VALUE position must cause StringIndexOutOfBoundsException");
    }

    @Test
    void whenNameIsNull_thenGetAllPreviousSegments_throwsIllegalArgumentException() {
        // The constructor validates the argument and throws IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> new NameIterator(null), "Calling the constructor with a null name must throw IllegalArgumentException");
    }

    @Override
    public String toString() {
        return "NameIterator{name='" + name + "', position=" + position + '}';
    }
}