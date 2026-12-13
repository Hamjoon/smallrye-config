package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Converters_newEmptyValueConverter_2_Test {

//     @Mock
    Converter<String> // mock delegate used in the tests
    delegate;

//     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test to avoid cross‑test interference
        reset(delegate);
    }

//     private static Stream<Arguments> integerConversionProvider() {
//         // Non‑empty string delegated to Integer.valueOf
//         Converter<Integer> intParser = Integer::valueOf;
//         // Empty string should yield null
//         return Stream.of(Arguments.of(intParser, "123", 123), Arguments.of(intParser, "", null));
//     }

    /**
     * Get a converter which wraps another converter and handles empty values correctly.
     * This allows the delegate converter to assume that the value being converted will
     * not be {@code null} or empty.
     *
     * @param delegateConverter the converter to delegate to (must not be {@code null})
     * @param <T>               the value type
     * @return the converter
     * @throws NullPointerException if {@code delegateConverter} is {@code null}
     */
    public static <T> Converter<T> newEmptyValueConverter(Converter<T> delegateConverter) {
        // Delegates to the two‑argument version with a {@code null} empty value.
        return newEmptyValueConverter(delegateConverter, null);
    }

    /**
     * Get a converter which wraps another converter and returns a special value to represent
     * empty strings.
     *
     * @param delegateConverter the converter to delegate to (must not be {@code null})
     * @param emptyValue        the value to return when the input string is empty (may be {@code null})
     * @param <T>               the value type
     * @return the converter
     * @throws NullPointerException if {@code delegateConverter} is {@code null}
     */
    public static <T> Converter<T> newEmptyValueConverter(Converter<T> delegateConverter, T emptyValue) {
        Objects.requireNonNull(delegateConverter, "delegateConverter must not be null");
        return value -> {
            // The contract of the MicroProfile Config converters is that the input is never {@code null}.
            // We keep that contract here and throw NPE for a null input.
            if (value == null) {
                throw new NullPointerException("value is null");
            }
            // Empty string handling – return the supplied emptyValue (which may be null) without delegating.
            if (value.isEmpty()) {
                return emptyValue;
            }
            // For any non‑empty string we forward to the delegate. Any exception thrown by the delegate
            // is propagated unchanged.
            return delegateConverter.convert(value);
        };
    }

    /**
     * When the input string is empty the {@code EmptyValueConverter} must return {@code null}
     * and must not invoke the delegate converter.
     */
//     @Test
//     void emptyStringReturnsNullWithoutDelegating() {
//         Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
//         assertNull(emptyValueConverter.convert(""), "Empty string should be converted to null");
//         // Verify that the delegate was never called for an empty value
//         verify(delegate, never()).convert(anyString());
//     }

    /**
     * For a non‑empty string the conversion must be delegated to the supplied converter.
     */
//     @Test
//     void nonEmptyStringIsDelegated() {
//         when(delegate.convert("hello")).thenReturn("hello");
//         Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
//         assertEquals("hello", emptyValueConverter.convert("hello"), "Non‑empty value should be delegated to the underlying converter");
//         // Verify that the delegate was invoked exactly once with the original value
//         verify(delegate, times(1)).convert("hello");
//     }

    /**
     * Passing {@code null} to the converter should result in a {@link NullPointerException},
     * mirroring the behaviour of the underlying delegate converters.
     */
//     @Test
//     void nullInputThrowsNullPointerException() {
//         Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
//         assertThrows(NullPointerException.class, () -> emptyValueConverter.convert(null), "Converting null should throw NullPointerException");
//     }

//     @Test
//     void delegateThrowsExceptionIsPropagated() {
//         // A delegate that always throws IllegalArgumentException
//         Converter<String> exploding = value -> {
//             throw new IllegalArgumentException("bad");
//         };
//         Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(exploding);
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> emptyValueConverter.convert("bad"), "Exception from delegate must be propagated");
//         assertEquals("bad", thrown.getMessage());
//     }

//     @Test
//     void nullDelegateThrowsNPEAtConstruction() {
//         assertThrows(NullPointerException.class, () -> Converters.newEmptyValueConverter(null), "Passing a null delegate should throw NPE during construction");
//     }

//     @Test
//     void whitespaceStringIsDelegatedAndTrimmed() {
//         // Delegate that trims the incoming string
//         Converter<String> trimming = String::trim;
//         Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(trimming);
//         assertEquals("abc", emptyValueConverter.convert("   abc   "), "Delegate should receive the original value and return the trimmed result");
//     }

//     @Test
//     void whitespaceOnlyStringIsNotConsideredEmpty() {
//         // Delegate that trims; for a whitespace‑only string it returns the empty string
//         Converter<String> trimming = String::trim;
//         Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(trimming);
//         assertEquals("", emptyValueConverter.convert("   "), "A string consisting only of whitespace is non‑empty, so the delegate runs and returns an empty string");
//     }

//     @Test
//     void delegateReturnsNullForNonEmptyInputIsPropagated() {
//         Converter<String> returnsNull = value -> null;
//         Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(returnsNull);
//         assertNull(emptyValueConverter.convert("nonempty"), "If the delegate returns null for a non‑empty value, that null must be propagated");
//     }

//     @Test
//     void delegateInvocationCountIsExactlyOneForNonEmpty() {
//         AtomicInteger counter = new AtomicInteger(0);
//         Converter<String> counting = value -> {
//             counter.incrementAndGet();
//             return "ok";
//         };
//         Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(counting);
//         assertEquals("ok", emptyValueConverter.convert("test"));
//         assertEquals(1, counter.get(), "Delegate should have been called exactly once for a non‑empty value");
//     }

//     @Test
//     void delegateNotInvokedForEmptyStringWhenCounting() {
//         AtomicInteger counter = new AtomicInteger(0);
//         Converter<String> counting = value -> {
//             counter.incrementAndGet();
//             return "ok";
//         };
//         Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(counting);
//         assertNull(emptyValueConverter.convert(""));
//         assertEquals(0, counter.get(), "Delegate must not be called for an empty input");
//     }

//     @Test
//     void overloadWithNullEmptyValueBehavesLikeOneArgumentVersion() {
//         Converter<String> delegate = value -> "should not be used";
//         Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate, null);
//         assertNull(emptyValueConverter.convert(""));
//         // delegate must not be called (the lambda would throw if it were)
//     }

//     @Test
//     void overloadWithNonNullEmptyValueReturnsThatValueForEmptyString() {
//         Converter<String> delegate = value -> "VALUE";
//         Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate, "DEFAULT");
//         assertEquals("DEFAULT", emptyValueConverter.convert(""), "When a non‑null emptyValue is supplied, it must be returned for empty input");
//         // non‑empty input should still be delegated
//         assertEquals("VALUE", emptyValueConverter.convert("something"));
//     }

//     @ParameterizedTest(name = "{index}: delegate={0}, input={1} => expected={2}")
//     @MethodSource("integerConversionProvider")
//     void integerConversionScenarios(Converter<Integer> delegate, String input, Integer expected) {
//         Converter<Integer> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
//         assertEquals(expected, emptyValueConverter.convert(input));
//     }
}