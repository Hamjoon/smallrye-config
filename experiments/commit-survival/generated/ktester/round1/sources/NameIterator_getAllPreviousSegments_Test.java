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
        return Stream.of(// No delimiter – fallback branch
        Arguments.of("nodelimiter", "", "When the name does not contain any segment delimiter"), // Single delimiter – normal branch
        Arguments.of("first.second", "first", "First segment before the first dot"), // Delimiter at start – edge case
        Arguments.of(".leading", "", "Delimiter at the very beginning yields empty string"), // Delimiter at end – edge case
        Arguments.of("trailing.", "trailing", "Delimiter at the end returns the part before it"), // Maximum length name – stress test (expected result is the part before the dot)
        Arguments.of(buildStringWithDelimiter(NameIterator.MAX_LENGTH, 1024), // Expected: everything before the dot (i.e. 1024 'a's)
        buildStringWithDelimiter(NameIterator.MAX_LENGTH, 1024).replace(".", ""), "Maximum length string with delimiter at position 1024"), // Empty name – edge case
        Arguments.of("", "", "Empty name should return empty string"), // Only delimiter – minimal name
        Arguments.of(".", "", "Single delimiter only"), // Multiple delimiters – normal operation
        Arguments.of("segment1.segment2.segment3", "segment1", "Stops at the first delimiter"), // Consecutive delimiters – edge case
        Arguments.of("first..second", "first", "First delimiter is the result even with consecutive dots"));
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
}
