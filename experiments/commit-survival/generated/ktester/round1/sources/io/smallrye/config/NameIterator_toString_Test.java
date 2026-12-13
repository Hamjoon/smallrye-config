package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NameIterator_toString_Test {

    /* --------------------------------------------------------------------- */
    private static NameIterator createIterator(String name, int pos) {
        // Use a non‑null placeholder for the constructor – the real value
        // will be injected via reflection.
        NameIterator iterator = new NameIterator(name != null ? name : "");
        try {
            Field nameField = NameIterator.class.getDeclaredField("name");
            nameField.setAccessible(true);
            // may be null
            nameField.set(iterator, name);
            Field posField = NameIterator.class.getDeclaredField("pos");
            posField.setAccessible(true);
            posField.setInt(iterator, pos);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject fields via reflection", e);
        }
        return iterator;
    }

    private static Stream<Arguments> provideNormalCases() {
        // Long string of exactly MAX_LENGTH 'x' characters
        final String longString = String.join("", Collections.nCopies(NameIterator.MAX_LENGTH, "x"));
        final String longMidExpected = longString.substring(0, 1024) + "*" + longString.substring(1025);
        final String longPrepend = "*" + longString;
        final String longAppend = longString + "*";
        return Stream.of(// Branch‑coverage cases
        Arguments.of("config", -1, "*config"), Arguments.of("config", 6, "config*"), Arguments.of("config", 2, "co*fig"), Arguments.of("a", 0, "*"), Arguments.of("", -1, "*"), Arguments.of("", 0, "*"), Arguments.of("abcde", 4, "abcd*"), Arguments.of("abcde", 1, "a*cde"), // Additional edge cases
        Arguments.of("config", 0, "*onfig"), Arguments.of("ab", 1, "a*"), Arguments.of("abcdef", 4, "abcd*f"), // Very long name cases
        Arguments.of(longString, 1024, longMidExpected), Arguments.of(longString, -1, longPrepend), Arguments.of(longString, 2048, longAppend));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Position out of bounds
        Arguments.of("config", 7, StringIndexOutOfBoundsException.class), Arguments.of("config", -2, StringIndexOutOfBoundsException.class), // Null internal name
        Arguments.of(null, 0, NullPointerException.class), Arguments.of(null, 5, NullPointerException.class));
    }

    @Test
    void toStringWhenPositionIsMinusOne() {
        // pos == -1 is the default when using the single‑arg constructor
        NameIterator iterator = new NameIterator("foo.bar");
        assertEquals("*foo.bar", iterator.toString(), "When position is -1 the iterator should prepend a '*'");
    }

    @Test
    void toStringWhenPositionIsAtEnd() {
        // Using the (String, boolean) ctor with startAtEnd = true sets pos == name.length()
        NameIterator iterator = new NameIterator("foo.bar", true);
        assertEquals("foo.bar*", iterator.toString(), "When position is at the end the iterator should append a '*'");
    }

    @Test
    void toStringWhenPositionIsInTheMiddle() {
        // Name "a.b" has a delimiter '.' at index 1
        NameIterator iterator = new NameIterator("a.b", 1);
        assertEquals("a*b", iterator.toString(), "When position is on a delimiter the '*' should replace that delimiter");
    }

    @Test
    void toStringWithLongerNameAndMiddlePosition() {
        // Another middle‑position scenario with a longer name
        // '.' after "one"
        NameIterator iterator = new NameIterator("one.two.three", 3);
        assertEquals("one*two.three", iterator.toString(), "The '*' should replace the delimiter at the given position");
    }

    @Test
    void toStringDoesNotModifyOriginalState() {
        // Verify that calling toString does not change the iterator's position
        NameIterator iterator = new NameIterator("alpha.beta", false);
        // should be -1
        int originalPos = iterator.getPosition();
        String str = iterator.toString();
        assertEquals("*alpha.beta", str);
        assertEquals(originalPos, iterator.getPosition(), "Calling toString must not alter the iterator's internal position");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] name=''{0}'', pos={1} → ''{2}''")
    @MethodSource("provideNormalCases")
    void toStringNormalCases(String name, int pos, String expected) {
        NameIterator iterator = createIterator(name, pos);
        assertEquals(expected, iterator.toString(), () -> String.format("toString() with name='%s' and pos=%d", name, pos));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] name=''{0}'', pos={1} → throws {2}")
    @MethodSource("provideExceptionCases")
    void toStringExceptionCases(String name, int pos, Class<? extends Throwable> exception) {
        NameIterator iterator = createIterator(name, pos);
        assertThrows(exception, iterator::toString, () -> String.format("Expected %s for name='%s' pos=%d", exception.getSimpleName(), name, pos));
    }
}
