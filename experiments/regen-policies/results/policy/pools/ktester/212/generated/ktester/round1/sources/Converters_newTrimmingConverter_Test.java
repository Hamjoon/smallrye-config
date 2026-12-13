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
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class Converters_newTrimmingConverter_Test {

    private static Stream<Arguments> basicTrimmingProvider() {
        return Stream.of(// ordinary spaces
        Arguments.of("   hello world   ", "hello world"), // various whitespace characters (tab, newline, carriage‑return)
        Arguments.of("\t\nfoo\r\n", "foo"), // no surrounding whitespace
        Arguments.of("noWhitespace", "noWhitespace"));
    }

    private static Stream<Arguments> nullAndEmptyProvider() {
        return Stream.of(// null input
        Arguments.of(null, null), // empty string
        Arguments.of("", ""), // whitespace‑only string becomes empty after trim
        Arguments.of("   ", ""));
    }

    @Test
    void shouldTrimLeadingAndTrailingWhitespace() {
        // Arrange: a delegate that simply returns the received string
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
        // Act
        String result = trimmingConverter.convert("  hello world  ");
        // Assert
        assertEquals("hello world", result, "The converter should return the trimmed string");
        verify(delegate, times(1)).convert("hello world");
    }

    @Test
    void shouldPassThroughNullWithoutCallingDelegate() {
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
        // Act
        String result = trimmingConverter.convert(null);
        // Assert
        assertNull(result, "A null input should result in null output");
        verifyNoInteractions(delegate);
    }

    @Test
    void shouldDelegateEmptyStringAfterTrim() {
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
        // Act
        String result = trimmingConverter.convert("   ");
        // Assert
        assertEquals("", result, "String consisting only of whitespace should become empty after trim");
        verify(delegate, times(1)).convert("");
    }

    @Test
    void delegateCanBeAnyConverterType() {
        // Use a delegate that converts to Integer after trimming.
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = mock(Converter.class);
        when(delegate.convert(anyString())).thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));
        Converter<Integer> trimmingConverter = Converters.newTrimmingConverter(delegate);
        Integer value = trimmingConverter.convert("  42 ");
        assertEquals(42, value);
        verify(delegate, times(1)).convert("42");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] input=''{0}'' → expected=''{1}''")
    @MethodSource("basicTrimmingProvider")
    void basicTrimming_shouldTrimAndDelegate(String input, String expected) {
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        // Identity behaviour – return whatever it receives.
        when(delegate.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
        String result = trimmingConverter.convert(input);
        assertEquals(expected, result);
        verify(delegate, times(1)).convert(expected);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] input={0} → expected={1}")
    @MethodSource("nullAndEmptyProvider")
    void nullAndEmptyHandling(String input, String expected) {
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
        String result = trimmingConverter.convert(input);
        assertEquals(expected, result);
        if (input == null) {
            // Null must not trigger the delegate.
            verifyNoInteractions(delegate);
        } else {
            // Empty string (or whitespace‑only) is still delegated.
            verify(delegate, times(1)).convert(expected);
        }
    }

    // -----------------------------------------------------------------
    @Test
    void delegateExceptionIsPropagated() {
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert(anyString())).thenThrow(new IllegalArgumentException("boom"));
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> trimmingConverter.convert("  bad  "), "The exception from the delegate must propagate unchanged");
        assertEquals("boom", thrown.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void multipleInstancesOperateIndependently() {
        @SuppressWarnings("unchecked")
        Converter<String> delegate1 = mock(Converter.class);
        when(delegate1.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        @SuppressWarnings("unchecked")
        Converter<String> delegate2 = mock(Converter.class);
        when(delegate2.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        Converter<String> trimming1 = Converters.newTrimmingConverter(delegate1);
        Converter<String> trimming2 = Converters.newTrimmingConverter(delegate2);
        String result1 = trimming1.convert("  a  ");
        String result2 = trimming2.convert("  b  ");
        assertEquals("a", result1);
        assertEquals("b", result2);
        verify(delegate1, times(1)).convert("a");
        verify(delegate2, times(1)).convert("b");
        // Ensure no cross‑talk between the two delegates.
        verifyNoMoreInteractions(delegate1, delegate2);
    }

    // -----------------------------------------------------------------
    @Test
    void genericTypeIsPreservedWhenDelegateReturnsInteger() {
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = mock(Converter.class);
        when(delegate.convert(anyString())).thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));
        Converter<Integer> trimmingConverter = Converters.newTrimmingConverter(delegate);
        Integer value = trimmingConverter.convert("  42  ");
        assertEquals(42, value);
        verify(delegate, times(1)).convert("42");
    }
}
