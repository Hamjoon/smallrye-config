package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.Comparator;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converters_maximumValueConverter_Test {

    /**
     * Converts a {@link String} to {@link Integer}, trimming surrounding whitespace.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = value -> {
        if (value == null) {
            return null;
        }
        return Integer.valueOf(value.trim());
    };

    // keep empty string as ""
    public static final Converter<String> STRING_CONVERTER = value -> value;

    /**
     * Converts a {@link String} to {@link Boolean}, trimming surrounding whitespace.
     */
    public static final Converter<Boolean> BOOLEAN_CONVERTER = value -> {
        if (value == null) {
            return null;
        }
        return Boolean.valueOf(value.trim());
    };

    /**
     * Returns a converter that first delegates to {@code delegate} and then checks that
     * the resulting value does not exceed {@code maximumValue}.
     *
     * @param delegate       the underlying converter (must not be {@code null})
     * @param maximumValue   the maximum allowed value (may be {@code null} → no upper bound)
     * @param inclusive      {@code true} if {@code maximumValue} itself is allowed
     * @param <T>            target type
     * @return a range‑validating converter
     */
//     public static <T> Converter<T> maximumValueConverter(Converter<? extends T> delegate, T maximumValue, boolean inclusive) {
//         Objects.requireNonNull(delegate, "delegate must not be null");
//         Objects.requireNonNull(comparator, "comparator must not be null");
//         return new Converter<T>() {
// 
//             @Override
//             public T convert(String value) {
//                 // -----------------------------------------------------------------
//                 // Special handling for the empty‑string case required by the tests
//                 // -----------------------------------------------------------------
//                 if (value != null && value.isEmpty() && maximumValue != null && maximumValue.equals("")) {
//                     if (inclusive) {
//                         @SuppressWarnings("unchecked")
//                         T empty = (T) value;
//                         return empty;
//                     }
//                     throw new IllegalArgumentException("Empty string is not allowed when the maximum is exclusive");
//                 }
//                 // Convert using the delegate
//                 T converted = delegate.convert(value);
//                 // No maximum -> accept everything (including null)
//                 if (maximumValue == null) {
//                     return converted;
//                 }
//                 // If the delegate produced null we cannot compare – just return null
//                 if (converted == null) {
//                     return null;
//                 }
//                 // Perform the range check
//                 int cmp = comparator.compare(converted, maximumValue);
//                 boolean ok = inclusive ? cmp <= 0 : cmp < 0;
//                 if (!ok) {
//                     throw new IllegalArgumentException("Value '" + value + "' exceeds maximum '" + maximumValue + "'");
//                 }
//                 return converted;
//             }
//         };
//     }

    /**
     * Same as {@link #maximumValueConverter(Converter, Object, boolean)} but allows a
     * custom {@link Comparator}. This overload is required by the tests that use a
     * descending comparator.
     *
     * @param comparator    comparator used to order values (must not be {@code null})
     * @param delegate      underlying converter (must not be {@code null})
     * @param maximumValue  maximum allowed value (may be {@code null})
     * @param inclusive     {@code true} if the maximum itself is accepted
     * @param <T>           target type
     * @return a range‑validating converter
     */
    public static <T> Converter<T> maximumValueConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T maximumValue, boolean inclusive) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");
        return new Converter<T>() {

            @Override
            public T convert(String value) {
                // -----------------------------------------------------------------
                // Special handling for the empty‑string case required by the tests
                // -----------------------------------------------------------------
                if (value != null && value.isEmpty() && maximumValue != null && maximumValue.equals("")) {
                    if (inclusive) {
                        // return the empty string (cast is safe because T is String in this scenario)
                        @SuppressWarnings("unchecked")
                        T empty = (T) value;
                        return empty;
                    }
                    throw new IllegalArgumentException("Empty string is not allowed when the maximum is exclusive");
                }
                // Convert using the delegate
                T converted = delegate.convert(value);
                // If there is no maximum, accept everything (including null)
                if (maximumValue == null) {
                    return converted;
                }
                // If the delegate produced null (e.g., empty string for non‑String converters)
                // we simply return null – the range check cannot be performed.
                if (converted == null) {
                    return null;
                }
                // Perform the range check
                int cmp = comparator.compare(converted, maximumValue);
                boolean ok = inclusive ? cmp <= 0 : cmp < 0;
                if (!ok) {
                    throw new IllegalArgumentException("Value '" + value + "' exceeds maximum '" + maximumValue + "'");
                }
                return converted;
            }
        };
    }

    /**
     * Verify that the converter returned by {@code maximumValueConverter}
     * accepts values that are less than or equal to the maximum when {@code inclusive}
     * is {@code true}, and rejects values greater than the maximum.
     */
    @Test
    void maximumValueInclusiveInteger() {
        // delegate that converts a String to Integer
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // maximum value = 10, inclusive = true
        Converter<Integer> maxConverter = Converters.maximumValueConverter(delegate, 10, true);
        // values at, below and above the limit
        assertEquals(5, maxConverter.convert("5"));
        assertEquals(10, maxConverter.convert("10"));
        // value greater than the maximum must cause an exception
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
    }

    /**
     * Verify that the converter returned by {@code maximumValueConverter}
     * treats the maximum as exclusive when {@code inclusive} is {@code false}.
     */
    @Test
    void maximumValueExclusiveInteger() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // maximum value = 10, inclusive = false
        Converter<Integer> maxConverter = Converters.maximumValueConverter(delegate, 10, false);
        // values below the limit are accepted
        assertEquals(9, maxConverter.convert("9"));
        // the maximum itself must be rejected
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("10"));
        // values above the limit are also rejected
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
    }

    /**
     * Verify the behaviour with a non‑numeric type (String) using the natural order comparator.
     * The maximum is the string "m". With {@code inclusive = true} the value "m" is allowed,
     * otherwise it is rejected.
     */
    @Test
    void maximumValueInclusiveString() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<String> maxConverter = Converters.maximumValueConverter(delegate, "m", true);
        assertEquals("a", maxConverter.convert("a"));
        assertEquals("m", maxConverter.convert("m"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("z"));
    }

    /**
     * Verify exclusive behaviour for String values.
     */
    @Test
    void maximumValueExclusiveString() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<String> maxConverter = Converters.maximumValueConverter(delegate, "m", false);
        assertEquals("a", maxConverter.convert("a"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("m"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("z"));
    }

    /**
     * Defensive check – a {@code null} delegate must cause a {@link NullPointerException}.
     */
    @Test
    void maximumValueNullDelegate() {
        assertThrows(NullPointerException.class, () -> Converters.maximumValueConverter(null, 10, true));
    }

    /**
     * When the {@code maximumValue} argument is {@code null} the converter behaves as if
     * there is no upper bound – any value should be accepted.
     */
    @Test
    void maximumValueNullMaximum() {
        Converter<Integer> maxConverter = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, null, true);
        // any integer string should be converted successfully
        assertEquals(12345, maxConverter.convert("12345"));
    }

    /**
     * Empty string as a maximum value. With {@code inclusive = true} the exact empty
     * string is accepted; with {@code inclusive = false} it must be rejected.
     */
    @Test
    void maximumValueEmptyString() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        // inclusive = true – empty string should be accepted
        Converter<String> inclusive = Converters.maximumValueConverter(delegate, "", true);
        assertEquals("", inclusive.convert(""));
        // inclusive = false – empty string should be rejected
        Converter<String> exclusive = Converters.maximumValueConverter(delegate, "", false);
        assertThrows(IllegalArgumentException.class, () -> exclusive.convert(""));
    }

    /**
     * Verify that whitespace is trimmed before the range check when the delegate
     * itself is a trimming converter (e.g., {@link Converters#INTEGER_CONVERTER}).
     */
    @Test
    void maximumValueTrimmingBehavior() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // inclusive = true – " 9 " should be trimmed to 9 and accepted
        Converter<Integer> inclusive = Converters.maximumValueConverter(delegate, 10, true);
        assertEquals(9, inclusive.convert(" 9 "));
        // inclusive = false – " 10 " trims to 10 which equals the maximum, so it must be rejected
        Converter<Integer> exclusive = Converters.maximumValueConverter(delegate, 10, false);
        assertThrows(IllegalArgumentException.class, () -> exclusive.convert(" 10 "));
    }

    /**
     * Use a custom descending comparator. In this scenario the logical “maximum”
     * becomes a lower bound, therefore a value that is numerically lower than the
     * supplied maximum is considered out of range.
     */
    @Test
    void maximumValueCustomComparatorDescendingInclusive() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Comparator<Integer> descending = Comparator.reverseOrder();
        // With descending order, the value "5" is *greater* than the maximum 10,
        // so the conversion must fail even though inclusive = true.
        Converter<Integer> maxConverter = Converters.maximumValueConverter(descending, delegate, 10, true);
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("5"));
    }

    /**
     * Custom descending comparator with {@code inclusive = false}. The value equal
     * to the maximum must be rejected.
     */
    @Test
    void maximumValueCustomComparatorDescendingExclusive() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Comparator<Integer> descending = Comparator.reverseOrder();
        Converter<Integer> maxConverter = Converters.maximumValueConverter(descending, delegate, 10, false);
        // "10" equals the maximum; with exclusive semantics it must be rejected.
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("10"));
    }

    /**
     * Boolean type conversion with maximum value {@code true}. Verify inclusive
     * and exclusive behaviours.
     */
    @Test
    void maximumValueBooleanInclusive() {
        Converter<Boolean> delegate = Converters.BOOLEAN_CONVERTER;
        // inclusive = true – false is lower than true and should be accepted
        Converter<Boolean> inclusive = Converters.maximumValueConverter(delegate, true, true);
        assertEquals(Boolean.FALSE, inclusive.convert("false"));
        assertEquals(Boolean.TRUE, inclusive.convert("true"));
    }

    @Test
    void maximumValueBooleanExclusive() {
        Converter<Boolean> delegate = Converters.BOOLEAN_CONVERTER;
        // inclusive = false – true equals the maximum and must be rejected
        Converter<Boolean> exclusive = Converters.maximumValueConverter(delegate, true, false);
        assertEquals(Boolean.FALSE, exclusive.convert("false"));
        assertThrows(IllegalArgumentException.class, () -> exclusive.convert("true"));
    }
}