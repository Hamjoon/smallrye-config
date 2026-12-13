package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.OptionalDouble;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class Converters_newOptionalDoubleConverter_Test {

    @Mock
    Converter<Double> // mocked delegate converter
    delegate;

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test to avoid cross‑test contamination
        reset(delegate);
    }

    /**
     * Provides input strings and the expected double values for the
     * {@link #shouldConvertValidStringToOptionalDouble_param(String, double)} test.
     */
    static Stream<Arguments> validConversionProvider() {
        return Stream.of(// JSON test case: "123.45"
        Arguments.of("123.45", 123.45), // JSON test case: "-0.001"
        Arguments.of("-0.001", -0.001));
    }

    @Test
    void shouldConvertValidStringToOptionalDouble() {
        // GIVEN
        when(delegate.convert("12.34")).thenReturn(12.34);
        Converter<OptionalDouble> optionalDoubleConverter = Converters.newOptionalDoubleConverter(delegate);
        // WHEN
        OptionalDouble result = optionalDoubleConverter.convert("12.34");
        // THEN
        assertTrue(result.isPresent(), "OptionalDouble should be present for a valid value");
        assertEquals(12.34, result.getAsDouble(), 0.000001);
        verify(delegate, times(1)).convert("12.34");
    }

    @Test
    void shouldPropagateExceptionFromDelegate() {
        // GIVEN
        NumberFormatException nfe = new NumberFormatException("bad number");
        when(delegate.convert("not-a-number")).thenThrow(nfe);
        Converter<OptionalDouble> optionalDoubleConverter = Converters.newOptionalDoubleConverter(delegate);
        // WHEN / THEN
        NumberFormatException thrown = assertThrows(NumberFormatException.class, () -> optionalDoubleConverter.convert("not-a-number"), "Exception from the delegate should be propagated");
        assertSame(nfe, thrown);
        verify(delegate, times(1)).convert("not-a-number");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenInputIsNull() {
        // GIVEN
        Converter<OptionalDouble> optionalDoubleConverter = Converters.newOptionalDoubleConverter(delegate);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> optionalDoubleConverter.convert(null), "Converting a null value must throw NPE");
        // The delegate should never be invoked for a null input
        verifyNoInteractions(delegate);
    }

    @ParameterizedTest(name = "should convert \"{0}\" to OptionalDouble.of({1})")
    @MethodSource("validConversionProvider")
    void shouldConvertValidStringToOptionalDouble_param(String input, double expected) {
        // GIVEN – a real delegate that simply parses the string into a Double
        Converter<Double> realDelegate = Double::valueOf;
        Converter<OptionalDouble> optionalDoubleConverter = Converters.newOptionalDoubleConverter(realDelegate);
        // WHEN
        OptionalDouble result = optionalDoubleConverter.convert(input);
        // THEN
        assertTrue(result.isPresent(), "OptionalDouble should be present for a valid value");
        assertEquals(expected, result.getAsDouble(), 0.000001, () -> "Converted value should match expected double for input \"" + input + "\"");
    }

    @Test
    void shouldReturnEmptyOptionalWhenDelegateReturnsNull() {
        // GIVEN – delegate mock returns null for a specific input
        when(delegate.convert("null-value")).thenReturn(null);
        Converter<OptionalDouble> optionalDoubleConverter = Converters.newOptionalDoubleConverter(delegate);
        // WHEN
        OptionalDouble result = optionalDoubleConverter.convert("null-value");
        // THEN
        assertFalse(result.isPresent(), "OptionalDouble should be empty when delegate returns null");
        verify(delegate, times(1)).convert("null-value");
    }
}
