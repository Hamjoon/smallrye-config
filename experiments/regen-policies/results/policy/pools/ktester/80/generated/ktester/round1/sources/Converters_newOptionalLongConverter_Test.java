package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.OptionalLong;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class Converters_newOptionalLongConverter_Test {

    /**
     * The delegate {@code Long} converter used by the tests.
     */
    private static Converter<Long> longDelegate;

    /**
     * The {@code OptionalLong} converter under test.
     */
    private static Converter<OptionalLong> optionalLongConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the built‑in LONG_CONVERTER provided by Converters as a realistic delegate.
        longDelegate = Converters.LONG_CONVERTER;
        // Create the OptionalLong converter that we want to test.
        optionalLongConverter = Converters.newOptionalLongConverter(longDelegate);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static references to help the GC (not strictly necessary).
        longDelegate = null;
        optionalLongConverter = null;
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// trimmed numeric string
        Arguments.of("  12345  ", OptionalLong.of(12345L)), // empty string -> empty optional
        Arguments.of("", OptionalLong.empty()), // null input -> empty optional
        Arguments.of(null, OptionalLong.empty()), // whitespace only -> empty optional
        Arguments.of("   \t\n  ", OptionalLong.empty()), // max long
        Arguments.of("9223372036854775807", OptionalLong.of(Long.MAX_VALUE)), // min long
        Arguments.of("-9223372036854775808", OptionalLong.of(Long.MIN_VALUE)), // negative number
        Arguments.of("-42", OptionalLong.of(-42L)), // explicit plus sign
        Arguments.of("+7", OptionalLong.of(7L)), // whitespace with tabs and newlines
        Arguments.of("\t\n 9876 \r", OptionalLong.of(9876L)));
    }

    @Test
    void convertValidLongString() {
        OptionalLong result = optionalLongConverter.convert("42");
        assertTrue(result.isPresent(), "Result should be present for a valid number");
        assertEquals(42L, result.getAsLong(), "Converted value does not match the input");
    }

    @Test
    void convertEmptyStringReturnsEmptyOptionalLong() {
        OptionalLong result = optionalLongConverter.convert("");
        assertNotNull(result, "Result should never be null");
        assertFalse(result.isPresent(), "Empty string should produce an empty OptionalLong");
    }

    @Test
    void convertNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> optionalLongConverter.convert(null), "Converting null should throw NullPointerException");
    }

    @Test
    void convertInvalidNumberThrowsConfigException() {
        // The underlying LONG_CONVERTER throws a ConfigException (subclass of RuntimeException)
        // when the value cannot be parsed as a Long. We verify that the same exception propagates.
        assertThrows(RuntimeException.class, () -> optionalLongConverter.convert("not-a-number"), "Invalid number should cause a conversion exception");
    }

    @Test
    void constructorWithNonNullDelegate_returnsConverterInstance() {
        Converter<Long> delegate = value -> Long.valueOf(value);
        Converter<OptionalLong> result = Converters.newOptionalLongConverter(delegate);
        assertNotNull(result, "Factory must never return null");
        assertTrue(result instanceof Converter, "Result must implement Converter");
    }

    @Test
    void constructorWithNullDelegate_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converters.newOptionalLongConverter(null), "Passing a null delegate must raise NPE");
    }

    @ParameterizedTest(name = "[{index}] convert \"{0}\" → {1}")
    @MethodSource("successfulConversionProvider")
    void convertValidAndEmptyInputs(String input, OptionalLong expected) {
        // Use a simple delegate that just parses the string (no trimming).
        Converter<Long> delegate = value -> Long.valueOf(value);
        Converter<OptionalLong> converter = Converters.newOptionalLongConverter(delegate);
        OptionalLong result = converter.convert(input);
        assertEquals(expected.isPresent(), result.isPresent(), "Presence of result does not match expectation for input: " + input);
        if (expected.isPresent()) {
            assertEquals(expected.getAsLong(), result.getAsLong(), "Converted value differs for input: " + input);
        }
    }

    @Test
    void delegateThrowsIllegalArgumentException_isPropagated() {
        Converter<Long> delegate = mock(Converter.class);
        when(delegate.convert(anyString())).thenThrow(new IllegalArgumentException("bad"));
        Converter<OptionalLong> converter = Converters.newOptionalLongConverter(delegate);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> converter.convert("not-a-number"));
        assertEquals("bad", thrown.getMessage());
    }

    @Test
    void delegateThrowsArithmeticException_isPropagated() {
        Converter<Long> delegate = mock(Converter.class);
        when(delegate.convert(eq("overflow"))).thenThrow(new ArithmeticException("overflow"));
        Converter<OptionalLong> converter = Converters.newOptionalLongConverter(delegate);
        ArithmeticException thrown = assertThrows(ArithmeticException.class, () -> converter.convert("overflow"));
        assertEquals("overflow", thrown.getMessage());
    }

    @Test
    void delegateReceivesTrimmedValue() {
        // Capture the argument passed to the delegate.
        final String[] captured = new String[1];
        Converter<Long> delegate = value -> {
            // record what we receive
            captured[0] = value;
            return Long.valueOf(value);
        };
        Converter<OptionalLong> converter = Converters.newOptionalLongConverter(delegate);
        OptionalLong result = converter.convert("  5555 \t");
        assertTrue(result.isPresent(), "Result should be present");
        assertEquals(5555L, result.getAsLong());
        assertEquals("5555", captured[0], "Delegate must receive trimmed string");
    }

    @Test
    void blankStringDoesNotInvokeDelegate_andReturnsEmpty() {
        final boolean[] invoked = new boolean[1];
        Converter<Long> delegate = value -> {
            invoked[0] = true;
            return Long.valueOf(value);
        };
        Converter<OptionalLong> converter = Converters.newOptionalLongConverter(delegate);
        OptionalLong result = converter.convert("   \t  ");
        assertFalse(result.isPresent(), "Blank string should yield empty OptionalLong");
        assertFalse(invoked[0], "Delegate must not be called for blank input");
    }

    @Test
    void emptyStringDoesNotInvokeDelegate_andReturnsEmpty() {
        final boolean[] invoked = new boolean[1];
        Converter<Long> delegate = value -> {
            invoked[0] = true;
            return Long.valueOf(value);
        };
        Converter<OptionalLong> converter = Converters.newOptionalLongConverter(delegate);
        OptionalLong result = converter.convert("");
        assertFalse(result.isPresent(), "Empty string should yield empty OptionalLong");
        assertFalse(invoked[0], "Delegate must not be called for empty input");
    }

    @Test
    void nullInputDoesNotInvokeDelegate_andReturnsEmpty() {
        final boolean[] invoked = new boolean[1];
        Converter<Long> delegate = value -> {
            invoked[0] = true;
            return Long.valueOf(value);
        };
        Converter<OptionalLong> converter = Converters.newOptionalLongConverter(delegate);
        OptionalLong result = converter.convert(null);
        assertFalse(result.isPresent(), "Null input should yield empty OptionalLong");
        assertFalse(invoked[0], "Delegate must not be called for null input");
    }

    @Test
    void delegateReturnsNull_causesNullPointerException() {
        // violates contract deliberately
        Converter<Long> delegate = value -> null;
        Converter<OptionalLong> converter = Converters.newOptionalLongConverter(delegate);
        assertThrows(NullPointerException.class, () -> converter.convert("123"), "If delegate returns null, OptionalLongConverter must throw NPE");
    }

    @Test
    void convertValidLongString_usingBuiltInDelegate() {
        OptionalLong result = optionalLongConverter.convert("42");
        assertTrue(result.isPresent());
        assertEquals(42L, result.getAsLong());
    }

    @Test
    void convertEmptyString_usingBuiltInDelegate_returnsEmpty() {
        OptionalLong result = optionalLongConverter.convert("");
        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    void convertNull_usingBuiltInDelegate_returnsEmpty() {
        OptionalLong result = optionalLongConverter.convert(null);
        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    void convertInvalidNumber_usingBuiltInDelegate_propagatesException() {
        // LONG_CONVERTER throws a ConfigException (runtime) for bad numbers.
        assertThrows(RuntimeException.class, () -> optionalLongConverter.convert("not-a-number"));
    }
}
