package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.util.*;
import java.util.function.IntFunction;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    /* ----------------------------------------------------------------------
     *  Public method list (extracted from Converters)
     * ----------------------------------------------------------------------
     *
     * public static Type getConverterType(Class<?> clazz)
     * public static <T> Converter<T> getImplicitConverter(Class<? extends T> type)
     * public static <T, C extends Collection<T>> Converter<C> newCollectionConverter(
     *          Converter<? extends T> itemConverter, IntFunction<C> collectionFactory)
     * public static <A, T> Converter<A> newArrayConverter(
     *          Converter<? extends T> itemConverter, Class<A> arrayType)
     * public static <K, V> Converter<Map<K, V>> newMapConverter(
     *          Converter<? extends K> keyConverter,
     *          Converter<? extends V> valueConverter,
     *          IntFunction<Map<K, V>> mapFactory)
     * public static <T> Converter<Optional<T>> newOptionalConverter(
     *          Converter<? extends T> delegateConverter)
     * public static Converter<OptionalInt> newOptionalIntConverter(
     *          Converter<Integer> delegateConverter)
     * public static Converter<OptionalLong> newOptionalLongConverter(
     *          Converter<Long> delegateConverter)
     * public static Converter<OptionalDouble> newOptionalDoubleConverter(
     *          Converter<Double> delegateConverter)
     * public static <T> Converter<T> newEmptyValueConverter(
     *          Converter<T> delegateConverter, T emptyValue)
     * public static <T> Converter<T> newEmptyValueConverter(
     *          Converter<T> delegateConverter)
     * public static <T> Converter<T> newTrimmingConverter(
     *          Converter<T> delegateConverter)
     * public static <T extends Comparable<T>> Converter<T> minimumValueConverter(
     *          Converter<? extends T> delegate, T minimumValue, boolean inclusive)
     * public static <T> Converter<T> minimumValueConverter(
     *          Comparator<? super T> comparator,
     *          Converter<? extends T> delegate,
     *          T minimumValue,
     *          boolean inclusive)
     * public static <T extends Comparable<T>> Converter<T> minimumValueStringConverter(
     *          Converter<? extends T> delegate,
     *          String minimumValue,
     *          boolean inclusive)
     * public static <T> Converter<T> minimumValueStringConverter(
     *          Comparator<? super T> comparator,
     *          Converter<? extends T> delegate,
     *          String minimumValue,
     *          boolean inclusive)
     * public static <T extends Comparable<T>> Converter<T> maximumValueConverter(
     *          Converter<? extends T> delegate, T maximumValue, boolean inclusive)
     * public static <T> Converter<T> maximumValueConverter(
     *          Comparator<? super T> comparator,
     *          Converter<? extends T> delegate,
     *          T maximumValue,
     *          boolean inclusive)
     * public static <T extends Comparable<T>> Converter<T> maximumValueStringConverter(
     *          Converter<? extends T> delegate,
     *          String maximumValue,
     *          boolean inclusive)
     * public static <T> Converter<T> maximumValueStringConverter(
     *          Comparator<? super T> comparator,
     *          Converter<? extends T> delegate,
     *          String maximumValue,
     *          boolean inclusive)
     * public static <T extends Comparable<T>> Converter<T> rangeValueConverter(
     *          Converter<? extends T> delegate,
     *          T minimumValue,
     *          boolean minInclusive,
     *          T maximumValue,
     *          boolean maxInclusive)
     * public static <T> Converter<T> rangeValueConverter(
     *          Comparator<? super T> comparator,
     *          Converter<? extends T> delegate,
     *          T minimumValue,
     *          boolean minInclusive,
     *          T maximumValue,
     *          boolean maxInclusive)
     * public static <T extends Comparable<T>> Converter<T> rangeValueStringConverter(
     *          Converter<? extends T> delegate,
     *          String minimumValue,
     *          boolean minInclusive,
     *          String maximumValue,
     *          boolean maxInclusive)
     * public static <T> Converter<T> rangeValueStringConverter(
     *          Comparator<? super T> comparator,
     *          Converter<? extends T> delegate,
     *          String minimumValue,
     *          boolean minInclusive,
     *          String maximumValue,
     *          boolean maxInclusive)
     * public static <T> Converter<T> patternValidatingConverter(
     *          Converter<? extends T> delegate,
     *          Pattern pattern)
     * public static <T> Converter<T> patternValidatingConverter(
     *          Converter<? extends T> delegate,
     *          String pattern)
     * static <T> boolean isOptionalConverter(Converter<T> converter)
     */

    /* ----------------------------------------------------------------------
     *  Helper converters used throughout the tests
     * ---------------------------------------------------------------------- */
    private static final Converter<String> STRING = Converters.STRING_CONVERTER;
    private static final Converter<Integer> INTEGER = Converters.INTEGER_CONVERTER;
    private static final Converter<Long> LONG = Converters.LONG_CONVERTER;
    private static final Converter<Double> DOUBLE = Converters.DOUBLE_CONVERTER;
    private static final Converter<Boolean> BOOLEAN = Converters.BOOLEAN_CONVERTER;
    private static final Converter<OptionalInt> OPTIONAL_INT = Converters.OPTIONAL_INT_CONVERTER;
    private static final Converter<OptionalLong> OPTIONAL_LONG = Converters.OPTIONAL_LONG_CONVERTER;
    private static final Converter<OptionalDouble> OPTIONAL_DOUBLE = Converters.OPTIONAL_DOUBLE_CONVERTER;

    /* ----------------------------------------------------------------------
     *  Tests for getConverterType
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetConverterType_validConverter() {
        Type t = Converters.getConverterType(MyStringConverter.class);
        assertTrue(t instanceof Class);
        assertEquals(String.class, t);
    }

    @Test
    public void testGetConverterType_notAConverter_returnsNull() {
        assertNull(Converters.getConverterType(Object.class));
    }

    @Test(expected = IllegalStateException.class)
    public void testGetConverterType_invalidGeneric_throws() {
        // Implements Converter with two type arguments – illegal for the spec
        Converters.getConverterType(InvalidGenericConverter.class);
    }

    /* ----------------------------------------------------------------------
     *  Tests for getImplicitConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetImplicitConverter_enum() {
        Converter<DayOfWeek> conv = Converters.getImplicitConverter(DayOfWeek.class);
        assertNotNull(conv);
        assertEquals(DayOfWeek.MONDAY, conv.convert("monday"));
        assertEquals(DayOfWeek.TUESDAY, conv.convert("tuesday"));
    }

    @Test
    public void testGetImplicitConverter_noImplicit_returnsNull() {
        assertNull(Converters.getImplicitConverter(UUID.class)); // UUID already has a built‑in, not implicit
    }

    /* ----------------------------------------------------------------------
     *  Tests for newCollectionConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewCollectionConverter_basic() {
        Converter<Collection<Integer>> collConv = Converters.newCollectionConverter(
                INTEGER,
                size -> new ArrayList<>(size));
        Collection<Integer> result = collConv.convert("1,2,3");
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(result));
    }

    @Test
    public void testNewCollectionConverter_emptyString_returnsNull() {
        Converter<Collection<Integer>> collConv = Converters.newCollectionConverter(
                INTEGER,
                ArrayList::new);
        assertNull(collConv.convert(""));
    }

    /* ----------------------------------------------------------------------
     *  Tests for newArrayConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewArrayConverter_basic() {
        Converter<Integer[]> arrConv = Converters.newArrayConverter(INTEGER, Integer[].class);
        Integer[] arr = arrConv.convert("4,5");
        assertArrayEquals(new Integer[]{4, 5}, arr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverter_notArrayClass_throws() {
        Converters.newArrayConverter(INTEGER, String.class);
    }

    @Test
    public void testNewArrayConverter_emptyString_returnsNull() {
        Converter<Integer[]> arrConv = Converters.newArrayConverter(INTEGER, Integer[].class);
        assertNull(arrConv.convert(""));
    }

    /* ----------------------------------------------------------------------
     *  Tests for newMapConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewMapConverter_basic() {
        Converter<Map<String, Integer>> mapConv = Converters.newMapConverter(
                STRING,
                INTEGER,
                HashMap::new);
        Map<String, Integer> map = mapConv.convert("a=10;b=20");
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(10), map.get("a"));
        assertEquals(Integer.valueOf(20), map.get("b"));
    }

    @Test
    public void testNewMapConverter_escapedSeparators() {
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(
                STRING,
                STRING,
                HashMap::new);
        Map<String, String> map = mapConv.convert("k\\=ey=val\\;ue;foo=bar");
        assertEquals(2, map.size());
        assertEquals("val;ue", map.get("k=ey"));
        assertEquals("bar", map.get("foo"));
    }

    @Test
    public void testNewMapConverter_nullInput_returnsNull() {
        Converter<Map<String, Integer>> mapConv = Converters.newMapConverter(
                STRING,
                INTEGER,
                HashMap::new);
        assertNull(mapConv.convert(null));
    }

    /* ----------------------------------------------------------------------
     *  Tests for newOptionalConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewOptionalConverter_presentValue() {
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(INTEGER);
        Optional<Integer> opt = optConv.convert("42");
        assertTrue(opt.isPresent());
        assertEquals(Integer.valueOf(42), opt.get());
    }

    @Test
    public void testNewOptionalConverter_emptyString_returnsEmpty() {
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(INTEGER);
        Optional<Integer> opt = optConv.convert("");
        assertFalse(opt.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for newOptionalInt/Long/Double converters
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewOptionalIntConverter() {
        OptionalInt opt = OPTIONAL_INT.convert("7");
        assertTrue(opt.isPresent());
        assertEquals(7, opt.getAsInt());

        assertFalse(OPTIONAL_INT.convert("").isPresent());
    }

    @Test
    public void testNewOptionalLongConverter() {
        OptionalLong opt = OPTIONAL_LONG.convert("123456789");
        assertTrue(opt.isPresent());
        assertEquals(123456789L, opt.getAsLong());

        assertFalse(OPTIONAL_LONG.convert("").isPresent());
    }

    @Test
    public void testNewOptionalDoubleConverter() {
        OptionalDouble opt = OPTIONAL_DOUBLE.convert("3.14");
        assertTrue(opt.isPresent());
        assertEquals(3.14, opt.getAsDouble(), 0.00001);

        assertFalse(OPTIONAL_DOUBLE.convert("").isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for newEmptyValueConverter (both overloads)
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewEmptyValueConverter_withCustomEmpty() {
        Converter<String> emptyConv = Converters.newEmptyValueConverter(STRING, "DEFAULT");
        assertEquals("DEFAULT", emptyConv.convert(""));
        assertEquals("foo", emptyConv.convert("foo"));
    }

    @Test
    public void testNewEmptyValueConverter_withoutEmptyValue_returnsDelegate() {
        Converter<String> conv = Converters.newEmptyValueConverter(STRING);
        assertEquals("bar", conv.convert("bar"));
        assertEquals("", conv.convert("")); // delegate returns empty string unchanged
    }

    /* ----------------------------------------------------------------------
     *  Tests for newTrimmingConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewTrimmingConverter_trimsInput() {
        Converter<String> trimConv = Converters.newTrimmingConverter(STRING);
        assertEquals("spaced", trimConv.convert("  spaced  "));
    }

    @Test(expected = NullPointerException.class)
    public void testNewTrimmingConverter_nullInput_throws() {
        Converters.newTrimmingConverter(STRING).convert(null);
    }

    /* ----------------------------------------------------------------------
     *  Tests for minimumValueConverter (both overloads) and string variant
     * ---------------------------------------------------------------------- */
    @Test
    public void testMinimumValueConverter_exclusive() {
        Converter<Integer> minConv = Converters.minimumValueConverter(INTEGER, 10, false);
        assertEquals(Integer.valueOf(11), minConv.convert("11"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumValueConverter_exclusiveTooSmall() {
        Converter<Integer> minConv = Converters.minimumValueConverter(INTEGER, 10, false);
        minConv.convert("9");
    }

    @Test
    public void testMinimumValueConverter_inclusiveEqualAllowed() {
        Converter<Integer> minConv = Converters.minimumValueConverter(INTEGER, 10, true);
        assertEquals(Integer.valueOf(10), minConv.convert("10"));
    }

    @Test
    public void testMinimumValueStringConverter() {
        Converter<Integer> minConv = Converters.minimumValueStringConverter(INTEGER, "5", true);
        assertEquals(Integer.valueOf(5), minConv.convert("5"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumValueStringConverter_invalidString() {
        Converter<Integer> minConv = Converters.minimumValueStringConverter(INTEGER, "not-an-int", true);
        // The exception is thrown during construction because delegate.convert(minimumValue) fails
        minConv.convert("10");
    }

    /* ----------------------------------------------------------------------
     *  Tests for maximumValueConverter (both overloads) and string variant
     * ---------------------------------------------------------------------- */
    @Test
    public void testMaximumValueConverter_exclusive() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(INTEGER, 20, false);
        assertEquals(Integer.valueOf(19), maxConv.convert("19"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumValueConverter_exclusiveTooLarge() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(INTEGER, 20, false);
        maxConv.convert("20");
    }

    @Test
    public void testMaximumValueConverter_inclusiveEqualAllowed() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(INTEGER, 20, true);
        assertEquals(Integer.valueOf(20), maxConv.convert("20"));
    }

    @Test
    public void testMaximumValueStringConverter() {
        Converter<Integer> maxConv = Converters.maximumValueStringConverter(INTEGER, "15", true);
        assertEquals(Integer.valueOf(15), maxConv.convert("15"));
    }

    /* ----------------------------------------------------------------------
     *  Tests for rangeValueConverter (both overloads) and string variant
     * ---------------------------------------------------------------------- */
    @Test
    public void testRangeValueConverter_insideRange() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(INTEGER, 5, true, 10, true);
        assertEquals(Integer.valueOf(7), rangeConv.convert("7"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverter_belowMinimum() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(INTEGER, 5, true, 10, true);
        rangeConv.convert("4");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverter_aboveMaximum() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(INTEGER, 5, true, 10, true);
        rangeConv.convert("11");
    }

    @Test
    public void testRangeValueStringConverter() {
        Converter<Integer> rangeConv = Converters.rangeValueStringConverter(INTEGER, "3", true, "8", true);
        assertEquals(Integer.valueOf(5), rangeConv.convert("5"));
    }

    /* ----------------------------------------------------------------------
     *  Tests for patternValidatingConverter (both overloads)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPatternValidatingConverter_match() {
        Converter<String> patConv = Converters.patternValidatingConverter(STRING, Pattern.compile("\\d{3}"));
        assertEquals("123", patConv.convert("123"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternValidatingConverter_noMatch() {
        Converter<String> patConv = Converters.patternValidatingConverter(STRING, Pattern.compile("\\d{3}"));
        patConv.convert("12a");
    }

    @Test
    public void testPatternValidatingConverter_stringPattern() {
        Converter<String> patConv = Converters.patternValidatingConverter(STRING, "\\w+");
        assertEquals("abcXYZ", patConv.convert("abcXYZ"));
    }

    @Test(expected = PatternSyntaxException.class)
    public void testPatternValidatingConverter_invalidPatternString() {
        Converters.patternValidatingConverter(STRING, "[unclosed");
    }

    /* ----------------------------------------------------------------------
     *  Tests for isOptionalConverter utility method
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsOptionalConverter_builtinOptional() {
        assertTrue(Converters.isOptionalConverter(Converters.newOptionalConverter(INTEGER)));
        assertTrue(Converters.isOptionalConverter(OPTIONAL_INT));
        assertTrue(Converters.isOptionalConverter(OPTIONAL_LONG));
        assertTrue(Converters.isOptionalConverter(OPTIONAL_DOUBLE));
    }

    @Test
    public void testIsOptionalConverter_nonOptional() {
        assertFalse(Converters.isOptionalConverter(INTEGER));
        assertFalse(Converters.isOptionalConverter(STRING));
    }

    /* ----------------------------------------------------------------------
     *  Helper classes used for specific edge‑case tests
     * ---------------------------------------------------------------------- */
    public static class MyStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Invalid generic: implements Converter with two type arguments (raw type would not be ParameterizedType)
    public static class InvalidGenericConverter implements Converter<String>, Converter<Integer> {
        @Override public String convert(String value) { return value; }
        @Override public Integer convert(Integer value) { return value; }
    }

    enum DayOfWeek { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }
}
