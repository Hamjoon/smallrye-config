package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.OptionalLong;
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
class Converters_newOptionalLongConverter_Test {

    @Mock
    Converter<Long> delegate;

    private Converter<OptionalLong> optionalLongConverter;

    @BeforeEach
    void setupBeforeEach() {
        // By default we use the mocked delegate; individual tests may replace it.
        optionalLongConverter = Converters.newOptionalLongConverter(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated.
        reset(delegate);
    }

    private static Converter<OptionalLong> realOptionalLongConverter() {
        return Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
    }

    private static Stream<Arguments> validLongValues() {
        return Stream.of(Arguments.of("123", OptionalLong.of(123L)), // trimming
        Arguments.of("   456   ", OptionalLong.of(456L)), Arguments.of("", OptionalLong.empty()), Arguments.of(null, OptionalLong.empty()), Arguments.of("9223372036854775807", OptionalLong.of(Long.MAX_VALUE)), Arguments.of("-9223372036854775808", OptionalLong.of(Long.MIN_VALUE)), // only whitespace
        Arguments.of("   ", OptionalLong.empty()), // leading plus
        Arguments.of("+123", OptionalLong.of(123L)), // leading zeros
        Arguments.of("0000123", OptionalLong.of(123L)), // negative zero
        Arguments.of("-0", OptionalLong.of(0L)));
    }

    private static Stream<Arguments> invalidLongValues() {
        return Stream.of(Arguments.of("notANumber"), // overflow
        Arguments.of("9223372036854775808"), // underflow
        Arguments.of("-9223372036854775809"), // trailing characters
        Arguments.of("123abc"));
    }

    @Test
    void convertValidLongString() {
        // Arrange
        when(delegate.convert("42")).thenReturn(42L);
        // Act
        OptionalLong result = optionalLongConverter.convert("42");
        // Assert
        assertTrue(result.isPresent(), "OptionalLong should be present for a valid value");
        assertEquals(42L, result.getAsLong(), "Converted value must match delegate result");
        verify(delegate, times(1)).convert("42");
    }

    @Test
    void convertEmptyStringReturnsEmptyOptional() {
        // Act
        OptionalLong result = optionalLongConverter.convert("");
        // Assert
        assertFalse(result.isPresent(), "Empty string should yield OptionalLong.empty()");
        // The delegate must not be invoked for an empty value.
        verifyNoInteractions(delegate);
    }

    @Test
    void convertNullThrowsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> optionalLongConverter.convert(null), "Converter should throw NPE when input is null");
        // No interaction with the delegate should happen.
        verifyNoInteractions(delegate);
    }

    @Test
    void delegateExceptionIsPropagated() {
        // Arrange
        IllegalArgumentException cause = new IllegalArgumentException("bad number");
        when(delegate.convert("not-a-number")).thenThrow(cause);
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> optionalLongConverter.convert("not-a-number"), "Exception from delegate must be propagated");
        assertSame(cause, thrown, "The same exception instance should be propagated");
        verify(delegate, times(1)).convert("not-a-number");
    }

    @Test
    void newOptionalLongConverterRejectsNullDelegate() {
        assertThrows(NullPointerException.class, () -> Converters.newOptionalLongConverter(null), "Passing a null delegate must result in NPE");
    }

    @ParameterizedTest(name = "[{index}] convert \"{0}\" → {1}")
    @MethodSource("validLongValues")
    void convertValidValuesUsingRealDelegate(String input, OptionalLong expected) {
        Converter<OptionalLong> conv = realOptionalLongConverter();
        OptionalLong result = conv.convert(input);
        assertEquals(expected, result, () -> "Input \"" + input + "\" should produce " + expected);
    }

    @ParameterizedTest(name = "[{index}] invalid input \"{0}\" throws")
    @MethodSource("invalidLongValues")
    void convertInvalidValuesPropagateException(String input) {
        Converter<OptionalLong> conv = realOptionalLongConverter();
        // The underlying LONG_CONVERTER throws a ConfigMessages exception which is a RuntimeException.
        assertThrows(RuntimeException.class, () -> conv.convert(input), () -> "Input \"" + input + "\" should cause a runtime exception");
    }

    @Test
    void customDelegateAlwaysReturns42() {
        // The mock returns 42L irrespective of the input string.
        when(delegate.convert(anyString())).thenReturn(42L);
        OptionalLong result = optionalLongConverter.convert("anyString");
        assertTrue(result.isPresent(), "Result must be present");
        assertEquals(42L, result.getAsLong(), "Result must wrap the delegate's 42L");
        verify(delegate, times(1)).convert("anyString");
    }

    @Test
    void customDelegateWithNullOrEmptyInputYieldsEmptyOptional() {
        // Empty string – the optional converter short‑circuits before delegating.
        OptionalLong emptyFromEmpty = optionalLongConverter.convert("");
        assertFalse(emptyFromEmpty.isPresent(), "Empty string should produce empty OptionalLong");
        verifyNoInteractions(delegate);
        // Null input – also short‑circuits.
        OptionalLong emptyFromNull = optionalLongConverter.convert(null);
        assertFalse(emptyFromNull.isPresent(), "Null input should produce empty OptionalLong");
        verifyNoInteractions(delegate);
    }

    @Test
    void delegateReturnsNullLeadsToNPE() {
        // Simulate a badly‑behaving delegate that returns null.
        when(delegate.convert("anyString")).thenReturn(null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> optionalLongConverter.convert("anyString"), "If delegate returns null, OptionalLong.of(null) should throw NPE");
        assertNotNull(npe.getMessage());
        verify(delegate, times(1)).convert("anyString");
    }

    @Test
    void delegateThrowsIllegalArgumentExceptionIsPropagated() {
        // The delegate throws an unchecked exception.
        IllegalArgumentException cause = new IllegalArgumentException("bad");
        when(delegate.convert("bad")).thenThrow(cause);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> optionalLongConverter.convert("bad"), "Unchecked exceptions must be propagated unchanged");
        assertSame(cause, thrown, "The same exception instance should be propagated");
        verify(delegate, times(1)).convert("bad");
    }
}
