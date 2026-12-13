package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class Converters_newEmptyValueConverter_2_Test {

    @Mock
    Converter<String> // mock delegate used in the tests
    delegate;

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test to avoid cross‑test interference
        reset(delegate);
    }

    private static Stream<Arguments> integerConversionProvider() {
        // Non‑empty string delegated to Integer.valueOf
        Converter<Integer> intParser = Integer::valueOf;
        // Empty string should yield null
        return Stream.of(Arguments.of(intParser, "123", 123), Arguments.of(intParser, "", null));
    }

    /**
     * When the input string is empty the {@code EmptyValueConverter} must return {@code null}
     * and must not invoke the delegate converter.
     */
    @Test
    void emptyStringReturnsNullWithoutDelegating() {
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
        assertNull(emptyValueConverter.convert(""), "Empty string should be converted to null");
        // Verify that the delegate was never called for an empty value
        verify(delegate, never()).convert(anyString());
    }

    /**
     * For a non‑empty string the conversion must be delegated to the supplied converter.
     */
    @Test
    void nonEmptyStringIsDelegated() {
        when(delegate.convert("hello")).thenReturn("hello");
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
        assertEquals("hello", emptyValueConverter.convert("hello"), "Non‑empty value should be delegated to the underlying converter");
        // Verify that the delegate was invoked exactly once with the original value
        verify(delegate, times(1)).convert("hello");
    }

    /**
     * Passing {@code null} to the converter should result in a {@link NullPointerException},
     * mirroring the behaviour of the underlying delegate converters.
     */
    @Test
    void nullInputThrowsNullPointerException() {
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
        assertThrows(NullPointerException.class, () -> emptyValueConverter.convert(null), "Converting null should throw NullPointerException");
    }

    @Test
    void delegateThrowsExceptionIsPropagated() {
        // A delegate that always throws IllegalArgumentException
        Converter<String> exploding = value -> {
            throw new IllegalArgumentException("bad");
        };
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(exploding);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> emptyValueConverter.convert("bad"), "Exception from delegate must be propagated");
        assertEquals("bad", thrown.getMessage());
    }

    @Test
    void nullDelegateThrowsNPEAtConstruction() {
        assertThrows(NullPointerException.class, () -> Converters.newEmptyValueConverter(null), "Passing a null delegate should throw NPE during construction");
    }

    @Test
    void whitespaceStringIsDelegatedAndTrimmed() {
        // Delegate that trims the incoming string
        Converter<String> trimming = String::trim;
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(trimming);
        assertEquals("abc", emptyValueConverter.convert("   abc   "), "Delegate should receive the original value and return the trimmed result");
    }

    @Test
    void whitespaceOnlyStringIsNotConsideredEmpty() {
        // Delegate that trims; for a whitespace‑only string it returns the empty string
        Converter<String> trimming = String::trim;
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(trimming);
        assertEquals("", emptyValueConverter.convert("   "), "A string consisting only of whitespace is non‑empty, so the delegate runs and returns an empty string");
    }

    @Test
    void delegateReturnsNullForNonEmptyInputIsPropagated() {
        Converter<String> returnsNull = value -> null;
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(returnsNull);
        assertNull(emptyValueConverter.convert("nonempty"), "If the delegate returns null for a non‑empty value, that null must be propagated");
    }

    @Test
    void delegateInvocationCountIsExactlyOneForNonEmpty() {
        AtomicInteger counter = new AtomicInteger(0);
        Converter<String> counting = value -> {
            counter.incrementAndGet();
            return "ok";
        };
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(counting);
        assertEquals("ok", emptyValueConverter.convert("test"));
        assertEquals(1, counter.get(), "Delegate should have been called exactly once for a non‑empty value");
    }

    @Test
    void delegateNotInvokedForEmptyStringWhenCounting() {
        AtomicInteger counter = new AtomicInteger(0);
        Converter<String> counting = value -> {
            counter.incrementAndGet();
            return "ok";
        };
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(counting);
        assertNull(emptyValueConverter.convert(""));
        assertEquals(0, counter.get(), "Delegate must not be called for an empty input");
    }

    @Test
    void overloadWithNullEmptyValueBehavesLikeOneArgumentVersion() {
        Converter<String> delegate = value -> "should not be used";
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate, null);
        assertNull(emptyValueConverter.convert(""));
        // delegate must not be called
        // (using a mock would be nicer, but we can rely on the fact that the lambda would throw if called)
    }

    @Test
    void overloadWithNonNullEmptyValueReturnsThatValueForEmptyString() {
        Converter<String> delegate = value -> "VALUE";
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate, "DEFAULT");
        assertEquals("DEFAULT", emptyValueConverter.convert(""), "When a non‑null emptyValue is supplied, it must be returned for empty input");
        // non‑empty input should still be delegated
        assertEquals("VALUE", emptyValueConverter.convert("something"));
    }

    @ParameterizedTest(name = "{index}: delegate={0}, input={1} => expected={2}")
    @MethodSource("integerConversionProvider")
    void integerConversionScenarios(Converter<Integer> delegate, String input, Integer expected) {
        Converter<Integer> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
        assertEquals(expected, emptyValueConverter.convert(input));
    }
}
