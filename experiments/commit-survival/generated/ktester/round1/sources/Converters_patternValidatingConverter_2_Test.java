package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Converters_patternValidatingConverter_2_Test {

    /**
     * Valid patterns from the JSON test suite.
     */
    private static Stream<Arguments> validPatternProvider() {
        return Stream.of(Arguments.of("[a-z]+"), Arguments.of("^\\d{3}$"), // empty pattern – valid, matches only empty input
        Arguments.of(""), // wildcard pattern – matches everything
        Arguments.of(".*"));
    }

    /**
     * Invalid patterns from the JSON test suite.
     */
    private static Stream<Arguments> invalidPatternProvider() {
        return Stream.of(// unclosed character class
        Arguments.of("[a-z"), // trailing escape character
        Arguments.of("\\"));
    }

    /**
     * Inputs that *should* match the supplied pattern.
     */
    private static Stream<Arguments> matchingInputProvider() {
        return Stream.of(Arguments.of("^\\d{3}$", "123"), // empty pattern with empty string
        Arguments.of("", ""), // wildcard pattern
        Arguments.of(".*", "any‑thing_123"));
    }

    /**
     * Inputs that *should not* match the supplied pattern.
     */
    private static Stream<Arguments> nonMatchingInputProvider() {
        return Stream.of(Arguments.of("^\\d{3}$", "12a"), // empty pattern does not match non‑empty string
        Arguments.of("", "nonEmpty"));
    }

    /**
     * Verify that a value matching the supplied regular expression is converted
     * successfully by the returned converter.
     */
    @Test
    void validInputIsConverted() {
        // a simple identity delegate converter
        Converter<String> delegate = value -> value;
        // pattern that accepts only digits
        Converter<String> validator = Converters.patternValidatingConverter(delegate, "\\d+");
        assertEquals("12345", validator.convert("12345"));
    }

    /**
     * Verify that a value *not* matching the supplied regular expression causes
     * the converter to throw an exception (the exact type is implementation
     * dependent, but it must be a RuntimeException).
     */
    @Test
    void invalidInputThrowsException() {
        Converter<String> delegate = value -> value;
        Converter<String> validator = Converters.patternValidatingConverter(delegate, "\\d+");
        assertThrows(RuntimeException.class, () -> validator.convert("abc"));
    }

    /**
     * Verify that providing an invalid regular expression string results in a
     * {@link PatternSyntaxException} being thrown when the converter is created.
     */
    @Test
    void invalidPatternStringThrowsPatternSyntaxException() {
        Converter<String> delegate = value -> value;
        assertThrows(PatternSyntaxException.class, () -> Converters.patternValidatingConverter(delegate, "[invalid"));
    }

    /**
     * Verify that passing {@code null} as the value to be converted results in a
     * {@link NullPointerException}. This mirrors the behaviour of the built‑in
     * converters which reject null inputs.
     */
    @Test
    void nullInputThrowsNullPointerException() {
        Converter<String> delegate = value -> value;
        Converter<String> validator = Converters.patternValidatingConverter(delegate, ".*");
        assertThrows(NullPointerException.class, () -> validator.convert(null));
    }

    /**
     * Valid regex pattern should be compiled without exception and a delegating
     * converter returned.
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\"")
    @MethodSource("validPatternProvider")
    void patternCompilation_validPattern_returnsConverter(String pattern) {
        Converter<String> identity = value -> value;
        Converter<String> result = Converters.patternValidatingConverter(identity, pattern);
        assertNotNull(result, "The method must return a non‑null Converter");
    }

    /**
     * Invalid regex (unclosed character class) must cause {@link PatternSyntaxException}
     * to propagate.
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\"")
    @MethodSource("invalidPatternProvider")
    void patternCompilation_invalidPattern_throwsPatternSyntaxException(String pattern) {
        Converter<String> identity = value -> value;
        assertThrows(PatternSyntaxException.class, () -> Converters.patternValidatingConverter(identity, pattern));
    }

    /**
     * Passing a {@code null} pattern string should cause {@link NullPointerException}
     * from {@link Pattern#compile(String)} to propagate.
     */
    @Test
    void patternCompilation_nullPattern_throwsNullPointerException() {
        Converter<String> identity = value -> value;
        // Explicit cast to String resolves the overload ambiguity between the
        // (Converter, Pattern) and (Converter, String) signatures.
        assertThrows(NullPointerException.class, () -> Converters.patternValidatingConverter(identity, (String) null));
    }

    /**
     * When the input string matches the regex, the returned converter should
     * delegate to the original converter and return the same value.
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\", value=\"{1}\"")
    @MethodSource("matchingInputProvider")
    void patternValidation_match_successfulConversion(String pattern, String value) {
        Converter<String> identity = value1 -> value1;
        Converter<String> validator = Converters.patternValidatingConverter(identity, pattern);
        assertEquals(value, validator.convert(value));
    }

    /**
     * If the input does not satisfy the regex, the converter must throw a
     * {@link RuntimeException}. The concrete type is not part of the public API,
     * therefore we only assert that it is a RuntimeException.
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\", value=\"{1}\"")
    @MethodSource("nonMatchingInputProvider")
    void patternValidation_mismatch_throwsRuntimeException(String pattern, String value) {
        Converter<String> identity = value1 -> value1;
        Converter<String> validator = Converters.patternValidatingConverter(identity, pattern);
        assertThrows(RuntimeException.class, () -> validator.convert(value));
    }

    @Test
    void delegateNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converters.patternValidatingConverter(null, "^.+$"));
    }
}
