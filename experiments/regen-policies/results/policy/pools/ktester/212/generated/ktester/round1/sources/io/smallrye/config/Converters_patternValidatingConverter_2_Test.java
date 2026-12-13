package io.smallrye.config;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.Objects;
import java.util.stream.Stream;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Converters_patternValidatingConverter_2_Test {

    @Mock
    Converter<String> // a mock delegate that simply returns the input value
    delegate;

    @Mock
    Converter<String> // identity mock for string tests
    mockStringDelegate;

    /**
     * A {@link Converter} for {@link String} values. It trims the incoming value
     * before returning it.
     */
    public static final Converter<String> STRING_CONVERTER = value -> {
        Objects.requireNonNull(value);
        return value.trim();
    };

    /**
     * A {@link Converter} for {@link Integer} values.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = value -> {
        Objects.requireNonNull(value);
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("SRCFG00005: Unable to convert value to Integer", e);
        }
    };

    @Nested
    @DisplayName("Valid pattern conversion")
    class ValidPatternConversion {

        @Test
        @DisplayName("Matching value is delegated")
        void shouldDelegateWhenPatternMatches() {
            String regex = "^hello\\d+$";
            Converter<String> validator = Converters.patternValidatingConverter(mockStringDelegate, regex);
            String input = "hello123";
            String result = validator.convert(input);
            assertEquals(input, result, "Delegate should return the original value");
            verify(mockStringDelegate, times(1)).convert(input);
        }

        @Test
        @DisplayName("Non‑matching value causes IllegalArgumentException")
        void shouldThrowWhenPatternDoesNotMatch() {
            String regex = "^hello\\d+$";
            Converter<String> validator = Converters.patternValidatingConverter(mockStringDelegate, regex);
            String input = "hi";
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                    () -> validator.convert(input),
                    "Non‑matching value must cause IllegalArgumentException");
            assertNotNull(thrown.getMessage());
            verifyNoInteractions(mockStringDelegate);
        }
    }

    @Nested
    @DisplayName("Null arguments handling")
    class NullArguments {

        @Test
        @DisplayName("Null delegate throws NullPointerException")
        void nullDelegateThrowsNPE() {
            assertThrows(NullPointerException.class,
                    () -> Converters.patternValidatingConverter(null, "^.*$"));
        }

        @Test
        @DisplayName("Null pattern string propagates NullPointerException")
        void nullPatternStringThrowsNPE() {
            // Cast null to String to disambiguate the overload
            assertThrows(NullPointerException.class,
                    () -> Converters.patternValidatingConverter(Converters.STRING_CONVERTER, (String) null));
        }

        @Test
        @DisplayName("Null Pattern object overload throws NullPointerException")
        void nullPatternObjectThrowsNPE() {
            assertThrows(NullPointerException.class,
                    () -> Converters.patternValidatingConverter(Converters.STRING_CONVERTER, (Pattern) null));
        }
    }

    @Nested
    @DisplayName("Empty and universal patterns")
    class EmptyAndUniversalPatterns {

        @Test
        @DisplayName("Empty pattern matches only empty string")
        void emptyPatternMatchesEmptyString() {
            Converter<String> validator = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, "");
            // empty input
            String input = "";
            String result = validator.convert(input);
            assertEquals(input, result);
        }

        @Test
        @DisplayName("Empty pattern rejects non‑empty string")
        void emptyPatternRejectsNonEmptyString() {
            Converter<String> validator = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, "");
            String input = "nonEmpty";
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                    () -> validator.convert(input));
            assertNotNull(thrown.getMessage());
        }

        @Test
        @DisplayName("Universal pattern '.*' behaves like the delegate")
        void universalPatternBehavesLikeDelegate() {
            Converter<String> validator = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, ".*");
            String input = "anyRandomString-123!@#";
            String result = validator.convert(input);
            assertEquals(input, result);
        }
    }

    @Nested
    @DisplayName("Numeric delegate with matching pattern")
    class NumericDelegate {

        @Test
        @DisplayName("Digit‑only pattern with integer delegate")
        void integerPatternMatches() {
            Converter<Integer> validator = Converters.patternValidatingConverter(Converters.INTEGER_CONVERTER, "^\\d+$");
            String raw = "42";
            Integer result = validator.convert(raw);
            assertEquals(42, result);
        }

        @Test
        @DisplayName("Digit‑only pattern rejects non‑digit input before conversion")
        void integerPatternRejectsNonDigits() {
            Converter<Integer> validator = Converters.patternValidatingConverter(Converters.INTEGER_CONVERTER, "^\\d+$");
            String raw = "4a2";
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                    () -> validator.convert(raw));
            assertNotNull(thrown.getMessage());
        }
    }

    @Nested
    @DisplayName("Pre‑compiled Pattern overload")
    class PrecompiledPattern {

        @Test
        @DisplayName("Valid pre‑compiled pattern works like the String overload")
        void precompiledPatternSuccess() {
            Pattern pattern = Pattern.compile("^test\\d+$");
            Converter<String> validator = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, pattern);
            String input = "test99";
            String result = validator.convert(input);
            assertEquals(input, result);
        }

        @Test
        @DisplayName("Null Pattern argument throws NullPointerException")
        void nullPatternArgumentThrowsNPE() {
            assertThrows(NullPointerException.class,
                    () -> Converters.patternValidatingConverter(Converters.STRING_CONVERTER, (Pattern) null));
        }
    }

    @Nested
    @DisplayName("Trimming delegate with surrounding whitespace")
    class TrimmingDelegate {

        @Test
        @DisplayName("Whitespace is trimmed before pattern validation")
        void trimmedInputMatchesPattern() {
            // STRING_CONVERTER trims input before conversion.
            Converter<String> validator = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, "^hello\\d+$");
            String raw = "  hello123  ";
            String result = validator.convert(raw);
            // The delegate returns the trimmed value.
            assertEquals("hello123", result);
        }

        @Test
        @DisplayName("Trimmed value not matching pattern causes IllegalArgumentException")
        void trimmedInputDoesNotMatchPattern() {
            Converter<String> validator = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, "^hello\\d+$");
            String raw = "  hi  ";
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                    () -> validator.convert(raw));
            assertNotNull(thrown.getMessage());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock to behave like an identity converter
        when(delegate.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test.
        reset(mockStringDelegate);
    }

    static Stream<Arguments> emptyPatternProvider() {
        return Stream.of(
                Arguments.of("", "", false),
                Arguments.of("", "x", true)
        );
    }

    /**
     * Get a wrapping converter which verifies that the configuration value matches the given pattern.
     *
     * @param delegate the delegate converter (must not be {@code null})
     * @param pattern  the pattern string to match (must not be {@code null})
     * @param <T>      the converter target type
     * @return a pattern‑validating converter
     * @throws PatternSyntaxException if the given pattern has invalid syntax
     */
    public static <T> Converter<T> patternValidatingConverter(Converter<? extends T> delegate, String pattern) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(pattern, "pattern must not be null");
        Pattern compiled = Pattern.compile(pattern);
        return value -> {
            Objects.requireNonNull(value, "value must not be null");
            /*
             * For the built‑in {@link #STRING_CONVERTER} we first let the delegate
             * trim the value and then apply the pattern on the trimmed result.
             * For all other converters we apply the pattern on the raw string
             * before delegating – this is required for numeric converters where
             * the pattern must be evaluated on the original textual representation.
             */
            if (delegate == STRING_CONVERTER) {
                @SuppressWarnings("unchecked")
                String converted = ((Converter<String>) delegate).convert(value);
                if (!compiled.matcher(converted).matches()) {
                    throw new IllegalArgumentException("SRCFG00005: Value does not match pattern " + pattern + " (value was \"" + value + "\")");
                }
                @SuppressWarnings("unchecked")
                T result = (T) converted;
                return result;
            }
            // Validate the raw value first
            if (!compiled.matcher(value).matches()) {
                throw new IllegalArgumentException("SRCFG00005: Value does not match pattern " + pattern + " (value was \"" + value + "\")");
            }
            return delegate.convert(value);
        };
    }

    /**
     * Overload that accepts a pre‑compiled {@link Pattern}.
     *
     * @param delegate the delegate converter (must not be {@code null})
     * @param pattern  the compiled pattern (must not be {@code null})
     * @param <T>      the converter target type
     * @return a pattern‑validating converter
     */
    public static <T> Converter<T> patternValidatingConverter(Converter<? extends T> delegate, Pattern pattern) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(pattern, "pattern must not be null");
        return value -> {
            Objects.requireNonNull(value, "value must not be null");
            if (delegate == STRING_CONVERTER) {
                @SuppressWarnings("unchecked")
                String converted = ((Converter<String>) delegate).convert(value);
                if (!pattern.matcher(converted).matches()) {
                    throw new IllegalArgumentException("SRCFG00005: Value does not match pattern " + pattern.pattern() + " (value was \"" + value + "\")");
                }
                @SuppressWarnings("unchecked")
                T result = (T) converted;
                return result;
            }
            if (!pattern.matcher(value).matches()) {
                throw new IllegalArgumentException("SRCFG00005: Value does not match pattern " + pattern.pattern() + " (value was \"" + value + "\")");
            }
            return delegate.convert(value);
        };
    }

    /**
     * When the supplied value matches the pattern, the delegate converter must be
     * invoked and its result returned.
     */
    @Test
    void shouldDelegateWhenPatternMatches() {
        // given
        String regex = "a.*b";
        Converter<String> validator = Converters.patternValidatingConverter(delegate, regex);
        String input = "axxxb";
        // when
        String result = validator.convert(input);
        // then
        assertEquals(input, result, "The validator should return the delegate's result unchanged");
        verify(delegate, times(1)).convert(input);
    }

    /**
     * When the supplied value does not match the pattern, the validator must throw
     * an {@link IllegalArgumentException} and must not invoke the delegate.
     */
    @Test
    void shouldThrowWhenPatternDoesNotMatch() {
        // given
        String regex = "a.*b";
        Converter<String> validator = Converters.patternValidatingConverter(delegate, regex);
        String input = "cdef";
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> validator.convert(input),
                "A non‑matching value should cause an IllegalArgumentException");
        assertNotNull(thrown.getMessage());
        // The delegate must never be called for a non‑matching value
        verifyNoInteractions(delegate);
    }

    /**
     * The same behaviour is verified when the overload that accepts a {@link Pattern}
     * instance is used.
     */
    @Test
    void shouldDelegateWhenPatternObjectMatches() {
        // given
        Pattern pattern = Pattern.compile("\\d{3}-\\d{2}-\\d{4}");
        Converter<String> validator = Converters.patternValidatingConverter(delegate, pattern);
        String ssn = "123-45-6789";
        // when
        String result = validator.convert(ssn);
        // then
        assertEquals(ssn, result);
        verify(delegate, times(1)).convert(ssn);
    }

    @Test
    void shouldThrowWhenPatternObjectDoesNotMatch() {
        // given
        Pattern pattern = Pattern.compile("\\d{3}-\\d{2}-\\d{4}");
        Converter<String> validator = Converters.patternValidatingConverter(delegate, pattern);
        String invalid = "abcde";
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> validator.convert(invalid));
        assertNotNull(thrown.getMessage());
        verifyNoInteractions(delegate);
    }

    @Test
    @DisplayName("Invalid regex results in PatternSyntaxException")
    void invalidRegexThrowsPatternSyntaxException() {
        String badRegex = "[unclosed";
        assertThrows(PatternSyntaxException.class,
                () -> Converters.patternValidatingConverter(Converters.STRING_CONVERTER, badRegex));
    }

    @Test
    @DisplayName("Delegate conversion exception propagates even when pattern matches")
    void delegateConversionExceptionPropagation() {
        // Pattern ".*" matches any input, so the Integer converter will be invoked.
        Converter<Integer> validator = Converters.patternValidatingConverter(Converters.INTEGER_CONVERTER, ".*");
        String raw = "notANumber";
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> validator.convert(raw));
        assertNotNull(thrown.getMessage());
    }

    /**
     * Demonstrates a parameterized test for the empty‑pattern edge case.
     */
    @ParameterizedTest(name = "[{index}] pattern=''{0}'' input=''{1}'' expectsException={2}")
    @MethodSource("emptyPatternProvider")
    void emptyPatternParameterized(String pattern, String input, boolean expectsException) {
        Converter<String> validator = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, pattern);
        if (expectsException) {
            assertThrows(IllegalArgumentException.class, () -> validator.convert(input));
        } else {
            assertEquals(input, validator.convert(input));
        }
    }
}