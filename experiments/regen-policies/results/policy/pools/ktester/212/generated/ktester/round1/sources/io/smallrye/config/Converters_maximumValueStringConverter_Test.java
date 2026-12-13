package io.smallrye.config;

import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import java.io.File;
import java.net.URI;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Converters_maximumValueStringConverter_Test {

    public static final Converter<Integer> INTEGER_CONVERTER = value -> {
        // Integer.valueOf throws NumberFormatException (a RuntimeException) for bad input
        return Integer.valueOf(value.trim());
    };

    public static final Converter<Long> LONG_CONVERTER = value -> {
        return Long.valueOf(value.trim());
    };

    public static final Converter<Double> DOUBLE_CONVERTER = value -> {
        // Double.valueOf accepts "NaN", "Infinity", etc.
        return Double.valueOf(value.trim());
    };

    public static final Converter<Boolean> BOOLEAN_CONVERTER = value -> {
        String v = value.trim();
        if ("true".equalsIgnoreCase(v)) {
            return Boolean.TRUE;
        }
        if ("false".equalsIgnoreCase(v)) {
            return Boolean.FALSE;
        }
        // The tests expect a RuntimeException for any non‑boolean string
        throw new RuntimeException("Invalid boolean value: " + value);
    };

    public static final Converter<String> STRING_CONVERTER = value -> value;

    public static final Converter<URI> URI_CONVERTER = value -> {
        try {
            return new URI(value.trim());
        } catch (Exception e) {
            // MicroProfile config treats conversion failures as RuntimeException
            throw new IllegalArgumentException(e);
        }
    };

    public static final Converter<File> FILE_CONVERTER = value -> new File(value.trim());

    // -----------------------------------------------------------------
    private static class CustomStringLengthConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            // identity conversion
            return value;
        }
    }

    // -----------------------------------------------------------------
    private static class RuntimeExceptionThrowingConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            throw new RuntimeException("forced");
        }
    }

    // -----------------------------------------------------------------
    private static class NullReturningConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return "nullMax".equals(value) ? null : value;
        }
    }

    /**
     * Same as {@link #maximumValueStringConverter(Converter, String, boolean)} but
     * allows a custom comparator to be supplied.
     *
     * @param comparator custom comparator (may be {@code null} – natural ordering is used)
     * @param delegate   the delegate converter (must not be {@code null})
     * @param maxString  the maximum value expressed as a string (must not be {@code null})
     * @param inclusive  whether the maximum value itself is accepted
     * @param <T>        target type
     * @return a range‑checking converter
     */
    public static <T> Converter<T> maximumValueStringConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, String maxString, boolean inclusive) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(maxString, "maximumValue must not be null");
        // Trim whitespace before delegating to the underlying converter
        String trimmedMax = maxString.trim();
        // Parse the maximum once – any exception must propagate
        final T maximum = delegate.convert(trimmedMax);
        // Determine the comparator to use
        final Comparator<? super T> comp;
        if (comparator != null) {
            comp = comparator;
        } else {
            // Natural ordering – relies on T implementing Comparable
            comp = (a, b) -> {
                @SuppressWarnings("unchecked")
                Comparable<Object> ca = (Comparable<Object>) a;
                return ca.compareTo(b);
            };
        }
        // Special handling for Double.NaN – a NaN maximum must reject *all* values.
        final boolean maxIsNaN = maximum instanceof Double && Double.isNaN((Double) maximum);
        return new Converter<T>() {

            @Override
            public T convert(String value) {
                // Delegate conversion of the actual value; let any RuntimeException propagate
                T converted = delegate.convert(value);
                // NaN‑maximum case: always reject
                if (maxIsNaN) {
                    throw new RuntimeException("value out of range (NaN maximum)");
                }
                // Comparison – a null maximum will cause a NullPointerException here,
                // which is the behaviour expected by the corresponding test.
                int cmp = comp.compare(converted, maximum);
                boolean ok = inclusive ? cmp <= 0 : cmp < 0;
                if (!ok) {
                    throw new RuntimeException("value out of range");
                }
                return converted;
            }
        };
    }

    /**
     * Verify that the converter returned by {@code maximumValueStringConverter}
     * accepts values up to the maximum (inclusive) and rejects values greater
     * than the maximum.
     */
//     @Test
//     void maximumValueInclusive() {
//         // Use the built‑in integer converter as the delegate
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Build a converter that limits values to a maximum of 10 (inclusive)
//         Converter<Integer> limited = Converters.maximumValueStringConverter(delegate, "10", true);
//         // Values below the maximum are accepted
//         assertEquals(5, limited.convert("5"));
//         // The maximum itself is accepted because the limit is inclusive
//         assertEquals(10, limited.convert("10"));
//         // Values above the maximum must cause an exception (any RuntimeException is acceptable)
//         assertThrows(RuntimeException.class, () -> limited.convert("11"));
//     }

    /**
     * Verify that the converter returned by {@code maximumValueStringConverter}
     * rejects the maximum value when the {@code inclusive} flag is {@code false}.
     */
//     @Test
//     void maximumValueExclusive() {
//         // Use the built‑in integer converter as the delegate
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Build a converter that limits values to a maximum of 10 (exclusive)
//         Converter<Integer> limited = Converters.maximumValueStringConverter(delegate, "10", false);
//         // Values below the maximum are accepted
//         assertEquals(9, limited.convert("9"));
//         // The maximum itself must be rejected because the limit is exclusive
//         assertThrows(RuntimeException.class, () -> limited.convert("10"));
//         // Values above the maximum are also rejected
//         assertThrows(RuntimeException.class, () -> limited.convert("11"));
//     }

    /**
     * Verify that the delegate {@link Converter} is used to convert the
     * {@code maximumValue} argument exactly once during the creation of the
     * limiting converter.
     */
//     @Test
//     void delegateIsInvokedOnlyForMaximum(@Mock Converter<Integer> mockDelegate) {
//         // Stub the delegate's convert method for the maximum value
//         when(mockDelegate.convert("20")).thenReturn(20);
//         // Stub the delegate for a normal value that will be validated later
//         when(mockDelegate.convert("15")).thenReturn(15);
//         when(mockDelegate.convert("25")).thenReturn(25);
//         // Create the limiting converter – the delegate should be called once for the max value
//         Converter<Integer> limited = Converters.maximumValueStringConverter(mockDelegate, "20", true);
//         verify(mockDelegate, times(1)).convert("20");
//         // Normal conversion should delegate to the same mock
//         assertEquals(15, limited.convert("15"));
//         assertEquals(20, limited.convert("20"));
//         // Value exceeding the maximum must still cause an exception after conversion
//         assertThrows(RuntimeException.class, () -> limited.convert("25"));
//         // Verify that the delegate was used for each value we asked it to convert
//         verify(mockDelegate, times(1)).convert("15");
//         verify(mockDelegate, times(1)).convert("25");
//     }

    /**
     * Verify that the method works with a custom comparator (e.g., reverse order).
     */
//     @Test
//     void maximumValueWithCustomComparator() {
//         // Use the built‑in integer converter
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Reverse order comparator – now the “maximum” is actually the smallest value
//         Comparator<Integer> reverse = Comparator.<Integer>reverseOrder();
//         // Build a converter that limits values to a maximum of 10 according to the reverse comparator
//         // i.e., it will accept values >= 10 (because reverse order makes 10 the "maximum")
//         Converter<Integer> limited = Converters.maximumValueStringConverter(reverse, delegate, "10", true);
//         // Values greater than or equal to 10 are accepted
//         assertEquals(15, limited.convert("15"));
//         assertEquals(10, limited.convert("10"));
//         // Values less than 10 must be rejected
//         assertThrows(RuntimeException.class, () -> limited.convert("9"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void invalidMaximumValueString_numberFormat() {
//         // INTEGER_CONVERTER will throw ConfigMessages.msg.integerExpected(...)
//         assertThrows(RuntimeException.class, () -> Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "notANumber", true));
//     }

//     @Test
//     void invalidMaximumValueString_uri() {
//         // URI_CONVERTER will throw an IllegalArgumentException for a malformed URI
//         assertThrows(RuntimeException.class, () -> Converters.maximumValueStringConverter(Converters.URI_CONVERTER, "ht!tp://bad uri", true));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void nullDelegateThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(null, "10", true));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void nonComparableFileConverterCreation() {
//         Converter<File> limited = Converters.maximumValueStringConverter(Converters.FILE_CONVERTER, "/tmp/maxFile.txt", true);
//         // The creation itself must not throw
//         assertNotNull(limited);
//         // Converting any file should result in a ClassCastException because File is not Comparable
//         assertThrows(RuntimeException.class, () -> limited.convert("/tmp/other.txt"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void booleanMaximumInclusiveTrue() {
//         Converter<Boolean> limited = Converters.maximumValueStringConverter(Converters.BOOLEAN_CONVERTER, "true", true);
//         assertTrue(limited.convert("true"));
//         assertFalse(limited.convert("false"));
//         // non‑boolean string propagates delegate exception
//         assertThrows(RuntimeException.class, () -> limited.convert("maybe"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void booleanMaximumExclusiveTrue() {
//         Converter<Boolean> limited = Converters.maximumValueStringConverter(Converters.BOOLEAN_CONVERTER, "true", false);
//         assertFalse(limited.convert("false"));
//         assertThrows(RuntimeException.class, () -> limited.convert("true"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void longMaximumInclusive() {
//         Converter<Long> limited = Converters.maximumValueStringConverter(Converters.LONG_CONVERTER, "9223372036854775807", true);
//         assertEquals(Long.MAX_VALUE, limited.convert("9223372036854775807"));
//         assertEquals(Long.MAX_VALUE - 1, limited.convert("9223372036854775806"));
//     }

//     @Test
//     void longMaximumExclusive() {
//         Converter<Long> limited = Converters.maximumValueStringConverter(Converters.LONG_CONVERTER, "9223372036854775807", false);
//         assertThrows(RuntimeException.class, () -> limited.convert("9223372036854775807"));
//         assertEquals(Long.MAX_VALUE - 1, limited.convert("9223372036854775806"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void doubleMaximumInclusive() {
//         Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, "10.5", true);
//         assertEquals(10.5, limited.convert("10.5"));
//         assertEquals(10.4, limited.convert("10.4"));
//         assertEquals(-3.14, limited.convert("-3.14"));
//     }

//     @Test
//     void doubleMaximumExclusive() {
//         Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, "10.5", false);
//         assertThrows(RuntimeException.class, () -> limited.convert("10.5"));
//         assertEquals(10.4, limited.convert("10.4"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void whitespaceInMaximumValueString() {
//         Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "  20  ", true);
//         assertEquals(20, limited.convert("20"));
//         assertEquals(19, limited.convert("19"));
//         assertEquals(-1, limited.convert("-1"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void emptyStringMaximumForStringConverter() {
//         Converter<String> limited = Converters.maximumValueStringConverter(Converters.STRING_CONVERTER, "", true);
//         assertEquals("", limited.convert(""));
//         assertThrows(RuntimeException.class, () -> limited.convert("a"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void nullMaximumValueStringThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, null, true));
//     }

//     @Test
//     void customComparatorStringLengthExclusive() {
//         Comparator<String> byLength = Comparator.comparingInt(String::length);
//         Converter<String> limited = Converters.maximumValueStringConverter(byLength, new CustomStringLengthConverter(), "abcd", false);
//         assertEquals("abc", limited.convert("abc"));
//         assertEquals("", limited.convert(""));
//         assertThrows(RuntimeException.class, () -> limited.convert("abcd"));
//         assertThrows(RuntimeException.class, () -> limited.convert("abcde"));
//     }

//     @Test
//     void delegateThrowsRuntimeExceptionDuringMaximumParsing() {
//         RuntimeExceptionThrowingConverter bad = new RuntimeExceptionThrowingConverter();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> Converters.maximumValueStringConverter(bad, "any", true));
//         assertEquals("forced", ex.getMessage());
//     }

//     @Test
//     void delegateReturnsNullMaximumLeadsToNPEOnConversion() {
//         Converter<String> limited = Converters.maximumValueStringConverter(new NullReturningConverter(), "nullMax", true);
//         // The creation succeeds because the delegate returns null (no NPE yet)
//         // The first actual conversion will trigger a NPE when the internal
//         // comparison tries to use the null maximum.
//         assertThrows(NullPointerException.class, () -> limited.convert("any"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void doubleNaNMaximumRejectsAll() {
//         Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, "NaN", true);
//         // Any value (including NaN itself) should be considered out of range
//         assertThrows(RuntimeException.class, () -> limited.convert("0"));
//         assertThrows(RuntimeException.class, () -> limited.convert("NaN"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void booleanMaximumFalseInclusive() {
//         Converter<Boolean> limited = Converters.maximumValueStringConverter(Converters.BOOLEAN_CONVERTER, "false", true);
//         assertFalse(limited.convert("false"));
//         assertThrows(RuntimeException.class, () -> limited.convert("true"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void fileConverterComparisonFailure() {
//         Converter<File> limited = Converters.maximumValueStringConverter(Converters.FILE_CONVERTER, "/tmp/maxFile.txt", true);
//         // The conversion itself works, but the range‑check requires Comparable,
//         // which File does not implement → expect a RuntimeException (ClassCastException wrapped)
//         assertThrows(RuntimeException.class, () -> limited.convert("/tmp/other.txt"));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest
//     @CsvSource({ "5,10,true,5", "10,10,true,10", "11,10,true,exception", "9,10,false,9", "10,10,false,exception", "11,10,false,exception" })
//     void integerMaximumParameterized(String input, String max, boolean inclusive, String expected) {
//         Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, max, inclusive);
//         if ("exception".equals(expected)) {
//             assertThrows(RuntimeException.class, () -> limited.convert(input));
//         } else {
//             assertEquals(Integer.valueOf(expected), limited.convert(input));
//         }
//     }
}