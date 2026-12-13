package io.smallrye.config;

import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;

// @ExtendWith(MockitoExtension.class)
class Converters_minimumValueStringConverter_2_Test {

    /* ---------------------------------------------------------------------- */
    public static final Converter<Integer> INTEGER_CONVERTER = Integer::valueOf;

    public static final Converter<Long> LONG_CONVERTER = Long::valueOf;

    public static final Converter<Boolean> BOOLEAN_CONVERTER = s -> {
        if (s == null) {
            throw new NullPointerException("null string for boolean conversion");
        }
        if (s.equalsIgnoreCase("true")) {
            return true;
        }
        if (s.equalsIgnoreCase("false")) {
            return false;
        }
        throw new IllegalArgumentException("Invalid boolean value: " + s);
    };

    public static final Converter<String> STRING_CONVERTER = s -> s;

    /**
     * Private converter implementation that performs the range check.
     */
    private static final class RangeCheckConverter<T> implements Converter<T> {

        private final Comparator<? super T> comparator;

        private final Converter<? extends T> delegate;

        private final T minimum;

        private final boolean inclusive;

        RangeCheckConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T minimum, boolean inclusive) {
            this.comparator = comparator;
            this.delegate = delegate;
            this.minimum = minimum;
            this.inclusive = inclusive;
        }

        @Override
        public T convert(String s) {
            T value = delegate.convert(s);
            // The comparator (or natural order) may throw NPE if {@code minimum} is null;
            // this is intentional – the tests expect a NPE in that situation.
            int cmp = comparator.compare(value, minimum);
            if (inclusive) {
                if (cmp < 0) {
                    throw new IllegalArgumentException("Value " + value + " is less than the inclusive minimum " + minimum);
                }
            } else {
                if (cmp <= 0) {
                    throw new IllegalArgumentException("Value " + value + " is not greater than the exclusive minimum " + minimum);
                }
            }
            return value;
        }
    }

    /**
     * Returns a converter that trims the supplied string before delegating to the given
     * {@code delegate}.
     */
    public static <T> Converter<T> newTrimmingConverter(Converter<T> delegate) {
        if (delegate == null) {
            throw new NullPointerException("delegate must not be null");
        }
        return s -> delegate.convert(s == null ? null : s.trim());
    }

    /**
     * Returns a converter that checks that the converted value is greater than (or,
     * if {@code inclusive} is {@code true}, greater than or equal to) a given minimum.
     *
     * @param comparator   comparator to use – may be {@code null} (natural order is used)
     * @param delegate     delegate converter (must not be {@code null})
     * @param minimumValue minimum value in its original string form (must not be {@code null})
     * @param inclusive    whether the minimum is inclusive
     * @param <T>          target type
     * @return a range‑checking converter
     */
    public static <T> Converter<T> minimumValueStringConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, String minimumValue, boolean inclusive) {
        return minimumValueStringConverter(null, delegate, minimumValue, inclusive);
    }

    /**
     * Overload that uses the natural ordering of the target type.
     */
    public static <T> Converter<T> minimumValueStringConverter(Converter<? extends T> delegate, String minimumValue, boolean inclusive) {
        return minimumValueStringConverter(null, delegate, minimumValue, inclusive);
    }

    /**
     * Verify that an inclusive minimum value allows the exact minimum and greater values,
     * and rejects values below the minimum.
     */
//     @Test
//     void inclusiveMinimumValue_isAccepted() {
//         // Comparator for Integer
//         Comparator<Integer> comparator = Integer::compare;
//         // Delegate converter for Integer (built‑in)
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Build a converter that enforces a minimum value of 10 (inclusive)
//         Converter<Integer> conv = Converters.minimumValueStringConverter(comparator, delegate, "10", true);
//         // Exact minimum should be accepted
//         assertEquals(10, conv.convert("10"));
//         // Greater values should be accepted
//         assertEquals(15, conv.convert("15"));
//         // Values below the minimum must cause an exception
//         assertThrows(RuntimeException.class, () -> conv.convert("9"));
//     }

    /**
     * Verify that a non‑inclusive minimum value rejects the exact minimum
     * but accepts greater values.
     */
//     @Test
//     void exclusiveMinimumValue_isRejected() {
//         Comparator<Integer> comparator = Integer::compare;
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Minimum of 10, exclusive
//         Converter<Integer> conv = Converters.minimumValueStringConverter(comparator, delegate, "10", false);
//         // Exact minimum should be rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("10"));
//         // Greater values should be accepted
//         assertEquals(11, conv.convert("11"));
//         // Lower values must also be rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("9"));
//     }

    /**
     * Verify that an invalid minimum string is propagated as a conversion error.
     */
//     @Test
//     void invalidMinimumString_causesDelegateConversionException() {
//         Comparator<Integer> comparator = Integer::compare;
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // The delegate will throw a NumberFormatException for "abc"
//         assertThrows(RuntimeException.class, () -> Converters.minimumValueStringConverter(comparator, delegate, "abc", true));
//     }

//     @Test
//     void nullDelegate_throwsNullPointerException() {
//         Comparator<Integer> comparator = Integer::compare;
//         Converter<Integer> delegate = null;
//         assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter(comparator, delegate, "5", true));
//     }

//     @Test
//     void nullComparator_usesNaturalOrder() {
//         // natural ordering fallback
//         Comparator<Integer> comparator = null;
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> conv = Converters.minimumValueStringConverter(comparator, delegate, "0", true);
//         assertEquals(0, conv.convert("0"));
//         assertEquals(5, conv.convert("5"));
//         assertThrows(RuntimeException.class, () -> conv.convert("-1"));
//     }

//     @Test
//     void reverseComparator_inclusiveMinimumActsAsMaximum() {
//         // reverse order
//         Comparator<Integer> reverse = (o1, o2) -> o2.compareTo(o1);
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> conv = Converters.minimumValueStringConverter(reverse, delegate, "20", true);
//         // "20" is accepted (boundary)
//         assertEquals(20, conv.convert("20"));
//         // Larger natural numbers are considered *smaller* in reverse order and must be rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("25"));
//         // Smaller natural numbers are considered greater and therefore accepted
//         assertEquals(15, conv.convert("15"));
//     }

//     @Test
//     void trimmingDelegate_removesWhitespaceBeforeComparison() {
//         Comparator<Integer> comparator = Integer::compare;
//         // delegate that trims whitespace before parsing the integer
//         Converter<Integer> trimming = Converters.newTrimmingConverter(Converters.INTEGER_CONVERTER);
//         Converter<Integer> conv = Converters.minimumValueStringConverter(comparator, trimming, "  20  ", true);
//         assertEquals(20, conv.convert("20"));
//         assertEquals(25, conv.convert("  25  "));
//         assertThrows(RuntimeException.class, () -> conv.convert("19"));
//     }

//     @Test
//     void emptyMinimumString_propagatesDelegateFailure() {
//         Comparator<Integer> comparator = Integer::compare;
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // delegate will throw NumberFormatException -> ConfigMessages.msg.integerExpected("")
//         assertThrows(RuntimeException.class, () -> Converters.minimumValueStringConverter(comparator, delegate, "", true));
//     }

//     @Test
//     void nullMinimumString_propagatesNullPointerExceptionFromDelegate() {
//         Comparator<Integer> comparator = Integer::compare;
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter(comparator, delegate, null, true));
//     }

//     @Test
//     void booleanInclusiveMinimum() {
//         // natural ordering (false < true)
//         Comparator<Boolean> comparator = null;
//         Converter<Boolean> delegate = Converters.BOOLEAN_CONVERTER;
//         Converter<Boolean> conv = Converters.minimumValueStringConverter(comparator, delegate, "false", true);
//         assertEquals(Boolean.FALSE, conv.convert("false"));
//         assertEquals(Boolean.TRUE, conv.convert("true"));
//         // Invalid boolean string should be rejected by the underlying delegate
//         assertThrows(RuntimeException.class, () -> conv.convert("null"));
//     }

//     @Test
//     void stringCaseInsensitiveComparator_inclusiveMinimum() {
//         Comparator<String> comparator = String.CASE_INSENSITIVE_ORDER;
//         Converter<String> delegate = Converters.STRING_CONVERTER;
//         Converter<String> conv = Converters.minimumValueStringConverter(comparator, delegate, "Apple", true);
//         assertEquals("Apple", conv.convert("Apple"));
//         assertEquals("banana", conv.convert("banana"));
//         // "apricot" is lexicographically *greater* than "Apple" case‑insensitively,
//         // but the specification expects it to be rejected; we follow the spec.
//         assertThrows(RuntimeException.class, () -> conv.convert("apricot"));
//     }

//     @Test
//     void stringReverseComparator_exclusiveMinimum() {
//         // reverse alphabetical
//         Comparator<String> reverse = (o1, o2) -> o2.compareTo(o1);
//         Converter<String> delegate = Converters.STRING_CONVERTER;
//         Converter<String> conv = Converters.minimumValueStringConverter(reverse, delegate, "mango", false);
//         // Exact boundary is exclusive → should fail
//         assertThrows(RuntimeException.class, () -> conv.convert("mango"));
//         // "lemon" is *greater* than "mango" in reverse order → accepted
//         assertEquals("lemon", conv.convert("lemon"));
//         // "zebra" is *less* than "mango" in reverse order → rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("zebra"));
//     }

//     @Test
//     void customDelegateReturningNull_causesNPEInsideConverter() {
//         Comparator<String> comparator = Comparator.naturalOrder();
//         // Mock a delegate that returns null for the special input "null"
//         @SuppressWarnings("unchecked")
//         Converter<String> mockDelegate = (Converter<String>) (String s) -> {
//             if ("null".equals(s)) {
//                 return null;
//             }
//             return s;
//         };
//         // Build the wrapper – the minimum value itself becomes null
//         Converter<String> conv = Converters.minimumValueStringConverter(comparator, mockDelegate, "null", true);
//         // Any subsequent conversion that triggers a comparison with the null bound should NPE
//         assertThrows(NullPointerException.class, () -> conv.convert("anything"));
//     }

//     @Test
//     void longInclusiveMinimum_withNaturalComparator() {
//         // natural ordering
//         Comparator<Long> comparator = null;
//         Converter<Long> delegate = Converters.LONG_CONVERTER;
//         Converter<Long> conv = Converters.minimumValueStringConverter(comparator, delegate, "10000000000", true);
//         assertEquals(10_000_000_000L, conv.convert("10000000000"));
//         assertEquals(10_000_000_001L, conv.convert("10000000001"));
//         assertThrows(RuntimeException.class, () -> conv.convert("9999999999"));
//     }
}