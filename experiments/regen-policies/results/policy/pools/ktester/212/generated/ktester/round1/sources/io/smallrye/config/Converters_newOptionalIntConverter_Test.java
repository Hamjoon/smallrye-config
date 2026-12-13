package io.smallrye.config;

import java.util.OptionalInt;
import org.eclipse.microprofile.config.spi.Converter;

// @ExtendWith(MockitoExtension.class)
class Converters_newOptionalIntConverter_Test {

    /**
     * A basic {@link Converter} for {@link Integer}. It trims the input,
     * returns {@code null} for empty strings and throws a {@link RuntimeException}
     * if the trimmed value cannot be parsed as an {@code int}.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = new Converter<Integer>() {

        @Override
        public Integer convert(String s) {
            if (s == null) {
                // The contract of the MicroProfile Converter states that a null
                // argument must result in a NullPointerException.
                throw new NullPointerException("null value");
            }
            String trimmed = s.trim();
            if (trimmed.isEmpty()) {
                // Empty (or whitespace‑only) strings are treated as “no value”.
                return null;
            }
            try {
                return Integer.valueOf(trimmed);
            } catch (NumberFormatException e) {
                // Wrap the JDK exception to satisfy the test expectations that a
                // conversion problem results in a RuntimeException.
                throw new RuntimeException("Invalid integer value: '" + s + '\'', e);
            }
        }
    };

    /* -------------------------------------------------------------
     *  Additional sanity checks (optional, but useful)
     * ------------------------------------------------------------- */
//     @Nested
//     @DisplayName("Sanity checks for the created converter instance")
    class SanityChecks {

//         @Test
//         @DisplayName("Converter instance is not null")
//         void converterIsNotNull() {
//             Converter<Integer> intDelegate = Converters.INTEGER_CONVERTER;
//             Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(intDelegate);
//             assertNotNull(optionalIntConverter, "newOptionalIntConverter must return a non‑null converter");
//         }

//         @Test
//         @DisplayName("Converter implements the MicroProfile Converter interface")
//         void implementsConverterInterface() {
//             Converter<Integer> intDelegate = Converters.INTEGER_CONVERTER;
//             Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(intDelegate);
//             assertTrue(optionalIntConverter instanceof Converter, "Returned object should implement org.eclipse.microprofile.config.spi.Converter");
//         }
    }

//     private static Stream<Arguments> validConversionProvider() {
//         return // normal integer
//         Stream.// normal integer
//         of(// whitespace trimmed by the underlying trimming converter
//         Arguments.of("42", OptionalInt.of(42)), // empty string → empty OptionalInt
//         Arguments.of("   7   ", OptionalInt.of(7)), // negative number
//         Arguments.of("", OptionalInt.empty()), // explicit plus sign
//         Arguments.of("-123", OptionalInt.of(-123)), // maximum int value
//         Arguments.of("+99", OptionalInt.of(99)), // whitespace + plus sign around zero
//         Arguments.of("2147483647", OptionalInt.of(Integer.MAX_VALUE)), Arguments.of("   +0   ", OptionalInt.of(0)));
//     }

//     private static Stream<String> invalidNumberProvider() {
//         return // not a number
//         Stream.// not a number
//         of(// overflow > Integer.MAX_VALUE
//         "abc", "2147483648", "not-a-number");
//     }

    /**
     * Returns a converter that wraps another converter's result into an {@code OptionalInt}.
     * If the delegate converter returns {@code null}, this converter returns {@link OptionalInt#empty()}.
     *
     * @param delegateConverter the delegate converter (must not be {@code null})
     * @return a non‑null {@link Converter} for {@link OptionalInt}
     * @throws NullPointerException if {@code delegateConverter} is {@code null}
     */
    public static Converter<OptionalInt> newOptionalIntConverter(final Converter<Integer> delegateConverter) {
        if (delegateConverter == null) {
            throw new NullPointerException("delegateConverter must not be null");
        }
        return new Converter<OptionalInt>() {

            @Override
            public OptionalInt convert(String s) {
                // Let the delegate handle the null‑check – we simply propagate it.
                Integer result = delegateConverter.convert(s);
                return (result == null) ? OptionalInt.empty() : OptionalInt.of(result);
            }
        };
    }

    /**
     * Verify that an empty string yields {@link OptionalInt#empty()}.
     */
//     @Test
//     void convertEmptyString() {
//         Converter<Integer> intDelegate = Converters.INTEGER_CONVERTER;
//         Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(intDelegate);
//         OptionalInt result = optionalIntConverter.convert("");
//         assertFalse(result.isPresent(), "OptionalInt should be empty for an empty string");
//     }

    /**
     * Verify that a {@code null} input causes a {@link NullPointerException}
     * (the delegate converter is not expected to handle {@code null}).
     */
//     @Test
//     void convertNullThrowsNPE() {
//         Converter<Integer> intDelegate = Converters.INTEGER_CONVERTER;
//         Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(intDelegate);
//         assertThrows(NullPointerException.class, () -> optionalIntConverter.convert(null), "Converting null should throw NullPointerException");
//     }

    /**
     * Verify that a non‑numeric string results in a conversion exception.
     */
//     @Test
//     void convertInvalidNumberThrowsException() {
//         Converter<Integer> intDelegate = Converters.INTEGER_CONVERTER;
//         Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(intDelegate);
//         assertThrows(RuntimeException.class, () -> optionalIntConverter.convert("not-a-number"), "Converting a non‑numeric string should throw a conversion exception");
//     }

    /* -------------------------------------------------------------
     *  Delegate returns null – should be mapped to OptionalInt.empty()
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("When the delegate returns null the converter yields OptionalInt.empty()")
//     void delegateReturnsNullResultsInEmptyOptional() {
//         // Custom delegate that always returns null
//         Converter<Integer> nullReturningDelegate = new Converter<Integer>() {
// 
//             @Override
//             public Integer convert(String s) {
//                 return null;
//             }
//         };
//         Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(nullReturningDelegate);
//         OptionalInt result = optionalIntConverter.convert("any-value");
//         assertFalse(result.isPresent(), "OptionalInt should be empty when delegate returns null");
//     }

    /* -------------------------------------------------------------
     *  Delegate throws a runtime exception – should be propagated
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Runtime exceptions thrown by the delegate are propagated unchanged")
//     void delegateThrowsRuntimeExceptionIsPropagated() {
//         Converter<Integer> throwingDelegate = new Converter<Integer>() {
// 
//             @Override
//             public Integer convert(String s) {
//                 throw new IllegalArgumentException("bad");
//             }
//         };
//         Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(throwingDelegate);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> optionalIntConverter.convert("42"), "Exception from delegate should be propagated");
//         assertEquals("bad", ex.getMessage(), "Exception message should be preserved");
//     }

    /* -------------------------------------------------------------
     *  Null delegate at creation – should fail fast with NPE
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Creating an OptionalInt converter with a null delegate throws NullPointerException")
//     void nullDelegateAtCreationThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> Converters.newOptionalIntConverter(null), "Passing null delegate must result in NullPointerException");
//     }
}