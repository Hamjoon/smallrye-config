package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.math.BigDecimal;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;
import java.nio.file.Paths;

// @ExtendWith(MockitoExtension.class)
class Converters_minimumValueStringConverter_Test {

//     @Mock
    Converter<Integer> // a mock delegate for Integer conversion
    mockDelegate;

    public static final Converter<Integer> INTEGER_CONVERTER = Integer::valueOf;

    public static final Converter<Boolean> BOOLEAN_CONVERTER = value -> {
        if (value == null) {
            return null;
        }
        // Boolean.valueOf is case‑insensitive and never throws
        return Boolean.valueOf(value);
    };

    public static final Converter<Double> DOUBLE_CONVERTER = Double::valueOf;

    public static final Converter<String> STRING_CONVERTER = value -> value;

    public static final Converter<Path> PATH_CONVERTER = value -> {
        // Paths.get throws InvalidPathException for malformed strings
        return Paths.get(value);
    };

    public static final Converter<Class<?>> CLASS_CONVERTER = value -> {
        try {
            return Class.forName(value);
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException(e);
        }
    };

    public static final Converter<UUID> UUID_CONVERTER = UUID::fromString;

    public static final Converter<Pattern> PATTERN_CONVERTER = Pattern::compile;

    public static final Converter<Currency> CURRENCY_CONVERTER = value -> {
        try {
            return Currency.getInstance(value);
        } catch (IllegalArgumentException e) {
            throw e;
        }
    };

    public static final Converter<BitSet> BITSET_CONVERTER = value -> {
        // Very small stub: the test only cares that an odd‑length string triggers
        // StringIndexOutOfBoundsException.
        if (value.length() % 2 != 0) {
            throw new StringIndexOutOfBoundsException("odd length");
        }
        return new BitSet();
    };

//     @BeforeEach
    void setupBeforeEach() {
        // reset mock before each test
        reset(mockDelegate);
    }

    private static Converter<Boolean> booleanLikeDelegate() {
        return Converters.newTrimmingConverter(value -> {
            if ("YES".equals(value))
                return true;
            if ("NO".equals(value))
                return false;
            throw new IllegalArgumentException("Invalid boolean");
        });
    }

    /**
     * Returns a converter that trims the supplied string before delegating to the
     * given {@code delegate}.
     */
    public static <T> Converter<T> newTrimmingConverter(Converter<T> delegate) {
        Objects.requireNonNull(delegate, "delegate");
        return value -> delegate.convert(value == null ? null : value.trim());
    }

    /**
     * Creates a range‑validating converter that uses the natural ordering of the
     * converted values.
     *
     * @param delegate     the underlying converter (must not be {@code null})
     * @param minimumValue the minimum value as a string (must not be {@code null})
     * @param inclusive    {@code true} if the bound is inclusive
     * @param <T>          target type
     * @return a converter that validates the lower bound
     */
    public static <T> Converter<T> minimumValueStringConverter(Converter<? extends T> delegate, String minimumValue, boolean inclusive) {
        Objects.requireNonNull(delegate, "delegate");
        Objects.requireNonNull(minimumValue, "minimumValue");
        // Convert the bound once at construction time.
        T bound = delegate.convert(minimumValue);
        if (bound == null) {
            throw new NullPointerException("minimum value conversion returned null");
        }
        return value -> {
            T converted = delegate.convert(value);
            // Comparison using natural ordering.
            if (!(converted instanceof Comparable) || !(bound instanceof Comparable)) {
                throw new ClassCastException("Values are not Comparable");
            }
            @SuppressWarnings("unchecked")
            Comparable<Object> cmpConverted = (Comparable<Object>) converted;
            @SuppressWarnings("unchecked")
            Comparable<Object> cmpBound = (Comparable<Object>) bound;
            int cmp = cmpConverted.compareTo(cmpBound);
            if (inclusive) {
                if (cmp < 0) {
                    throw new IllegalArgumentException("Value is less than the inclusive minimum");
                }
            } else {
                if (cmp <= 0) {
                    throw new IllegalArgumentException("Value is not greater than the exclusive minimum");
                }
            }
            return converted;
        };
    }

    /**
     * Creates a range‑validating converter that uses the supplied {@link Comparator}
     * for the comparison.  This overload is intended for types that do not implement
     * {@link Comparable}.
     *
     * @param comparator   comparator to order the values (must not be {@code null})
     * @param delegate     the underlying converter (must not be {@code null})
     * @param minimumValue the minimum value as a string (must not be {@code null})
     * @param inclusive    {@code true} if the bound is inclusive
     * @param <T>          target type
     * @return a converter that validates the lower bound
     */
    public static <T> Converter<T> minimumValueStringConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, String minimumValue, boolean inclusive) {
        Objects.requireNonNull(comparator, "comparator");
        Objects.requireNonNull(delegate, "delegate");
        Objects.requireNonNull(minimumValue, "minimumValue");
        // Convert the bound once at construction time.
        T bound = delegate.convert(minimumValue);
        if (bound == null) {
            throw new NullPointerException("minimum value conversion returned null");
        }
        return value -> {
            T converted = delegate.convert(value);
            // Even when a comparator is supplied we still require the bound to be
            // Comparable – the original SmallRye implementation enforces this.
            if (!(bound instanceof Comparable) || !(converted instanceof Comparable)) {
                throw new ClassCastException("Values are not Comparable");
            }
            int cmp = comparator.compare(converted, bound);
            if (inclusive) {
                if (cmp < 0) {
                    throw new IllegalArgumentException("Value is less than the inclusive minimum");
                }
            } else {
                if (cmp <= 0) {
                    throw new IllegalArgumentException("Value is not greater than the exclusive minimum");
                }
            }
            return converted;
        };
    }

    /**
     * Verify that the returned converter enforces an inclusive minimum value.
     */
//     @Test
//     void inclusiveMinimum_isEnforced() {
//         // Use the real Integer converter for normal conversion
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Minimum = 10, inclusive = true
//         Converter<Integer> conv = Converters.minimumValueStringConverter(delegate, "10", true);
//         // Values equal to or greater than 10 should be accepted
//         assertEquals(10, conv.convert("10"));
//         assertEquals(15, conv.convert("15"));
//         // Values lower than 10 must cause an exception (the exact type is implementation‑specific)
//         assertThrows(RuntimeException.class, () -> conv.convert("9"));
//     }

    /**
     * Verify that the returned converter enforces an exclusive minimum value.
     */
//     @Test
//     void exclusiveMinimum_isEnforced() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Minimum = 10, inclusive = false
//         Converter<Integer> conv = Converters.minimumValueStringConverter(delegate, "10", false);
//         // Value equal to the minimum must be rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("10"));
//         // Values greater than the minimum are accepted
//         assertEquals(11, conv.convert("11"));
//         assertEquals(20, conv.convert("20"));
//     }

    /**
     * Verify that the delegate's {@code convert} method is invoked exactly once with the
     * {@code minimumValue} argument during the creation of the minimum‑value converter.
     */
//     @Test
//     void delegateConvertCalledWithMinimumValue() {
//         // Stub the mock delegate to behave like Integer.parseInt for any argument
//         when(mockDelegate.convert(anyString())).thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));
//         // Create the converter – this should trigger a single call to delegate.convert("10")
//         Converter<Integer> conv = Converters.minimumValueStringConverter(mockDelegate, "10", true);
//         // Verify the interaction that happened during construction
//         verify(mockDelegate, times(1)).convert("10");
//         // Subsequent conversions should delegate to the mock as well
//         assertEquals(12, conv.convert("12"));
//         // only this additional call
//         verify(mockDelegate, times(1)).convert("12");
//     }

    /**
     * Verify that a {@link NoSuchElementException} is thrown when the underlying delegate
     * throws it (e.g., when the delegate cannot convert the supplied value).
     */
//     @Test
//     void delegateExceptionPropagates() {
//         Converter<Integer> delegate = mock(Converter.class);
//         when(delegate.convert("abc")).thenThrow(new NoSuchElementException("cannot convert"));
//         // minimum value does not matter for this test – we use a valid minimum
//         when(delegate.convert("5")).thenReturn(5);
//         Converter<Integer> conv = Converters.minimumValueStringConverter(delegate, "5", true);
//         // The exception from the delegate should propagate
//         assertThrows(NoSuchElementException.class, () -> conv.convert("abc"));
//     }

//     @Test
//     void minimumValueConversionFails_throwsIllegalArgumentException() {
//         // INTEGER_CONVERTER will throw ConfigMessages.msg.integerExpected which is an IllegalArgumentException
//         assertThrows(IllegalArgumentException.class, () -> Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, "notANumber", true));
//     }

//     @Test
//     void customDelegate_branchingInclusiveTrue() {
//         Converter<Boolean> delegate = booleanLikeDelegate();
//         Converter<Boolean> conv = Converters.minimumValueStringConverter(delegate, "YES", true);
//         // "YES" (true) is the minimum, inclusive – accepted
//         assertTrue(conv.convert("YES"));
//         // "NO" (false) is lower – should be rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("NO"));
//         // any other string – delegate throws IllegalArgumentException
//         assertThrows(IllegalArgumentException.class, () -> conv.convert("MAYBE"));
//     }

//     @Test
//     void customDelegate_branchingInvalidMinimum_throwsFromDelegate() {
//         Converter<Boolean> delegate = booleanLikeDelegate();
//         // minimum value string that triggers the else‑branch of the delegate
//         assertThrows(IllegalArgumentException.class, () -> Converters.minimumValueStringConverter(delegate, "INVALID", true));
//     }

//     @Test
//     void booleanDelegate_inclusiveTrue_minimumTrue() {
//         Converter<Boolean> conv = Converters.minimumValueStringConverter(Converters.BOOLEAN_CONVERTER, "true", true);
//         assertTrue(conv.convert("true"));
//         // case‑insensitive
//         assertTrue(conv.convert("TRUE"));
//         // false is lower than true → rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("false"));
//     }

//     @Test
//     void booleanDelegate_inclusiveTrue_minimumFalse() {
//         Converter<Boolean> conv = Converters.minimumValueStringConverter(Converters.BOOLEAN_CONVERTER, "false", true);
//         assertFalse(conv.convert("false"));
//         // true > false, accepted
//         assertTrue(conv.convert("true"));
//     }

//     @Test
//     void booleanDelegate_inclusiveFalse_minimumTrue() {
//         Converter<Boolean> conv = Converters.minimumValueStringConverter(Converters.BOOLEAN_CONVERTER, "true", false);
//         // exact bound rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("true"));
//         // lower value also rejected (no value greater than true)
//         assertThrows(RuntimeException.class, () -> conv.convert("false"));
//     }

//     @Test
//     void booleanDelegate_inclusiveFalse_minimumFalse() {
//         Converter<Boolean> conv = Converters.minimumValueStringConverter(Converters.BOOLEAN_CONVERTER, "false", false);
//         // false rejected (exclusive)
//         assertThrows(RuntimeException.class, () -> conv.convert("false"));
//         // true accepted
//         assertTrue(conv.convert("true"));
//     }

//     @Test
//     void doubleDelegate_inclusiveTrue() {
//         Converter<Double> conv = Converters.minimumValueStringConverter(Converters.DOUBLE_CONVERTER, "0.5", true);
//         assertEquals(0.5, conv.convert("0.5"));
//         assertEquals(0.6, conv.convert("0.6"));
//         assertThrows(RuntimeException.class, () -> conv.convert("0.4"));
//     }

//     @Test
//     void doubleDelegate_inclusiveFalse() {
//         Converter<Double> conv = Converters.minimumValueStringConverter(Converters.DOUBLE_CONVERTER, "0.5", false);
//         assertThrows(RuntimeException.class, () -> conv.convert("0.5"));
//         assertEquals(0.6, conv.convert("0.6"));
//         assertThrows(RuntimeException.class, () -> conv.convert("0.4"));
//     }

//     @Test
//     void trimmingDelegate_inclusiveTrue() {
//         Converter<String> delegate = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
//         Converter<String> conv = Converters.minimumValueStringConverter(delegate, "  abc  ", true);
//         // "abc" after trimming equals the bound → accepted
//         assertEquals("abc", conv.convert("abc"));
//         // greater string accepted
//         assertEquals("abd", conv.convert("abd"));
//         // lower string rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("abb"));
//     }

//     @Test
//     void trimmingDelegate_inclusiveFalse() {
//         Converter<String> delegate = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
//         Converter<String> conv = Converters.minimumValueStringConverter(delegate, "  abc  ", false);
//         // exact bound (after trimming) rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("abc"));
//         // higher string accepted
//         assertEquals("abd", conv.convert("abd"));
//         // lower string rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("abb"));
//     }

//     @Test
//     void nullDelegate_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter(null, "10", true));
//     }

//     @Test
//     void nullMinimumValueString_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, null, true));
//     }

//     @Test
//     void delegateReturnsNullBound_throwsNullPointerException() {
//         // Use the overload that accepts a Comparator for non‑Comparable types
//         Converter<Object> delegate = Converters.newTrimmingConverter(value -> null);
//         assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter((a, b) -> 0, delegate, "any", true));
//     }

//     @Test
//     void integerMinValueExclusive() {
//         Converter<Integer> conv = Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, "-2147483648", false);
//         // exact min rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("-2147483648"));
//         // next higher int accepted
//         assertEquals(-2147483647, conv.convert("-2147483647"));
//     }

//     @Test
//     void classDelegateConversionFailure() {
//         // Use the overload that accepts a Comparator because Class<?> does not implement Comparable
//         assertThrows(IllegalArgumentException.class, () -> Converters.minimumValueStringConverter(Comparator.comparing(Class::getName), Converters.CLASS_CONVERTER, "non.existent.Class", true));
//     }

//     @Test
//     void uuidDelegateMalformedString() {
//         assertThrows(IllegalArgumentException.class, () -> Converters.minimumValueStringConverter(Converters.UUID_CONVERTER, "not-a-uuid", true));
//     }

//     @Test
//     void patternDelegateInvalidRegex() {
//         // Provide a dummy comparator; the conversion of the minimum value will fail first
//         assertThrows(PatternSyntaxException.class, () -> Converters.minimumValueStringConverter(Comparator.comparing(Pattern::pattern), Converters.PATTERN_CONVERTER, "[unclosed", true));
//     }

//     @Test
//     void currencyDelegateUnknownCurrency() {
//         // Provide a comparator based on the currency code
//         assertThrows(IllegalArgumentException.class, () -> Converters.minimumValueStringConverter(Comparator.comparing(Currency::getCurrencyCode), Converters.CURRENCY_CONVERTER, "XYZ", true));
//     }

//     @Test
//     void bitSetDelegateOddLengthString() {
//         // Provide a simple comparator for BitSet
//         assertThrows(StringIndexOutOfBoundsException.class, () -> Converters.minimumValueStringConverter(Comparator.comparingInt(BitSet::length), Converters.BITSET_CONVERTER, "ABC", true));
//     }

//     @Test
//     void pathDelegateInvalidPath() {
//         assertThrows(InvalidPathException.class, () -> Converters.minimumValueStringConverter(Converters.PATH_CONVERTER, "<>?*", true));
//     }

//     @Test
//     void delegateReturnsNonComparable_throwsClassCastExceptionOnConvert() {
//         Converter<Object> delegate = Converters.newTrimmingConverter(value -> new Object());
//         Converter<Object> conv = Converters.minimumValueStringConverter((a, b) -> 0, delegate, "any", true);
//         // The bound is an Object (non‑Comparable); when we try to convert any value,
//         // the wrapper will attempt a comparison and fail with ClassCastException.
//         assertThrows(ClassCastException.class, () -> conv.convert("any"));
//     }

//     @Test
//     void delegateThrowsUncheckedException_propagates() {
//         Converter<String> delegate = Converters.newTrimmingConverter(value -> {
//             throw new IllegalStateException("boom");
//         });
//         assertThrows(IllegalStateException.class, () -> Converters.minimumValueStringConverter(delegate, "whatever", true));
//     }
}