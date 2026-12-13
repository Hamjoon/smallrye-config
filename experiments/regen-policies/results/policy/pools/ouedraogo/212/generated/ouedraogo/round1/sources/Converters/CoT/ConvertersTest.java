package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.net.InetAddress;
import java.net.URI;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from Converters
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
     *  Helper classes for tests
     * ---------------------------------------------------------------------- */
    public static class SimpleStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value == null ? null : value.toUpperCase();
        }
    }

    public enum SampleEnum {
        FIRST_VALUE,
        SECOND_VALUE
    }

    /* ----------------------------------------------------------------------
     *  Tests for getConverterType
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetConverterTypeValidConverter() {
        // Using built‑in Boolean converter as a test class
        Type type = Converters.getConverterType(Converters.BOOLEAN_CONVERTER.getClass());
        assertEquals(Boolean.class, type);
    }

    @Test
    public void testGetConverterTypeObjectClassReturnsNull() {
        assertNull(Converters.getConverterType(Object.class));
    }

    @Test
    public void testGetConverterTypeNonConverterReturnsNull() {
        assertNull(Converters.getConverterType(String.class));
    }

    @Test(expected = IllegalStateException.class)
    public void testGetConverterTypeInvalidParameterizedConverter() {
        // Create a converter class with two generic parameters to provoke the exception
        class BadConverter implements Converter<String> {
            // Not parameterized as required – the reflection will find no ParameterizedType with a single argument
        }
        // Force the method to walk up the hierarchy until it reaches Object.class → should throw
        Converters.getConverterType(BadConverter.class);
    }

    /* ----------------------------------------------------------------------
     *  Tests for getImplicitConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetImplicitConverterEnum() {
        Converter<SampleEnum> enumConverter = Converters.getImplicitConverter(SampleEnum.class);
        assertNotNull(enumConverter);
        assertEquals(SampleEnum.FIRST_VALUE, enumConverter.convert("first-value"));
    }

    @Test
    public void testGetImplicitConverterStringViaStaticMethod() {
        // java.net.URI has a static method URI.create(String)
        Converter<URI> uriConverter = Converters.getImplicitConverter(URI.class);
        assertNotNull(uriConverter);
        URI uri = uriConverter.convert("http://example.com");
        assertEquals("http", uri.getScheme());
        assertEquals("example.com", uri.getHost());
    }

    @Test
    public void testGetImplicitConverterWithNoSuitableMethodReturnsNull() {
        // A class with no static factory or suitable constructor
        class NoConverter {
        }
        assertNull(Converters.getImplicitConverter(NoConverter.class));
    }

    /* ----------------------------------------------------------------------
     *  Tests for newCollectionConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewCollectionConverterBasic() {
        Converter<Collection<Integer>> collConv = Converters.newCollectionConverter(
                Converters.INTEGER_CONVERTER,
                size -> new ArrayList<>(size));
        Collection<Integer> result = collConv.convert("1,2,3");
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(result));
    }

    @Test
    public void testNewCollectionConverterEmptyStringReturnsNull() {
        Converter<Collection<Integer>> collConv = Converters.newCollectionConverter(
                Converters.INTEGER_CONVERTER,
                ArrayList::new);
        assertNull(collConv.convert(""));
    }

    /* ----------------------------------------------------------------------
     *  Tests for newArrayConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewArrayConverterBasic() {
        Converter<int[]> arrayConv = Converters.newArrayConverter(Converters.INTEGER_CONVERTER, int[].class);
        int[] arr = arrayConv.convert("4,5,6");
        assertArrayEquals(new int[]{4,5,6}, arr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverterNonArrayTypeThrows() {
        Converters.newArrayConverter(Converters.INTEGER_CONVERTER, String.class);
    }

    /* ----------------------------------------------------------------------
     *  Tests for newMapConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewMapConverterBasic() {
        Converter<Map<String, Integer>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                HashMap::new);
        Map<String, Integer> map = mapConv.convert("a=1;b=2;c=3");
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    public void testNewMapConverterEscapedSeparators() {
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                HashMap::new);
        Map<String, String> map = mapConv.convert("key\\=with\\=equals=val\\;with\\;semicolon;plain=ok");
        assertEquals(2, map.size());
        assertEquals("val;with;semicolon", map.get("key=with=equals"));
        assertEquals("ok", map.get("plain"));
    }

    @Test
    public void testNewMapConverterNullInputReturnsNull() {
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                HashMap::new);
        assertNull(mapConv.convert(null));
    }

    /* ----------------------------------------------------------------------
     *  Tests for newOptionalConverter and related optional converters
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewOptionalConverterWithEmptyStringReturnsEmpty() {
        Converter<Optional<String>> optConv = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        Optional<String> result = optConv.convert("");
        assertTrue(result.isEmpty());
    }

    @Test
    public void testNewOptionalConverterWithValue() {
        Converter<Optional<String>> optConv = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        Optional<String> result = optConv.convert("hello");
        assertTrue(result.isPresent());
        assertEquals("hello", result.get());
    }

    @Test
    public void testNewOptionalIntConverterEmpty() {
        Converter<OptionalInt> optInt = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        assertEquals(OptionalInt.empty(), optInt.convert(""));
    }

    @Test
    public void testNewOptionalIntConverterValue() {
        Converter<OptionalInt> optInt = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        assertEquals(OptionalInt.of(42), optInt.convert("42"));
    }

    @Test
    public void testNewOptionalLongConverterEmpty() {
        Converter<OptionalLong> optLong = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        assertEquals(OptionalLong.empty(), optLong.convert(""));
    }

    @Test
    public void testNewOptionalLongConverterValue() {
        Converter<OptionalLong> optLong = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        assertEquals(OptionalLong.of(123L), optLong.convert("123"));
    }

    @Test
    public void testNewOptionalDoubleConverterEmpty() {
        Converter<OptionalDouble> optDouble = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        assertEquals(OptionalDouble.empty(), optDouble.convert(""));
    }

    @Test
    public void testNewOptionalDoubleConverterValue() {
        Converter<OptionalDouble> optDouble = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        assertEquals(OptionalDouble.of(3.14), optDouble.convert("3.14"));
    }

    /* ----------------------------------------------------------------------
     *  Tests for newEmptyValueConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewEmptyValueConverterReturnsEmptyValueOnEmptyString() {
        Converter<String> emptyConv = Converters.newEmptyValueConverter(Converters.STRING_CONVERTER, "DEFAULT");
        assertEquals("DEFAULT", emptyConv.convert(""));
    }

    @Test
    public void testNewEmptyValueConverterPassesThroughNonEmpty() {
        Converter<String> emptyConv = Converters.newEmptyValueConverter(Converters.STRING_CONVERTER, "DEFAULT");
        assertEquals("value", emptyConv.convert("value"));
    }

    @Test
    public void testNewEmptyValueConverterNullEmptyValueBehavesLikeDelegate() {
        Converter<String> conv = Converters.newEmptyValueConverter(Converters.STRING_CONVERTER);
        assertEquals("foo", conv.convert("foo"));
        assertNull(conv.convert(""));
    }

    /* ----------------------------------------------------------------------
     *  Tests for newTrimmingConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewTrimmingConverterTrimsInput() {
        Converter<String> trimConv = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        assertEquals("trimmed", trimConv.convert("  trimmed  "));
    }

    @Test(expected = NullPointerException.class)
    public void testNewTrimmingConverterNullInputThrows() {
        Converter<String> trimConv = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        trimConv.convert(null);
    }

    /* ----------------------------------------------------------------------
     *  Tests for minimum/maximum/range value converters
     * ---------------------------------------------------------------------- */
    @Test
    public void testMinimumValueConverterInclusivePasses() {
        Converter<Integer> minConv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        assertEquals(Integer.valueOf(10), minConv.convert("10"));
        assertEquals(Integer.valueOf(15), minConv.convert("15"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumValueConverterExclusiveFails() {
        Converter<Integer> minConv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        minConv.convert("10"); // should fail because exclusive
    }

    @Test
    public void testMaximumValueConverterInclusivePasses() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 20, true);
        assertEquals(Integer.valueOf(20), maxConv.convert("20"));
        assertEquals(Integer.valueOf(5), maxConv.convert("5"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumValueConverterExclusiveFails() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 20, false);
        maxConv.convert("20"); // exclusive, should fail
    }

    @Test
    public void testRangeValueConverterBothBoundsInclusive() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER,
                5, true, 15, true);
        assertEquals(Integer.valueOf(5), rangeConv.convert("5"));
        assertEquals(Integer.valueOf(15), rangeConv.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConv.convert("10"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverterBelowMinimumFails() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER,
                5, true, 15, true);
        rangeConv.convert("4");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverterAboveMaximumFails() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER,
                5, true, 15, true);
        rangeConv.convert("16");
    }

    @Test
    public void testMinimumValueStringConverterUsesDelegateConversion() {
        Converter<Integer> minStrConv = Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER,
                "30", true);
        assertEquals(Integer.valueOf(30), minStrConv.convert("30"));
        assertEquals(Integer.valueOf(31), minStrConv.convert("31"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumValueStringConverterInvalidValueFails() {
        Converter<Integer> maxStrConv = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER,
                "invalid", true);
        // The delegate conversion of "invalid" throws NumberFormatException wrapped as IllegalArgumentException
        maxStrConv.convert("10");
    }

    /* ----------------------------------------------------------------------
     *  Tests for patternValidatingConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testPatternValidatingConverterMatches() {
        Pattern pattern = Pattern.compile("\\d{4}");
        Converter<String> patConv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, pattern);
        assertEquals("1234", patConv.convert("1234"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternValidatingConverterNoMatch() {
        Pattern pattern = Pattern.compile("\\d{4}");
        Converter<String> patConv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, pattern);
        patConv.convert("12AB");
    }

    @Test(expected = PatternSyntaxException.class)
    public void testPatternValidatingConverterInvalidRegexThrows() {
        Converters.patternValidatingConverter(Converters.STRING_CONVERTER, "[unclosed");
    }

    /* ----------------------------------------------------------------------
     *  Tests for isOptionalConverter (package‑private static)
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsOptionalConverterRecognisesOptionalConverters() {
        // Using known optional converters
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));

        // Using a regular converter should be false
        assertFalse(Converters.isOptionalConverter(Converters.STRING_CONVERTER));
    }

    /* ----------------------------------------------------------------------
     *  Tests for internal RangeCheckConverter directly (edge cases)
     * ---------------------------------------------------------------------- */
    @Test
    public void testRangeCheckConverterNullResultPassesThrough() {
        // Create a delegate that returns null irrespective of input
        Converter<String> nullDelegate = value -> null;
        Converters.RangeCheckConverter<String> rangeConv =
                new Converters.RangeCheckConverter<>(Comparator.naturalOrder(), nullDelegate,
                        "a", true, "z", true);
        assertNull(rangeConv.convert("any"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeCheckConverterLessThanMinimumThrows() {
        Converters.RangeCheckConverter<Integer> rangeConv =
                new Converters.RangeCheckConverter<>(Comparator.naturalOrder(),
                        Converters.INTEGER_CONVERTER, 10, true, null, false);
        rangeConv.convert("5");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeCheckConverterGreaterThanMaximumThrows() {
        Converters.RangeCheckConverter<Integer> rangeConv =
                new Converters.RangeCheckConverter<>(Comparator.naturalOrder(),
                        Converters.INTEGER_CONVERTER, null, false, 20, true);
        rangeConv.convert("25");
    }

    /* ----------------------------------------------------------------------
     *  Tests for ArrayConverter copyArray handling of primitive arrays
     * ---------------------------------------------------------------------- */
    @Test
    public void testArrayConverterTrimsTrailingEmptyItems() {
        Converter<int[]> intArrayConv = Converters.newArrayConverter(Converters.INTEGER_CONVERTER, int[].class);
        int[] result = intArrayConv.convert("1,,2,");
        // The empty items are ignored, resulting size should be 2
        assertArrayEquals(new int[]{1,2}, result);
    }

    /* ----------------------------------------------------------------------
     *  Tests for CollectionConverter handling of empty strings and null items
     * ---------------------------------------------------------------------- */
    @Test
    public void testCollectionConverterIgnoresEmptyItems() {
        Converter<List<Integer>> collConv = Converters.newCollectionConverter(
                Converters.INTEGER_CONVERTER,
                ArrayList::new);
        List<Integer> list = collConv.convert("1,,2,");
        assertEquals(Arrays.asList(1,2), list);
    }

    /* ----------------------------------------------------------------------
     *  Tests for MapConverter handling of null values and escaped characters
     * ---------------------------------------------------------------------- */
    @Test
    public void testMapConverterHandlesEscapedEqualsAndSemicolons() {
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                HashMap::new);
        Map<String, String> map = mapConv.convert("k\\=ey=val\\;ue;plain=ok");
        assertEquals(2, map.size());
        assertEquals("val;ue", map.get("k=ey"));
        assertEquals("ok", map.get("plain"));
    }

    /* ----------------------------------------------------------------------
     *  Tests for newEmptyValueConverter with non‑null empty value
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewEmptyValueConverterWithNonNullEmptyValue() {
        Converter<Integer> conv = Converters.newEmptyValueConverter(Converters.INTEGER_CONVERTER, -1);
        assertEquals(Integer.valueOf(-1), conv.convert(""));
        assertEquals(Integer.valueOf(42), conv.convert("42"));
    }

    /* ----------------------------------------------------------------------
     *  Tests for newTrimmingConverter combined with a delegate that throws on empty after trim
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testTrimmingConverterDelegateReceivesTrimmedValue() {
        // Delegate that throws if the string is empty after trimming
        Converter<String> delegate = value -> {
            if (value.isEmpty()) {
                throw new IllegalArgumentException("empty after trim");
            }
            return value;
        };
        Converter<String> trimConv = Converters.newTrimmingConverter(delegate);
        trimConv.convert("   "); // becomes empty after trim -> delegate throws
    }
}
