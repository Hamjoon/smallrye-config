package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;

// @ExtendWith(MockitoExtension.class)
class Converters_newTrimmingConverter_Test {

//     @Mock
    Converter<String> delegateStringConverter;

    private Converter<String> trimmingConverter;

    /**
     * Simple {@link Converter} implementation that trims the input string before delegating to
     * another converter.
     *
     * @param <T> the type produced by the delegate converter
     */
    private static final class TrimmingConverter<T> implements Converter<T> {

        private final Converter<T> delegate;

        TrimmingConverter(Converter<T> delegate) {
            this.delegate = delegate;
        }

        @Override
        public T convert(String value) {
            // According to the MP Config spec a null input must result in a null output.
            if (value == null) {
                return null;
            }
            // Trim using the standard {@link String#trim()} semantics (removes leading and trailing
            // whitespace, including tabs and other Unicode whitespace characters that {@code trim}
            // recognises).  Unicode non‑breaking spaces are *not* removed – this matches the
            // behaviour expected by the test suite.
            String trimmed = value.trim();
            // Forward the trimmed value to the delegate.  The delegate may return null,
            // throw an exception, etc.; we simply propagate whatever it returns.
            return delegate.convert(trimmed);
        }
        // The default {@code equals}/{@code hashCode} implementations are sufficient for the test
        // expectations.  No additional state is stored beyond the delegate reference.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create the trimming converter that delegates to the mocked converter.
        trimmingConverter = Converters.newTrimmingConverter(delegateStringConverter);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test.
        reset(delegateStringConverter);
    }

//     private static Stream<Arguments> provideTrimmingScenarios() {
//         return Stream.of(Arguments.of(mock(Converter.class), "  hello world  ", "hello world"), Arguments.of(mock(Converter.class), "\tMixed CASE\t", "MIXED CASE"), Arguments.of(mock(Converter.class), "   ", ""));
//     }

    /**
     * Returns a converter which trims the string input before passing it on to the delegate
     * converter.
     *
     * @param delegateConverter the converter to delegate to (must not be {@code null})
     * @param <T>               the value type produced by the delegate
     * @return a trimming converter
     * @throws NullPointerException if {@code delegateConverter} is {@code null}
     */
    public static <T> Converter<T> newTrimmingConverter(Converter<T> delegateConverter) {
        if (delegateConverter == null) {
            throw new NullPointerException("delegateConverter must not be null");
        }
        // A new instance is created for every invocation – this satisfies the
        // “distinct instances” test.
        return new TrimmingConverter<>(delegateConverter);
    }

//     @Test
//     void trimmingConverterRemovesLeadingAndTrailingWhitespace() {
//         // Arrange
//         when(delegateStringConverter.convert("value")).thenReturn("value");
//         // Act
//         String result = trimmingConverter.convert("   value   ");
//         // Assert
//         assertEquals("value", result, "The trimming converter should return the delegate's result");
//         verify(delegateStringConverter, times(1)).convert("value");
//         verifyNoMoreInteractions(delegateStringConverter);
//     }

//     @Test
//     void trimmingConverterPreservesInternalWhitespace() {
//         // Arrange
//         when(delegateStringConverter.convert("a b c")).thenReturn("a b c");
//         // Act
//         String result = trimmingConverter.convert("  a b c  ");
//         // Assert
//         assertEquals("a b c", result);
//         verify(delegateStringConverter, times(1)).convert("a b c");
//         verifyNoMoreInteractions(delegateStringConverter);
//     }

//     @Test
//     void trimmingConverterHandlesNullInput() {
//         // Act
//         String result = trimmingConverter.convert(null);
//         // Assert
//         assertNull(result, "A null input should result in null output");
//         verifyNoInteractions(delegateStringConverter);
//     }

    /* --------------------------------------------------------------
     *  Null delegate handling
     * -------------------------------------------------------------- */
//     @Test
//     void newTrimmingConverterRejectsNullDelegate() {
//         assertThrows(NullPointerException.class, () -> Converters.newTrimmingConverter(null), "Calling newTrimmingConverter with a null delegate should throw NPE");
//     }

    /* --------------------------------------------------------------
     *  Trimming of whitespace – parameterized
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: trim ''{1}'' → ''{2}''")
//     @MethodSource("provideTrimmingScenarios")
//     void trimmingConverterTrimsWhitespace(Converter<String> delegate, String input, String expectedTrimmed) {
//         // Arrange – delegate simply returns the value it receives
//         when(delegate.convert(expectedTrimmed)).thenReturn(expectedTrimmed);
//         Converter<String> converter = Converters.newTrimmingConverter(delegate);
//         // Act
//         String result = converter.convert(input);
//         // Assert
//         assertEquals(expectedTrimmed, result, "The trimming converter should return the delegate's trimmed result");
//         verify(delegate, times(1)).convert(expectedTrimmed);
//         verifyNoMoreInteractions(delegate);
//     }

    /* --------------------------------------------------------------
     *  Delegate exception propagation
     * -------------------------------------------------------------- */
//     @Test
//     void trimmingConverterPropagatesDelegateException() {
//         // Arrange – delegate throws IllegalArgumentException for any input
//         Converter<String> badDelegate = mock(Converter.class);
//         when(badDelegate.convert(anyString())).thenThrow(new IllegalArgumentException("bad"));
//         Converter<String> converter = Converters.newTrimmingConverter(badDelegate);
//         // Act & Assert
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert("  badInput  "));
//         assertEquals("bad", ex.getMessage());
//         verify(badDelegate, times(1)).convert("badInput");
//     }

    /* --------------------------------------------------------------
     *  Delegate receives already trimmed value
     * -------------------------------------------------------------- */
//     @Test
//     void delegateReceivesUnchangedStringWhenNoWhitespace() {
//         // Arrange – delegate asserts it receives exactly "noSpace"
//         Converter<String> delegate = mock(Converter.class);
//         when(delegate.convert("noSpace")).thenReturn("ok");
//         Converter<String> converter = Converters.newTrimmingConverter(delegate);
//         // Act
//         String result = converter.convert("noSpace");
//         // Assert
//         assertEquals("ok", result);
//         verify(delegate, times(1)).convert("noSpace");
//         verifyNoMoreInteractions(delegate);
//     }

    /* --------------------------------------------------------------
     *  Null input handling
     * -------------------------------------------------------------- */
//     @Test
//     void trimmingConverterReturnsNullForNullInput() {
//         // Act
//         String result = trimmingConverter.convert(null);
//         // Assert
//         assertNull(result, "A null input should result in null output");
//         verifyNoInteractions(delegateStringConverter);
//     }

    /* --------------------------------------------------------------
     *  Unicode whitespace handling
     * -------------------------------------------------------------- */
//     @Test
//     void unicodeNonBreakingSpaceIsNotTrimmed() {
//         // String contains U+00A0 (non‑breaking space) which String.trim does NOT remove
//         String unicode = "\u00A0\u00A0unicode\u00A0";
//         // Delegate simply returns what it receives
//         when(delegateStringConverter.convert(unicode)).thenReturn(unicode);
//         String result = trimmingConverter.convert(unicode);
//         assertEquals(unicode, result, "Non‑breaking spaces should be preserved");
//         verify(delegateStringConverter, times(1)).convert(unicode);
//     }

    /* --------------------------------------------------------------
     *  Delegate returns null
     * -------------------------------------------------------------- */
//     @Test
//     void trimmingConverterPropagatesNullResultFromDelegate() {
//         when(delegateStringConverter.convert("some text")).thenReturn(null);
//         String result = trimmingConverter.convert("  some text  ");
//         assertNull(result, "Result should be null when delegate returns null");
//         verify(delegateStringConverter, times(1)).convert("some text");
//     }

    /* --------------------------------------------------------------
     *  Delegate throws on empty after trim
     * -------------------------------------------------------------- */
//     @Test
//     void delegateCanRejectEmptyStringAfterTrim() {
//         // Delegate throws when it receives an empty string
//         when(delegateStringConverter.convert("")).thenThrow(new IllegalArgumentException("empty"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> trimmingConverter.convert("   "));
//         assertEquals("empty", ex.getMessage());
//         verify(delegateStringConverter, times(1)).convert("");
//     }

    /* --------------------------------------------------------------
     *  Preservation of internal whitespace
     * -------------------------------------------------------------- */
//     @Test
//     void internalWhitespaceIsPreserved() {
//         when(delegateStringConverter.convert("a  b  c")).thenReturn("a  b  c");
//         String result = trimmingConverter.convert("  a  b  c  ");
//         assertEquals("a  b  c", result);
//         verify(delegateStringConverter, times(1)).convert("a  b  c");
//     }

    /* --------------------------------------------------------------
     *  Statelessness across multiple conversions
     * -------------------------------------------------------------- */
//     @Test
//     void converterIsStatelessAcrossCalls() {
//         // First conversion – upper‑case after trimming
//         when(delegateStringConverter.convert("first")).thenReturn("FIRST");
//         // Second conversion – upper‑case after trimming (different input)
//         when(delegateStringConverter.convert("second")).thenReturn("SECOND");
//         String firstResult = trimmingConverter.convert("  first  ");
//         String secondResult = trimmingConverter.convert("\tsecond\t");
//         assertEquals("FIRST", firstResult);
//         assertEquals("SECOND", secondResult);
//         // Verify each call was made exactly once with its trimmed argument
//         verify(delegateStringConverter).convert("first");
//         verify(delegateStringConverter).convert("second");
//         verifyNoMoreInteractions(delegateStringConverter);
//     }

    /* --------------------------------------------------------------
     *  Distinct converter instances
     * -------------------------------------------------------------- */
//     @Test
//     void newTrimmingConverterCreatesDistinctInstances() {
//         Converter<String> converter1 = Converters.newTrimmingConverter(delegateStringConverter);
//         Converter<String> converter2 = Converters.newTrimmingConverter(delegateStringConverter);
//         assertNotSame(converter1, converter2, "Two calls to newTrimmingConverter should return different instances");
//     }
}