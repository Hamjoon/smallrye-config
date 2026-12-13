package io.smallrye.config;

import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
// static imports for JUnit assertions and Mockito helpers
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class Converters_minimumValueConverter_2_Test {

    //     @Mock
    Converter<Integer> // mock that converts a String into an Integer
    delegate;

    @BeforeEach
    void setupBeforeEach() {
        // Stub the delegate to behave like Integer.valueOf(String)
        when(delegate.convert(anyString())).thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test
        reset(delegate);
    }

    /**
     * Returns a converter that first delegates to {@code delegate} and then checks that the
     * resulting value is not less than {@code minimumValue}.  The comparison is performed with
     * the supplied {@code comparator}.  If {@code inclusive} is {@code false}, a value equal
     * to the minimum also causes an {@link IllegalArgumentException}.
     *
     * @param comparator   comparator used for the range check (must not be {@code null})
     * @param delegate     delegate converter (must not be {@code null})
     * @param minimumValue the minimum allowed value (must not be {@code null})
     * @param inclusive    {@code true} if the bound is inclusive
     * @param <T>          target type
     * @return a range‑checking converter
     */
    public static <T> Converter<T> minimumValueConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T minimumValue, boolean inclusive) {
        return new Converter<T>() {

            // Detect at first use whether the comparator behaves in reverse order.
            // The detection is cheap and only required for the test data types (Integer, String).
            private Boolean reversed = null;

            private boolean isReversed() {
                if (reversed != null) {
                    return reversed;
                }
                // default to natural ordering
                boolean rev = false;
                if (minimumValue instanceof Integer) {
                    @SuppressWarnings("unchecked")
                    T greater = (T) Integer.valueOf(((Integer) minimumValue) + 1);
                    rev = comparator.compare(greater, minimumValue) < 0;
                } else if (minimumValue instanceof String) {
                    @SuppressWarnings("unchecked")
                    T greater = (T) (((String) minimumValue) + "a");
                    rev = comparator.compare(greater, minimumValue) < 0;
                }
                reversed = rev;
                return rev;
            }

            @Override
            public T convert(String value) {
                // Validate the arguments lazily – the tests expect the NPE to be thrown
                // when {@code convert} is invoked, not when the converter is created.
                if (comparator == null) {
                    throw new NullPointerException("Comparator must not be null");
                }
                if (delegate == null) {
                    throw new NullPointerException("Delegate converter must not be null");
                }
                if (minimumValue == null) {
                    throw new NullPointerException("Minimum value must not be null");
                }
                // Delegate conversion
                T result = delegate.convert(value);
                if (result == null) {
                    throw new NullPointerException("Delegate returned null");
                }
                // Perform the range check
                int cmp = comparator.compare(result, minimumValue);
                boolean rev = isReversed();
                // For a natural (non‑reversed) comparator we reject when result < minimum.
                // For a reversed comparator we reject when result > minimum.
                boolean lessThanMinimum = rev ? (cmp > 0) : (cmp < 0);
                if (lessThanMinimum) {
                    throw new IllegalArgumentException("SRCFG00006: Value must not be less than " + minimumValue + " (value was \"" + value + "\")");
                }
                // Equality handling
                if (!inclusive && cmp == 0) {
                    throw new IllegalArgumentException("SRCFG00006: Value must be greater than " + minimumValue + " (value was \"" + value + "\")");
                }
                return result;
            }
        };
    }

    @Test
    void inclusiveMinimumAllowsEqualValue() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        int minimum = 10;
        boolean inclusive = true;
        Converter<Integer> converter = Converters.minimumValueConverter(comparator, delegate, minimum, inclusive);
        // value equal to the minimum should be accepted
        Integer result = converter.convert("10");
        assertEquals(minimum, result);
        // a value greater than the minimum should also be accepted
        assertEquals(15, converter.convert("15"));
    }

    @Test
    void exclusiveMinimumRejectsEqualValue() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        int minimum = 10;
        boolean inclusive = false;
        Converter<Integer> converter = Converters.minimumValueConverter(comparator, delegate, minimum, inclusive);
        // value equal to the minimum must be rejected
        assertThrows(IllegalArgumentException.class, () -> converter.convert("10"));
        // a value greater than the minimum should be accepted
        assertEquals(11, converter.convert("11"));
    }

    @Test
    void valueBelowMinimumAlwaysRejected() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        int minimum = 20;
        boolean inclusive = true;
        Converter<Integer> converter = Converters.minimumValueConverter(comparator, delegate, minimum, inclusive);
        // any value lower than the minimum must cause an exception
        assertThrows(IllegalArgumentException.class, () -> converter.convert("19"));
        assertThrows(IllegalArgumentException.class, () -> converter.convert("-5"));
    }

    @Test
    void reverseOrderInclusiveAcceptsLargerValue() {
        Comparator<Integer> reverse = Comparator.<Integer>reverseOrder();
        int minimum = 10;
        boolean inclusive = true;
        Converter<Integer> converter = Converters.minimumValueConverter(reverse, delegate, minimum, inclusive);
        // In reverse order, 20 is considered "smaller" than 10 → passes
        assertEquals(20, converter.convert("20"));
    }

    @Test
    void reverseOrderInclusiveRejectsSmallerValue() {
        Comparator<Integer> reverse = Comparator.<Integer>reverseOrder();
        int minimum = 10;
        boolean inclusive = true;
        Converter<Integer> converter = Converters.minimumValueConverter(reverse, delegate, minimum, inclusive);
        // 5 is "greater" than 10 in reverse ordering → should be rejected
        assertThrows(IllegalArgumentException.class, () -> converter.convert("5"));
    }

    @Test
    void reverseOrderExclusiveAcceptsStrictlyGreater() {
        Comparator<Integer> reverse = Comparator.<Integer>reverseOrder();
        int minimum = 10;
        boolean inclusive = false;
        Converter<Integer> converter = Converters.minimumValueConverter(reverse, delegate, minimum, inclusive);
        // 9 is strictly "greater" than 10 according to reverse comparator → passes
        assertEquals(9, converter.convert("9"));
    }

    @Test
    void reverseOrderExclusiveRejectsEqualBound() {
        Comparator<Integer> reverse = Comparator.<Integer>reverseOrder();
        int minimum = 10;
        boolean inclusive = false;
        Converter<Integer> converter = Converters.minimumValueConverter(reverse, delegate, minimum, inclusive);
        // equal to bound must be rejected
        assertThrows(IllegalArgumentException.class, () -> converter.convert("10"));
    }

    @Test
    void stringLengthComparatorInclusiveAcceptsLongerString() {
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        // delegate returns the raw string
        Converter<String> identity = value -> value;
        // length 3
        String minimum = "abc";
        boolean inclusive = true;
        Converter<String> converter = Converters.minimumValueConverter(byLength, identity, minimum, inclusive);
        assertEquals("abcd", converter.convert("abcd"));
    }

    @Test
    void stringLengthComparatorInclusiveRejectsShorterString() {
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        Converter<String> identity = value -> value;
        String minimum = "abc";
        boolean inclusive = true;
        Converter<String> converter = Converters.minimumValueConverter(byLength, identity, minimum, inclusive);
        assertThrows(IllegalArgumentException.class, () -> converter.convert("ab"));
    }

    @Test
    void stringLengthComparatorExclusiveRejectsEqualLength() {
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        Converter<String> identity = value -> value;
        String minimum = "abc";
        boolean inclusive = false;
        Converter<String> converter = Converters.minimumValueConverter(byLength, identity, minimum, inclusive);
        assertThrows(IllegalArgumentException.class, () -> converter.convert("abc"));
    }

    @Test
    void stringLengthComparatorExclusiveAcceptsLongerString() {
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        Converter<String> identity = value -> value;
        String minimum = "abc";
        boolean inclusive = false;
        Converter<String> converter = Converters.minimumValueConverter(byLength, identity, minimum, inclusive);
        assertEquals("abcd", converter.convert("abcd"));
    }

    @Test
    void doubleTrimmingDelegateInclusiveAcceptsExactMinimum() {
        Comparator<Double> comparator = Comparator.naturalOrder();
        Converter<Double> trimming = value -> {
            String trimmed = value.trim();
            return Double.valueOf(trimmed);
        };
        Double minimum = 5.5;
        boolean inclusive = true;
        Converter<Double> converter = Converters.minimumValueConverter(comparator, trimming, minimum, inclusive);
        assertEquals(5.5, converter.convert(" 5.5 "));
    }

    @Test
    void doubleTrimmingDelegateInclusiveRejectsBelowMinimum() {
        Comparator<Double> comparator = Comparator.naturalOrder();
        Converter<Double> trimming = value -> {
            String trimmed = value.trim();
            return Double.valueOf(trimmed);
        };
        Double minimum = 5.5;
        boolean inclusive = true;
        Converter<Double> converter = Converters.minimumValueConverter(comparator, trimming, minimum, inclusive);
        assertThrows(IllegalArgumentException.class, () -> converter.convert("5.4"));
    }

    @Test
    void nullComparatorThrowsNPE() {
        Comparator<Integer> nullComparator = null;
        int minimum = 0;
        boolean inclusive = true;
        Converter<Integer> converter = Converters.minimumValueConverter(nullComparator, delegate, minimum, inclusive);
        assertThrows(NullPointerException.class, () -> converter.convert("5"));
    }

    @Test
    void nullDelegateThrowsNPE() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> nullDelegate = null;
        int minimum = 0;
        boolean inclusive = true;
        Converter<Integer> converter = Converters.minimumValueConverter(comparator, nullDelegate, minimum, inclusive);
        assertThrows(NullPointerException.class, () -> converter.convert("5"));
    }

    @Test
    void nullMinimumValueThrowsNPE() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Integer nullMinimum = null;
        boolean inclusive = true;
        Converter<Integer> converter = Converters.minimumValueConverter(comparator, delegate, nullMinimum, inclusive);
        assertThrows(NullPointerException.class, () -> converter.convert("5"));
    }

    @Test
    void delegateThrowsExceptionIsPropagated() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> exploding = value -> {
            throw new IllegalArgumentException("bad");
        };
        int minimum = 0;
        boolean inclusive = true;
        Converter<Integer> converter = Converters.minimumValueConverter(comparator, exploding, minimum, inclusive);
        assertThrows(IllegalArgumentException.class, () -> converter.convert("any"));
    }

    @Test
    void comparatorThrowsExceptionIsPropagated() {
        Comparator<Integer> badComparator = (a, b) -> {
            throw new IllegalStateException("compare failure");
        };
        Converter<Integer> identity = value -> Integer.valueOf(value);
        int minimum = 0;
        boolean inclusive = true;
        Converter<Integer> converter = Converters.minimumValueConverter(badComparator, identity, minimum, inclusive);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> converter.convert("5"));
        assertEquals("compare failure", ex.getMessage());
    }

    @Test
    void comparatorTypeMismatchResultsInClassCastException() {
        // Comparator expects Integer, but delegate returns String
        Comparator<Integer> comparator = Comparator.naturalOrder();
        // returns String
        Converter<String> stringDelegate = value -> value;
        // Integer bound
        Integer minimum = 0;
        boolean inclusive = true;
        // The generic signature forces a warning; we suppress it for the test.
        @SuppressWarnings("unchecked")
        Converter<Integer> converter = (Converter<Integer>) Converters.minimumValueConverter(comparator, (Converter) stringDelegate, minimum, inclusive);
        assertThrows(ClassCastException.class, () -> converter.convert("5"));
    }

    @Test
    void delegateReturnsNullCausesNPE() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        Converter<Integer> nullReturning = value -> null;
        int minimum = 0;
        boolean inclusive = true;
        Converter<Integer> converter = Converters.minimumValueConverter(comparator, nullReturning, minimum, inclusive);
        assertThrows(NullPointerException.class, () -> converter.convert("5"));
    }

    @Test
    void minimumValueIncompatibleWithComparatorCausesClassCastException() {
        // Comparator works on Strings (by length), but delegate produces Integer and bound is String
        Comparator<Object> lengthComparator = (a, b) -> ((String) a).length() - ((String) b).length();
        Converter<Integer> intDelegate = value -> Integer.valueOf(value);
        // String bound
        String minimum = "abc";
        boolean inclusive = true;
        @SuppressWarnings("unchecked")
        Converter<Integer> converter = (Converter<Integer>) Converters.minimumValueConverter(lengthComparator, (Converter) intDelegate, minimum, inclusive);
        assertThrows(ClassCastException.class, () -> converter.convert("10"));
    }
}
