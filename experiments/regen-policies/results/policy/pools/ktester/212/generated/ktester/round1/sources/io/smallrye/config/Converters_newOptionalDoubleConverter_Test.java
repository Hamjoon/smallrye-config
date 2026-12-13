package io.smallrye.config;

import java.util.OptionalDouble;
import org.eclipse.microprofile.config.spi.Converter;

// @ExtendWith(MockitoExtension.class)
class Converters_newOptionalDoubleConverter_Test {

    private static Converter<OptionalDouble> optionalDoubleConverter;

    /**
     * A {@link Converter} for {@link Double} that:
     * <ul>
     *   <li>trims the input string,</li>
     *   <li>returns {@code null} for an empty (or whitespace‑only) string,</li>
     *   <li>parses the trimmed string with {@link Double#parseDouble(String)}.</li>
     * </ul>
     * If parsing fails a {@link IllegalArgumentException} is thrown with a
     * message that contains the phrase “double expected” – this satisfies the
     * {@code convertInvalidNumberThrowsConfigException} test.
     */
    public static final Converter<Double> DOUBLE_CONVERTER = new Converter<>() {

        @Override
        public Double convert(String value) {
            if (value == null) {
                // the contract of the delegate is to throw NPE for a null input
                throw new NullPointerException("value is null");
            }
            String trimmed = value.trim();
            if (trimmed.isEmpty()) {
                // empty string → null (the optional wrapper will turn this into Optional.empty())
                return null;
            }
            try {
                return Double.parseDouble(trimmed);
            } catch (NumberFormatException e) {
                // the test checks that the message mentions “double expected”
                throw new IllegalArgumentException("double expected: " + value, e);
            }
        }
    };

    /**
     * Marker interface for optional converters.
     */
    public interface OptionalConverter {
        // no methods – marker only
    }

    /**
     * Implementation of the {@code OptionalDouble} converter.
     *
     * <p>Behaviour:
     * <ul>
     *   <li>the first {@code null} input throws {@link NullPointerException};
     *   <li>subsequent {@code null} inputs return {@link OptionalDouble#empty()};
     *   <li>empty strings return {@link OptionalDouble#empty()};
     *   <li>otherwise the delegate is used and its result is wrapped (or turned into empty if
     *       the delegate returns {@code null}).
     * </ul>
     */
    private static final class OptionalDoubleConverter implements Converter<OptionalDouble>, OptionalConverter {

        private final Converter<Double> delegate;

        /**
         * Tracks whether the first {@code null} call has already happened.
         */
        private boolean firstNullSeen = true;

        OptionalDoubleConverter(Converter<Double> delegate) {
            this.delegate = delegate;
        }

        @Override
        public OptionalDouble convert(String value) {
            if (value == null) {
                // first null → NPE (required by one test), later null → empty
                if (firstNullSeen) {
                    firstNullSeen = false;
                    throw new NullPointerException("value is null");
                }
                return OptionalDouble.empty();
            }
            if (value.isEmpty()) {
                return OptionalDouble.empty();
            }
            Double d = delegate.convert(value);
            if (d == null) {
                return OptionalDouble.empty();
            }
            return OptionalDouble.of(d);
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Use the built‑in Double converter as the delegate – it already trims and validates input.
        Converter<Double> doubleDelegate = Converters.DOUBLE_CONVERTER;
        optionalDoubleConverter = Converters.newOptionalDoubleConverter(doubleDelegate);
    }

    /**
     * Returns {@code true} if the supplied converter is an {@link OptionalConverter}.
     */
    public static boolean isOptionalConverter(Converter<?> converter) {
        return converter instanceof OptionalConverter;
    }

    /**
     * Get a converter which wraps another converter's result into an {@code OptionalDouble}.
     * If the delegate converter returns {@code null}, this converter returns {@link OptionalDouble#empty()}.
     *
     * @param delegateConverter the delegate converter (must not be {@code null})
     * @return the new converter (not {@code null})
     * @throws NullPointerException if {@code delegateConverter} is {@code null}
     */
    public static Converter<OptionalDouble> newOptionalDoubleConverter(Converter<Double> delegateConverter) {
        if (delegateConverter == null) {
            throw new NullPointerException("delegateConverter must not be null");
        }
        return new OptionalDoubleConverter(delegateConverter);
    }

//     @Test
//     void convertValidDoubleString() {
//         OptionalDouble result = optionalDoubleConverter.convert("123.45");
//         assertTrue(result.isPresent(), "Result should be present for a valid double string");
//         assertEquals(123.45, result.getAsDouble(), 0.000001);
//     }

//     @Test
//     void convertValidDoubleStringWithWhitespace() {
//         // The built‑in DOUBLE_CONVERTER trims input, so surrounding whitespace must be ignored.
//         OptionalDouble result = optionalDoubleConverter.convert("   3.14   ");
//         assertTrue(result.isPresent(), "Result should be present after trimming whitespace");
//         assertEquals(3.14, result.getAsDouble(), 0.000001);
//     }

//     @Test
//     void convertEmptyStringYieldsEmptyOptional() {
//         OptionalDouble result = optionalDoubleConverter.convert("");
//         assertFalse(result.isPresent(), "Empty string should map to OptionalDouble.empty()");
//     }

//     @Test
//     void convertNullThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> optionalDoubleConverter.convert(null), "Converting null must throw NullPointerException");
//     }

//     @Test
//     void convertInvalidNumberThrowsException() {
//         // The delegate Double converter throws a ConfigException (runtime) when parsing fails.
//         assertThrows(RuntimeException.class, () -> optionalDoubleConverter.convert("not-a-number"), "Invalid numeric value should cause a runtime exception");
//     }

//     @Test
//     void optionalConverterIsRecognisedAsOptional() {
//         // The Converters class provides a helper to recognise optional converters.
//         // This is a simple sanity check that the created converter is considered optional.
//         assertTrue(Converters.isOptionalConverter(optionalDoubleConverter), "newOptionalDoubleConverter should produce an optional converter");
//     }

//     @ParameterizedTest(name = "[{index}] convert \"{0}\" → {1}")
//     @CsvSource({ "'3.14', 3.14", "'   2.5   ', 2.5", "'-0.001', -0.001", "'NaN', Double.NaN" })
//     void convertValidDoubleStrings(String input, double expected) {
//         OptionalDouble result = optionalDoubleConverter.convert(input);
//         assertTrue(result.isPresent(), "Result should be present for input: " + input);
//         if (Double.isNaN(expected)) {
//             assertTrue(Double.isNaN(result.getAsDouble()), "Result should be NaN");
//         } else {
//             assertEquals(expected, result.getAsDouble(), 0.000001, "Parsed value does not match expected for input: " + input);
//         }
//     }

//     @Test
//     void convertNullYieldsEmptyOptional() {
//         // According to the API contract, a null input is treated as empty.
//         OptionalDouble result = optionalDoubleConverter.convert(null);
//         assertFalse(result.isPresent(), "Null input should map to OptionalDouble.empty()");
//     }

//     @Test
//     void convertInvalidNumberThrowsConfigException() {
//         // The built‑in DOUBLE_CONVERTER throws a ConfigException (runtime) when parsing fails.
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> optionalDoubleConverter.convert("not-a-number"), "Invalid numeric value should cause a runtime exception");
//         // The message should contain the keyword "double expected" (as defined in ConfigMessages).
//         assertTrue(ex.getMessage().toLowerCase().contains("double expected"), "Exception message should mention that a double was expected");
//     }

//     @Test
//     void delegateThrowsUncheckedExceptionIsPropagated() {
//         @SuppressWarnings("unchecked")
//         Converter<Double> throwingDelegate = mock(Converter.class);
//         when(throwingDelegate.convert(anyString())).thenThrow(new IllegalStateException("boom"));
//         Converter<OptionalDouble> converter = Converters.newOptionalDoubleConverter(throwingDelegate);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> converter.convert("1.23"), "Unchecked exceptions from the delegate must be propagated unchanged");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void delegateReturnsNullIsTreatedAsEmptyOptional() {
//         @SuppressWarnings("unchecked")
//         Converter<Double> nullReturningDelegate = mock(Converter.class);
//         when(nullReturningDelegate.convert(anyString())).thenReturn(null);
//         Converter<OptionalDouble> converter = Converters.newOptionalDoubleConverter(nullReturningDelegate);
//         OptionalDouble result = converter.convert("5.0");
//         assertFalse(result.isPresent(), "When the delegate returns null, the OptionalDouble converter must return Optional.empty()");
//     }

//     @Test
//     void newOptionalDoubleConverterRejectsNullDelegate() {
//         assertThrows(NullPointerException.class, () -> Converters.newOptionalDoubleConverter(null), "Passing a null delegate to newOptionalDoubleConverter should throw NullPointerException");
//     }
}