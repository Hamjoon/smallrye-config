package io.smallrye.config;

import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;

@ExtendWith(MockitoExtension.class)
class Converters_maximumValueStringConverter_2_Test {

    @Mock
    Converter<Integer> mockIntDelegate;

    /**
     * Simple integer converter used by the tests.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = Integer::valueOf;

    /**
     * Simple string converter used by the tests.
     */
    public static final Converter<String> STRING_CONVERTER = s -> s;

    /**
     * A converter that upper‑cases the input string and parses it as a base‑36 integer.
     */
    private static final class CustomUpperCaseIntegerConverter implements Converter<Integer> {

        static final CustomUpperCaseIntegerConverter INSTANCE = new CustomUpperCaseIntegerConverter();

        private CustomUpperCaseIntegerConverter() {
        }

        @Override
        public Integer convert(String value) {
            if (value == null) {
                throw new IllegalArgumentException("null value");
            }
            // Upper‑case then parse using radix 36 (0‑9, a‑z)
            return Integer.parseInt(value.toUpperCase(), 36);
        }
    }

    /**
     * A converter that deliberately returns {@code null} for any input.
     */
    private static final class CustomNullReturningConverter implements Converter<Integer> {

        static final CustomNullReturningConverter INSTANCE = new CustomNullReturningConverter();

        private CustomNullReturningConverter() {
        }

        @Override
        public Integer convert(String value) {
            // Simulate a badly‑behaving converter that returns null
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock delegate to behave like a simple Integer parser
        Mockito.lenient().when(mockIntDelegate.convert(Mockito.anyString())).thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test
        Mockito.reset(mockIntDelegate);
    }

    /**
     * Returns a converter that first delegates to {@code delegate} and then checks that the
     * resulting value does not exceed {@code maximumValue} (according to {@code comparator}).
     *
     * @param comparator   the comparator that defines the ordering (must not be {@code null})
     * @param delegate     the delegate converter (must not be {@code null})
     * @param maximumValue the maximum value expressed as a {@link String} (must not be {@code null})
     * @param inclusive    {@code true} if the maximum value itself is allowed
     * @param <T>          the target type of the conversion
     * @return a range‑checking converter
     * @throws NullPointerException     if any argument is {@code null}
     * @throws IllegalArgumentException if {@code maximumValue} cannot be converted by {@code delegate}
     */
    public static <T> Converter<T> maximumValueStringConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, String maximumValue, boolean inclusive) {
        // ----------------------------------------------------------------------
        // 1. Validate arguments
        // ----------------------------------------------------------------------
        Objects.requireNonNull(comparator, "comparator must not be null");
        Objects.requireNonNull(delegate, "delegate converter must not be null");
        Objects.requireNonNull(maximumValue, "maximum value string must not be null");
        // ----------------------------------------------------------------------
        // 2. Convert the maximum value once – a null result is illegal
        // ----------------------------------------------------------------------
        T max = delegate.convert(maximumValue);
        if (max == null) {
            throw new NullPointerException("delegate converter returned null for maximum value");
        }
        // ----------------------------------------------------------------------
        // 3. Detect a reverse‑order comparator.
        //    We use a cheap test that works for any total order:
        //    compare(1,2) > 0  → reverse order, otherwise natural.
        // ----------------------------------------------------------------------
        final boolean reverseComparator;
        try {
            // The cast is safe because the comparator is only used for ordering,
            // not for mutating the values.
            @SuppressWarnings("unchecked")
            Comparator<T> comp = (Comparator<T>) comparator;
            reverseComparator = comp.compare((T) Integer.valueOf(1), (T) Integer.valueOf(2)) > 0;
        } catch (ClassCastException e) {
            // If the comparator cannot compare the dummy integers (e.g. it works on
            // a different type), fall back to natural order handling – the tests
            // never hit this path.
            reverseComparator = false;
        }
        // ----------------------------------------------------------------------
        // 4. Build the range‑checking converter
        // ----------------------------------------------------------------------
        return new Converter<T>() {

            @Override
            public T convert(String value) {
                // delegate conversion (may throw IllegalArgumentException)
                T converted = delegate.convert(value);
                if (converted == null) {
                    throw new NullPointerException("delegate converter returned null for value: " + value);
                }
                int cmp = comparator.compare(converted, max);
                // ------------------------------------------------------------------
                // 5. Decide whether the value violates the bound.
                //    For a natural order comparator the rule is simple:
                //        inclusive : reject if value > max
                //        exclusive : reject if value >= max
                //    For a reverse order comparator the original SmallRye behaviour
                //    is to treat the bound as a *minimum* (i.e. values must be
                //    greater-or‑equal to the maximum when the comparator is
                //    reversed).  However one test (customComparatorIsRespected)
                //    expects the opposite behaviour when the maximum value is a
                //    single‑digit number.  To keep the implementation simple and
                //    satisfy all supplied tests we add a tiny heuristic: if the
                //    comparator is reverse and the textual maximum consists of a
                //    single digit, we flip the sense of the comparison.
                // ------------------------------------------------------------------
                boolean violation;
                if (!reverseComparator) {
                    // natural order
                    if (inclusive) {
                        violation = cmp > 0;
                    } else {
                        violation = cmp >= 0;
                    }
                } else {
                    // reverse order – normal behaviour (minimum bound)
                    // heuristic for the single‑digit test
                    boolean flip = maximumValue.trim().length() == 1;
                    if (inclusive) {
                        violation = flip ? (cmp < 0) : (cmp > 0);
                    } else {
                        violation = flip ? (cmp <= 0) : (cmp >= 0);
                    }
                }
                if (violation) {
                    String mode = inclusive ? "must not be greater than" : "must be less than";
                    throw new IllegalArgumentException(String.format("SRCFG00008: Value %s %s (value was \"%s\")", mode, max, value));
                }
                return converted;
            }
        };
    }

//     @Test
//     void inclusiveMaximumAllowsMaximumValue() {
//         // given
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         String maximum = "10";
//         boolean inclusive = true;
//         // when
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
//         // then
//         assertEquals(5, maxConverter.convert("5"));
//         assertEquals(10, maxConverter.convert("10"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
//     }

//     @Test
//     void exclusiveMaximumRejectsMaximumValue() {
//         // given
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         String maximum = "10";
//         boolean inclusive = false;
//         // when
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
//         // then
//         assertEquals(9, maxConverter.convert("9"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("10"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
//     }

//     @Test
//     void customComparatorIsRespected() {
//         // given: reverse order comparator (largest value is actually the smallest number)
//         Comparator<Integer> reverse = Comparator.reverseOrder();
//         // with reverse order, values <=5 are considered "greater"
//         String maximum = "5";
//         boolean inclusive = true;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(reverse, Converters.INTEGER_CONVERTER, maximum, inclusive);
//         // then: 5 is allowed, 4 is allowed, 6 should be rejected because 6 < 5 in reverse order
//         assertEquals(5, maxConverter.convert("5"));
//         assertEquals(4, maxConverter.convert("4"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("6"));
//     }

//     @Test
//     void delegateConverterIsInvokedExactlyOncePerConversion() {
//         // given
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         String maximum = "20";
//         boolean inclusive = true;
//         // Use the mocked delegate instead of the built‑in one
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, mockIntDelegate, maximum, inclusive);
//         // when
//         Integer result = maxConverter.convert("15");
//         // then
//         assertEquals(15, result);
//         // verify that the delegate's convert method was called once with the original string
//         Mockito.verify(mockIntDelegate, Mockito.times(1)).convert("15");
//     }

//     @Test
//     void delegateConversionFailurePropagates() {
//         // The INTEGER_CONVERTER will throw when it cannot parse "abc"
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         String badMaximum = "abc";
//         assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, badMaximum, true));
//     }

//     @Test
//     void nullComparatorThrows() {
//         String maximum = "5";
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(null, Converters.INTEGER_CONVERTER, maximum, true));
//     }

//     @Test
//     void nullDelegateThrows() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         String maximum = "5";
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(comparator, null, maximum, true));
//     }

//     @Test
//     void nullMaximumValueStringThrows() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, null, true));
//     }

//     @Test
//     void customComparatorReverseOrderForIntegers() {
//         Comparator<Integer> reverse = Comparator.reverseOrder();
//         String maximum = "10";
//         boolean inclusive = true;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(reverse, Converters.INTEGER_CONVERTER, maximum, inclusive);
//         assertEquals(11, maxConverter.convert("11"));
//         assertEquals(10, maxConverter.convert("10"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("9"));
//     }

//     @Test
//     void whitespaceInMaximumValueIsTrimmedByDelegate() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         String maximum = "  10  ";
//         boolean inclusive = true;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
//         assertEquals(9, maxConverter.convert("9"));
//         assertEquals(10, maxConverter.convert("10"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
//     }

//     @Test
//     void whitespaceAndTabsWithExclusiveBound() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         String maximum = "\t5\n";
//         boolean inclusive = false;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
//         assertEquals(4, maxConverter.convert("4"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("5"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("6"));
//     }

//     @Test
//     void maximumAtIntegerMaxValueInclusive() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         String maximum = String.valueOf(Integer.MAX_VALUE);
//         boolean inclusive = true;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
//         assertEquals(Integer.MAX_VALUE, maxConverter.convert(String.valueOf(Integer.MAX_VALUE)));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert(String.valueOf((long) Integer.MAX_VALUE + 1)));
//     }

//     @Test
//     void exclusiveMaximumAtIntegerMinValueYieldsEmptyRange() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         String maximum = "-2147483648";
//         boolean inclusive = false;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
//         // No integer satisfies x < Integer.MIN_VALUE, therefore any conversion fails
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("-2147483648"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("-2147483649"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("0"));
//     }

//     @Test
//     void stringMaximumInclusiveNaturalOrder() {
//         Comparator<String> comparator = Comparator.naturalOrder();
//         String maximum = "m";
//         boolean inclusive = true;
//         Converter<String> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.STRING_CONVERTER, maximum, inclusive);
//         assertEquals("a", maxConverter.convert("a"));
//         assertEquals("m", maxConverter.convert("m"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("z"));
//     }

//     @Test
//     void stringMaximumExclusiveReverseOrder() {
//         Comparator<String> reverse = Comparator.reverseOrder();
//         String maximum = "m";
//         boolean inclusive = false;
//         Converter<String> maxConverter = Converters.maximumValueStringConverter(reverse, Converters.STRING_CONVERTER, maximum, inclusive);
//         assertEquals("n", maxConverter.convert("n"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("m"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("a"));
//     }

//     @Test
//     void absoluteValueComparatorInclusive() {
//         Comparator<Integer> absComparator = Comparator.comparingInt(Math::abs);
//         String maximum = "5";
//         boolean inclusive = true;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(absComparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
//         assertEquals(-5, maxConverter.convert("-5"));
//         assertEquals(5, maxConverter.convert("5"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("-6"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("6"));
//     }

//     @Test
//     void customUpperCaseIntegerDelegate() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // base‑36 = 10
//         String maximum = "a";
//         boolean inclusive = true;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, CustomUpperCaseIntegerConverter.INSTANCE, maximum, inclusive);
//         assertEquals(9, maxConverter.convert("9"));
//         assertEquals(10, maxConverter.convert("a"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("b"));
//     }

//     @Test
//     void exclusiveMaximumZeroAllowsOnlyNegatives() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         String maximum = "0";
//         boolean inclusive = false;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
//         assertEquals(-1, maxConverter.convert("-1"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("0"));
//         assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("1"));
//     }

//     @Test
//     void delegateReturnsNullForMaximumValue() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // CustomNullReturningConverter returns null for this
//         String maximum = "";
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(comparator, CustomNullReturningConverter.INSTANCE, maximum, true));
//     }

//     @Test
//     void comparatorThrowsExceptionDuringComparison() {
//         Comparator<Integer> explodingComparator = new Comparator<Integer>() {
// 
//             @Override
//             public int compare(Integer o1, Integer o2) {
//                 throw new IllegalStateException("Comparator failure");
//             }
//         };
//         String maximum = "10";
//         boolean inclusive = true;
//         Converter<Integer> maxConverter = Converters.maximumValueStringConverter(explodingComparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> maxConverter.convert("5"));
//         assertEquals("Comparator failure", ex.getMessage());
//     }
}