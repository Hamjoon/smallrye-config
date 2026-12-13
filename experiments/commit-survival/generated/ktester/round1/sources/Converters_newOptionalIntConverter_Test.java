package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.OptionalInt;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class Converters_newOptionalIntConverter_Test {

    @Mock
    Converter<Integer> // mocked integer converter
    delegateConverter;

    // converter under test
    private Converter<OptionalInt> optionalIntConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh converter for each test using the mocked delegate
        optionalIntConverter = Converters.newOptionalIntConverter(delegateConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests independent
        reset(delegateConverter);
    }

    private static Stream<Arguments> validIntegerProvider() {
        return Stream.of(Arguments.of("42", 42), Arguments.of("0", 0), Arguments.of("-7", -7));
    }

    private static Stream<Arguments> emptyOrWhitespaceProvider() {
        return Stream.of(Arguments.of(""), Arguments.of("   "));
    }

    private static Stream<Arguments> invalidIntegerProvider() {
        return Stream.of(Arguments.of("abc"), // > Integer.MAX_VALUE
        Arguments.of("2147483648"), // < Integer.MIN_VALUE
        Arguments.of("-2147483649"));
    }

    @Test
    void convertValidIntegerString() {
        // GIVEN
        String input = "42";
        when(delegateConverter.convert(input)).thenReturn(42);
        // WHEN
        OptionalInt result = optionalIntConverter.convert(input);
        // THEN
        assertTrue(result.isPresent(), "Result should be present for a valid integer string");
        assertEquals(42, result.getAsInt(), "Converted value does not match expected");
        verify(delegateConverter, times(1)).convert(input);
    }

    @Test
    void convertEmptyStringReturnsEmptyOptional() {
        // GIVEN
        String input = "";
        // WHEN
        OptionalInt result = optionalIntConverter.convert(input);
        // THEN
        assertFalse(result.isPresent(), "Result should be empty for an empty string");
        // The delegate should not be invoked for an empty value
        verifyNoInteractions(delegateConverter);
    }

    @Test
    void convertNullThrowsNullPointerException() {
        // GIVEN
        String input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> optionalIntConverter.convert(input), "Converting a null value should throw NPE");
        // No interaction with the delegate should happen
        verifyNoInteractions(delegateConverter);
    }

    @Test
    void delegateThrowsExceptionIsPropagated() {
        // GIVEN
        String input = "not-an-int";
        when(delegateConverter.convert(input)).thenThrow(NumberFormatException.class);
        // WHEN / THEN
        assertThrows(NumberFormatException.class, () -> optionalIntConverter.convert(input), "Exception from the delegate should be propagated");
        verify(delegateConverter, times(1)).convert(input);
    }

    @ParameterizedTest(name = "[{index}] convert \"{0}\" → OptionalInt.empty()")
    @MethodSource("emptyOrWhitespaceProvider")
    void convertEmptyOrWhitespaceReturnsEmptyOptional(String input) {
        // WHEN
        OptionalInt result = optionalIntConverter.convert(input);
        // THEN
        assertFalse(result.isPresent(), "Result should be empty for empty or whitespace‑only input");
        // The delegate must not be invoked for empty values
        verifyNoInteractions(delegateConverter);
    }

    @ParameterizedTest(name = "[{index}] convert \"{0}\" throws NumberFormatException")
    @MethodSource("invalidIntegerProvider")
    void convertInvalidIntegerStringPropagatesException(String input) {
        // GIVEN: delegate throws NumberFormatException for the given input
        when(delegateConverter.convert(input)).thenThrow(NumberFormatException.class);
        // WHEN / THEN
        assertThrows(NumberFormatException.class, () -> optionalIntConverter.convert(input), "Exception from the delegate should be propagated");
        verify(delegateConverter, times(1)).convert(input);
    }

    @Test
    void delegateReturnsNullIsTreatedAsEmptyOptional() {
        // GIVEN
        String input = "42";
        when(delegateConverter.convert(input)).thenReturn(null);
        // WHEN
        OptionalInt result = optionalIntConverter.convert(input);
        // THEN
        assertFalse(result.isPresent(), "When delegate returns null, the converter must return OptionalInt.empty()");
        verify(delegateConverter, times(1)).convert(input);
    }

    @Test
    void nullDelegateConverterThrowsAtConstruction() {
        // GIVEN / WHEN / THEN
        assertThrows(NullPointerException.class, () -> Converters.newOptionalIntConverter(null), "Passing a null delegate to newOptionalIntConverter must throw NPE");
    }

    @Test
    void delegateThrowsCustomUncheckedExceptionIsPropagated() {
        // GIVEN
        String input = "10";
        IllegalStateException cause = new IllegalStateException("boom");
        when(delegateConverter.convert(input)).thenThrow(cause);
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> optionalIntConverter.convert(input), "Custom unchecked exception must be propagated unchanged");
        assertSame(cause, thrown, "The propagated exception should be the original one");
        verify(delegateConverter, times(1)).convert(input);
    }
}
