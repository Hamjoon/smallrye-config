package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.regex.Pattern;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class Converters_patternValidatingConverter_Test {

    @Mock
    Converter<String> // a simple delegate that just returns the input string
    mockDelegate;

    @Mock
    Converter<String> // generic string delegate (echoes input)
    mockStringDelegate;

    @Mock
    Converter<Integer> // integer delegate used in some tests
    mockIntegerDelegate;

    @Nested
    class NullArguments {

        @Test
        void nullPatternThrowsNPE() {
            // The delegate is valid, pattern is null
            assertThrows(NullPointerException.class, () -> Converters.patternValidatingConverter(Converters.STRING_CONVERTER, (Pattern) null), "Providing a null Pattern must result in NullPointerException");
        }

        @Test
        void nullDelegateThrowsNPE() {
            // The pattern is valid, delegate is null
            assertThrows(NullPointerException.class, () -> Converters.patternValidatingConverter(null, Pattern.compile(".*")), "Providing a null delegate must result in NullPointerException");
        }
    }

    @Nested
    class IntegerConversionWithPattern {

        private static final Pattern DIGIT_PATTERN = Pattern.compile("\\d+");

        @Test
        void matchingInputConvertsToInteger() {
            // Arrange
            String input = "123";
            when(mockIntegerDelegate.convert(input)).thenReturn(123);
            Converter<Integer> converter = Converters.patternValidatingConverter(mockIntegerDelegate, DIGIT_PATTERN);
            // Act
            Integer result = converter.convert(input);
            // Assert
            assertEquals(123, result);
            verify(mockIntegerDelegate, times(1)).convert(input);
        }

        @Test
        void nonMatchingInputThrowsIllegalArgumentException() {
            // Arrange
            String input = "12a";
            // No stubbing – delegate must not be called
            Converter<Integer> converter = Converters.patternValidatingConverter(mockIntegerDelegate, DIGIT_PATTERN);
            // Act & Assert
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> converter.convert(input), "Non‑matching input must cause IllegalArgumentException");
            verifyNoInteractions(mockIntegerDelegate);
            assertTrue(thrown.getMessage().toLowerCase().contains("pattern"));
        }
    }

    @Nested
    class CaseInsensitivePattern {

        private static final Pattern CASE_INSENSITIVE = Pattern.compile("^[a-z]+$", Pattern.CASE_INSENSITIVE);

        @Test
        void matchingMixedCaseInputIsAccepted() {
            // Arrange
            String input = "HeLLo";
            when(mockStringDelegate.convert(input)).thenReturn(input);
            Converter<String> converter = Converters.patternValidatingConverter(mockStringDelegate, CASE_INSENSITIVE);
            // Act
            String result = converter.convert(input);
            // Assert
            assertEquals(input, result);
            verify(mockStringDelegate, times(1)).convert(input);
        }

        @Test
        void nonMatchingInputThrowsException() {
            // Arrange
            // exclamation mark not allowed
            String input = "Hello!";
            Converter<String> converter = Converters.patternValidatingConverter(mockStringDelegate, CASE_INSENSITIVE);
            // Act & Assert
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> converter.convert(input), "Input containing illegal characters must be rejected");
            verifyNoInteractions(mockStringDelegate);
            assertTrue(thrown.getMessage().toLowerCase().contains("pattern"));
        }
    }

    @Nested
    class EmptyStringPattern {

        private static final Pattern EMPTY_PATTERN = Pattern.compile("^$");

        @Test
        void emptyStringMatchesPattern() {
            // Arrange
            String input = "";
            when(mockStringDelegate.convert(input)).thenReturn(input);
            Converter<String> converter = Converters.patternValidatingConverter(mockStringDelegate, EMPTY_PATTERN);
            // Act
            String result = converter.convert(input);
            // Assert
            assertEquals(input, result);
            verify(mockStringDelegate, times(1)).convert(input);
        }

        @Test
        void nonEmptyStringFailsPattern() {
            // Arrange
            String input = "nonempty";
            Converter<String> converter = Converters.patternValidatingConverter(mockStringDelegate, EMPTY_PATTERN);
            // Act & Assert
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> converter.convert(input), "Non‑empty input must not match the ^$ pattern");
            verifyNoInteractions(mockStringDelegate);
            assertTrue(thrown.getMessage().toLowerCase().contains("pattern"));
        }
    }

    @Nested
    class UniversalPattern {

        private static final Pattern UNIVERSAL = Pattern.compile(".*");

        @Test
        void anyValueIsAccepted() {
            // Arrange
            String input = "any‑value!@#";
            when(mockStringDelegate.convert(input)).thenReturn(input);
            Converter<String> converter = Converters.patternValidatingConverter(mockStringDelegate, UNIVERSAL);
            // Act
            String result = converter.convert(input);
            // Assert
            assertEquals(input, result);
            verify(mockStringDelegate, times(1)).convert(input);
        }
    }

    @Nested
    class NullInputValue {

        @Test
        void convertNullThrowsNPE() {
            // Arrange
            Pattern anyPattern = Pattern.compile(".*");
            Converter<String> converter = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, anyPattern);
            // Act & Assert
            assertThrows(NullPointerException.class, () -> converter.convert(null), "Calling convert(null) must throw NullPointerException because Pattern.matcher(null) is illegal");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset all mocks before each test to avoid cross‑test interference
        reset(mockStringDelegate, mockIntegerDelegate);
    }

    /**
     * Provides test data for matching‑and‑non‑matching scenarios that use
     * {@link Converters#STRING_CONVERTER} as the delegate.
     */
    private static java.util.stream.Stream<org.junit.jupiter.params.provider.Arguments> stringPatternCases() {
        return java.util.stream.Stream.of(// group: PatternValidatingConverter - Matching input
        org.junit.jupiter.params.provider.Arguments.of("hello", Pattern.compile("^[a-z]+$"), true, "hello"), // group: PatternValidatingConverter - Non-matching input
        org.junit.jupiter.params.provider.Arguments.of("Hello", Pattern.compile("^[a-z]+$"), false, null), // group: PatternValidatingConverter - Pattern with CASE_INSENSITIVE flag (matching)
        org.junit.jupiter.params.provider.Arguments.of("HeLLo", Pattern.compile("^[a-z]+$", Pattern.CASE_INSENSITIVE), true, "HeLLo"), // group: PatternValidatingConverter - Pattern with CASE_INSENSITIVE flag (non‑matching)
        org.junit.jupiter.params.provider.Arguments.of("Hello!", Pattern.compile("^[a-z]+$", Pattern.CASE_INSENSITIVE), false, null), // group: PatternValidatingConverter - Empty string pattern (matching)
        org.junit.jupiter.params.provider.Arguments.of("", Pattern.compile("^$"), true, ""), // group: PatternValidatingConverter - Empty string pattern (non‑matching)
        org.junit.jupiter.params.provider.Arguments.of("nonempty", Pattern.compile("^$"), false, null), // group: PatternValidatingConverter - Universal pattern (always matches)
        org.junit.jupiter.params.provider.Arguments.of("any‑value!@#", Pattern.compile(".*"), true, "any‑value!@#"));
    }

    /**
     * When the supplied pattern matches the input value the delegate converter must be
     * invoked and its result returned unchanged.
     */
    @Test
    void matchingPatternInvokesDelegate() {
        // Arrange
        String input = "12345";
        // only digits
        Pattern pattern = Pattern.compile("\\d+");
        // delegate echoes the input
        when(mockDelegate.convert(input)).thenReturn(input);
        Converter<String> converter = Converters.patternValidatingConverter(mockDelegate, pattern);
        // Act
        String result = converter.convert(input);
        // Assert
        assertEquals(input, result, "Converter should return the delegate's result for matching input");
        verify(mockDelegate, times(1)).convert(input);
    }

    /**
     * When the supplied pattern does **not** match the input value the converter must
     * throw an {@link IllegalArgumentException} and must **not** invoke the delegate.
     */
    @Test
    void nonMatchingPatternThrowsException() {
        // Arrange
        String input = "abcde";
        // only digits, so this will fail
        Pattern pattern = Pattern.compile("\\d+");
        // No need to stub the mock – it should never be called
        Converter<String> converter = Converters.patternValidatingConverter(mockDelegate, pattern);
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> converter.convert(input), "Converter should throw IllegalArgumentException when pattern does not match");
        // Verify that the delegate was never consulted
        verifyNoInteractions(mockDelegate);
        // Optional: check that the exception message mentions the pattern (implementation‑specific)
        assertTrue(thrown.getMessage().contains("pattern"), "Exception message should reference pattern validation");
    }

    /**
     * The overload that accepts a {@code String} pattern must compile the pattern and
     * behave identically to the {@code Pattern} overload.
     */
    @Test
    void stringPatternOverloadBehavesTheSame() {
        // Arrange
        String input = "hello-world";
        String patternString = "[a-z]+\\-[a-z]+";
        Pattern compiled = Pattern.compile(patternString);
        when(mockDelegate.convert(input)).thenReturn(input);
        // Using the String‑based overload
        Converter<String> converter = Converters.patternValidatingConverter(mockDelegate, patternString);
        // Act
        String result = converter.convert(input);
        // Assert
        assertEquals(input, result);
        verify(mockDelegate, times(1)).convert(input);
        // Verify that the same behaviour would be observed with the Pattern overload
        reset(mockDelegate);
        when(mockDelegate.convert(input)).thenReturn(input);
        Converter<String> converter2 = Converters.patternValidatingConverter(mockDelegate, compiled);
        assertEquals(input, converter2.convert(input));
        verify(mockDelegate, times(1)).convert(input);
    }

    @ParameterizedTest(name = "[{index}] input=\"{0}\" pattern={1}")
    @MethodSource("stringPatternCases")
    void stringPatternBehaviour(String input, Pattern pattern, boolean shouldMatch, String expected) {
        Converter<String> converter = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, pattern);
        if (shouldMatch) {
            // Expected successful conversion
            assertEquals(expected, converter.convert(input), "Expected conversion to succeed and return the original string");
        } else {
            // Expected failure
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> converter.convert(input), "Expected IllegalArgumentException for non‑matching input");
            assertTrue(thrown.getMessage().toLowerCase().contains("pattern"));
        }
    }
}
