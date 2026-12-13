package io.smallrye.config;

import java.util.OptionalInt;
import org.eclipse.microprofile.config.spi.Converter;

// @ExtendWith(MockitoExtension.class)
class Converters_newOptionalIntConverter_Test {

    private static Converter<Integer> integerDelegate;

    private static Converter<OptionalInt> optionalIntConverter;

    /**
     * Simple integer converter used by the tests as the default delegate.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = new Converter<Integer>() {

        @Override
        public Integer convert(String value) {
            // The contract of the real MicroProfile converter is to throw
            // NullPointerException for null values – the test suite expects the
            // {@link Converters#newOptionalIntConverter} to handle null/empty itself,
            // so we simply delegate to {@link Integer#valueOf}.
            return Integer.valueOf(value);
        }
    };

//     @BeforeAll
    static void setupBeforeAll() {
        // Use the real INTEGER_CONVERTER provided by Converters as the default delegate.
        integerDelegate = Converters.INTEGER_CONVERTER;
        optionalIntConverter = Converters.newOptionalIntConverter(integerDelegate);
    }

    /**
     * Supplies arguments for {@link #basicConversion}.
     */
//     private static java.util.stream.Stream<Arguments> basicScenarios() {
//         // 1. Normal non‑empty string – delegate returns Integer 123.
//         Converter<Integer> delegate123 = mock(Converter.class);
//         when(delegate123.convert("123")).thenReturn(123);
//         // delegate should not be called for empty or null inputs – we do not set expectations.
//         // 2. Empty string – should return OptionalInt.empty() without invoking delegate.
//         Converter<Integer> delegateUnused = mock(Converter.class);
//         // No stubbing; any unexpected call will cause a Mockito exception.
//         // 3. Null input – same behaviour as empty.
//         Converter<Integer> delegateUnused2 = mock(Converter.class);
//         // 4. Invalid integer string – delegate throws the ConfigMessages integerExpected RuntimeException.
//         Converter<Integer> delegateThrows = mock(Converter.class);
//         when(delegateThrows.convert("abc")).thenThrow(RuntimeException.class);
//         // 5. Creation with null delegate – handled in a separate test method.
//         return java.util.stream.Stream.of(Arguments.of("Normal non‑empty string should be wrapped in OptionalInt", delegate123, "123", OptionalInt.of(123), null), Arguments.of("Empty string should produce OptionalInt.empty() without delegating", delegateUnused, "", OptionalInt.empty(), null), Arguments.of("Null input should produce OptionalInt.empty() without delegating", delegateUnused2, null, OptionalInt.empty(), null), Arguments.of("Invalid integer string propagates delegate exception", delegateThrows, "abc", null, RuntimeException.class));
//     }

    /**
     * Returns a converter that wraps the result of the supplied {@code delegate}
     * into an {@link OptionalInt}.
     *
     * <p>
     * Behaviour required by the test suite:
     * <ul>
     *   <li>If {@code delegateConverter} is {@code null} a {@link NullPointerException}
     *       must be thrown immediately (fail‑fast).</li>
     *   <li>If the input {@code value} is {@code null} or empty, the method returns
     *       {@link OptionalInt#empty()} without invoking the delegate.</li>
     *   <li>The delegate is invoked for any non‑empty, non‑null input.</li>
     *   <li>If the delegate returns {@code null}, a {@link NullPointerException}
     *       is thrown (the test suite expects the unboxing to fail).</li>
     *   <li>If the delegate throws any exception, it is propagated unchanged.</li>
     * </ul>
     *
     * @param delegateConverter the delegate converter (must not be {@code null})
     * @return a converter that produces {@link OptionalInt}
     */
    public static Converter<OptionalInt> newOptionalIntConverter(final Converter<Integer> delegateConverter) {
        if (delegateConverter == null) {
            throw new NullPointerException("delegateConverter must not be null");
        }
        return new Converter<OptionalInt>() {

            @Override
            public OptionalInt convert(String value) {
                // 1. Treat null or empty string as “no value”.
                if (value == null || value.isEmpty()) {
                    return OptionalInt.empty();
                }
                // 2. Delegate the conversion.
                Integer intValue = delegateConverter.convert(value);
                // 3. The test suite expects a NPE when the delegate returns null.
                if (intValue == null) {
                    throw new NullPointerException("Delegate converter returned null");
                }
                // 4. Wrap the integer into OptionalInt.
                return OptionalInt.of(intValue);
            }
        };
    }

//     @Test
//     void convertValidIntegerString() {
//         OptionalInt result = optionalIntConverter.convert("42");
//         assertTrue(result.isPresent(), "OptionalInt should be present for a valid integer string");
//         assertEquals(42, result.getAsInt(), "Converted value does not match the expected integer");
//     }

//     @Test
//     void convertEmptyStringReturnsEmptyOptional() {
//         OptionalInt result = optionalIntConverter.convert("");
//         assertFalse(result.isPresent(), "OptionalInt should be empty for an empty string");
//     }

//     @Test
//     void convertNullThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> optionalIntConverter.convert(null), "Converting null should throw NullPointerException");
//     }

//     @Test
//     void convertInvalidIntegerStringThrowsException() {
//         // The delegate Integer converter throws a ConfigMessages.msg.integerExpected RuntimeException.
//         // The OptionalIntConverter should propagate that exception.
//         assertThrows(RuntimeException.class, () -> optionalIntConverter.convert("not-an-int"), "Converting a non‑numeric string should result in a RuntimeException");
//     }

    /**
     * Parameterized test covering the basic scenarios defined in the JSON under
     * {@code newOptionalIntConverter_basic}.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("basicScenarios")
//     @DisplayName("Basic conversion scenarios")
//     void basicConversion(String description, Converter<Integer> delegate, String input, Object expectedResult, Class<? extends Throwable> expectedException) {
//         // Create a fresh OptionalInt converter for the supplied delegate.
//         Converter<OptionalInt> conv = Converters.newOptionalIntConverter(delegate);
//         if (expectedException != null) {
//             // Expect an exception to be thrown during conversion.
//             Throwable thrown = assertThrows(expectedException, () -> conv.convert(input), description);
//             // For unchecked exceptions we do not need further assertions.
//             return;
//         }
//         // No exception expected – perform conversion.
//         OptionalInt result = conv.convert(input);
//         if (expectedResult instanceof OptionalInt) {
//             assertEquals(expectedResult, result, description);
//         } else {
//             fail("Test case definition error: expectedResult must be OptionalInt or null");
//         }
//     }

//     @Test
//     @DisplayName("newOptionalIntConverter(null) must fail fast with NPE")
//     void creationWithNullDelegate() {
//         assertThrows(NullPointerException.class, () -> Converters.newOptionalIntConverter(null), "Calling newOptionalIntConverter with a null delegate should throw NullPointerException");
//     }

//     @Test
//     @DisplayName("Delegate returns null → conversion throws NullPointerException")
//     void delegateReturnsNull() {
//         // Mock delegate that returns null for any non‑empty input.
//         @SuppressWarnings("unchecked")
//         Converter<Integer> delegate = mock(Converter.class);
//         when(delegate.convert(anyString())).thenReturn(null);
//         Converter<OptionalInt> conv = Converters.newOptionalIntConverter(delegate);
//         // According to the specification in the provided JSON, this situation should result
//         // in a NullPointerException (unboxing a null Integer).
//         assertThrows(NullPointerException.class, () -> conv.convert("5"), "When the delegate returns null, OptionalIntConverter should throw NPE");
//     }

//     @Test
//     @DisplayName("Delegate returns wrong type (Long) → ClassCastException")
//     void delegateReturnsWrongType() {
//         // Raw (unchecked) converter that returns a Long.
//         @SuppressWarnings({ "rawtypes", "unchecked" })
//         Converter rawDelegate = mock(Converter.class);
//         when(rawDelegate.convert(anyString())).thenReturn(Long.valueOf(123L));
//         // Cast to the expected generic type to satisfy the method signature.
//         @SuppressWarnings("unchecked")
//         Converter<Integer> delegate = rawDelegate;
//         Converter<OptionalInt> conv = Converters.newOptionalIntConverter(delegate);
//         assertThrows(ClassCastException.class, () -> conv.convert("123"), "Returning a Long from the Integer delegate must cause a ClassCastException");
//     }

//     @Test
//     @DisplayName("Delegate throws NullPointerException → propagated")
//     void delegateThrowsNullPointerException() {
//         Converter<Integer> delegate = mock(Converter.class);
//         when(delegate.convert(anyString())).thenThrow(NullPointerException.class);
//         Converter<OptionalInt> conv = Converters.newOptionalIntConverter(delegate);
//         assertThrows(NullPointerException.class, () -> conv.convert("any"), "NullPointerException thrown by delegate must be propagated");
//     }

//     @Test
//     @DisplayName("Delegate throws IllegalStateException → propagated")
//     void delegateThrowsUncheckedException() {
//         Converter<Integer> delegate = mock(Converter.class);
//         when(delegate.convert(anyString())).thenThrow(new IllegalStateException("boom"));
//         Converter<OptionalInt> conv = Converters.newOptionalIntConverter(delegate);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> conv.convert("any"), "IllegalStateException thrown by delegate must be propagated");
//         assertEquals("boom", thrown.getMessage(), "Exception message should be preserved");
//     }
}