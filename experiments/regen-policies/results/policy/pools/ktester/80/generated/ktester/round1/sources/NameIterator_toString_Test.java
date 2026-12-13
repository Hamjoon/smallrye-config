package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_toString_Test {

    private NameIterator newIterator(String name, int pos) {
        return new NameIterator(name, pos);
    }

    static Stream<Arguments> provideStartSentinelCases() {
        return Stream.of(
                Arguments.of("config", -1, "*config"),
                Arguments.of("", -1, "*"));
    }

    static Stream<Arguments> provideEndSentinelCases() {
        return Stream.of(
                Arguments.of("config", 6, "config*"),
                Arguments.of("", 0, "*"));
    }

    static Stream<Arguments> provideMiddlePositionCases() {
        return Stream.of(
                Arguments.of("configuration", 5, "config*ration"),
                Arguments.of("abcd", 2, "ab*d"),
                Arguments.of("hello", 0, "*ello"),
                Arguments.of("world", 4, "worl*"),
                Arguments.of("x", 0, "*"),
                Arguments.of("café☕", 3, "caf*☕"),
                Arguments.of("😀😁😂🤣", 2, "😀😁*🤣"));
    }

    static Stream<Arguments> provideSingleCharCases() {
        return Stream.of(
                Arguments.of("x", -1, "*x"),
                Arguments.of("x", 0, "*"),
                Arguments.of("x", 1, "x*"));
    }

    static Stream<Arguments> provideInvalidPositionCases() {
        return Stream.of(
                Arguments.of("test", -2),
                Arguments.of("test", 5));
    }

    @Test
    void toStringWhenAtStart() {
        NameIterator iterator = new NameIterator("alpha.beta.gamma", -1);
        String expected = "*alpha.beta.gamma";
        assertEquals(expected, iterator.toString());
    }

    @Test
    void toStringWhenAtEnd() {
        String name = "alpha.beta.gamma";
        NameIterator iterator = new NameIterator(name, name.length());
        String expected = "alpha.beta.gamma*";
        assertEquals(expected, iterator.toString());
    }

    @Test
    void toStringWhenInMiddle() {
        String name = "alpha.beta.gamma";
        int pos = name.indexOf('.');
        NameIterator iterator = new NameIterator(name, pos);
        String expected = name.substring(0, pos) + '*' + name.substring(pos + 1);
        assertEquals(expected, iterator.toString());
    }

    @Test
    void constructorRejectsInvalidPosition() {
        String name = "alpha.beta";
        int invalidPos = 2; // not a delimiter and not -1 or length
        assertThrows(IllegalArgumentException.class, () -> new NameIterator(name, invalidPos));
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", pos={1} → \"{2}\"")
    @MethodSource("provideStartSentinelCases")
    void toString_startSentinel(String name, int pos, String expected) {
        NameIterator iterator = newIterator(name, pos);
        assertEquals(expected, iterator.toString());
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", pos={1} → \"{2}\"")
    @MethodSource("provideEndSentinelCases")
    void toString_endSentinel(String name, int pos, String expected) {
        NameIterator iterator = newIterator(name, pos);
        assertEquals(expected, iterator.toString());
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", pos={1} → \"{2}\"")
    @MethodSource("provideMiddlePositionCases")
    void toString_middlePosition(String name, int pos, String expected) {
        NameIterator iterator = newIterator(name, pos);
        assertEquals(expected, iterator.toString());
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", pos={1} → \"{2}\"")
    @MethodSource("provideSingleCharCases")
    void toString_singleCharName(String name, int pos, String expected) {
        NameIterator iterator = newIterator(name, pos);
        assertEquals(expected, iterator.toString());
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", invalidPos={1}")
    @MethodSource("provideInvalidPositionCases")
    void toString_invalidPositions_throw(String name, int pos) {
        NameIterator iterator = newIterator(name, pos);
        assertThrows(StringIndexOutOfBoundsException.class, iterator::toString);
    }

    @ParameterizedTest(name = "[{index}] null name, pos={0}")
    @ValueSource(ints = {0, 5, -2})
    void toString_nullName_throwsNPE(int pos) {
        NameIterator iterator = newIterator(null, pos);
        assertThrows(NullPointerException.class, iterator::toString);
    }
}