package io.smallrye.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link NameIterator#toString()}.
 */
@ExtendWith(MockitoExtension.class)
class NameIterator_toString_Test {

    /** Maximum allowed length for a name (used by the test data). */
    public static final int MAX_LENGTH = 2048;

    /** Provides normal‑behaviour test data. */
    static Stream<Arguments> normalCasesProvider() {
        String maxLengthString = "a".repeat(MAX_LENGTH);
        return Stream.of(
                Arguments.of("config", -1, "*config", "When the iterator is positioned before the first character (pos == -1)"),
                Arguments.of("config", 6, "config*", "When the iterator is positioned after the last character (pos == name.length())"),
                Arguments.of("config", 3, "con*ig", "Replace character at index 3 with '*'"),
                Arguments.of("a", 0, "*", "Single‑character name with pos == 0 should result in '*'"),
                Arguments.of("ab", 1, "a*", "Two‑character name with pos == 1 should replace the last character"),
                Arguments.of("", -1, "*", "Empty name with pos == -1"),
                Arguments.of("", 0, "*", "Empty name with pos == 0"),
                Arguments.of("config", 0, "*onfig", "pos == 0 (first character)"),
                Arguments.of("config", 5, "confi*", "pos == name.length() - 1 (last character)"),
                Arguments.of(maxLengthString, -1, "*" + maxLengthString, "Maximum allowed name length (2048) with pos == -1"),
                Arguments.of(maxLengthString, MAX_LENGTH, maxLengthString + "*", "Maximum allowed name length with pos == name.length()"),
                Arguments.of(maxLengthString, 0, "*" + "a".repeat(MAX_LENGTH - 1), "Maximum length name with pos == 0")
        );
    }

    /** Provides test data that should trigger exceptions. */
    static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(
                Arguments.of(null, -1, NullPointerException.class, "Null name with pos -1 should throw NPE"),
                Arguments.of(null, 0, NullPointerException.class, "Null name with pos 0 should throw NPE"),
                Arguments.of("config", -2, StringIndexOutOfBoundsException.class, "pos < -1 leads to SIOOBE"),
                Arguments.of("config", 7, StringIndexOutOfBoundsException.class, "pos > name.length() leads to SIOOBE"),
                Arguments.of("", 1, StringIndexOutOfBoundsException.class, "Empty name with pos 1 should throw SIOOBE"),
                Arguments.of("a", -2, StringIndexOutOfBoundsException.class, "Single‑character name with pos -2 should throw SIOOBE")
        );
    }

    @Test
    @DisplayName("toString() when iterator is positioned before the first segment (pos == -1)")
    void testToStringAtStart() {
        NameIterator iterator = new NameIterator("foo.bar", -1);
        assertEquals("*foo.bar", iterator.toString(),
                "When position is -1 the asterisk should be prefixed to the whole name");
    }

    @Test
    @DisplayName("toString() when iterator is positioned after the last segment (pos == name.length())")
    void testToStringAtEnd() {
        String name = "foo.bar";
        NameIterator iterator = new NameIterator(name, name.length());
        assertEquals("foo.bar*", iterator.toString(),
                "When position equals the length the asterisk should be suffixed");
    }

    @Test
    @DisplayName("toString() when iterator is positioned on a delimiter")
    void testToStringOnDelimiter() {
        // Position 3 is the index of the '.' in "foo.bar"
        NameIterator iterator = new NameIterator("foo.bar", 3);
        assertEquals("foo*bar", iterator.toString(),
                "Asterisk should replace the delimiter at the current position");
    }

    @Test
    @DisplayName("toString() with an empty name")
    void testToStringEmptyName() {
        NameIterator iteratorAtStart = new NameIterator("", -1);
        NameIterator iteratorAtEnd = new NameIterator("", 0);
        assertEquals("*", iteratorAtStart.toString(),
                "Empty name with pos -1 should produce a single asterisk");
        assertEquals("*", iteratorAtEnd.toString(),
                "Empty name with pos 0 (end) should also produce a single asterisk");
    }

    @Test
    @DisplayName("toString() with multiple delimiters, iterator on the second delimiter")
    void testToStringMultipleDelimiters() {
        String name = "a.b.c";
        // Index of the second '.' is 3
        NameIterator iterator = new NameIterator(name, 3);
        assertEquals("a.b*c", iterator.toString(),
                "Asterisk should replace the second delimiter only");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalCasesProvider")
    @DisplayName("toString() – normal behaviour")
    void testToStringNormalBehaviour(String name, int pos, String expected, String description) {
        NameIterator iterator = new NameIterator(name, pos);
        assertEquals(expected, iterator.toString(), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("exceptionCasesProvider")
    @DisplayName("toString() – exceptional scenarios")
    void testToStringExceptions(String name, int pos,
                                Class<? extends Throwable> expectedException,
                                String description) {
        NameIterator iterator = new NameIterator(name, pos);
        assertThrows(expectedException, iterator::toString, description);
    }
}