package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Converters_newOptionalDoubleConverter_Test {

    private static Converter<OptionalDouble> optionalDoubleConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the built‑in Double converter as the delegate – it already trims and validates input.
        Converter<Double> doubleDelegate = Converters.DOUBLE_CONVERTER;
        optionalDoubleConverter = Converters.newOptionalDoubleConverter(doubleDelegate);
    }

    @Test
    void convertValidDoubleString() {
        OptionalDouble result = optionalDoubleConverter.convert("123.45");
        assertTrue(result.isPresent(), "Result should be present for a valid double string");
        assertEquals(123.45, result.getAsDouble(), 0.000001);
    }

    @Test
    void convertValidDoubleStringWithWhitespace() {
        // The built‑in DOUBLE_CONVERTER trims input, so surrounding whitespace must be ignored.
        OptionalDouble result = optionalDoubleConverter.convert("   3.14   ");
        assertTrue(result.isPresent(), "Result should be present after trimming whitespace");
        assertEquals(3.14, result.getAsDouble(), 0.000001);
    }

    @Test
    void convertEmptyStringYieldsEmptyOptional() {
        OptionalDouble result = optionalDoubleConverter.convert("");
        assertFalse(result.isPresent(), "Empty string should map to OptionalDouble.empty()");
    }

    @Test
    void convertNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> optionalDoubleConverter.convert(null), "Converting null must throw NullPointerException");
    }

    @Test
    void convertInvalidNumberThrowsException() {
        // The delegate Double converter throws a ConfigException (runtime) when parsing fails.
        assertThrows(RuntimeException.class, () -> optionalDoubleConverter.convert("not-a-number"), "Invalid numeric value should cause a runtime exception");
    }

    @Test
    void optionalConverterIsRecognisedAsOptional() {
        // The Converters class provides a helper to recognise optional converters.
        // This is a simple sanity check that the created converter is considered optional.
        assertTrue(Converters.isOptionalConverter(optionalDoubleConverter), "newOptionalDoubleConverter should produce an optional converter");
    }

    @ParameterizedTest(name = "[{index}] convert \"{0}\" → {1}")
    @CsvSource({ "'3.14', 3.14", "'   2.5   ', 2.5", "'-0.001', -0.001", "'NaN', Double.NaN" })
    void convertValidDoubleStrings(String input, double expected) {
        OptionalDouble result = optionalDoubleConverter.convert(input);
        assertTrue(result.isPresent(), "Result should be present for input: " + input);
        if (Double.isNaN(expected)) {
            assertTrue(Double.isNaN(result.getAsDouble()), "Result should be NaN");
        } else {
            assertEquals(expected, result.getAsDouble(), 0.000001, "Parsed value does not match expected for input: " + input);
        }
    }

    @Test
    void convertNullYieldsEmptyOptional() {
        // According to the API contract, a null input is treated as empty.
        OptionalDouble result = optionalDoubleConverter.convert(null);
        assertFalse(result.isPresent(), "Null input should map to OptionalDouble.empty()");
    }

    @Test
    void convertInvalidNumberThrowsConfigException() {
        // The built‑in DOUBLE_CONVERTER throws a ConfigException (runtime) when parsing fails.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> optionalDoubleConverter.convert("not-a-number"), "Invalid numeric value should cause a runtime exception");
        // The message should contain the keyword "double expected" (as defined in ConfigMessages).
        assertTrue(ex.getMessage().toLowerCase().contains("double expected"), "Exception message should mention that a double was expected");
    }

    @Test
    void delegateThrowsUncheckedExceptionIsPropagated() {
        @SuppressWarnings("unchecked")
        Converter<Double> throwingDelegate = mock(Converter.class);
        when(throwingDelegate.convert(anyString())).thenThrow(new IllegalStateException("boom"));
        Converter<OptionalDouble> converter = Converters.newOptionalDoubleConverter(throwingDelegate);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> converter.convert("1.23"), "Unchecked exceptions from the delegate must be propagated unchanged");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void delegateReturnsNullIsTreatedAsEmptyOptional() {
        @SuppressWarnings("unchecked")
        Converter<Double> nullReturningDelegate = mock(Converter.class);
        when(nullReturningDelegate.convert(anyString())).thenReturn(null);
        Converter<OptionalDouble> converter = Converters.newOptionalDoubleConverter(nullReturningDelegate);
        OptionalDouble result = converter.convert("5.0");
        assertFalse(result.isPresent(), "When the delegate returns null, the OptionalDouble converter must return Optional.empty()");
    }

    @Test
    void newOptionalDoubleConverterRejectsNullDelegate() {
        assertThrows(NullPointerException.class, () -> Converters.newOptionalDoubleConverter(null), "Passing a null delegate to newOptionalDoubleConverter should throw NullPointerException");
    }
}
