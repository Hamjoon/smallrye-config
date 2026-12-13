package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converters.*;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.net.InetAddress;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures (extracted from Converters)
     * ---------------------------------------------------------------------- */
    // public static Type getConverterType(Class<?> clazz)
    // public static <T> Converter<T> getImplicitConverter(Class<? extends T> type)
    // public static <T, C extends Collection<T>> Converter<C> newCollectionConverter(Converter<? extends T> itemConverter,
    //        IntFunction<C> collectionFactory)
    // public static <A, T> Converter<A> newArrayConverter(Converter<? extends T> itemConverter, Class<A> arrayType)
    // public static <K, V> Converter<Map<K, V>> newMapConverter(Converter<? extends K> keyConverter,
    //        Converter<? extends V> valueConverter, IntFunction<Map<K, V>> mapFactory)
    // public static <T> Converter<Optional<T>> newOptionalConverter(Converter<? extends T> delegateConverter)
    // public static Converter<OptionalInt> newOptionalIntConverter(Converter<Integer> delegateConverter)
    // public static Converter<OptionalLong> newOptionalLongConverter(Converter<Long> delegateConverter)
    // public static Converter<OptionalDouble> newOptionalDoubleConverter(Converter<Double> delegateConverter)
    // public static <T> Converter<T> newEmptyValueConverter(Converter<T> delegateConverter, T emptyValue)
    // public static <T> Converter<T> newEmptyValueConverter(Converter<T> delegateConverter)
    // public static <T> Converter<T> newTrimmingConverter(Converter<T> delegateConverter)
    // public static <T extends Comparable<T>> Converter<T> minimumValueConverter(Converter<? extends T> delegate,
    //        T minimumValue, boolean inclusive)
    // public static <T> Converter<T> minimumValueConverter(Comparator<? super T> comparator,
    //        Converter<? extends T> delegate, T minimumValue, boolean inclusive)
    // public static <T extends Comparable<T>> Converter<T> minimumValueStringConverter(Converter<? extends T> delegate,
    //        String minimumValue, boolean inclusive)
    // public static <T> Converter<T> minimumValueStringConverter(Comparator<? super T> comparator,
    //        Converter<? extends T> delegate, String minimumValue, boolean inclusive)
    // public static <T extends Comparable<T>> Converter<T> maximumValueConverter(Converter<? extends T> delegate,
    //        T maximumValue, boolean inclusive)
    // public static <T> Converter<T> maximumValueConverter(Comparator<? super T> comparator,
    //        Converter<? extends T> delegate, T maximumValue, boolean inclusive)
    // public static <T extends Comparable<T>> Converter<T> maximumValueStringConverter(Converter<? extends T> delegate,
    //        String maximumValue, boolean inclusive)
    // public static <T> Converter<T> maximumValueStringConverter(Comparator<? super T> comparator,
    //        Converter<? extends T> delegate, String maximumValue, boolean inclusive)
    // public static <T extends Comparable<T>> Converter<T> rangeValueConverter(Converter<? extends T> delegate,
    //        T minimumValue, boolean minInclusive, T maximumValue, boolean maxInclusive)
    // public static <T> Converter<T> rangeValueConverter(Comparator<? super T> comparator,
    //        Converter<? extends T> delegate, T minimumValue, boolean minInclusive,
    //        T maximumValue, boolean maxInclusive)
    // public static <T extends Comparable<T>> Converter<T> rangeValueStringConverter(Converter<? extends T> delegate,
    //        String minimumValue, boolean minInclusive, String maximumValue, boolean maxInclusive)
    // public static <T> Converter<T> rangeValueStringConverter(Comparator<? super T> comparator,
    //        Converter<? extends T> delegate, String minimumValue, boolean minInclusive,
    //        String maximumValue, boolean maxInclusive)
    // public static <T> Converter<T> patternValidatingConverter(Converter<? extends T> delegate, Pattern pattern)
    // public static <T> Converter<T> patternValidatingConverter(Converter<? extends T> delegate, String pattern)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetConverterTypeValid() {
        // a simple class implementing Converter<String>
        class StringConv implements Converter<String> {
            public String convert(String value) { return value; }
        }
        Type type = Converters.getConverterType(StringConv.class);
        assertEquals(String.class, type);
    }

    @Test
    public void testGetConverterTypeObjectReturnsNull() {
        assertNull(Converters.getConverterType(Object.class));
    }

    @Test
    public void testGetConverterTypeNonConverterReturnsNull() {
        class NotAConverter {}
        assertNull(Converters.getConverterType(NotAConverter.class));
    }

    @Test
    public void testGetImplicitConverterReturnsNullForUnknown() {
        // ImplicitConverters is not visible; for a type we know is not implicit we expect null
        assertNull(Converters.getImplicitConverter(String.class));
    }

    @Test
    public void testNewCollectionConverter() {
        Converter<Collection<Integer>> collConv = Converters.newCollectionConverter(
                Converters.INTEGER_CONVERTER,
                size -> new ArrayList<>(size));
        Collection<Integer> result = collConv.convert("10,20,30");
        assertNotNull(result);
        assertEquals(Arrays.asList(10, 20, 30), new ArrayList<>(result));
    }

    @Test
    public void testNewCollectionConverterEmptyStringReturnsNull() {
        Converter<Collection<Integer>> collConv = Converters.newCollectionConverter(
                Converters.INTEGER_CONVERTER,
                size -> new ArrayList<>(size));
        assertNull(collConv.convert(""));
    }

    @Test
    public void testNewArrayConverter() {
        Converter<int[]> arrConv = Converters.newArrayConverter(
                Converters.INTEGER_CONVERTER,
                int[].class);
        int[] arr = arrConv.convert("5,6,7");
        assertArrayEquals(new int[]{5,6,7}, arr);
    }

    @Test
    public void testNewArrayConverterEmptyStringReturnsNull() {
        Converter<int[]> arrConv = Converters.newArrayConverter(
                Converters.INTEGER_CONVERTER,
                int[].class);
        assertNull(arrConv.convert(""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverterWithNonArrayTypeThrows() {
        // String.class is not an array type – should trigger ConfigMessages.msg.notArrayType(...)
        Converters.newArrayConverter(Converters.STRING_CONVERTER, String.class);
    }

    @Test
    public void testNewMapConverter() {
        Converter<Map<String, Integer>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                size -> new LinkedHashMap<>(size));
        Map<String, Integer> map = mapConv.convert("a=1;b=2;c=3");
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));
    }

    @Test
    public void testNewMapConverterNullInputReturnsNull() {
        Converter<Map<String, Integer>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                size -> new HashMap<>(size));
        assertNull(mapConv.convert(null));
    }

    @Test(expected = NoSuchElementException.class)
    public void testNewMapConverterMalformedInputThrows() {
        Converter<Map<String, Integer>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                size -> new HashMap<>(size));
        // missing '=' separator
        mapConv.convert("badEntry");
    }

    @Test
    public void testNewOptionalConverterEmptyStringYieldsEmpty() {
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        Optional<Integer> opt = optConv.convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testNewOptionalConverterValidValue() {
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        Optional<Integer> opt = optConv.convert("42");
        assertTrue(opt.isPresent());
        assertEquals(Integer.valueOf(42), opt.get());
    }

    @Test
    public void testNewOptionalIntConverterEmptyString() {
        Converter<OptionalInt> optConv = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        OptionalInt opt = optConv.convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testNewOptionalIntConverterValid() {
        Converter<OptionalInt> optConv = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        OptionalInt opt = optConv.convert("7");
        assertTrue(opt.isPresent());
        assertEquals(7, opt.getAsInt());
    }

    @Test
    public void testNewOptionalLongConverterEmptyString() {
        Converter<OptionalLong> optConv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        OptionalLong opt = optConv.convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testNewOptionalLongConverterValid() {
        Converter<OptionalLong> optConv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        OptionalLong opt = optConv.convert("123456789");
        assertTrue(opt.isPresent());
        assertEquals(123456789L, opt.getAsLong());
    }

    @Test
    public void testNewOptionalDoubleConverterEmptyString() {
        Converter<OptionalDouble> optConv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        OptionalDouble opt = optConv.convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testNewOptionalDoubleConverterValid() {
        Converter<OptionalDouble> optConv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        OptionalDouble opt = optConv.convert("3.14");
        assertTrue(opt.isPresent());
        assertEquals(3.14, opt.getAsDouble(), 0.00001);
    }

    @Test
    public void testNewEmptyValueConverterWithEmptyValue() {
        Converter<String> emptyConv = Converters.newEmptyValueConverter(Converters.STRING_CONVERTER, "EMPTY");
        assertEquals("EMPTY", emptyConv.convert(""));
        assertEquals("foo", emptyConv.convert("foo"));
    }

    @Test
    public void testNewTrimmingConverter() {
        Converter<String> trimConv = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        assertEquals("abc", trimConv.convert("  abc  "));
    }

    @Test(expected = NullPointerException.class)
    public void testTrimmingConverterNullInputThrows() {
        Converter<String> trimConv = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        trimConv.convert(null);
    }

    @Test
    public void testMinimumValueConverterInclusive() {
        Converter<Integer> minConv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 5, true);
        assertEquals(Integer.valueOf(5), minConv.convert("5"));
        assertEquals(Integer.valueOf(10), minConv.convert("10"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumValueConverterExclusiveViolation() {
        Converter<Integer> minConv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 5, false);
        // 5 is not allowed because exclusive
        minConv.convert("5");
    }

    @Test
    public void testMaximumValueConverterInclusive() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        assertEquals(Integer.valueOf(10), maxConv.convert("10"));
        assertEquals(Integer.valueOf(3), maxConv.convert("3"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumValueConverterExclusiveViolation() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        // 10 is not allowed because exclusive
        maxConv.convert("10");
    }

    @Test
    public void testRangeValueConverterBothInclusive() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(
                Converters.INTEGER_CONVERTER,
                5, true,
                15, true);
        assertEquals(Integer.valueOf(5), rangeConv.convert("5"));
        assertEquals(Integer.valueOf(15), rangeConv.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConv.convert("10"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverterBelowMinimum() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(
                Converters.INTEGER_CONVERTER,
                5, true,
                15, true);
        rangeConv.convert("4");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverterAboveMaximum() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(
                Converters.INTEGER_CONVERTER,
                5, true,
                15, true);
        rangeConv.convert("16");
    }

    @Test
    public void testPatternValidatingConverterMatches() {
        Converter<String> patConv = Converters.patternValidatingConverter(
                Converters.STRING_CONVERTER,
                Pattern.compile("\\d{3}-\\d{2}-\\d{4}"));
        assertEquals("123-45-6789", patConv.convert("123-45-6789"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternValidatingConverterDoesNotMatch() {
        Converter<String> patConv = Converters.patternValidatingConverter(
                Converters.STRING_CONVERTER,
                Pattern.compile("\\d{3}-\\d{2}-\\d{4}"));
        patConv.convert("not-a-ssn");
    }

    @Test
    public void testPatternValidatingConverterWithStringPattern() {
        Converter<String> patConv = Converters.patternValidatingConverter(
                Converters.STRING_CONVERTER,
                "\\w+@\\w+\\.com");
        assertEquals("test@example.com", patConv.convert("test@example.com"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternValidatingConverterWithStringPatternMismatch() {
        Converter<String> patConv = Converters.patternValidatingConverter(
                Converters.STRING_CONVERTER,
                "\\w+@\\w+\\.com");
        patConv.convert("invalid-email");
    }

    @Test
    public void testPatternCheckConverterNullInputReturnsNull() {
        PatternCheckConverter<String> pcc = new PatternCheckConverter<>(Converters.STRING_CONVERTER, Pattern.compile(".*"));
        assertNull(pcc.convert(null));
    }

    @Test
    public void testRangeCheckConverterDelegateReturnsNullPropagatesNull() {
        // Create a dummy delegate that always returns null
        Converter<Integer> nullDelegate = value -> null;
        RangeCheckConverter<Integer> rcc = new RangeCheckConverter<>(Comparator.naturalOrder(), nullDelegate, null, false, null, false);
        assertNull(rcc.convert("any"));
    }

    @Test
    public void testCollectionConverterNullDelegateResultProducesEmptyCollection() {
        // delegate that returns null for any item
        Converter<Integer> nullInt = v -> null;
        Converter<Collection<Integer>> collConv = Converters.newCollectionConverter(nullInt, size -> new ArrayList<>(size));
        assertNull(collConv.convert("1,2,3"));
    }

    @Test
    public void testArrayConverterPartialFillCopiesArray() {
        // delegate that returns null for the second element
        Converter<Integer> delegate = s -> s.equals("2") ? null : Integer.valueOf(s);
        Converter<Integer[]> arrConv = Converters.newArrayConverter(delegate, Integer[].class);
        Integer[] result = arrConv.convert("1,2,3");
        // Expected array length 2 (elements 1 and 3)
        assertArrayEquals(new Integer[]{1, 3}, result);
    }
}
