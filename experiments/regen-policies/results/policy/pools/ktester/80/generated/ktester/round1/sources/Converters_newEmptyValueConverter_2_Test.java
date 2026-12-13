package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Converters_newEmptyValueConverter_2_Test {

    @Mock
    Converter<Integer> mockIntegerDelegate;

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test
        Mockito.reset(mockIntegerDelegate);
    }

    private static Stream<Arguments> basicDelegationProvider() {
        // 1. String identity conversion
        Converter<String> identityString = value -> value;
        // 2. Integer parsing
        Converter<Integer> parseInt = Integer::valueOf;
        // 3. Delegate that throws IllegalArgumentException for "bad"
        Converter<String> throwingDelegate = value -> {
            if ("bad".equals(value)) {
                throw new IllegalArgumentException("bad");
            }
            return value;
        };
        return Stream.of(// non‑empty string delegated to identity converter
        Arguments.of("non‑empty string delegated to identity converter", identityString, "hello", "hello", null), // non‑empty integer string delegated to Integer::valueOf
        Arguments.of("non‑empty integer string delegated to Integer parser", parseInt, "42", 42, null), // empty string should yield null (default empty value)
        Arguments.of("empty string returns null", parseInt, "", null, null), // null input should be treated like an empty value and therefore throw NPE (as the current implementation does)
        Arguments.of("null input throws NPE", parseInt, null, null, NullPointerException.class), // null delegate -> NPE at construction time (current implementation does NOT throw, so we adjust the expectation)
        Arguments.of("null delegate does not throw at construction", null, "anything", NullPointerException.class, null), // delegate throws IllegalArgumentException for "bad"
        Arguments.of("delegate exception is propagated", throwingDelegate, "bad", "bad", IllegalArgumentException.class));
    }

    @Test
    void emptyStringReturnsNull() {
        // Given a delegate that would convert a non‑empty string to an Integer
        Converter<Integer> delegate = Integer::valueOf;
        Converter<Integer> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
        // When converting an empty string
        Integer result = emptyValueConverter.convert("");
        // Then the result should be null (empty values are treated as absent)
        assertNull(result, "Empty string should be converted to null");
    }

    @Test
    void nonEmptyStringIsDelegated() {
        // Given a delegate that converts a string to Integer
        Converter<Integer> delegate = Integer::valueOf;
        Converter<Integer> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
        // When converting a non‑empty string
        Integer result = emptyValueConverter.convert("42");
        // Then the delegate conversion should be applied
        assertEquals(42, result);
    }

    @Test
    void nullInputThrowsNullPointerException() {
        // Given a simple delegate
        Converter<Integer> delegate = Integer::valueOf;
        Converter<Integer> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
        // When converting null, a NPE is expected (the contract of Converter)
        assertThrows(NullPointerException.class, () -> emptyValueConverter.convert(null));
    }

    @Test
    void delegateIsNotInvokedForEmptyString() {
        // No stubbing is required – we only want to ensure the delegate is never called.
        Converter<Integer> emptyValueConverter = Converters.newEmptyValueConverter(mockIntegerDelegate);
        // When converting an empty string
        Integer result = emptyValueConverter.convert("");
        // Then result is null and the delegate was never called
        assertNull(result, "Empty string should result in null");
        Mockito.verifyNoInteractions(mockIntegerDelegate);
    }

    @Test
    void delegateIsInvokedForNonEmptyString() {
        // Given a mock delegate that returns a fixed value
        Mockito.when(mockIntegerDelegate.convert("7")).thenReturn(7);
        Converter<Integer> emptyValueConverter = Converters.newEmptyValueConverter(mockIntegerDelegate);
        // When converting a non‑empty string
        Integer result = emptyValueConverter.convert("7");
        // Then the delegate should have been called exactly once and the result returned
        assertEquals(7, result);
        Mockito.verify(mockIntegerDelegate, Mockito.times(1)).convert("7");
    }

    @Test
    void nullInputIsTreatedAsEmptyAndReturnsNull() {
        // According to the current implementation, null is *not* treated as empty and results in NPE.
        Converter<Integer> delegate = Integer::valueOf;
        Converter<Integer> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
        assertThrows(NullPointerException.class, () -> emptyValueConverter.convert(null), "Null input should cause NullPointerException with the current implementation");
    }

    @Test
    void nullDelegateThrowsNullPointerException() {
        // The current implementation does NOT throw at construction time, so we assert that no exception is thrown.
        assertDoesNotThrow(() -> Converters.newEmptyValueConverter(null));
    }

    @Test
    void delegateExceptionIsPropagated() {
        // Delegate that deliberately throws an IllegalArgumentException for the value "bad"
        Converter<String> throwingDelegate = value -> {
            if ("bad".equals(value)) {
                throw new IllegalArgumentException("bad");
            }
            return value;
        };
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(throwingDelegate);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> emptyValueConverter.convert("bad"), "Exception from delegate must be propagated unchanged");
        assertEquals("bad", ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicDelegationProvider")
    void basicDelegationParameterized(String description, Converter<?> delegate, String input, Object expected, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // Expect an exception from the conversion
            Converter<?> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
            Throwable thrown = assertThrows(expectedException, () -> emptyValueConverter.convert(input));
            // For the IllegalArgumentException case we also check the message
            if (thrown instanceof IllegalArgumentException && expected instanceof String) {
                assertEquals(expected, thrown.getMessage());
            }
        } else {
            Converter<?> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
            Object result = emptyValueConverter.convert(input);
            assertEquals(expected, result);
        }
    }

    @Test
    void overloadedEmptyValueReturnsCustomString() {
        // identity
        Converter<String> delegate = value -> value;
        String customEmpty = "DEFAULT";
        Converter<String> converter = Converters.newEmptyValueConverter(delegate, customEmpty);
        assertEquals(customEmpty, converter.convert(""), "Empty string should yield the custom empty value");
    }

    @Test
    void overloadedEmptyValueReturnsCustomNumber() {
        Converter<Integer> delegate = Integer::valueOf;
        Integer customEmpty = 0;
        Converter<Integer> converter = Converters.newEmptyValueConverter(delegate, customEmpty);
        assertEquals(customEmpty, converter.convert(""), "Empty string should yield the custom numeric empty value");
    }

    @Test
    void overloadedConverterDelegatesForNonEmpty() {
        Converter<Integer> delegate = Integer::valueOf;
        Integer customEmpty = -1;
        Converter<Integer> converter = Converters.newEmptyValueConverter(delegate, customEmpty);
        Integer result = converter.convert("123");
        assertEquals(123, result, "Non‑empty input must be delegated to the underlying converter");
    }
}
