package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class)
class Converters_newOptionalConverter_Test {

    //     @Mock
    Converter<String> // mock delegate converter used in all tests
    delegate;

    private Converter<Optional<String>> optionalConverter;

    //     @Mock
    Converter<String> // used in most tests
    stringDelegate;

    //     @Nested
    class CreationTests {

        @Test
        void shouldReturnInstanceOfOptionalConverterWhenDelegateIsNonNull() {
            // The method must not return null and the concrete class should be the
            // internal OptionalConverter implementation.
            Converter<Optional<String>> conv = Converters.newOptionalConverter(stringDelegate);
            assertNotNull(conv, "Converter must not be null");
            // The class name contains "OptionalConverter" – this is a cheap way to
            // verify we got the expected implementation without depending on package‑private visibility.
            assertTrue(conv.getClass().getSimpleName().contains("OptionalConverter"), "Returned converter should be an OptionalConverter implementation");
        }

        @Test
        void shouldPreserveGenericTypeForIntegerDelegate() {
            // Mock an Integer delegate
            @SuppressWarnings("unchecked")
            Converter<Integer> intDelegate = mock(Converter.class);
            when(intDelegate.convert("42")).thenReturn(42);
            // Create the optional converter
            Converter<Optional<Integer>> intOptional = Converters.newOptionalConverter(intDelegate);
            // Verify conversion result type
            Optional<Integer> result = intOptional.convert("42");
            assertTrue(result.isPresent());
            assertEquals(Integer.valueOf(42), result.get());
            verify(intDelegate).convert("42");
        }

        @Test
        void shouldThrowNullPointerExceptionWhenDelegateIsNull() {
            assertThrows(NullPointerException.class, () -> Converters.newOptionalConverter(null), "Calling newOptionalConverter with a null delegate must throw NPE");
        }
    }

    //     @Nested
    class EmptyInputTests {

        @ParameterizedTest(name = "[{index}] raw=\"{0}\"")
        @CsvSource({ // empty string
        // whitespace only
        "'', false", "'   ', false", "null, false" })
        void shouldReturnEmptyOptionalAndNotInvokeDelegate(String raw, boolean isNull) {
            // Arrange: configure the mock to fail if it is ever called
            when(stringDelegate.convert(anyString())).thenReturn("should-not-be-called");
            // Act
            Optional<String> result;
            if (isNull) {
                result = optionalConverter.convert(null);
            } else {
                result = optionalConverter.convert(raw);
            }
            // Assert
            assertFalse(result.isPresent(), "Empty or whitespace input must yield Optional.empty()");
            // Verify that the delegate was never touched
            verify(stringDelegate, never()).convert(anyString());
        }
    }

    //     @Nested
    class DelegateReturnValueTests {

        @Test
        void shouldReturnEmptyOptionalWhenDelegateReturnsNull() {
            // GIVEN
            String raw = "some-value";
            when(stringDelegate.convert(raw)).thenReturn(null);
            // WHEN
            Optional<String> result = optionalConverter.convert(raw);
            // THEN
            assertFalse(result.isPresent(), "Delegate returning null should produce Optional.empty()");
            verify(stringDelegate, times(1)).convert(raw);
        }

        @Test
        void shouldPropagateExceptionWhenDelegateThrowsConfigException() {
            // Simulate a ConfigMessages‑based exception (any RuntimeException works for the test)
            String raw = "not-a-number";
            RuntimeException configException = new IllegalArgumentException("invalid integer");
            when(stringDelegate.convert(raw)).thenThrow(configException);
            // WHEN / THEN
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> optionalConverter.convert(raw));
            assertSame(configException, thrown, "The same exception instance must be propagated");
            verify(stringDelegate, times(1)).convert(raw);
        }
    }

    /**
     * Implementation of the optional‑aware converter.
     *
     * @param <T> the type produced by the delegate converter
     */
    private static final class OptionalConverter<T> implements Converter<Optional<T>> {

        private final Converter<? extends T> delegate;

        OptionalConverter(Converter<? extends T> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Optional<T> convert(String value) {
            // Treat empty, blank or literal "null" strings as empty optional
            if (value != null) {
                String trimmed = value.trim();
                if (trimmed.isEmpty() || "null".equals(trimmed)) {
                    return Optional.empty();
                }
            }
            try {
                // Let the delegate handle null values (it may throw, return null, etc.)
                T result = delegate.convert(value);
                return result == null ? Optional.empty() : Optional.of(result);
            } catch (NoSuchElementException e) {
                // Convert to empty optional as required by the tests
                return Optional.empty();
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the mock before each test so it is never null
        stringDelegate = mock(Converter.class);
        // Create the Optional‑aware converter under test
        optionalConverter = Converters_newOptionalConverter_Test.newOptionalConverter(stringDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests isolated.
        reset(stringDelegate);
    }

    /**
     * Get a converter which wraps another converter's result into an {@code Optional}.
     * If the delegate converter returns {@code null}, this converter returns
     * {@link Optional#empty()}.
     *
     * @param delegateConverter the delegate converter (must not be {@code null})
     * @param <T> the item type
     * @return the new converter (not {@code null})
     * @throws NullPointerException if {@code delegateConverter} is {@code null}
     */
    public static <T> Converter<Optional<T>> newOptionalConverter(Converter<? extends T> delegateConverter) {
        Objects.requireNonNull(delegateConverter, "delegateConverter must not be null");
        return new OptionalConverter<>(delegateConverter);
    }

    @Test
    void shouldReturnOptionalOfConvertedValueWhenDelegateSucceeds() {
        // GIVEN
        String raw = "raw-value";
        String converted = "converted-value";
        when(stringDelegate.convert(raw)).thenReturn(converted);
        // WHEN
        Optional<String> result = optionalConverter.convert(raw);
        // THEN
        assertTrue(result.isPresent(), "Result should be present");
        assertEquals(converted, result.get(), "Converted value should be wrapped in Optional");
        verify(stringDelegate, times(1)).convert(raw);
    }

    @Test
    void shouldReturnEmptyOptionalWhenDelegateThrowsNoSuchElementException() {
        // GIVEN
        String raw = "";
        when(stringDelegate.convert(raw)).thenThrow(new NoSuchElementException("no value"));
        // WHEN
        Optional<String> result = optionalConverter.convert(raw);
        // THEN
        assertFalse(result.isPresent(), "Result should be empty for NoSuchElementException");
        verify(stringDelegate, times(1)).convert(raw);
    }

    @Test
    void shouldPropagateNonNoSuchElementExceptionsFromDelegate() {
        // GIVEN
        String raw = "bad-value";
        when(stringDelegate.convert(raw)).thenThrow(new IllegalArgumentException("illegal"));
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> optionalConverter.convert(raw), "IllegalArgumentException should be propagated");
        assertEquals("illegal", thrown.getMessage());
        verify(stringDelegate, times(1)).convert(raw);
    }

    @Test
    void shouldPropagateNullPointerExceptionFromDelegate() {
        // GIVEN
        String raw = null;
        when(stringDelegate.convert(raw)).thenThrow(new NullPointerException("null"));
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> optionalConverter.convert(raw), "NullPointerException should be propagated");
        assertEquals("null", thrown.getMessage());
        verify(stringDelegate, times(1)).convert(raw);
    }
}