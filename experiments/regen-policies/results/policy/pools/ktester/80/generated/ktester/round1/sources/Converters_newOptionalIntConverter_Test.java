package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.OptionalInt;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class Converters_newOptionalIntConverter_Test {

    private static Converter<Integer> integerDelegate;

    private static Converter<OptionalInt> optionalIntConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the real INTEGER_CONVERTER provided by Converters as the default delegate.
        integerDelegate = Converters.INTEGER_CONVERTER;
        optionalIntConverter = Converters.newOptionalIntConverter(integerDelegate);
    }

    /**
     * Supplies arguments for {@link #basicConversion}.
     */
    private static java.util.stream.Stream<Arguments> basicScenarios() {
        // 1. Normal non‑empty string – delegate returns Integer 123.
        Converter<Integer> delegate123 = mock(Converter.class);
        when(delegate123.convert("123")).thenReturn(123);
        // delegate should not be called for empty or null inputs – we do not set expectations.
        // 2. Empty string – should return OptionalInt.empty() without invoking delegate.
        Converter<Integer> delegateUnused = mock(Converter.class);
        // No stubbing; any unexpected call will cause a Mockito exception.
        // 3. Null input – same behaviour as empty.
        Converter<Integer> delegateUnused2 = mock(Converter.class);
        // 4. Invalid integer string – delegate throws the ConfigMessages integerExpected RuntimeException.
        Converter<Integer> delegateThrows = mock(Converter.class);
        // simplified
        when(delegateThrows.convert("abc")).thenThrow(RuntimeException.class);
        // 5. Creation with null delegate – handled in a separate test method.
        return java.util.stream.Stream.of(// description, delegate, input, expectedResult, expectedException
        Arguments.of("Normal non‑empty string should be wrapped in OptionalInt", delegate123, "123", OptionalInt.of(123), null), Arguments.of("Empty string should produce OptionalInt.empty() without delegating", delegateUnused, "", OptionalInt.empty(), null), Arguments.of("Null input should produce OptionalInt.empty() without delegating", delegateUnused2, null, OptionalInt.empty(), null), Arguments.of("Invalid integer string propagates delegate exception", delegateThrows, "abc", null, RuntimeException.class));
    }

    @Test
    void convertValidIntegerString() {
        OptionalInt result = optionalIntConverter.convert("42");
        assertTrue(result.isPresent(), "OptionalInt should be present for a valid integer string");
        assertEquals(42, result.getAsInt(), "Converted value does not match the expected integer");
    }

    @Test
    void convertEmptyStringReturnsEmptyOptional() {
        OptionalInt result = optionalIntConverter.convert("");
        assertFalse(result.isPresent(), "OptionalInt should be empty for an empty string");
    }

    @Test
    void convertNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> optionalIntConverter.convert(null), "Converting null should throw NullPointerException");
    }

    @Test
    void convertInvalidIntegerStringThrowsException() {
        // The delegate Integer converter throws a ConfigMessages.msg.integerExpected RuntimeException.
        // The OptionalIntConverter should propagate that exception.
        assertThrows(RuntimeException.class, () -> optionalIntConverter.convert("not-an-int"), "Converting a non‑numeric string should result in a RuntimeException");
    }

    /**
     * Parameterized test covering the basic scenarios defined in the JSON under
     * {@code newOptionalIntConverter_basic}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicScenarios")
    @DisplayName("Basic conversion scenarios")
    void basicConversion(String description, Converter<Integer> delegate, String input, Object expectedResult, Class<? extends Throwable> expectedException) {
        // Create a fresh OptionalInt converter for the supplied delegate.
        Converter<OptionalInt> conv = Converters.newOptionalIntConverter(delegate);
        if (expectedException != null) {
            // Expect an exception to be thrown during conversion.
            Throwable thrown = assertThrows(expectedException, () -> conv.convert(input), description);
            // For unchecked exceptions we do not need further assertions.
            return;
        }
        // No exception expected – perform conversion.
        OptionalInt result = conv.convert(input);
        if (expectedResult instanceof OptionalInt) {
            assertEquals(expectedResult, result, description);
        } else {
            fail("Test case definition error: expectedResult must be OptionalInt or null");
        }
    }

    @Test
    @DisplayName("newOptionalIntConverter(null) must fail fast with NPE")
    void creationWithNullDelegate() {
        assertThrows(NullPointerException.class, () -> Converters.newOptionalIntConverter(null), "Calling newOptionalIntConverter with a null delegate should throw NullPointerException");
    }

    @Test
    @DisplayName("Delegate returns null → conversion throws NullPointerException")
    void delegateReturnsNull() {
        // Mock delegate that returns null for any non‑empty input.
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = mock(Converter.class);
        when(delegate.convert(anyString())).thenReturn(null);
        Converter<OptionalInt> conv = Converters.newOptionalIntConverter(delegate);
        // According to the specification in the provided JSON, this situation should result
        // in a NullPointerException (unboxing a null Integer).
        assertThrows(NullPointerException.class, () -> conv.convert("5"), "When the delegate returns null, OptionalIntConverter should throw NPE");
    }

    @Test
    @DisplayName("Delegate returns wrong type (Long) → ClassCastException")
    void delegateReturnsWrongType() {
        // Raw (unchecked) converter that returns a Long.
        @SuppressWarnings({ "rawtypes", "unchecked" })
        Converter rawDelegate = mock(Converter.class);
        when(rawDelegate.convert(anyString())).thenReturn(Long.valueOf(123L));
        // Cast to the expected generic type to satisfy the method signature.
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = rawDelegate;
        Converter<OptionalInt> conv = Converters.newOptionalIntConverter(delegate);
        assertThrows(ClassCastException.class, () -> conv.convert("123"), "Returning a Long from the Integer delegate must cause a ClassCastException");
    }

    @Test
    @DisplayName("Delegate throws NullPointerException → propagated")
    void delegateThrowsNullPointerException() {
        Converter<Integer> delegate = mock(Converter.class);
        when(delegate.convert(anyString())).thenThrow(NullPointerException.class);
        Converter<OptionalInt> conv = Converters.newOptionalIntConverter(delegate);
        assertThrows(NullPointerException.class, () -> conv.convert("any"), "NullPointerException thrown by delegate must be propagated");
    }

    @Test
    @DisplayName("Delegate throws IllegalStateException → propagated")
    void delegateThrowsUncheckedException() {
        Converter<Integer> delegate = mock(Converter.class);
        when(delegate.convert(anyString())).thenThrow(new IllegalStateException("boom"));
        Converter<OptionalInt> conv = Converters.newOptionalIntConverter(delegate);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> conv.convert("any"), "IllegalStateException thrown by delegate must be propagated");
        assertEquals("boom", thrown.getMessage(), "Exception message should be preserved");
    }
}
