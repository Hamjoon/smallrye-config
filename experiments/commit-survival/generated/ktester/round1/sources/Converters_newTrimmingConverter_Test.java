package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class Converters_newTrimmingConverter_Test {

    @Mock
    Converter<String> delegateStringConverter;

    private Converter<String> trimmingConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Create the trimming converter that delegates to the mocked converter.
        trimmingConverter = Converters.newTrimmingConverter(delegateStringConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test.
        reset(delegateStringConverter);
    }

    private static Stream<Arguments> provideTrimmingScenarios() {
        // lambda equivalents are expressed via mocks in the test body
        return Stream.of(// simple spaces
        Arguments.of(mock(Converter.class), "  hello world  ", "hello world"), // tabs and mixed case – delegate upper‑cases the trimmed value
        Arguments.of(mock(Converter.class), "\tMixed CASE\t", "MIXED CASE"), // string consisting only of spaces → empty string
        Arguments.of(mock(Converter.class), "   ", ""));
    }

    @Test
    void trimmingConverterRemovesLeadingAndTrailingWhitespace() {
        // Arrange
        when(delegateStringConverter.convert("value")).thenReturn("value");
        // Act
        String result = trimmingConverter.convert("   value   ");
        // Assert
        assertEquals("value", result, "The trimming converter should return the delegate's result");
        verify(delegateStringConverter, times(1)).convert("value");
        verifyNoMoreInteractions(delegateStringConverter);
    }

    @Test
    void trimmingConverterPreservesInternalWhitespace() {
        // Arrange
        when(delegateStringConverter.convert("a b c")).thenReturn("a b c");
        // Act
        String result = trimmingConverter.convert("  a b c  ");
        // Assert
        assertEquals("a b c", result);
        verify(delegateStringConverter, times(1)).convert("a b c");
        verifyNoMoreInteractions(delegateStringConverter);
    }

    @Test
    void trimmingConverterHandlesNullInput() {
        // Act
        String result = trimmingConverter.convert(null);
        // Assert
        assertNull(result, "A null input should result in null output");
        verifyNoInteractions(delegateStringConverter);
    }

    /* --------------------------------------------------------------
     *  Null delegate handling
     * -------------------------------------------------------------- */
    @Test
    void newTrimmingConverterRejectsNullDelegate() {
        assertThrows(NullPointerException.class, () -> Converters.newTrimmingConverter(null), "Calling newTrimmingConverter with a null delegate should throw NPE");
    }

    /* --------------------------------------------------------------
     *  Trimming of whitespace – parameterized
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: trim ''{1}'' → ''{2}''")
    @MethodSource("provideTrimmingScenarios")
    void trimmingConverterTrimsWhitespace(Converter<String> delegate, String input, String expectedTrimmed) {
        // Arrange – delegate simply returns the value it receives
        when(delegate.convert(expectedTrimmed)).thenReturn(expectedTrimmed);
        Converter<String> converter = Converters.newTrimmingConverter(delegate);
        // Act
        String result = converter.convert(input);
        // Assert
        assertEquals(expectedTrimmed, result, "The trimming converter should return the delegate's trimmed result");
        verify(delegate, times(1)).convert(expectedTrimmed);
        verifyNoMoreInteractions(delegate);
    }

    /* --------------------------------------------------------------
     *  Delegate exception propagation
     * -------------------------------------------------------------- */
    @Test
    void trimmingConverterPropagatesDelegateException() {
        // Arrange – delegate throws IllegalArgumentException for any input
        Converter<String> badDelegate = mock(Converter.class);
        when(badDelegate.convert(anyString())).thenThrow(new IllegalArgumentException("bad"));
        Converter<String> converter = Converters.newTrimmingConverter(badDelegate);
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert("  badInput  "));
        assertEquals("bad", ex.getMessage());
        verify(badDelegate, times(1)).convert("badInput");
    }

    /* --------------------------------------------------------------
     *  Delegate receives already trimmed value
     * -------------------------------------------------------------- */
    @Test
    void delegateReceivesUnchangedStringWhenNoWhitespace() {
        // Arrange – delegate asserts it receives exactly "noSpace"
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert("noSpace")).thenReturn("ok");
        Converter<String> converter = Converters.newTrimmingConverter(delegate);
        // Act
        String result = converter.convert("noSpace");
        // Assert
        assertEquals("ok", result);
        verify(delegate, times(1)).convert("noSpace");
        verifyNoMoreInteractions(delegate);
    }

    /* --------------------------------------------------------------
     *  Null input handling
     * -------------------------------------------------------------- */
    @Test
    void trimmingConverterReturnsNullForNullInput() {
        // Act
        String result = trimmingConverter.convert(null);
        // Assert
        assertNull(result, "A null input should result in null output");
        verifyNoInteractions(delegateStringConverter);
    }

    /* --------------------------------------------------------------
     *  Unicode whitespace handling
     * -------------------------------------------------------------- */
    @Test
    void unicodeNonBreakingSpaceIsNotTrimmed() {
        // String contains U+00A0 (non‑breaking space) which String.trim does NOT remove
        String unicode = "\u00A0\u00A0unicode\u00A0";
        // Delegate simply returns what it receives
        when(delegateStringConverter.convert(unicode)).thenReturn(unicode);
        String result = trimmingConverter.convert(unicode);
        assertEquals(unicode, result, "Non‑breaking spaces should be preserved");
        verify(delegateStringConverter, times(1)).convert(unicode);
    }

    /* --------------------------------------------------------------
     *  Delegate returns null
     * -------------------------------------------------------------- */
    @Test
    void trimmingConverterPropagatesNullResultFromDelegate() {
        when(delegateStringConverter.convert("some text")).thenReturn(null);
        String result = trimmingConverter.convert("  some text  ");
        assertNull(result, "Result should be null when delegate returns null");
        verify(delegateStringConverter, times(1)).convert("some text");
    }

    /* --------------------------------------------------------------
     *  Delegate throws on empty after trim
     * -------------------------------------------------------------- */
    @Test
    void delegateCanRejectEmptyStringAfterTrim() {
        // Delegate throws when it receives an empty string
        when(delegateStringConverter.convert("")).thenThrow(new IllegalArgumentException("empty"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> trimmingConverter.convert("   "));
        assertEquals("empty", ex.getMessage());
        verify(delegateStringConverter, times(1)).convert("");
    }

    /* --------------------------------------------------------------
     *  Preservation of internal whitespace
     * -------------------------------------------------------------- */
    @Test
    void internalWhitespaceIsPreserved() {
        when(delegateStringConverter.convert("a  b  c")).thenReturn("a  b  c");
        String result = trimmingConverter.convert("  a  b  c  ");
        assertEquals("a  b  c", result);
        verify(delegateStringConverter, times(1)).convert("a  b  c");
    }

    /* --------------------------------------------------------------
     *  Statelessness across multiple conversions
     * -------------------------------------------------------------- */
    @Test
    void converterIsStatelessAcrossCalls() {
        // First conversion – upper‑case after trimming
        when(delegateStringConverter.convert("first")).thenReturn("FIRST");
        // Second conversion – upper‑case after trimming (different input)
        when(delegateStringConverter.convert("second")).thenReturn("SECOND");
        String firstResult = trimmingConverter.convert("  first  ");
        String secondResult = trimmingConverter.convert("\tsecond\t");
        assertEquals("FIRST", firstResult);
        assertEquals("SECOND", secondResult);
        // Verify each call was made exactly once with its trimmed argument
        verify(delegateStringConverter).convert("first");
        verify(delegateStringConverter).convert("second");
        verifyNoMoreInteractions(delegateStringConverter);
    }

    /* --------------------------------------------------------------
     *  Distinct converter instances
     * -------------------------------------------------------------- */
    @Test
    void newTrimmingConverterCreatesDistinctInstances() {
        Converter<String> converter1 = Converters.newTrimmingConverter(delegateStringConverter);
        Converter<String> converter2 = Converters.newTrimmingConverter(delegateStringConverter);
        assertNotSame(converter1, converter2, "Two calls to newTrimmingConverter should return different instances");
    }
}
