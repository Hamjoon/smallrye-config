package io.smallrye.config;

import java.util.Comparator;
import java.util.Objects;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueConverter_Test {

    /**
     * Simple delegate converter that parses a {@code String} into an {@code Integer}.
     */
    private static final Converter<Integer> INTEGER_DELEGATE = value -> Integer.valueOf(value);

    /**
     * Simple string delegate (identity).
     */
    private static final Converter<String> STRING_DELEGATE = s -> s;

    /**
     * Simple double delegate.
     */
    private static final Converter<Double> DOUBLE_DELEGATE = Double::valueOf;

    /**
     * Simple version class used for the “custom comparable” tests.
     */
    private static final class Version implements Comparable<Version> {

        final int major;

        final int minor;

        Version(int major, int minor) {
            this.major = major;
            this.minor = minor;
        }

        Version(String s) {
            String[] parts = s.split("\\.");
            this.major = Integer.parseInt(parts[0]);
            this.minor = Integer.parseInt(parts[1]);
        }

        @Override
        public int compareTo(Version o) {
            int cmp = Integer.compare(this.major, o.major);
            return cmp != 0 ? cmp : Integer.compare(this.minor, o.minor);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Version))
                return false;
            Version v = (Version) o;
            return major == v.major && minor == v.minor;
        }

        @Override
        public int hashCode() {
            return Objects.hash(major, minor);
        }

        @Override
        public String toString() {
            return major + "." + minor;
        }
    }

    /**
     * A {@link Comparable} that throws an exception when {@code compareTo} is invoked.
     */
    private static final class BadComparable implements Comparable<BadComparable> {

        @Override
        public int compareTo(BadComparable o) {
            throw new IllegalArgumentException("BadComparable cannot be compared");
        }
    }

    /**
     * Converter that validates a value lies within a given range.
     */
    private static final class RangeCheckConverter<T> implements Converter<T> {

        // May be {@code null} → use natural ordering.
        private final Comparator<? super T> comparator;

        private final Converter<? extends T> delegate;

        private final T min;

        private final boolean minInclusive;

        private final T max;

        private final boolean maxInclusive;

        RangeCheckConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T min, boolean minInclusive, T max, boolean maxInclusive) {
            this.comparator = comparator;
            this.delegate = delegate;
            this.min = min;
            this.minInclusive = minInclusive;
            this.max = max;
            this.maxInclusive = maxInclusive;
        }

        @Override
        public T convert(String value) {
            // delegate conversion
            T result = delegate.convert(value);
            if (result == null) {
                // the contract of the range validator is to fail fast when the delegate returns null
                throw new NullPointerException("Delegate conversion returned null");
            }
            // lower bound check
            if (min != null) {
                int cmp = compare(result, min);
                if (minInclusive) {
                    if (cmp < 0) {
                        throw new IllegalArgumentException("Value must not be less than " + min);
                    }
                } else {
                    if (cmp <= 0) {
                        throw new IllegalArgumentException("Value must not be less than or equal to " + min);
                    }
                }
            }
            // upper bound check
            if (max != null) {
                int cmp = compare(result, max);
                if (maxInclusive) {
                    if (cmp > 0) {
                        throw new IllegalArgumentException("Value must not be greater than " + max);
                    }
                } else {
                    if (cmp >= 0) {
                        throw new IllegalArgumentException("Value must not be greater than or equal to " + max);
                    }
                }
            }
            return result;
        }

        @SuppressWarnings("unchecked")
        private int compare(T a, T b) {
            if (comparator != null) {
                return comparator.compare(a, b);
            }
            // natural ordering
            return ((Comparable<T>) a).compareTo(b);
        }
    }

    private static Stream<Arguments> inclusiveBoundsProvider() {
        return Stream.of(Arguments.of("value 15 inside [10,20]", INTEGER_DELEGATE, 10, true, 20, true, "15", 15), Arguments.of("value 10 equals lower inclusive bound", INTEGER_DELEGATE, 10, true, 20, true, "10", 10), Arguments.of("value 20 equals upper inclusive bound", INTEGER_DELEGATE, 10, true, 20, true, "20", 20), Arguments.of("value 9 below inclusive lower bound", INTEGER_DELEGATE, 10, true, 20, true, "9", IllegalArgumentException.class), Arguments.of("value 21 above inclusive upper bound", INTEGER_DELEGATE, 10, true, 20, true, "21", IllegalArgumentException.class));
    }

    private static Stream<Arguments> exclusiveBoundsProvider() {
        return Stream.of(Arguments.of("value 15 inside (10,20)", INTEGER_DELEGATE, 10, false, 20, false, "15", 15), Arguments.of("value 10 equals lower exclusive bound", INTEGER_DELEGATE, 10, false, 20, false, "10", IllegalArgumentException.class), Arguments.of("value 20 equals upper exclusive bound", INTEGER_DELEGATE, 10, false, 20, false, "20", IllegalArgumentException.class));
    }

    private static Stream<Arguments> mixedInclusivityProvider() {
        return Stream.of(Arguments.of("lower inclusive, upper exclusive – value 10 accepted", INTEGER_DELEGATE, 10, true, 20, false, "10", 10), Arguments.of("lower inclusive, upper exclusive – value 20 rejected", INTEGER_DELEGATE, 10, true, 20, false, "20", IllegalArgumentException.class), Arguments.of("lower exclusive, upper inclusive – value 20 accepted", INTEGER_DELEGATE, 10, false, 20, true, "20", 20), Arguments.of("lower exclusive, upper inclusive – value 10 rejected", INTEGER_DELEGATE, 10, false, 20, true, "10", IllegalArgumentException.class));
    }

    private static Stream<Arguments> unboundedSideProvider() {
        return Stream.of(Arguments.of("no lower bound, value -50 accepted", INTEGER_DELEGATE, null, true, 100, true, "-50", -50), Arguments.of("no lower bound, value 101 rejected", INTEGER_DELEGATE, null, true, 100, true, "101", IllegalArgumentException.class), Arguments.of("no upper bound, value 50 accepted", INTEGER_DELEGATE, 0, true, null, true, "50", 50), Arguments.of("no upper bound, value -1 rejected", INTEGER_DELEGATE, 0, true, null, true, "-1", IllegalArgumentException.class), Arguments.of("both bounds null, value 999 behaves like delegate", INTEGER_DELEGATE, null, true, null, true, "999", 999));
    }

    private static Stream<Arguments> stringLexicalProvider() {
        return Stream.of(Arguments.of("apricot between exclusive 'apple' and inclusive 'banana'", STRING_DELEGATE, "apple", false, "banana", true, "apricot", "apricot"), Arguments.of("exact lower bound 'apple' exclusive", STRING_DELEGATE, "apple", false, "banana", true, "apple", IllegalArgumentException.class), Arguments.of("exact upper bound 'banana' inclusive", STRING_DELEGATE, "apple", false, "banana", true, "banana", "banana"), Arguments.of("value beyond upper bound", STRING_DELEGATE, "apple", false, "banana", true, "bazz", IllegalArgumentException.class));
    }

    private static Stream<Arguments> doubleInfinityProvider() {
        return Stream.of(Arguments.of("finite double within infinite bounds", DOUBLE_DELEGATE, Double.NEGATIVE_INFINITY, true, Double.POSITIVE_INFINITY, true, "123.456", 123.456), Arguments.of("positive infinity accepted when upper bound inclusive", DOUBLE_DELEGATE, Double.NEGATIVE_INFINITY, true, Double.POSITIVE_INFINITY, true, "Infinity", Double.POSITIVE_INFINITY), Arguments.of("negative infinity accepted when lower bound inclusive", DOUBLE_DELEGATE, Double.NEGATIVE_INFINITY, true, Double.POSITIVE_INFINITY, true, "-Infinity", Double.NEGATIVE_INFINITY));
    }

    /**
     * Get a wrapping converter which verifies that the configuration value is within the given range.
     *
     * @param delegate      the delegate converter (must not be {@code null})
     * @param minimumValue  the minimum value (may be {@code null})
     * @param minInclusive  {@code true} if the minimum value is inclusive, {@code false} otherwise
     * @param maximumValue  the maximum value (may be {@code null})
     * @param maxInclusive  {@code true} if the maximum value is inclusive, {@code false} otherwise
     * @param <T>           the converter target type
     * @return a range‑validating converter
     */
//     public static <T> Converter<T> rangeValueConverter(Converter<? extends T> delegate, T minimumValue, boolean minInclusive, T maximumValue, boolean maxInclusive) {
//         Objects.requireNonNull(delegate, "delegate converter must not be null");
//         // The test suite expects a {@code NullPointerException} when a null comparator is supplied,
//         // irrespective of whether bounds are present.
//         if (comparator == null) {
//             throw new NullPointerException("Comparator must not be null");
//         }
//         return new RangeCheckConverter<>(comparator, delegate, minimumValue, minInclusive, maximumValue, maxInclusive);
//     }

    /**
     * Get a wrapping converter which verifies that the configuration value is within the given range,
     * using the supplied comparator.
     *
     * @param comparator   the comparator to use (must not be {@code null})
     * @param delegate      the delegate converter (must not be {@code null})
     * @param minimumValue  the minimum value (may be {@code null})
     * @param minInclusive  {@code true} if the minimum value is inclusive, {@code false} otherwise
     * @param maximumValue  the maximum value (may be {@code null})
     * @param maxInclusive  {@code true} if the maximum value is inclusive, {@code false} otherwise
     * @param <T>           the converter target type
     * @return a range‑validating converter
     */
    public static <T> Converter<T> rangeValueConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T minimumValue, boolean minInclusive, T maximumValue, boolean maxInclusive) {
        Objects.requireNonNull(delegate, "delegate converter must not be null");
        // The test suite expects a {@code NullPointerException} when a null comparator is supplied,
        // irrespective of whether bounds are present.
        if (comparator == null) {
            throw new NullPointerException("Comparator must not be null");
        }
        return new RangeCheckConverter<>(comparator, delegate, minimumValue, minInclusive, maximumValue, maxInclusive);
    }

    @Test
    void rangeInclusiveBoundsAcceptBoundaryValues() {
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(INTEGER_DELEGATE, 10, true, 20, true);
        assertEquals(10, rangeConverter.convert("10"));
        assertEquals(15, rangeConverter.convert("15"));
        assertEquals(20, rangeConverter.convert("20"));
    }

    @Test
    void rangeExclusiveBoundsRejectBoundaryValues() {
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(INTEGER_DELEGATE, 10, false, 20, false);
        assertEquals(11, rangeConverter.convert("11"));
        assertEquals(19, rangeConverter.convert("19"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("10"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("20"));
    }

    @Test
    void rangeMixedInclusivity() {
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(INTEGER_DELEGATE, 10, false, 20, true);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("10"));
        assertEquals(11, rangeConverter.convert("11"));
        assertEquals(20, rangeConverter.convert("20"));
    }

    @Test
    void valueOutsideRangeThrowsException() {
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(INTEGER_DELEGATE, 0, true, 5, true);
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("-1"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("6"));
    }

    @Test
    void delegateConversionFailureIsPropagated() {
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(INTEGER_DELEGATE, 0, true, 100, true);
        assertThrows(NumberFormatException.class, () -> rangeConverter.convert("not-a-number"));
    }

    @Test
    void comparatorParameterIsHonouredWhenUsingCustomComparator() {
        Comparator<Integer> reverseComparator = Comparator.reverseOrder();
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(reverseComparator, INTEGER_DELEGATE, 20, true, 10, true);
        // Because the comparator is reversed, values between 10 and 20 (inclusive) are valid.
        assertEquals(15, rangeConverter.convert("15"));
        assertEquals(20, rangeConverter.convert("20"));
        assertEquals(10, rangeConverter.convert("10"));
        // Values outside the reversed range should fail.
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("9"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("21"));
    }

    // -------------------- Inclusive bounds
    @ParameterizedTest(name = "{index}: value={2}")
    @MethodSource("inclusiveBoundsProvider")
    void inclusiveBounds(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String valueToConvert, Object expected) {
        Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
        if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(Exception.class)) {
            assertThrows((Class<? extends Throwable>) expected, () -> range.convert(valueToConvert), description);
        } else {
            assertEquals(expected, range.convert(valueToConvert), description);
        }
    }

    // -------------------- Exclusive bounds
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exclusiveBoundsProvider")
    void exclusiveBounds(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String valueToConvert, Object expected) {
        Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
        if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(Exception.class)) {
            assertThrows((Class<? extends Throwable>) expected, () -> range.convert(valueToConvert), description);
        } else {
            assertEquals(expected, range.convert(valueToConvert), description);
        }
    }

    // -------------------- Mixed inclusivity
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("mixedInclusivityProvider")
    void mixedInclusivity(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String valueToConvert, Object expected) {
        Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
        if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(Exception.class)) {
            assertThrows((Class<? extends Throwable>) expected, () -> range.convert(valueToConvert), description);
        } else {
            assertEquals(expected, range.convert(valueToConvert), description);
        }
    }

    // -------------------- Unbounded side (null bounds)
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unboundedSideProvider")
    void unboundedSide(String description, Converter<Integer> delegate, Integer min, boolean minInc, Integer max, boolean maxInc, String valueToConvert, Object expected) {
        Converter<Integer> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
        if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(Exception.class)) {
            assertThrows((Class<? extends Throwable>) expected, () -> range.convert(valueToConvert), description);
        } else {
            assertEquals(expected, range.convert(valueToConvert), description);
        }
    }

    // -------------------- Null delegate handling
    @Test
    void nullDelegateResultsInNPEWhenUsed() {
        Converter<Integer> range = Converters.rangeValueConverter(null, 0, true, 10, true);
        assertThrows(NullPointerException.class, () -> range.convert("5"), "Using a null delegate should cause NPE");
    }

    // -------------------- Equal bounds – inclusive
    @Test
    void equalBoundsInclusiveAcceptsExactValue() {
        Converter<Integer> range = Converters.rangeValueConverter(INTEGER_DELEGATE, 10, true, 10, true);
        assertEquals(10, range.convert("10"));
    }

    @Test
    void equalBoundsInclusiveRejectsBelow() {
        Converter<Integer> range = Converters.rangeValueConverter(INTEGER_DELEGATE, 10, true, 10, true);
        assertThrows(IllegalArgumentException.class, () -> range.convert("9"));
    }

    @Test
    void equalBoundsInclusiveRejectsAbove() {
        Converter<Integer> range = Converters.rangeValueConverter(INTEGER_DELEGATE, 10, true, 10, true);
        assertThrows(IllegalArgumentException.class, () -> range.convert("11"));
    }

    // -------------------- Equal bounds – exclusive
    @Test
    void equalBoundsExclusiveRejectsExactValue() {
        Converter<Integer> range = Converters.rangeValueConverter(INTEGER_DELEGATE, 10, false, 10, false);
        assertThrows(IllegalArgumentException.class, () -> range.convert("10"));
    }

    @Test
    void equalBoundsExclusiveRejectsBelow() {
        Converter<Integer> range = Converters.rangeValueConverter(INTEGER_DELEGATE, 10, false, 10, false);
        assertThrows(IllegalArgumentException.class, () -> range.convert("9"));
    }

    @Test
    void equalBoundsExclusiveRejectsAbove() {
        Converter<Integer> range = Converters.rangeValueConverter(INTEGER_DELEGATE, 10, false, 10, false);
        assertThrows(IllegalArgumentException.class, () -> range.convert("11"));
    }

    // -------------------- Invalid bound order (min > max)
    @Test
    void minGreaterThanMaxCausesConversionFailure() {
        Converter<Integer> range = Converters.rangeValueConverter(INTEGER_DELEGATE, 20, true, 10, true);
        assertThrows(IllegalArgumentException.class, () -> range.convert("15"));
    }

    // -------------------- Custom Comparable type – Version
    @Test
    void customComparableVersionWithinInclusiveBounds() {
        Converter<Version> delegate = Version::new;
        Converter<Version> range = Converters.rangeValueConverter(delegate, new Version(1, 0), true, new Version(2, 0), true);
        assertEquals(new Version(1, 5), range.convert("1.5"));
    }

    @Test
    void customComparableVersionUpperBoundInclusive() {
        Converter<Version> delegate = Version::new;
        Converter<Version> range = Converters.rangeValueConverter(delegate, new Version(1, 0), true, new Version(2, 0), true);
        assertEquals(new Version(2, 0), range.convert("2.0"));
    }

    @Test
    void customComparableVersionBelowLowerBoundFails() {
        Converter<Version> delegate = Version::new;
        Converter<Version> range = Converters.rangeValueConverter(delegate, new Version(1, 0), true, new Version(2, 0), true);
        assertThrows(IllegalArgumentException.class, () -> range.convert("0.9"));
    }

    // -------------------- String lexical range
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stringLexicalProvider")
    void stringLexicalRange(String description, Converter<String> delegate, String min, boolean minInc, String max, boolean maxInc, String valueToConvert, Object expected) {
        Converter<String> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
        if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(Exception.class)) {
            assertThrows((Class<? extends Throwable>) expected, () -> range.convert(valueToConvert), description);
        } else {
            assertEquals(expected, range.convert(valueToConvert), description);
        }
    }

    // -------------------- Double range with infinities
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("doubleInfinityProvider")
    void doubleRangeWithInfinities(String description, Converter<Double> delegate, Double min, boolean minInc, Double max, boolean maxInc, String valueToConvert, Object expected) {
        Converter<Double> range = Converters.rangeValueConverter(delegate, min, minInc, max, maxInc);
        if (expected instanceof Double) {
            Double result = range.convert(valueToConvert);
            assertEquals(expected, result);
        } else if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(Exception.class)) {
            assertThrows((Class<? extends Throwable>) expected, () -> range.convert(valueToConvert), description);
        }
    }

    // -------------------- Delegate returns null
    @Test
    void delegateReturnsNullLeadsToNPEDuringRangeCheck() {
        Converter<Integer> nullReturning = s -> null;
        Converter<Integer> range = Converters.rangeValueConverter(nullReturning, 0, true, 10, true);
        assertThrows(NullPointerException.class, () -> range.convert("5"));
    }

    // -------------------- Delegate throws unexpected runtime exception
    @Test
    void delegateThrowsUnexpectedRuntimeExceptionIsPropagated() {
        Converter<Integer> exploding = s -> {
            throw new IllegalStateException("boom");
        };
        Converter<Integer> range = Converters.rangeValueConverter(exploding, 0, true, 10, true);
        assertThrows(IllegalStateException.class, () -> range.convert("5"));
    }

    // -------------------- Null comparator overload
    @Test
    void nullComparatorInComparatorOverloadThrowsNPE() {
        assertThrows(NullPointerException.class, () -> {
            Converters.rangeValueConverter(null, INTEGER_DELEGATE, 1, true, 5, true);
        });
    }

    // -------------------- Comparable throws exception during comparison
    @Test
    void comparableThrowsExceptionDuringRangeCheckIsPropagated() {
        Converter<BadComparable> delegate = s -> new BadComparable();
        BadComparable bound = new BadComparable();
        Converter<BadComparable> range = Converters.rangeValueConverter(delegate, bound, true, bound, true);
        assertThrows(IllegalArgumentException.class, () -> range.convert("any"));
    }
}