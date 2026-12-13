package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import java.util.regex.PatternSyntaxException;
import java.nio.file.InvalidPathException;
import java.net.UnknownHostException;
import java.util.regex.Pattern;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class Converters_maximumValueStringConverter_Test {

    static Stream<Arguments> inclusiveIntegerProvider() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        return Stream.of(// normal inclusive case
        Arguments.of(delegate, "10", true, "9", 9), Arguments.of(delegate, "10", true, "10", 10), Arguments.of(delegate, "10", true, "11", IllegalArgumentException.class), // whitespace handling – delegate is a trimming converter
        Arguments.of(delegate, " 10 ", true, "9", 9), Arguments.of(delegate, " 10 ", true, "10", 10), Arguments.of(delegate, " 10 ", true, "11", IllegalArgumentException.class), // Integer.MIN_VALUE inclusive
        Arguments.of(delegate, "-2147483648", true, "-2147483648", -2147483648), Arguments.of(delegate, "-2147483648", true, "-2147483647", IllegalArgumentException.class), // empty string -> conversion error
        Arguments.of(delegate, "", true, "0", RuntimeException.class));
    }

    static Stream<Arguments> exclusiveIntegerProvider() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        return Stream.of(// normal exclusive case
        Arguments.of(delegate, "10", false, "9", 9), Arguments.of(delegate, "10", false, "10", IllegalArgumentException.class), Arguments.of(delegate, "10", false, "11", IllegalArgumentException.class), // whitespace handling
        Arguments.of(delegate, " 10 ", false, "9", 9), Arguments.of(delegate, " 10 ", false, "10", IllegalArgumentException.class), // Integer.MAX_VALUE exclusive
        Arguments.of(delegate, "2147483647", false, "2147483646", 2147483646), Arguments.of(delegate, "2147483647", false, "2147483647", IllegalArgumentException.class));
    }

    static Stream<Arguments> longProvider() {
        Converter<Long> delegate = Converters.LONG_CONVERTER;
        return Stream.of(Arguments.of(delegate, "10000000000", true, "10000000000", 10000000000L), Arguments.of(delegate, "10000000000", true, "10000000001", IllegalArgumentException.class));
    }

    static Stream<Arguments> doubleProvider() {
        Converter<Double> delegate = Converters.DOUBLE_CONVERTER;
        return Stream.of(Arguments.of(delegate, "3.14", true, "3.14", 3.14), Arguments.of(delegate, "3.14", true, "3.1415", IllegalArgumentException.class));
    }

    static Stream<Arguments> uuidProvider() {
        Converter<UUID> delegate = Converters.UUID_CONVERTER;
        return Stream.of(Arguments.of(delegate, "123e4567-e89b-12d3-a456-426655440000", true, "123e4567-e89b-12d3-a456-426655440000", UUID.fromString("123e4567-e89b-12d3-a456-426655440000")), Arguments.of(delegate, "123e4567-e89b-12d3-a456-426655440000", true, "123e4567-e89b-12d3-a456-426655440001", IllegalArgumentException.class));
    }

    /**
     * Verify that a converter created with an inclusive maximum accepts values
     * up to and including the limit.
     */
    @Test
    void inclusiveMaximumAllowsBoundaryValue() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(delegate, "10", true);
        assertEquals(5, maxConverter.convert("5"));
        assertEquals(10, maxConverter.convert("10"));
    }

    /**
     * Verify that a converter created with an inclusive maximum rejects values
     * greater than the limit.
     */
    @Test
    void inclusiveMaximumRejectsAboveLimit() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(delegate, "10", true);
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
    }

    /**
     * Verify that a converter created with an exclusive maximum rejects the
     * boundary value itself.
     */
    @Test
    void exclusiveMaximumRejectsBoundaryValue() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(delegate, "10", false);
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("10"));
        assertEquals(9, maxConverter.convert("9"));
    }

    /**
     * Verify that the method works with a different Comparable type (e.g., Long)
     * and that the conversion of the maximum string is delegated correctly.
     */
    @Test
    void worksWithLongDelegate() {
        Converter<Long> delegate = Converters.LONG_CONVERTER;
        Converter<Long> maxConverter = Converters.maximumValueStringConverter(delegate, "100", true);
        assertEquals(Long.valueOf(42L), maxConverter.convert("42"));
        assertEquals(Long.valueOf(100L), maxConverter.convert("100"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("101"));
    }

    /**
     * Verify that passing a malformed maximum value (that the delegate cannot
     * convert) results in the same exception that the delegate would throw.
     */
    @Test
    void malformedMaximumValuePropagatesException() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(RuntimeException.class, () -> Converters.maximumValueStringConverter(delegate, "notANumber", true));
    }

    /* ---------- Inclusive maximum (Integer) ---------- */
    @ParameterizedTest(name = "[{index}] inclusive max ''{1}'' input=''{3}''")
    @MethodSource("inclusiveIntegerProvider")
    void inclusiveIntegerMaximum(Converter<Integer> delegate, String maxStr, boolean inclusive, String input, Object expected) {
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(delegate, maxStr, inclusive);
        if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exc = (Class<? extends Throwable>) expected;
            assertThrows(exc, () -> maxConverter.convert(input));
        } else {
            assertEquals(expected, maxConverter.convert(input));
        }
    }

    /* ---------- Exclusive maximum (Integer) ---------- */
    @ParameterizedTest(name = "[{index}] exclusive max ''{1}'' input=''{3}''")
    @MethodSource("exclusiveIntegerProvider")
    void exclusiveIntegerMaximum(Converter<Integer> delegate, String maxStr, boolean inclusive, String input, Object expected) {
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(delegate, maxStr, inclusive);
        if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exc = (Class<? extends Throwable>) expected;
            assertThrows(exc, () -> maxConverter.convert(input));
        } else {
            assertEquals(expected, maxConverter.convert(input));
        }
    }

    /* ---------- Long type ---------- */
    @ParameterizedTest(name = "[{index}] Long max ''{1}'' inclusive={2} input=''{3}''")
    @MethodSource("longProvider")
    void longMaximum(Converter<Long> delegate, String maxStr, boolean inclusive, String input, Object expected) {
        Converter<Long> maxConverter = Converters.maximumValueStringConverter(delegate, maxStr, inclusive);
        if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exc = (Class<? extends Throwable>) expected;
            assertThrows(exc, () -> maxConverter.convert(input));
        } else {
            assertEquals(expected, maxConverter.convert(input));
        }
    }

    /* ---------- Double type ---------- */
    @ParameterizedTest(name = "[{index}] Double max ''{1}'' inclusive={2} input=''{3}''")
    @MethodSource("doubleProvider")
    void doubleMaximum(Converter<Double> delegate, String maxStr, boolean inclusive, String input, Object expected) {
        Converter<Double> maxConverter = Converters.maximumValueStringConverter(delegate, maxStr, inclusive);
        if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exc = (Class<? extends Throwable>) expected;
            assertThrows(exc, () -> maxConverter.convert(input));
        } else {
            assertEquals(expected, maxConverter.convert(input));
        }
    }

    /* ---------- UUID type ---------- */
    @ParameterizedTest(name = "[{index}] UUID max ''{1}'' inclusive={2} input=''{3}''")
    @MethodSource("uuidProvider")
    void uuidMaximum(Converter<UUID> delegate, String maxStr, boolean inclusive, String input, Object expected) {
        Converter<UUID> maxConverter = Converters.maximumValueStringConverter(delegate, maxStr, inclusive);
        if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exc = (Class<? extends Throwable>) expected;
            assertThrows(exc, () -> maxConverter.convert(input));
        } else {
            assertEquals(expected, maxConverter.convert(input));
        }
    }

    /* ---------- Boolean type (exclusive) ---------- */
    @Test
    void booleanExclusiveMaximum() {
        Converter<Boolean> delegate = Converters.BOOLEAN_CONVERTER;
        Converter<Boolean> maxConverter = Converters.maximumValueStringConverter(delegate, "true", false);
        assertEquals(Boolean.FALSE, maxConverter.convert("false"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("true"));
    }

    /* ---------- Invalid maximum value string (delegate conversion failure) ---------- */
    @Test
    void invalidMaximumValueStringPropagation() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(RuntimeException.class, () -> Converters.maximumValueStringConverter(delegate, "notANumber", true));
    }

    /* ---------- Null arguments handling ---------- */
    @Test
    void nullDelegateThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(null, "10", true));
    }

    @Test
    void nullMaximumStringThrowsNPE() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(delegate, null, true));
    }

    /* ---------- Character converter (invalid character string) ---------- */
    @Test
    void characterConverterInvalidInput() {
        Converter<Character> delegate = Converters.CHARACTER_CONVERTER;
        assertThrows(RuntimeException.class, () -> Converters.maximumValueStringConverter(delegate, "ab", true));
    }

    /* ---------- Currency converter (unknown code) ---------- */
    @Test
    void currencyConverterInvalidCode() {
        Converter<Currency> delegate = Converters.CURRENCY_CONVERTER;
        // Currency does not implement Comparable, so we need to use the overload that accepts a Comparator.
        Comparator<Currency> comparator = (c1, c2) -> c1.getCurrencyCode().compareTo(c2.getCurrencyCode());
        assertThrows(RuntimeException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "XYZ", true));
    }

    /* ---------- Pattern converter (malformed regex) ---------- */
    @Test
    void patternConverterMalformedRegex() {
        Converter<Pattern> delegate = Converters.PATTERN_CONVERTER;
        // Use the comparator overload to bypass the Comparable bound
        assertThrows(PatternSyntaxException.class, () -> Converters.maximumValueStringConverter((a, b) -> 0, delegate, "[unclosed", true));
    }

    /* ---------- InetAddress converter (unknown host) ---------- */
    @Test
    void inetAddressConverterUnknownHost() {
        Converter<java.net.InetAddress> delegate = Converters.INET_ADDRESS_CONVERTER;
        assertThrows(RuntimeException.class, () -> Converters.maximumValueStringConverter((a, b) -> 0, delegate, "nonexistent.host.invalid", true));
    }

    /* ---------- Class converter (class not found) ---------- */
    @Test
    void classConverterClassNotFound() {
        Converter<Class<?>> delegate = Converters.CLASS_CONVERTER;
        assertThrows(RuntimeException.class, () -> Converters.maximumValueStringConverter((a, b) -> 0, delegate, "com.example.DoesNotExist", true));
    }

    /* ---------- BitSet converter (odd‑length string) ---------- */
    @Test
    void bitSetConverterOddLengthString() {
        Converter<BitSet> delegate = Converters.BITSET_CONVERTER;
        assertThrows(StringIndexOutOfBoundsException.class, () -> Converters.maximumValueStringConverter((a, b) -> 0, delegate, "ABC", true));
    }

    /* ---------- Path converter (invalid path) ---------- */
    @Test
    void pathConverterInvalidPath() {
        Converter<java.nio.file.Path> delegate = Converters.PATH_CONVERTER;
        assertThrows(InvalidPathException.class, () -> Converters.maximumValueStringConverter(delegate, "<>?", true));
    }

    /* ---------- Delegate returns null maximum value ---------- */
    @Test
    void delegateReturnsNullMaximumValue() {
        Converter<String> nullReturning = Converters.newEmptyValueConverter(Converters.STRING_CONVERTER, null);
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(nullReturning, "", true));
    }
}
