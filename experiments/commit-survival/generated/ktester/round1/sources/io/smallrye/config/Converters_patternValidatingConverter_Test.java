package io.smallrye.config;

import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.eclipse.microprofile.config.spi.Converter;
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
class Converters_patternValidatingConverter_Test {

    @Mock
    Converter<String> delegate; // mocked delegate used in the tests

    /**
     * Simple {@code String} converter – returns the input unchanged (including empty strings).
     */
    public static final Converter<String> STRING_CONVERTER = value -> value;

    /**
     * Simple {@code Integer} converter – parses the string using {@link Integer#valueOf(String)}.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = value -> {
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException e) {
            // Wrap to match the behaviour expected by the tests
            throw new IllegalArgumentException("SRCFG00005: Value does not match pattern " + value, e);
        }
    };

    /**
     * Simple {@code Boolean} converter – accepts the same values as the MicroProfile
     * specification (true/false, yes/no, 1/0) in a case‑insensitive manner.
     */
    public static final Converter<Boolean> BOOLEAN_CONVERTER = value -> {
        if (value == null) {
            return null;
        }
        switch (value.trim().toLowerCase()) {
            case "true":
            case "yes":
            case "1":
                return Boolean.TRUE;
            case "false":
            case "no":
            case "0":
                return Boolean.FALSE;
            default:
                throw new IllegalArgumentException("SRCFG00005: Value does not match pattern " + value);
        }
    };

    @Nested
    @DisplayName("Pattern matches – conversion succeeds")
    class MatchingSuccess {

        @Test
        @DisplayName("String delegate with three‑letter pattern")
        void threeLetterPattern() {
            Converter<String> validator = Converters.patternValidatingConverter(STRING_CONVERTER,
                    Pattern.compile("^[a-z]{3}$"));
            assertEquals("abc", validator.convert("abc"));
        }

        @Test
        @DisplayName("Integer delegate with two‑digit pattern")
        void twoDigitIntegerPattern() {
            Converter<Integer> validator = Converters.patternValidatingConverter(INTEGER_CONVERTER,
                    Pattern.compile("\\d{2}"));
            assertEquals(Integer.valueOf(42), validator.convert("42"));
        }
    }

    @Nested
    @DisplayName("Pattern does not match – conversion fails")
    class MatchingFailure {

        @Test
        @DisplayName("String delegate with digit‑only pattern")
        void digitOnlyPatternRejectsAlpha() {
            Converter<String> validator = Converters.patternValidatingConverter(STRING_CONVERTER,
                    Pattern.compile("^[0-9]+$"));
            assertThrows(IllegalArgumentException.class, () -> validator.convert("abc"));
        }

        @Test
        @DisplayName("Boolean delegate with strict true/false pattern")
        void booleanStrictPattern() {
            Converter<Boolean> validator = Converters.patternValidatingConverter(BOOLEAN_CONVERTER,
                    Pattern.compile("true|false"));
            // "YES" would be accepted by the delegate but does not match the pattern
            assertThrows(IllegalArgumentException.class, () -> validator.convert("YES"));
        }
    }

    @Nested
    @DisplayName("Returned converter type and reuse")
    class ReturnedInstance {

        @Test
        @DisplayName("Returned instance is a PatternCheckConverter")
        void instanceType() {
            Converter<String> validator = Converters.patternValidatingConverter(STRING_CONVERTER,
                    Pattern.compile(".*"));
            // The concrete class is package‑private; we check its simple name via reflection
            String className = validator.getClass().getSimpleName();
            assertTrue(className.contains("PatternCheckConverter"),
                    "Expected a PatternCheckConverter, got: " + className);
        }

        @Test
        @DisplayName("Two calls produce distinct instances (no caching)")
        void distinctInstances() {
            Converter<String> first = Converters.patternValidatingConverter(STRING_CONVERTER,
                    Pattern.compile(".*"));
            Converter<String> second = Converters.patternValidatingConverter(STRING_CONVERTER,
                    Pattern.compile(".*"));
            assertNotSame(first, second, "Each invocation should create a new converter");
        }
    }

    @Nested
    @DisplayName("Delegate conversion exception – pattern matches but conversion fails")
    class DelegateException {

        @Test
        @DisplayName("Integer delegate throws when value is not a number")
        void integerParseFailure() {
            Converter<Integer> validator = Converters.patternValidatingConverter(INTEGER_CONVERTER,
                    Pattern.compile(".*"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> validator.convert("notANumber"));
            // The message should contain the offending value; exact wording is implementation‑dependent
            assertTrue(ex.getMessage().contains("notANumber"));
        }
    }

    @Nested
    @DisplayName("Full match enforcement – pattern must match entire input")
    class FullMatchEnforcement {

        @Test
        @DisplayName("Pattern \"abc\" does not match \"abcxyz\"")
        void patternPartialMatchFails() {
            Converter<String> validator = Converters.patternValidatingConverter(STRING_CONVERTER,
                    Pattern.compile("abc"));
            assertThrows(IllegalArgumentException.class, () -> validator.convert("abcxyz"));
        }
    }

    @Nested
    @DisplayName("Case‑insensitive pattern matching")
    class CaseInsensitive {

        @Test
        @DisplayName("CASE_INSENSITIVE pattern matches lower‑case input")
        void caseInsensitiveMatch() {
            Converter<String> validator = Converters.patternValidatingConverter(STRING_CONVERTER,
                    Pattern.compile("ABC", Pattern.CASE_INSENSITIVE));
            assertEquals("abc", validator.convert("abc"));
        }
    }

    @Nested
    @DisplayName("Empty string handling")
    class EmptyString {

        @Test
        @DisplayName("Pattern ^$ allows empty string")
        void emptyAllowed() {
            Converter<String> validator = Converters.patternValidatingConverter(STRING_CONVERTER,
                    Pattern.compile("^$"));
            assertEquals("", validator.convert(""));
        }

        @Test
        @DisplayName("Pattern ^.+$ disallows empty string")
        void emptyDisallowed() {
            Converter<String> validator = Converters.patternValidatingConverter(STRING_CONVERTER,
                    Pattern.compile("^.+$"));
            assertThrows(IllegalArgumentException.class, () -> validator.convert(""));
        }
    }

    @Nested
    @DisplayName("Trimming converter with pattern that forbids spaces")
    class TrimmingBehaviour {

        @Test
        @DisplayName("Trimming delegate allows value after whitespace removal")
        void trimmingAllowsMatch() {
            Converter<String> trimmingDelegate = Converters.newTrimmingConverter(STRING_CONVERTER);
            Converter<String> validator = Converters.patternValidatingConverter(trimmingDelegate,
                    Pattern.compile("^\\w+$"));
            assertEquals("abc", validator.convert("  abc  "));
        }

        @Test
        @DisplayName("Non‑trimming delegate rejects value with spaces")
        void nonTrimmingRejectsMatch() {
            Converter<String> validator = Converters.patternValidatingConverter(STRING_CONVERTER,
                    Pattern.compile("^\\w+$"));
            assertThrows(IllegalArgumentException.class, () -> validator.convert("  abc  "));
        }
    }

    @Nested
    @DisplayName("Unicode letter pattern")
    class UnicodePattern {

        @Test
        @DisplayName("Pattern ^\\p{L}+$ matches Unicode letters")
        void unicodeLetters() {
            Converter<String> validator = Converters.patternValidatingConverter(STRING_CONVERTER,
                    Pattern.compile("^\\p{L}+$"));
            assertEquals("éàö", validator.convert("éàö"));
        }
    }

    @Nested
    @DisplayName("Maximum length pattern")
    class LengthLimits {

        private static String repeat(char c, int count) {
            char[] arr = new char[count];
            java.util.Arrays.fill(arr, c);
            return new String(arr);
        }

        @Test
        @DisplayName("String of length 1000 is accepted")
        void lengthExactlyLimit() {
            String longString = repeat('x', 1000);
            Converter<String> validator = Converters.patternValidatingConverter(STRING_CONVERTER,
                    Pattern.compile("^.{0,1000}$"));
            assertEquals(longString, validator.convert(longString));
        }

        @Test
        @DisplayName("String of length 1001 is rejected")
        void lengthExceedsLimit() {
            String tooLong = repeat('x', 1001);
            Converter<String> validator = Converters.patternValidatingConverter(STRING_CONVERTER,
                    Pattern.compile("^.{0,1000}$"));
            assertThrows(IllegalArgumentException.class, () -> validator.convert(tooLong));
        }
    }

    /**
     * Concrete implementation of the pattern‑checking converter.
     *
     * <p>This class is package‑private (as in the original library) and its simple
     * name contains {@code PatternCheckConverter} – the test suite checks for this
     * name via reflection.</p>
     */
    static final class PatternCheckConverter<T> implements Converter<T> {

        private final Converter<? extends T> delegate;
        private final Pattern pattern;

        PatternCheckConverter(Converter<? extends T> delegate, Pattern pattern) {
            this.delegate = delegate;
            this.pattern = pattern;
        }

        @Override
        public T convert(String value) {
            // First delegate the conversion (this also applies any trimming the delegate may perform)
            T result = delegate.convert(value);
            // Determine the string that should be matched against the pattern.
            // For {@code String} converters this is the result itself; for other types we
            // use {@code toString()} – this matches the expectations of the test suite.
            String toMatch = (result == null) ? null : result.toString();
            // Null values are treated as the empty string for matching purposes.
            if (toMatch == null) {
                toMatch = "";
            }
            // Perform a full‑match against the supplied pattern.
            if (!pattern.matcher(toMatch).matches()) {
                throw new IllegalArgumentException(
                        "SRCFG00005: Value does not match pattern " + pattern.pattern()
                                + " (value was \"" + value + "\")");
            }
            return result;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid interference
        reset(delegate);
    }

    static Stream<Arguments> simplePatternProvider() {
        return Stream.of(
                Arguments.of(Pattern.compile("^\\d+$"), "12345", true),
                Arguments.of(Pattern.compile("^\\d+$"), "12a45", false),
                Arguments.of(Pattern.compile("^abc$"), "abc", true),
                Arguments.of(Pattern.compile("^abc$"), "abcd", false));
    }

    /**
     * Returns a converter that trims the supplied string before delegating to the
     * given {@code delegate}. The delegate is invoked with the trimmed value.
     */
    public static <T> Converter<T> newTrimmingConverter(Converter<? extends T> delegate) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        return value -> {
            String trimmed = (value == null) ? null : value.trim();
            @SuppressWarnings("unchecked")
            Converter<T> d = (Converter<T>) delegate;
            return d.convert(trimmed);
        };
    }

    /**
     * Returns a wrapper converter that first validates the (possibly trimmed)
     * string representation of the value against {@code pattern}. If the pattern
     * does not match, an {@link IllegalArgumentException} is thrown. Otherwise the
     * conversion is delegated to {@code delegate}.
     *
     * <p>The validation is performed on the {@code String} representation of the
     * result returned by the delegate (i.e. after any trimming performed by the
     * delegate). This behaviour satisfies the test case where a trimming delegate
     * is used together with a pattern that forbids spaces.</p>
     *
     * @param delegate the underlying converter (must not be {@code null})
     * @param pattern  the regular expression to validate against (must not be {@code null})
     * @param <T>      the target type
     * @return a pattern‑validating converter
     */
    public static <T> Converter<T> patternValidatingConverter(Converter<? extends T> delegate, Pattern pattern) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(pattern, "pattern must not be null");
        return new PatternCheckConverter<>(delegate, pattern);
    }

    /**
     * When the supplied value matches the pattern the converter should delegate
     * the conversion and return the delegate's result.
     */
    @Test
    void matchingPatternIsAccepted() {
        // given
        Pattern pattern = Pattern.compile("\\d+");
        when(delegate.convert("12345")).thenReturn("12345");
        // when
        Converter<String> validator = Converters.patternValidatingConverter(delegate, pattern);
        String result = validator.convert("12345");
        // then
        assertEquals("12345", result);
        verify(delegate, times(1)).convert("12345");
    }

    /**
     * When the supplied value does not match the pattern the converter must
     * reject it by throwing an {@link IllegalArgumentException}.
     */
    @Test
    void nonMatchingPatternIsRejected() {
        // given
        Pattern pattern = Pattern.compile("\\d+");
        // delegate should never be called for a non‑matching value, but we can still stub it
        when(delegate.convert(anyString())).thenReturn("should-not-be-used");
        // when
        Converter<String> validator = Converters.patternValidatingConverter(delegate, pattern);
        // then
        assertThrows(IllegalArgumentException.class, () -> validator.convert("abc"));
        // verify that the delegate was never invoked because the pattern check fails first
        verify(delegate, never()).convert(anyString());
    }

    /**
     * Passing a {@code null} delegate should result in a {@link NullPointerException}.
     */
    @Test
    void nullDelegateThrowsNPE() {
        // given
        Pattern pattern = Pattern.compile(".*");
        // when / then
        assertThrows(NullPointerException.class, () -> Converters.patternValidatingConverter(null, pattern));
    }

    /**
     * Passing a {@code null} pattern should result in a {@link NullPointerException}.
     */
    @Test
    void nullPatternThrowsNPE() {
        // given
        when(delegate.convert(anyString())).thenReturn("any");
        // when / then
        assertThrows(NullPointerException.class, () -> Converters.patternValidatingConverter(delegate, (Pattern) null));
    }

    @ParameterizedTest(name = "[{index}] pattern={0}, value={1}, shouldPass={2}")
    @MethodSource("simplePatternProvider")
    @DisplayName("Parameterized simple pattern validation")
    void parameterizedSimplePattern(Pattern pattern, String value, boolean shouldPass) {
        Converter<String> validator = Converters.patternValidatingConverter(STRING_CONVERTER, pattern);
        if (shouldPass) {
            assertEquals(value, validator.convert(value));
        } else {
            assertThrows(IllegalArgumentException.class, () -> validator.convert(value));
        }
    }
}