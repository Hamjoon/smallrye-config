package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Objects;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.Path;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class Converters_newEmptyValueConverter_Test {

    @Mock
    Converter<String> // mock delegate for String conversion
    delegate;

    /* --------------------------------------------------------------------- */
    @Mock
    Converter<String> // mock delegate for String conversion
    stringDelegate;

    @BeforeEach
    void setUp() {
        // Lenient stubbing – the stub may or may not be used in a particular test.
        lenient().when(delegate.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(stringDelegate.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void returnsDelegateWhenEmptyValueIsNull() {
        Converter<String> result = Converters.newEmptyValueConverter(delegate, null);
        assertSame(delegate, result, "When emptyValue is null the original delegate must be returned");
    }

    @Test
    void returnsEmptyValueWhenInputIsEmpty() {
        String emptyValue = "EMPTY";
        Converter<String> converter = Converters.newEmptyValueConverter(delegate, emptyValue);
        String converted = converter.convert("");
        assertEquals(emptyValue, converted, "Empty input should be converted to the supplied empty value");
        verify(delegate, never()).convert("");
    }

    @Test
    void delegatesWhenInputIsNonEmpty() {
        String emptyValue = "EMPTY";
        Converter<String> converter = Converters.newEmptyValueConverter(delegate, emptyValue);
        String input = "someValue";
        String converted = converter.convert(input);
        assertEquals(input, converted, "Non‑empty input must be delegated to the original converter");
        verify(delegate, times(1)).convert(input);
    }

    @Test
    void emptyValueConverterIsDistinctFromDelegateWhenEmptyValueIsNonNull() {
        String emptyValue = "EMPTY";
        Converter<String> converter = Converters.newEmptyValueConverter(delegate, emptyValue);
        assertNotSame(delegate, converter, "A distinct converter instance must be created when emptyValue is non‑null");
        assertNotEquals(delegate.getClass(), converter.getClass(), "The returned converter should be of a different implementation class than the mock delegate");
    }

    @Test
    void nullDelegateThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.newEmptyValueConverter(null, "anything"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void overloadNewEmptyValueConverterReturnsOriginalDelegate() {
        Converter<String> delegate = s -> s.toUpperCase();
        Converter<String> result = Converters.newEmptyValueConverter(delegate);
        assertSame(delegate, result, "The overload without emptyValue must return the original delegate");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void integerWrapperReturnsEmptyValueAndDelegates() {
        Converter<Integer> delegate = Integer::valueOf;
        Integer emptyValue = 0;
        Converter<Integer> converter = Converters.newEmptyValueConverter(delegate, emptyValue);
        assertEquals(emptyValue, converter.convert(""), "Empty string should yield the configured empty integer");
        assertEquals(123, converter.convert("123"), "Non‑empty string should be parsed by the delegate");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void uuidWrapperHandlesEmptyAndNonEmptyValues() {
        Converter<UUID> delegate = UUID::fromString;
        UUID emptyUuid = UUID.fromString("00000000-0000-0000-0000-000000000000");
        Converter<UUID> converter = Converters.newEmptyValueConverter(delegate, emptyUuid);
        assertEquals(emptyUuid, converter.convert(""), "Empty input must return the configured empty UUID");
        UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        assertEquals(expected, converter.convert("123e4567-e89b-12d3-a456-426614174000"), "Non‑empty input must be delegated to UUID.fromString");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void booleanWrapperReturnsConfiguredEmptyValue() {
        Converter<Boolean> delegate = Boolean::valueOf;
        Boolean emptyValue = false;
        Converter<Boolean> converter = Converters.newEmptyValueConverter(delegate, emptyValue);
        assertEquals(false, converter.convert(""), "Empty input should yield the configured empty boolean");
        assertEquals(true, converter.convert("true"), "Non‑empty input must be delegated to Boolean.valueOf");
        assertEquals(false, converter.convert("FALSE"), "Delegate handles case‑insensitive values");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void pathWrapperReturnsEmptyValueAndDelegates() {
        Converter<Path> delegate = Path::of;
        Path emptyPath = Path.of("/tmp/default");
        Converter<Path> converter = Converters.newEmptyValueConverter(delegate, emptyPath);
        assertEquals(emptyPath, converter.convert(""), "Empty input should return the configured empty Path");
        Path expected = Path.of("/var/log");
        assertEquals(expected, converter.convert("/var/log"), "Non‑empty input must be delegated to Path.of");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void characterWrapperReturnsEmptyValueAndDelegates() {
        Converter<Character> delegate = s -> s.charAt(0);
        Character emptyChar = 'X';
        Converter<Character> converter = Converters.newEmptyValueConverter(delegate, emptyChar);
        assertEquals(emptyChar, converter.convert(""), "Empty input should yield the configured empty character");
        assertEquals('A', converter.convert("A"), "Non‑empty input should be delegated to the lambda");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullInputStringReturnsEmptyValue() {
        Converter<Integer> delegate = Integer::valueOf;
        Integer emptyValue = 42;
        Converter<Integer> converter = Converters.newEmptyValueConverter(delegate, emptyValue);
        assertEquals(emptyValue, converter.convert(null), "A null argument should be treated the same as an empty string and return the empty value");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void delegateNotInvokedForEmptyInputEvenIfItWouldThrow() {
        @SuppressWarnings("unchecked")
        Converter<String> throwingDelegate = mock(Converter.class);
        when(throwingDelegate.convert(anyString())).thenThrow(new IllegalStateException("delegate should not be called"));
        String emptyValue = "fallback";
        Converter<String> converter = Converters.newEmptyValueConverter(throwingDelegate, emptyValue);
        assertEquals(emptyValue, converter.convert(""), "Empty input must return the configured empty value without invoking the delegate");
        verify(throwingDelegate, never()).convert(anyString());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void wrapperIsDistinctFromDelegateForInteger() {
        Converter<Integer> delegate = Integer::valueOf;
        Converter<Integer> wrapper = Converters.newEmptyValueConverter(delegate, 1);
        assertNotSame(delegate, wrapper, "Wrapper should be a distinct instance");
    }
}
