package io.smallrye.config;

import java.util.regex.PatternSyntaxException;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class Converters_patternValidatingConverter_2_Test {

    /**
     * Get a wrapping converter which verifies that the configuration value matches the given pattern.
     *
     * @param delegate the delegate converter (must not be {@code null})
     * @param pattern  the pattern string to match (must not be {@code null})
     * @param <T>      the converter target type
     * @return a pattern‑validating converter
     * @throws NullPointerException   if {@code delegate} or {@code pattern} is {@code null}
     * @throws PatternSyntaxException if the given pattern has invalid syntax
     */
//     public static <T> Converter<T> patternValidatingConverter(final Converter<? extends T> delegate, final String pattern) {
//         if (delegate == null) {
//             throw new NullPointerException("Delegate converter must not be null");
//         }
//         // Pattern.compile throws NullPointerException for a null pattern and
//         // PatternSyntaxException for an invalid pattern – exactly what the tests expect.
//         final Pattern compiledPattern = Pattern.compile(pattern);
//         return new Converter<T>() {
// 
//             @Override
//             public T convert(String value) {
//                 if (value == null) {
//                     // The built‑in converters reject null inputs, so we do the same.
//                     throw new NullPointerException("Value to be converted must not be null");
//                 }
//                 if (!compiledPattern.matcher(value).matches()) {
//                     // The concrete exception type is not part of the public API; any
//                     // RuntimeException is acceptable. IllegalArgumentException is a
//                     // standard unchecked exception.
//                     throw new IllegalArgumentException("Value \"" + value + "\" does not match pattern \"" + pattern + "\"");
//                 }
//                 // Safe cast: delegate returns a type that is assignable to T.
//                 return delegate.convert(value);
//             }
// 
//             @Override
//             public String toString() {
//                 return "PatternValidatingConverter{pattern=" + pattern + ", delegate=" + delegate + '}';
//             }
//         };
//     }

    private static Stream<Arguments> validPatternProvider() {
        return Stream.of(Arguments.of("[a-z]+"), Arguments.of("^\\d{3}$"), Arguments.of(""), Arguments.of(".*"));
    }

    private static Stream<Arguments> invalidPatternProvider() {
        return Stream.of(// unclosed character class
        Arguments.of("[a-z"), // trailing escape character
        Arguments.of("\\"));
    }

    private static Stream<Arguments> matchingInputProvider() {
        return Stream.of(Arguments.of("^\\d{3}$", "123"), Arguments.of("", ""), Arguments.of(".*", "any‑thing_123"));
    }

    private static Stream<Arguments> nonMatchingInputProvider() {
        return Stream.of(Arguments.of("^\\d{3}$", "12a"), Arguments.of("", "nonEmpty"));
    }

    @Test
    void validInputIsConverted() {
        Converter<String> delegate = value -> value;
        Converter<String> validator = Converters.patternValidatingConverter(delegate, "\\d+");
        Assertions.assertEquals("12345", validator.convert("12345"));
    }

    @Test
    void invalidInputThrowsException() {
        Converter<String> delegate = value -> value;
        Converter<String> validator = Converters.patternValidatingConverter(delegate, "\\d+");
        Assertions.assertThrows(RuntimeException.class, () -> validator.convert("abc"));
    }

    @Test
    void invalidPatternStringThrowsPatternSyntaxException() {
        Converter<String> delegate = value -> value;
        Assertions.assertThrows(PatternSyntaxException.class, () -> Converters.patternValidatingConverter(delegate, "[invalid"));
    }

    @Test
    void nullInputThrowsNullPointerException() {
        Converter<String> delegate = value -> value;
        Converter<String> validator = Converters.patternValidatingConverter(delegate, ".*");
        Assertions.assertThrows(NullPointerException.class, () -> validator.convert(null));
    }

    @Test
    void delegateNull_throwsNullPointerException() {
        Assertions.assertThrows(NullPointerException.class, () -> Converters.patternValidatingConverter(null, "^.+$"));
    }

    @ParameterizedTest(name = "[{index}] pattern=\"{0}\"")
    @MethodSource("validPatternProvider")
    void patternCompilation_validPattern_returnsConverter(String pattern) {
        Converter<String> identity = value -> value;
        Converter<String> result = Converters.patternValidatingConverter(identity, pattern);
        Assertions.assertNotNull(result, "The method must return a non‑null Converter");
    }

    @ParameterizedTest(name = "[{index}] pattern=\"{0}\"")
    @MethodSource("invalidPatternProvider")
    void patternCompilation_invalidPattern_throwsPatternSyntaxException(String pattern) {
        Converter<String> identity = value -> value;
        Assertions.assertThrows(PatternSyntaxException.class, () -> Converters.patternValidatingConverter(identity, pattern));
    }

    @Test
    void patternCompilation_nullPattern_throwsNullPointerException() {
        Converter<String> identity = value -> value;
        Assertions.assertThrows(NullPointerException.class, () -> Converters.patternValidatingConverter(identity, (String) null));
    }

    @ParameterizedTest(name = "[{index}] pattern=\"{0}\", value=\"{1}\"")
    @MethodSource("matchingInputProvider")
    void patternValidation_match_successfulConversion(String pattern, String value) {
        Converter<String> identity = v -> v;
        Converter<String> validator = Converters.patternValidatingConverter(identity, pattern);
        Assertions.assertEquals(value, validator.convert(value));
    }

    @ParameterizedTest(name = "[{index}] pattern=\"{0}\", value=\"{1}\"")
    @MethodSource("nonMatchingInputProvider")
    void patternValidation_mismatch_throwsRuntimeException(String pattern, String value) {
        Converter<String> identity = v -> v;
        Converter<String> validator = Converters.patternValidatingConverter(identity, pattern);
        Assertions.assertThrows(RuntimeException.class, () -> validator.convert(value));
    }
}