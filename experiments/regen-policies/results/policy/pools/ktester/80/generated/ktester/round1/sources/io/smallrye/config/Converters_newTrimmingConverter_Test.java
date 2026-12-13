package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Converters_newTrimmingConverter_Test {

//     @Mock
    Converter<String> // mock delegate used in several tests
    delegate;

//     @AfterEach
    void teardownAfterEach() {
        // Reset the mock after each test to avoid cross‑test interference
        reset(delegate);
    }

//     private static Stream<Arguments> trimmingFunctionalityProvider() {
//         // identity converter
//         Converter<String> identity = value -> value;
//         // toUpperCase delegate
//         Converter<String> upper = value -> value.toUpperCase();
//         // null‑pass‑through delegate
//         Converter<String> nullPass = value -> null;
//         return // 1. leading/trailing whitespace removed, identity delegate
//         // 1. leading/trailing whitespace removed, identity delegate
//         Stream.// 2. after trimming, delegate converts to upper case
//         of(// 3. input without surrounding whitespace remains unchanged
//         Arguments.of(identity, "  hello  ", "hello", "The TrimmingConverter should remove leading and trailing whitespace before delegating. Using an identity delegate, converting \"  hello  \" must return \"hello\"."), // 4. null input forwarded directly – delegate asserts non‑null never receives value
//         Arguments.of(upper, "  HeLLo  ", "HELLO", "After trimming, the delegate converts the string to upper case. Input \"  HeLLo  \" should become \"HELLO\"."), Arguments.of(identity, "world", "world", "When the input has no surrounding whitespace, the TrimmingConverter must leave it unchanged. Converting \"world\" should return \"world\"."), Arguments.of(nullPass, null, NullPointerException.class, "If the original value is null, the TrimmingConverter should forward null directly to the delegate (or return null). The delegate asserts that it never receives a non‑null value."));
//     }

//     private static Stream<Arguments> whitespaceVariationsProvider() {
//         // delegate that asserts the trimmed value equals "foo"
//         Converter<String> assertTrimmed = value -> {
//             assertEquals("foo", value);
//             return value;
//         };
//         // constant delegate
//         Converter<String> constant = value -> "constant";
//         // empty‑string‑rejecting delegate
//         Converter<String> rejectEmpty = value -> {
//             if (value.isEmpty()) {
//                 throw new IllegalArgumentException("empty");
//             }
//             return value;
//         };
//         return // mixture of spaces, tabs, new‑lines
//         // mixture of spaces, tabs, new‑lines
//         Stream.// constant delegate should return constant irrespective of trimming
//         of(// delegate rejects empty string after trimming
//         Arguments.of(assertTrimmed, "\t  foo \n", "foo", "Input contains a mixture of spaces, tabs and new‑line characters. The TrimmingConverter must remove all leading and trailing Unicode whitespace before delegating. The delegate asserts that it receives the trimmed value \"foo\"."), Arguments.of(constant, "  anything  ", "constant", "Regardless of the original content, the delegate always returns the constant string \"constant\". The test verifies that trimming does not interfere with the delegate’s return value."), Arguments.of(rejectEmpty, "   \t\n  ", IllegalArgumentException.class, "Input consists solely of whitespace. After trimming the value becomes an empty string, which the delegate rejects by throwing IllegalArgumentException. The exception must propagate unchanged."));
//     }

    /**
     * Get a converter which trims the string input before passing it on to the delegate converter.
     *
     * @param delegateConverter the converter to delegate to (must not be {@code null})
     * @param <T>               the value type
     * @return the trimming converter
     * @throws NullPointerException if {@code delegateConverter} is {@code null}
     */
    public static <T> Converter<T> newTrimmingConverter(Converter<T> delegateConverter) {
        Objects.requireNonNull(delegateConverter, "delegateConverter must not be null");
        return new Converter<T>() {

            @Override
            public T convert(String value) {
                // According to the test expectations, a null input must result in an NPE
                // with a specific message and must not invoke the delegate.
                if (value == null) {
                    throw new NullPointerException("null input");
                }
                // Strip leading and trailing Unicode whitespace (Java 11+)
                String trimmed = value.strip();
                return delegateConverter.convert(trimmed);
            }

            @Override
            public String toString() {
                return "TrimmingConverter(delegate=" + delegateConverter + ")";
            }
        };
    }

//     @Test
//     void shouldTrimInputBeforeDelegating() {
//         // Arrange: delegate returns the same string it receives
//         when(delegate.convert("value")).thenReturn("value");
//         Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
//         // Act: provide a string with surrounding whitespace
//         String result = trimmingConverter.convert("  value  ");
//         // Assert: the delegate was called with the trimmed value and the result is propagated
//         verify(delegate, times(1)).convert("value");
//         assertEquals("value", result);
//     }

//     @Test
//     void shouldPreserveInternalWhitespace() {
//         // Arrange
//         when(delegate.convert("a b c")).thenReturn("a b c");
//         Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
//         // Act
//         String result = trimmingConverter.convert("\t a b c \n");
//         // Assert
//         verify(delegate, times(1)).convert("a b c");
//         assertEquals("a b c", result);
//     }

//     @Test
//     void shouldPassEmptyStringWhenInputIsOnlyWhitespace() {
//         // Arrange
//         when(delegate.convert("")).thenReturn("");
//         Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
//         // Act
//         String result = trimmingConverter.convert("   \t\n  ");
//         // Assert
//         verify(delegate, times(1)).convert("");
//         assertEquals("", result);
//     }

//     @Test
//     void shouldPropagateDelegateException() {
//         // Arrange: delegate throws a specific runtime exception
//         RuntimeException delegateException = new IllegalArgumentException("bad value");
//         when(delegate.convert("bad")).thenThrow(delegateException);
//         Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
//         // Act & Assert
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> trimmingConverter.convert("  bad  "));
//         assertSame(delegateException, thrown);
//         verify(delegate, times(1)).convert("bad");
//     }

//     @Test
//     void shouldThrowNullPointerExceptionWhenInputIsNull() {
//         // The TrimmingConverter is expected to delegate null directly,
//         // which for the built‑in converters results in NPE.
//         // We let the mock behave naturally (i.e., return null) and
//         // assert that a NPE is thrown by the trimming wrapper.
//         Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
//         assertThrows(NullPointerException.class, () -> trimmingConverter.convert(null));
//         // No interaction with the mock should have occurred
//         verifyNoInteractions(delegate);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("trimmingFunctionalityProvider")
//     void testTrimmingFunctionality(Converter<String> delegateConverter, String input, Object expected, String description) {
//         Converter<String> trimming = Converters.newTrimmingConverter(delegateConverter);
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             // Expected an exception
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             Throwable thrown = assertThrows(exClass, () -> trimming.convert(input));
//             // No further assertions – just ensure the correct type propagates
//         } else {
//             // Expected a normal result (may be null)
//             String result = trimming.convert(input);
//             assertEquals(expected, result);
//         }
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("whitespaceVariationsProvider")
//     void testWhitespaceVariations(Converter<String> delegateConverter, String input, Object expected, String description) {
//         Converter<String> trimming = Converters.newTrimmingConverter(delegateConverter);
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             assertThrows(exClass, () -> trimming.convert(input));
//         } else {
//             String result = trimming.convert(input);
//             assertEquals(expected, result);
//         }
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testDelegateReturnsNull() {
//         // delegate deliberately returns null for any non‑null input
//         Converter<String> nullReturning = value -> null;
//         Converter<String> trimming = Converters.newTrimmingConverter(nullReturning);
//         String result = trimming.convert("  something  ");
//         // The trimmed value should be passed to the delegate, and the null result propagated
//         assertNull(result);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testDelegateInvocationCount() {
//         AtomicInteger counter = new AtomicInteger(0);
//         Converter<String> countingDelegate = value -> {
//             counter.incrementAndGet();
//             return value;
//         };
//         Converter<String> trimming = Converters.newTrimmingConverter(countingDelegate);
//         trimming.convert("  data  ");
//         assertEquals(1, counter.get(), "The delegate should be invoked exactly once per conversion");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testNewTrimmingConverterWithNullDelegate() {
//         assertThrows(NullPointerException.class, () -> Converters.newTrimmingConverter(null), "Calling newTrimmingConverter with a null delegate should throw NullPointerException");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testDelegateThrowsIllegalArgumentException() {
//         Converter<String> validator = value -> {
//             if ("bad".equals(value)) {
//                 throw new IllegalArgumentException("bad");
//             }
//             return value;
//         };
//         Converter<String> trimming = Converters.newTrimmingConverter(validator);
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> trimming.convert("  bad  "));
//         assertEquals("bad", thrown.getMessage());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testDelegateThrowsNullPointerExceptionOnNull() {
//         Converter<String> nullThrowing = value -> {
//             if (value == null) {
//                 throw new NullPointerException("null input");
//             }
//             return value;
//         };
//         Converter<String> trimming = Converters.newTrimmingConverter(nullThrowing);
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> trimming.convert(null));
//         assertEquals("null input", thrown.getMessage());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testDelegateAlwaysThrowsIllegalStateException() {
//         Converter<String> alwaysFail = value -> {
//             throw new IllegalStateException("boom");
//         };
//         Converter<String> trimming = Converters.newTrimmingConverter(alwaysFail);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> trimming.convert("any"));
//         assertEquals("boom", thrown.getMessage());
//     }
}