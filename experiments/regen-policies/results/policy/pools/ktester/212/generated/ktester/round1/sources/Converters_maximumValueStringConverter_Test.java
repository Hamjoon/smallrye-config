package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.net.URI;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class Converters_maximumValueStringConverter_Test {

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
     * Verify that the converter returned by {@code maximumValueStringConverter}
     * accepts values up to the maximum (inclusive) and rejects values greater
     * than the maximum.
     */
    @Test
    void maximumValueInclusive() {
        // Use the built‑in integer converter as the delegate
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Build a converter that limits values to a maximum of 10 (inclusive)
        Converter<Integer> limited = Converters.maximumValueStringConverter(delegate, "10", true);
        // Values below the maximum are accepted
        assertEquals(5, limited.convert("5"));
        // The maximum itself is accepted because the limit is inclusive
        assertEquals(10, limited.convert("10"));
        // Values above the maximum must cause an exception (any RuntimeException is acceptable)
        assertThrows(RuntimeException.class, () -> limited.convert("11"));
    }

    /**
     * Verify that the converter returned by {@code maximumValueStringConverter}
     * rejects the maximum value when the {@code inclusive} flag is {@code false}.
     */
    @Test
    void maximumValueExclusive() {
        // Use the built‑in integer converter as the delegate
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Build a converter that limits values to a maximum of 10 (exclusive)
        Converter<Integer> limited = Converters.maximumValueStringConverter(delegate, "10", false);
        // Values below the maximum are accepted
        assertEquals(9, limited.convert("9"));
        // The maximum itself must be rejected because the limit is exclusive
        assertThrows(RuntimeException.class, () -> limited.convert("10"));
        // Values above the maximum are also rejected
        assertThrows(RuntimeException.class, () -> limited.convert("11"));
    }

    /**
     * Verify that the delegate {@link Converter} is used to convert the
     * {@code maximumValue} argument exactly once during the creation of the
     * limiting converter.
     */
    @Test
    void delegateIsInvokedOnlyForMaximum(@Mock Converter<Integer> mockDelegate) {
        // Stub the delegate's convert method for the maximum value
        when(mockDelegate.convert("20")).thenReturn(20);
        // Stub the delegate for a normal value that will be validated later
        when(mockDelegate.convert("15")).thenReturn(15);
        when(mockDelegate.convert("25")).thenReturn(25);
        // Create the limiting converter – the delegate should be called once for the max value
        Converter<Integer> limited = Converters.maximumValueStringConverter(mockDelegate, "20", true);
        verify(mockDelegate, times(1)).convert("20");
        // Normal conversion should delegate to the same mock
        assertEquals(15, limited.convert("15"));
        assertEquals(20, limited.convert("20"));
        // Value exceeding the maximum must still cause an exception after conversion
        assertThrows(RuntimeException.class, () -> limited.convert("25"));
        // Verify that the delegate was used for each value we asked it to convert
        verify(mockDelegate, times(1)).convert("15");
        verify(mockDelegate, times(1)).convert("25");
    }

    /**
     * Verify that the method works with a custom comparator (e.g., reverse order).
     */
    @Test
    void maximumValueWithCustomComparator() {
        // Use the built‑in integer converter
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Reverse order comparator – now the “maximum” is actually the smallest value
        Comparator<Integer> reverse = Comparator.<Integer>reverseOrder();
        // Build a converter that limits values to a maximum of 10 according to the reverse comparator
        // i.e., it will accept values >= 10 (because reverse order makes 10 the "maximum")
        Converter<Integer> limited = Converters.maximumValueStringConverter(reverse, delegate, "10", true);
        // Values greater than or equal to 10 are accepted
        assertEquals(15, limited.convert("15"));
        assertEquals(10, limited.convert("10"));
        // Values less than 10 must be rejected
        assertThrows(RuntimeException.class, () -> limited.convert("9"));
    }

    // -----------------------------------------------------------------
    @Test
    void invalidMaximumValueString_numberFormat() {
        // INTEGER_CONVERTER will throw ConfigMessages.msg.integerExpected(...)
        assertThrows(RuntimeException.class, () -> Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "notANumber", true));
    }

    @Test
    void invalidMaximumValueString_uri() {
        // URI_CONVERTER will throw an IllegalArgumentException for a malformed URI
        assertThrows(RuntimeException.class, () -> Converters.maximumValueStringConverter(Converters.URI_CONVERTER, "ht!tp://bad uri", true));
    }

    // -----------------------------------------------------------------
    @Test
    void nullDelegateThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(null, "10", true));
    }

    // -----------------------------------------------------------------
    @Test
    void nonComparableFileConverterCreation() {
        Converter<File> limited = Converters.maximumValueStringConverter(Converters.FILE_CONVERTER, "/tmp/maxFile.txt", true);
        // The creation itself must not throw
        assertNotNull(limited);
        // Converting any file should result in a ClassCastException because File is not Comparable
        assertThrows(RuntimeException.class, () -> limited.convert("/tmp/other.txt"));
    }

    // -----------------------------------------------------------------
    @Test
    void booleanMaximumInclusiveTrue() {
        Converter<Boolean> limited = Converters.maximumValueStringConverter(Converters.BOOLEAN_CONVERTER, "true", true);
        assertTrue(limited.convert("true"));
        assertFalse(limited.convert("false"));
        // non‑boolean string propagates delegate exception
        assertThrows(RuntimeException.class, () -> limited.convert("maybe"));
    }

    // -----------------------------------------------------------------
    @Test
    void booleanMaximumExclusiveTrue() {
        Converter<Boolean> limited = Converters.maximumValueStringConverter(Converters.BOOLEAN_CONVERTER, "true", false);
        assertFalse(limited.convert("false"));
        assertThrows(RuntimeException.class, () -> limited.convert("true"));
    }

    // -----------------------------------------------------------------
    @Test
    void longMaximumInclusive() {
        Converter<Long> limited = Converters.maximumValueStringConverter(Converters.LONG_CONVERTER, "9223372036854775807", true);
        assertEquals(Long.MAX_VALUE, limited.convert("9223372036854775807"));
        assertEquals(Long.MAX_VALUE - 1, limited.convert("9223372036854775806"));
    }

    @Test
    void longMaximumExclusive() {
        Converter<Long> limited = Converters.maximumValueStringConverter(Converters.LONG_CONVERTER, "9223372036854775807", false);
        assertThrows(RuntimeException.class, () -> limited.convert("9223372036854775807"));
        assertEquals(Long.MAX_VALUE - 1, limited.convert("9223372036854775806"));
    }

    // -----------------------------------------------------------------
    @Test
    void doubleMaximumInclusive() {
        Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, "10.5", true);
        assertEquals(10.5, limited.convert("10.5"));
        assertEquals(10.4, limited.convert("10.4"));
        assertEquals(-3.14, limited.convert("-3.14"));
    }

    @Test
    void doubleMaximumExclusive() {
        Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, "10.5", false);
        assertThrows(RuntimeException.class, () -> limited.convert("10.5"));
        assertEquals(10.4, limited.convert("10.4"));
    }

    // -----------------------------------------------------------------
    @Test
    void whitespaceInMaximumValueString() {
        Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "  20  ", true);
        assertEquals(20, limited.convert("20"));
        assertEquals(19, limited.convert("19"));
        assertEquals(-1, limited.convert("-1"));
    }

    // -----------------------------------------------------------------
    @Test
    void emptyStringMaximumForStringConverter() {
        Converter<String> limited = Converters.maximumValueStringConverter(Converters.STRING_CONVERTER, "", true);
        assertEquals("", limited.convert(""));
        assertThrows(RuntimeException.class, () -> limited.convert("a"));
    }

    // -----------------------------------------------------------------
    @Test
    void nullMaximumValueStringThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, null, true));
    }

    @Test
    void customComparatorStringLengthExclusive() {
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        Converter<String> limited = Converters.maximumValueStringConverter(byLength, new CustomStringLengthConverter(), "abcd", // exclusive -> length < 4
        false);
        assertEquals("abc", limited.convert("abc"));
        assertEquals("", limited.convert(""));
        assertThrows(RuntimeException.class, () -> limited.convert("abcd"));
        assertThrows(RuntimeException.class, () -> limited.convert("abcde"));
    }

    @Test
    void delegateThrowsRuntimeExceptionDuringMaximumParsing() {
        RuntimeExceptionThrowingConverter bad = new RuntimeExceptionThrowingConverter();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> Converters.maximumValueStringConverter(bad, "any", true));
        assertEquals("forced", ex.getMessage());
    }

    @Test
    void delegateReturnsNullMaximumLeadsToNPEOnConversion() {
        Converter<String> limited = Converters.maximumValueStringConverter(new NullReturningConverter(), "nullMax", true);
        // The creation succeeds because the delegate returns null (no NPE yet)
        // The first actual conversion will trigger a NPE when the internal
        // comparison tries to use the null maximum.
        assertThrows(NullPointerException.class, () -> limited.convert("any"));
    }

    // -----------------------------------------------------------------
    @Test
    void doubleNaNMaximumRejectsAll() {
        Converter<Double> limited = Converters.maximumValueStringConverter(Converters.DOUBLE_CONVERTER, "NaN", true);
        // Any value (including NaN itself) should be considered out of range
        assertThrows(RuntimeException.class, () -> limited.convert("0"));
        assertThrows(RuntimeException.class, () -> limited.convert("NaN"));
    }

    // -----------------------------------------------------------------
    @Test
    void booleanMaximumFalseInclusive() {
        Converter<Boolean> limited = Converters.maximumValueStringConverter(Converters.BOOLEAN_CONVERTER, "false", true);
        assertFalse(limited.convert("false"));
        assertThrows(RuntimeException.class, () -> limited.convert("true"));
    }

    // -----------------------------------------------------------------
    @Test
    void fileConverterComparisonFailure() {
        Converter<File> limited = Converters.maximumValueStringConverter(Converters.FILE_CONVERTER, "/tmp/maxFile.txt", true);
        // The conversion itself works, but the range‑check requires Comparable,
        // which File does not implement → expect a RuntimeException (ClassCastException wrapped)
        assertThrows(RuntimeException.class, () -> limited.convert("/tmp/other.txt"));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest
    @CsvSource({ "5,10,true,5", "10,10,true,10", "11,10,true,exception", "9,10,false,9", "10,10,false,exception", "11,10,false,exception" })
    void integerMaximumParameterized(String input, String max, boolean inclusive, String expected) {
        Converter<Integer> limited = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, max, inclusive);
        if ("exception".equals(expected)) {
            assertThrows(RuntimeException.class, () -> limited.convert(input));
        } else {
            assertEquals(Integer.valueOf(expected), limited.convert(input));
        }
    }
}
