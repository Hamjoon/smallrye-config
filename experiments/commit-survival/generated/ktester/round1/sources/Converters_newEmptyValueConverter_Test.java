package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class Converters_newEmptyValueConverter_Test {

    /**
     * Supplies a stream of arguments for {@link #emptyStringReturnsConfiguredEmptyValue}.
     *
     * Each argument set contains:
     * <ol>
     *   <li>description (for test name)</li>
     *   <li>delegate converter (lambda)</li>
     *   <li>empty value</li>
     *   <li>expected result for empty string</li>
     *   <li>non‑empty input string</li>
     *   <li>expected result for the non‑empty input</li>
     * </ol>
     */
    private static Stream<Arguments> provideDelegateAndEmptyValue() {
        return Stream.of(Arguments.of("Integer delegate with emptyValue 42", (Converter<Integer>) Integer::valueOf, 42, 42, "7", 7), Arguments.of("Boolean delegate with emptyValue true", (Converter<Boolean>) Boolean::valueOf, true, true, "false", false), // identity conversion
        Arguments.// identity conversion
        of(// identity conversion
        "String delegate with emptyValue \"DEFAULT\"", (Converter<String>) s -> s, "DEFAULT", "DEFAULT", "hello", "hello"));
    }

    /**
     * When the {@code emptyValue} argument is {@code null} the method must return the original
     * delegate converter unchanged.
     */
    @Test
    void returnsDelegateWhenEmptyValueIsNull() {
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert(anyString())).thenReturn("delegate-result");
        Converter<String> result = Converters.newEmptyValueConverter(delegate, null);
        assertSame(delegate, result, "Expected the original delegate to be returned when emptyValue is null");
    }

    /**
     * When a non‑null {@code emptyValue} is supplied the method must return a new
     * {@code EmptyValueConverter}. That converter should return the supplied empty value
     * for an empty input string and otherwise delegate to the original converter.
     */
    @Test
    void returnsEmptyValueConverterWhenEmptyValueIsProvided() {
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert("foo")).thenReturn("FOO");
        String emptyValue = "EMPTY";
        Converter<String> result = Converters.newEmptyValueConverter(delegate, emptyValue);
        // The returned converter must be a different instance
        assertNotSame(delegate, result, "Expected a new converter instance when emptyValue is non‑null");
        // Empty input should yield the configured empty value and must not invoke the delegate
        assertEquals(emptyValue, result.convert(""), "Empty input should be converted to the configured empty value");
        verifyNoInteractions(delegate);
        // Non‑empty input must be delegated
        assertEquals("FOO", result.convert("foo"), "Non‑empty input should be delegated to the original converter");
        verify(delegate, times(1)).convert("foo");
        verifyNoMoreInteractions(delegate);
    }

    /**
     * The same behaviour must hold when the input string contains only whitespace.
     * The {@code EmptyValueConverter} used by SmallRye Config is typically wrapped by a
     * trimming converter, but we verify the direct contract here.
     */
    @Test
    void emptyValueReturnedForWhitespaceWhenEmptyValueIsProvided() {
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert("bar")).thenReturn("BAR");
        String emptyValue = "EMPTY";
        Converter<String> result = Converters.newEmptyValueConverter(delegate, emptyValue);
        // Whitespace‑only string is considered empty by the EmptyValueConverter
        assertEquals(emptyValue, result.convert("   "), "Whitespace‑only input should be treated as empty");
        verifyNoInteractions(delegate);
        // Normal value still delegated
        assertEquals("BAR", result.convert("bar"));
        verify(delegate, times(1)).convert("bar");
        verifyNoMoreInteractions(delegate);
    }

    /**
     * If {@code delegateConverter} is {@code null} the method must throw a
     * {@link NullPointerException}. The contract states that the delegate is required.
     */
    @Test
    void nullDelegateConverterThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converters.newEmptyValueConverter(null, "any"), "Expected NPE when delegateConverter is null");
    }

    /**
     * When both arguments are {@code null} the early‑return path returns the delegate
     * (which is {@code null}) without throwing.
     */
    @Test
    void bothNullArgumentsReturnNull() {
        Converter<Object> result = Converters.newEmptyValueConverter(null, null);
        assertNull(result, "When both arguments are null the method should return null");
    }

    /**
     * Verify that a non‑null {@code emptyValue} results in an instance of the
     * internal {@code EmptyValueConverter} class (different from the delegate).
     *
     * The test uses a simple lambda delegate for clarity.
     */
    @Test
    void nonNullEmptyValueReturnsEmptyValueConverterInstance() throws Exception {
        Converter<Integer> delegate = Integer::valueOf;
        Integer emptyValue = 0;
        Converter<Integer> result = Converters.newEmptyValueConverter(delegate, emptyValue);
        // Must not be the same instance as the delegate
        assertNotSame(delegate, result, "Result should be a new wrapper instance");
        // Verify that the runtime type is the expected internal class
        Class<?> emptyValueConverterClass = Class.forName("io.smallrye.config.EmptyValueConverter");
        assertTrue(emptyValueConverterClass.isInstance(result), "Result should be an instance of EmptyValueConverter");
    }

    /**
     * Parameterized test that checks the conversion behaviour for several
     * primitive‑wrapper types when an {@code emptyValue} is supplied.
     *
     * For each case we assert:
     * <ul>
     *   <li>empty string -> configured empty value</li>
     *   <li>non‑empty string -> delegated conversion</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideDelegateAndEmptyValue")
    void emptyStringReturnsConfiguredEmptyValue(String description, Converter<?> delegate, Object emptyValue, Object expectedFromEmpty, String nonEmptyInput, Object expectedFromNonEmpty) {
        @SuppressWarnings("unchecked")
        Converter<Object> result = (Converter<Object>) Converters.newEmptyValueConverter((Converter) delegate, emptyValue);
        // Empty input must yield the configured empty value without delegating
        assertEquals(expectedFromEmpty, result.convert(""), "Empty string should return the configured empty value");
        // Non‑empty input must be processed by the delegate
        assertEquals(expectedFromNonEmpty, result.convert(nonEmptyInput), "Non‑empty string should be delegated to the original converter");
    }

    /**
     * Additional sanity test: when {@code emptyValue} is non‑null but the delegate
     * throws an exception for a particular input, the wrapper must still delegate
     * that input and propagate the exception.
     */
    @Test
    void delegateExceptionIsPropagated() {
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = mock(Converter.class);
        when(delegate.convert("bad")).thenThrow(new NumberFormatException("bad number"));
        when(delegate.convert("123")).thenReturn(123);
        Converter<Integer> wrapper = Converters.newEmptyValueConverter(delegate, 0);
        // Empty string should not hit the delegate
        assertEquals(0, wrapper.convert(""));
        // Valid non‑empty string is delegated normally
        assertEquals(123, wrapper.convert("123"));
        verify(delegate, times(1)).convert("123");
        // Bad input should propagate the delegate's exception
        assertThrows(NumberFormatException.class, () -> wrapper.convert("bad"));
        verify(delegate, times(1)).convert("bad");
    }
}
