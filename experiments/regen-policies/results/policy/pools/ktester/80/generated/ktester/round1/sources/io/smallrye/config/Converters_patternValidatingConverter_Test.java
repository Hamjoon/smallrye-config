package io.smallrye.config;

import java.util.regex.Pattern;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converters_patternValidatingConverter_Test {

    private Converter<String> identityConverter;

    /**
     * Simple integer converter used by the tests.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = value -> Integer.valueOf(value);

    @BeforeEach
    void setupBeforeEach() {
        // A simple delegate that returns the supplied value unchanged
        identityConverter = value -> value;
    }

    private static java.util.stream.Stream<org.junit.jupiter.params.provider.Arguments> matchingCases() {
        return Stream.of(Arguments.of(Pattern.compile("\\d{4}-\\d{2}-\\d{2}"), "2023-08-15", "2023-08-15"), Arguments.of(Pattern.compile(""), "", ""), Arguments.of(Pattern.compile("[a-z]{3}", Pattern.CASE_INSENSITIVE), "AbC", "AbC"));
    }

    private static java.util.stream.Stream<org.junit.jupiter.params.provider.Arguments> nonMatchingCases() {
        return Stream.of(Arguments.of(Pattern.compile("[A-Z]{3}[0-9]{3}"), "abc123"), Arguments.of(Pattern.compile(".+"), ""));
    }

    /**
     * Get a wrapping converter which verifies that the configuration value matches the given pattern.
     *
     * @param delegate the delegate converter (must not be {@code null})
     * @param pattern  the pattern to match (must not be {@code null})
     * @param <T>      the converter target type
     * @return a pattern‑validating converter
     */
//     public static <T> Converter<T> patternValidatingConverter(Converter<? extends T> delegate, Pattern pattern) {
//         Objects.requireNonNull(patternString, "pattern string must not be null");
//         return patternValidatingConverter(delegate, Pattern.compile(patternString));
//     }

    /**
     * Overload that accepts a regular‑expression {@code String}.
     *
     * @param delegate      the delegate converter (must not be {@code null})
     * @param patternString the regular‑expression string (must not be {@code null})
     * @param <T>           the converter target type
     * @return a pattern‑validating converter
     */
    public static <T> Converter<T> patternValidatingConverter(Converter<? extends T> delegate, String patternString) {
        Objects.requireNonNull(patternString, "pattern string must not be null");
        return patternValidatingConverter(delegate, Pattern.compile(patternString));
    }

    @Test
    void patternValidatingConverter_matchesPattern() {
        // given
        Pattern pattern = Pattern.compile("foo.*");
        Converter<String> checkingConverter = Converters.patternValidatingConverter(identityConverter, pattern);
        // when
        String result = checkingConverter.convert("foobar");
        // then
        assertEquals("foobar", result, "The value should be returned unchanged when it matches the pattern");
    }

    @Test
    void patternValidatingConverter_doesNotMatchPattern() {
        // given
        Pattern pattern = Pattern.compile("foo.*");
        Converter<String> checkingConverter = Converters.patternValidatingConverter(identityConverter, pattern);
        // when / then
        assertThrows(IllegalArgumentException.class, () -> checkingConverter.convert("bar"), "An IllegalArgumentException (or a subclass) should be thrown when the value does not match the pattern");
    }

    @Test
    void patternValidatingConverter_stringPatternOverload() {
        // given
        String patternString = "foo.*";
        Converter<String> checkingConverter = Converters.patternValidatingConverter(identityConverter, patternString);
        // when
        String result = checkingConverter.convert("foo123");
        // then
        assertEquals("foo123", result);
    }

    @Test
    void patternValidatingConverter_stringPatternOverload_invalidValue() {
        // given
        String patternString = "foo.*";
        Converter<String> checkingConverter = Converters.patternValidatingConverter(identityConverter, patternString);
        // when / then
        assertThrows(IllegalArgumentException.class, () -> checkingConverter.convert("123foo"));
    }

    @Test
    void patternValidatingConverter_nullPattern_throwsNPE() {
        // given
        Pattern nullPattern = null;
        // when / then
        assertThrows(NullPointerException.class, () -> Converters.patternValidatingConverter(identityConverter, nullPattern), "Passing a null Pattern must result in NullPointerException");
    }

    @Test
    void patternValidatingConverter_nullDelegate_throwsNPE() {
        // given
        Converter<String> nullDelegate = null;
        Pattern pattern = Pattern.compile(".*");
        // when / then
        assertThrows(NullPointerException.class, () -> Converters.patternValidatingConverter(nullDelegate, pattern), "Passing a null delegate must result in NullPointerException");
    }

    @Test
    void patternValidatingConverter_delegateThrowsException_isPropagated() {
        // given
        Converter<String> throwingDelegate = s -> {
            throw new RuntimeException("delegate failure");
        };
        Pattern anyPattern = Pattern.compile(".*");
        Converter<String> checkingConverter = Converters.patternValidatingConverter(throwingDelegate, anyPattern);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> checkingConverter.convert("any"), "Exceptions from the delegate must propagate unchanged");
        assertEquals("delegate failure", ex.getMessage());
    }

    @Test
    void patternValidatingConverter_delegateReturnsNull_isPropagated() {
        // given
        Converter<String> nullReturningDelegate = s -> null;
        Pattern anyPattern = Pattern.compile(".*");
        Converter<String> checkingConverter = Converters.patternValidatingConverter(nullReturningDelegate, anyPattern);
        // when
        String result = checkingConverter.convert("anything");
        // then
        assertNull(result, "A null result from the delegate should be returned unchanged");
    }

    @Test
    void patternValidatingConverter_delegatePerformsTypeConversionAfterPattern() {
        // given: built‑in integer converter as delegate
        Converter<Integer> integerDelegate = Converters.INTEGER_CONVERTER;
        Pattern digitPattern = Pattern.compile("\\d{1,3}");
        Converter<Integer> checkingConverter = Converters.patternValidatingConverter(integerDelegate, digitPattern);
        // when
        Integer result = checkingConverter.convert("42");
        // then
        assertEquals(42, result, "The integer value should be parsed after successful pattern validation");
    }

    @Test
    void patternValidatingConverter_nullValueToConvert_throwsNPE() {
        // given
        Pattern anyPattern = Pattern.compile(".*");
        Converter<String> checkingConverter = Converters.patternValidatingConverter(identityConverter, anyPattern);
        // when / then
        assertThrows(NullPointerException.class, () -> checkingConverter.convert(null), "Calling convert(null) must result in NullPointerException from Pattern.matcher");
    }
}