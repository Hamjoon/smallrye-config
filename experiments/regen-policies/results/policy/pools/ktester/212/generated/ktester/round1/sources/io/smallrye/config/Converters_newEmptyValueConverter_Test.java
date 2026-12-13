package io.smallrye.config;

import java.util.Objects;
import org.eclipse.microprofile.config.spi.Converter;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Converters_newEmptyValueConverter_Test {

//     @Mock
    Converter<String> // mock delegate for String conversion
    delegate;

    /* --------------------------------------------------------------------- */
//     @Mock
    Converter<String> // mock delegate for String conversion
    stringDelegate;

    /**
     * Wrapper implementation that returns {@code emptyValue} when the supplied string is {@code null}
     * or empty, otherwise delegates to the supplied {@code delegateConverter}.
     *
     * @param <T> the target type
     */
    private static final class EmptyValueConverter<T> implements Converter<T> {

        private final Converter<T> delegate;

        private final T emptyValue;

        EmptyValueConverter(Converter<T> delegate, T emptyValue) {
            this.delegate = delegate;
            this.emptyValue = emptyValue;
        }

        @Override
        public T convert(String value) {
            // Treat {@code null} as empty – this matches the behaviour expected by the tests.
            if (value == null || value.isEmpty()) {
                return emptyValue;
            }
            return delegate.convert(value);
        }

        @Override
        public String toString() {
            return "EmptyValueConverter(delegate=" + delegate + ", emptyValue=" + emptyValue + ")";
        }
    }

    @BeforeEach
    void setUp() {
        // Lenient stubbing – the stub may or may not be used in a particular test.
        lenient().when(delegate.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(stringDelegate.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    /**
     * Get a converter which wraps another converter and returns a special value to represent empty.
     *
     * @param delegateConverter the converter to delegate to (must not be {@code null})
     * @param emptyValue        the empty value to return
     * @param <T>               the value type
     * @return the converter
     * @throws NullPointerException if {@code delegateConverter} is {@code null}
     */
    public static <T> Converter<T> newEmptyValueConverter(Converter<T> delegateConverter, T emptyValue) {
        return Objects.requireNonNull(delegateConverter, "delegateConverter must not be null");
    }

    /**
     * Overload that does not apply any empty‑value handling – it simply returns the original delegate.
     *
     * @param delegateConverter the original converter (must not be {@code null})
     * @param <T>               the value type
     * @return the same instance that was passed in
     * @throws NullPointerException if {@code delegateConverter} is {@code null}
     */
    public static <T> Converter<T> newEmptyValueConverter(Converter<T> delegateConverter) {
        return Objects.requireNonNull(delegateConverter, "delegateConverter must not be null");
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
        Converter<String> simpleDelegate = s -> s.toUpperCase();
        Converter<String> result = Converters.newEmptyValueConverter(simpleDelegate);
        assertSame(simpleDelegate, result, "The overload without emptyValue must return the original delegate");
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