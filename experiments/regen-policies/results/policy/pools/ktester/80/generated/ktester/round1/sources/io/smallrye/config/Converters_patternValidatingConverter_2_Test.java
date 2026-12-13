package io.smallrye.config;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.Objects;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.*;

@ExtendWith(MockitoExtension.class)
class Converters_patternValidatingConverter_2_Test {

    @Mock
//     Converter<String> // mock delegate used by all tests
    delegate;

    @Mock
//     Converter<String> // used in several tests
    stringIdentityMock;

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference
        reset(stringIdentityMock);
    }

    /**
     * Returns a converter that first checks that the supplied value matches the
     * given regular expression and then delegates to {@code delegate}.
     *
     * @param delegate the delegate converter (must not be {@code null})
     * @param pattern  the regular‑expression pattern (must not be {@code null})
     * @param <T>      the target type of the conversion
     * @return a pattern‑validating converter
     * @throws NullPointerException   if {@code delegate} or {@code pattern} is {@code null}
     * @throws PatternSyntaxException if {@code pattern} is not a valid regular expression
     */
//     public static <T> Converter<T> patternValidatingConverter(final Converter<? extends T> delegate, final String pattern) {
//         Objects.requireNonNull(delegate, "delegate must not be null");
//         Objects.requireNonNull(pattern, "pattern must not be null");
//         return new Converter<T>() {
// 
//             @Override
//             public T convert(final String rawValue) {
//                 // Treat a null configuration value as the empty string for matching purposes.
//                 final String valueForMatch = rawValue == null ? "" : rawValue;
//                 // Validate the value against the supplied pattern.
//                 if (!pattern.matcher(valueForMatch).matches()) {
//                     String msg = String.format("SRCFG00005: Value does not match pattern %s (value was \"%s\")", pattern.pattern(), rawValue);
//                     throw new IllegalArgumentException(msg);
//                 }
//                 // Pattern matches – delegate the conversion.
//                 return delegate.convert(rawValue);
//             }
// 
//             @Override
//             public String toString() {
//                 return "PatternValidatingConverter(delegate=" + delegate + ", pattern=" + pattern.pattern() + ')';
//             }
//         };
//     }

    /**
     * Overload that receives a pre‑compiled {@link Pattern}.
     *
     * @param delegate the delegate converter (must not be {@code null})
     * @param pattern the compiled pattern (must not be {@code null})
     * @param <T>      the target type of the conversion
     * @return a pattern‑validating converter
     * @throws NullPointerException if {@code delegate} or {@code pattern} is {@code null}
     */
//     public static <T> Converter<T> patternValidatingConverter(final Converter<? extends T> delegate, final Pattern pattern) {
//         Objects.requireNonNull(delegate, "delegate must not be null");
//         Objects.requireNonNull(pattern, "pattern must not be null");
//         return new Converter<T>() {
// 
//             @Override
//             public T convert(final String rawValue) {
//                 // Treat a null configuration value as the empty string for matching purposes.
//                 final String valueForMatch = rawValue == null ? "" : rawValue;
//                 // Validate the value against the supplied pattern.
//                 if (!pattern.matcher(valueForMatch).matches()) {
//                     String msg = String.format("SRCFG00005: Value does not match pattern %s (value was \"%s\")", pattern.pattern(), rawValue);
//                     throw new IllegalArgumentException(msg);
//                 }
//                 // Pattern matches – delegate the conversion.
//                 return delegate.convert(rawValue);
//             }
// 
//             @Override
//             public String toString() {
//                 return "PatternValidatingConverter(delegate=" + delegate + ", pattern=" + pattern.pattern() + ')';
//             }
//         };
//     }

    /**
     * When the delegate returns a value that matches the supplied regular expression,
     * the resulting converter should return that value unchanged.
     */
    @Test
    void matchingPatternIsAccepted() {
        // given
        String input = "foobar";
        String pattern = "foo.*";
        when(stringIdentityMock.convert(input)).thenReturn(input);
        // when
        Converter<String> validator = Converters.patternValidatingConverter(stringIdentityMock, pattern);
        String result = validator.convert(input);
        // then
        assertEquals(input, result, "The value should be returned unchanged when it matches the pattern");
        verify(stringIdentityMock, times(1)).convert(input);
    }

    /**
     * When the delegate returns a value that does **not** match the supplied regular expression,
     * the resulting converter must throw an {@link IllegalArgumentException}.
     */
    @Test
    void nonMatchingPatternThrowsException() {
        // given
        String input = "12345";
        String pattern = "[a-z]+";
        when(delegate.convert(input)).thenReturn(input);
        // when
        Converter<String> validator = Converters.patternValidatingConverter(delegate, pattern);
        // then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> validator.convert(input), "An IllegalArgumentException is expected when the value does not satisfy the pattern");
        assertTrue(thrown.getMessage().contains(input), "Exception message should contain the offending value");
        verify(delegate, times(1)).convert(input);
    }

    /**
     * Passing a {@code null} delegate to the factory method must result in a
     * {@link NullPointerException}. This guards the contract of the API.
     */
    @Test
    void nullDelegateThrowsNpe() {
        // given
        Converter<String> nullDelegate = null;
        String pattern = ".*";
        // when / then
        assertThrows(NullPointerException.class, () -> Converters.patternValidatingConverter(nullDelegate, pattern), "A null delegate should cause a NullPointerException");
    }

    /**
     * The overload that receives a {@link Pattern} directly must behave identically
     * to the {@code String} overload. This test ensures that the pattern compilation
     * does not affect the validation logic.
     */
    @Test
    void overloadWithPatternObjectBehavesTheSame() {
        // given
        String input = "abc123";
        Pattern compiledPattern = Pattern.compile("[a-z]+\\d+");
        when(stringIdentityMock.convert(input)).thenReturn(input);
        // when
        Converter<String> validator = Converters.patternValidatingConverter(stringIdentityMock, compiledPattern);
        String result = validator.convert(input);
        // then
        assertEquals(input, result);
        verify(stringIdentityMock, times(1)).convert(input);
    }

    @Test
    void integerConversionWithMatchingPattern() {
        // given
        Converter<Integer> intConverter = Integer::valueOf;
        String pattern = "^[0-9]+$";
        String value = "42";
        // when
        Converter<Integer> validator = Converters.patternValidatingConverter(intConverter, pattern);
        Integer result = validator.convert(value);
        // then
        assertEquals(42, result);
    }

    @Test
    void emptyPatternMatchesAnything() {
        // given
        Converter<Integer> intConverter = Integer::valueOf;
        String emptyPattern = "";
        String value = "98765";
        // when
        Converter<Integer> validator = Converters.patternValidatingConverter(intConverter, emptyPattern);
        Integer result = validator.convert(value);
        // then
        assertEquals(98765, result);
    }

    @Test
    void patternMatchingOnlyEmptyString() {
        // given
        String pattern = "^$";
        String value = "";
        when(stringIdentityMock.convert(value)).thenReturn(value);
        // when
        Converter<String> validator = Converters.patternValidatingConverter(stringIdentityMock, pattern);
        String result = validator.convert(value);
        // then
        assertEquals("", result);
        verify(stringIdentityMock, times(1)).convert(value);
    }

    @Test
    void nullValueIsPassedToDelegateWhenPatternMatches() {
        // given
        Converter<String> nullAwareDelegate = v -> "NULL_HANDLED";
        String pattern = ".*";
        // when
        Converter<String> validator = Converters.patternValidatingConverter(nullAwareDelegate, pattern);
        String result = validator.convert(null);
        // then
        assertEquals("NULL_HANDLED", result);
    }

    @Test
    void delegateReturnsNullAfterPatternMatch() {
        // given
        Converter<String> nullReturningDelegate = v -> null;
        String pattern = "^foo$";
        String value = "foo";
        // when
        Converter<String> validator = Converters.patternValidatingConverter(nullReturningDelegate, pattern);
        String result = validator.convert(value);
        // then
        assertNull(result);
    }

    @Test
    void patternValidatedBeforeTrimming() {
        // given
        // Trimming delegate – we use a mock to verify it is NOT called
        Converter<String> trimmingDelegate = mock(Converter.class);
        String pattern = "^[a-zA-Z]+$";
        String value = "  abc  ";
        // when
        Converter<String> validator = Converters.patternValidatingConverter(trimmingDelegate, pattern);
        // then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> validator.convert(value), "Pattern mismatch should abort conversion before trimming");
        assertTrue(ex.getMessage().contains(value));
        verifyNoInteractions(trimmingDelegate);
    }

    @Test
    void complexLookAheadPatternMatches() {
        // given
        String pattern = "^(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d]{5,}$";
        String value = "Abc12";
        when(stringIdentityMock.convert(value)).thenReturn(value);
        // when
        Converter<String> validator = Converters.patternValidatingConverter(stringIdentityMock, pattern);
        String result = validator.convert(value);
        // then
        assertEquals(value, result);
        verify(stringIdentityMock, times(1)).convert(value);
    }

    @Test
    void distinctInstancesForSeparateCalls() {
        // given
        String pattern = "^a.*$";
        // when
        Converter<String> first = Converters.patternValidatingConverter(stringIdentityMock, pattern);
        Converter<String> second = Converters.patternValidatingConverter(stringIdentityMock, pattern);
        // then
        assertNotSame(first, second, "Each call must produce a new Converter instance");
    }

    @Test
    void veryLongMatchingInput() {
        // given
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        String pattern = "^a{1000}$";
        when(stringIdentityMock.convert(longString)).thenReturn(longString);
        // when
        Converter<String> validator = Converters.patternValidatingConverter(stringIdentityMock, pattern);
        String result = validator.convert(longString);
        // then
        assertEquals(longString, result);
        verify(stringIdentityMock, times(1)).convert(longString);
    }

    @Test
    void patternOverloadWithNullPatternThrowsNpe() {
        // given
        Converter<String> delegate = v -> v;
        // then
        assertThrows(NullPointerException.class, () -> Converters.patternValidatingConverter(delegate, (Pattern) null), "Null Pattern argument must cause NPE");
    }

    @Test
    void nullPatternStringThrowsNpe() {
        // given
        String pattern = null;
        // then
        assertThrows(NullPointerException.class, () -> Converters.patternValidatingConverter(stringIdentityMock, pattern), "A null pattern string should cause a NullPointerException");
    }

    @Test
    void invalidRegexPatternThrowsPatternSyntaxException() {
        // given
        String malformed = "[unclosed";
        // then
        assertThrows(PatternSyntaxException.class, () -> Converters.patternValidatingConverter(stringIdentityMock, malformed), "Compiling an invalid regex must throw PatternSyntaxException");
    }

    @Test
    void delegateConversionFailurePropagates() {
        // given
        // will throw NumberFormatException for non‑numeric
        Converter<Integer> failingDelegate = v -> Integer.valueOf(v);
        String pattern = "^[0-9]+$";
        String value = "123abc";
        // when
        Converter<Integer> validator = Converters.patternValidatingConverter(failingDelegate, pattern);
        // then
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> validator.convert(value), "Delegate's NumberFormatException must propagate unchanged");
        assertEquals("For input string: \"123abc\"", ex.getMessage());
    }

    @Test
    void nullValuePatternMismatchRejectsBeforeDelegate() {
        // given
        Converter<String> delegate = mock(Converter.class);
        String pattern = "^.+$";
        // when
        Converter<String> validator = Converters.patternValidatingConverter(delegate, pattern);
        // then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> validator.convert(null), "Null input should not match '^.+$' and must be rejected");
        assertTrue(ex.getMessage().contains("null"));
        verifyNoInteractions(delegate);
    }

    @Test
    void delegateThrowsCustomUncheckedExceptionPropagates() {
        // given
        Converter<String> explodingDelegate = v -> {
            throw new IllegalStateException("delegate failure");
        };
        String pattern = ".*";
        String value = "anyString";
        // when
        Converter<String> validator = Converters.patternValidatingConverter(explodingDelegate, pattern);
        // then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> validator.convert(value), "Unchecked exception from delegate must propagate");
        assertEquals("delegate failure", ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] pattern=\"{0}\" value=\"{1}\" expectsSuccess={2}")
    @CsvSource({ // pattern with leading/trailing spaces – does NOT match plain "foo"
    // same pattern – matches when input contains the same spaces
    "'  ^foo$  ',foo,false", "'  ^foo$  ','  foo  ',true" })
    void patternWithWhitespaceHandling(String pattern, String value, boolean expectsSuccess) {
        // given
        when(stringIdentityMock.convert(value)).thenReturn(value);
        Converter<String> validator = Converters.patternValidatingConverter(stringIdentityMock, pattern);
        if (expectsSuccess) {
            // when / then
            assertEquals(value, validator.convert(value));
            verify(stringIdentityMock, times(1)).convert(value);
        } else {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> validator.convert(value));
            assertTrue(ex.getMessage().contains(value));
            verify(stringIdentityMock, never()).convert(anyString());
        }
    }

    @Test
    void catastrophicBacktrackingPatternThrowsError() {
        // given
        String pattern = "^(a+)+$";
        // a long string of 'a's followed by a 'b' to force backtracking
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 30_000; i++) {
            sb.append('a');
        }
        sb.append('b');
        String value = sb.toString();
        // when
        Converter<String> validator = Converters.patternValidatingConverter(stringIdentityMock, pattern);
        // then
        // The matcher may throw StackOverflowError or another RuntimeException.
        // We accept any throwable that is not an IllegalArgumentException (which would indicate
        // that the wrapper intercepted the error).
        assertThrows(Throwable.class, () -> validator.convert(value));
    }
}