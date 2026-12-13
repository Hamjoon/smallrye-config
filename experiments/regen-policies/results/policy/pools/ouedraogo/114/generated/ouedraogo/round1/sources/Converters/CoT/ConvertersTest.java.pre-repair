package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converters.ArrayConverter;
import io.smallrye.config.Converters.CollectionConverter;
import io.smallrye.config.Converters.EmptyValueConverter;
import io.smallrye.config.Converters.OptionalConverter;
import io.smallrye.config.Converters.OptionalIntConverter;
import io.smallrye.config.Converters.OptionalLongConverter;
import io.smallrye.config.Converters.OptionalDoubleConverter;
import io.smallrye.config.Converters.PatternCheckConverter;
import io.smallrye.config.Converters.RangeCheckConverter;
import io.smallrye.config.Converters.TrimmingConverter;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.net.InetAddress;
import java.nio.file.Path;
import java.util.*;
import java.util.function.IntFunction;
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
    // static <T> boolean isOptionalConverter(Converter<T> converter)

    /* ----------------------------------------------------------------------
     *  Helper classes used in tests
     * ---------------------------------------------------------------------- */
    public static class SimpleStringConverter implements Converter<String> {
        public String convert(String value) {
            return value;
        }
    }

    public static class RawConverter implements Converter { // raw (no generic) implementation
        public Object convert(String value) {
            return value;
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for getConverterType
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetConverterTypeValid() {
        Type type = Converters.getConverterType(SimpleStringConverter.class);
        assertEquals(String.class, type);
    }

    @Test
    public void testGetConverterTypeObjectClassReturnsNull() {
        assertNull(Converters.getConverterType(Object.class));
    }

    @Test
    public void testGetConverterTypeNoConverterInterfaceReturnsNull() {
        class NoConverter { }
        assertNull(Converters.getConverterType(NoConverter.class));
    }

    /* ----------------------------------------------------------------------
     *  Tests for newArrayConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewArrayConverterSuccess() {
        Converter<String[]> conv = Converters.newArrayConverter(Converters.STRING_CONVERTER, String[].class);
        String[] result = conv.convert("a,b,c");
        assertArrayEquals(new String[]{"a", "b", "c"}, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverterNotArrayType() {
        // Integer.class is not an array type – should throw IllegalArgumentException from ConfigMessages
        Converters.newArrayConverter(Converters.INTEGER_CONVERTER, Integer.class);
    }

    /* ----------------------------------------------------------------------
     *  Tests for newCollectionConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewCollectionConverterList() {
        Converter<List<String>> conv = Converters.newCollectionConverter(Converters.STRING_CONVERTER, List::new);
        List<String> list = conv.convert("x,y,z");
        assertEquals(Arrays.asList("x", "y", "z"), list);
    }

    @Test
    public void testNewCollectionConverterEmptyInput() {
        Converter<List<String>> conv = Converters.newCollectionConverter(Converters.STRING_CONVERTER, ArrayList::new);
        assertNull(conv.convert(""));
    }

    /* ----------------------------------------------------------------------
     *  Tests for newMapConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewMapConverterSimple() {
        Converter<Map<String, String>> conv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                HashMap::new);
        Map<String, String> map = conv.convert("k1=v1;k2=v2");
        assertEquals(2, map.size());
        assertEquals("v1", map.get("k1"));
        assertEquals("v2", map.get("k2"));
    }

    @Test
    public void testNewMapConverterEscapedCharacters() {
        Converter<Map<String, String>> conv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                HashMap::new);
        // key contains escaped '=', value contains escaped ';'
        Map<String, String> map = conv.convert("k\\=ey=val\\;ue");
        assertEquals(1, map.size());
        assertEquals("val;ue", map.get("k=ey"));
    }

    @Test
    public void testNewMapConverterInvalidFormatThrows() {
        Converter<Map<String, String>> conv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                HashMap::new);
        try {
            conv.convert("invalid-format");
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException e) {
            // expected – message comes from ConfigMessages.msg.valueNotMatchMapFormat
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for newOptionalConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewOptionalConverterEmptyString() {
        Converter<Optional<String>> conv = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        Optional<String> opt = conv.convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testNewOptionalConverterNonEmpty() {
        Converter<Optional<String>> conv = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        Optional<String> opt = conv.convert("hello");
        assertTrue(opt.isPresent());
        assertEquals("hello", opt.get());
    }

    /* ----------------------------------------------------------------------
     *  Tests for newOptionalIntConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testOptionalIntEmpty() {
        Converter<OptionalInt> conv = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        OptionalInt result = conv.convert("");
        assertFalse(result.isPresent());
    }

    @Test
    public void testOptionalIntValid() {
        Converter<OptionalInt> conv = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        OptionalInt result = conv.convert("42");
        assertTrue(result.isPresent());
        assertEquals(42, result.getAsInt());
    }

    @Test(expected = NumberFormatException.class)
    public void testOptionalIntInvalidNumber() {
        Converter<OptionalInt> conv = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        conv.convert("not-a-number");
    }

    /* ----------------------------------------------------------------------
     *  Tests for newOptionalLongConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testOptionalLongEmpty() {
        Converter<OptionalLong> conv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        OptionalLong result = conv.convert("");
        assertFalse(result.isPresent());
    }

    @Test
    public void testOptionalLongValid() {
        Converter<OptionalLong> conv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        OptionalLong result = conv.convert("1234567890123");
        assertTrue(result.isPresent());
        assertEquals(1234567890123L, result.getAsLong());
    }

    @Test(expected = NumberFormatException.class)
    public void testOptionalLongInvalidNumber() {
        Converter<OptionalLong> conv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        conv.convert("abc");
    }

    /* ----------------------------------------------------------------------
     *  Tests for newOptionalDoubleConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testOptionalDoubleEmpty() {
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        OptionalDouble result = conv.convert("");
        assertFalse(result.isPresent());
    }

    @Test
    public void testOptionalDoubleValid() {
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        OptionalDouble result = conv.convert("3.1415");
        assertTrue(result.isPresent());
        assertEquals(3.1415, result.getAsDouble(), 0.00001);
    }

    @Test(expected = NumberFormatException.class)
    public void testOptionalDoubleInvalidNumber() {
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        conv.convert("NaN-foo");
    }

    /* ----------------------------------------------------------------------
     *  Tests for newEmptyValueConverter (with explicit empty value)
     * ---------------------------------------------------------------------- */
    @Test
    public void testEmptyValueConverterReturnsEmptyValue() {
        Converter<String> conv = Converters.newEmptyValueConverter(Converters.STRING_CONVERTER, "EMPTY");
        assertEquals("EMPTY", conv.convert(""));
        assertEquals("test", conv.convert("test"));
    }

    @Test
    public void testEmptyValueConverterNullEmptyValueBehavesLikeDelegate() {
        Converter<String> conv = Converters.newEmptyValueConverter(Converters.STRING_CONVERTER, null);
        assertNull(conv.convert(""));
        assertEquals("foo", conv.convert("foo"));
    }

    /* ----------------------------------------------------------------------
     *  Tests for newTrimmingConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testTrimmingConverterRemovesWhitespace() {
        Converter<String> conv = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        assertEquals("trimmed", conv.convert("  trimmed  "));
    }

    @Test(expected = NullPointerException.class)
    public void testTrimmingConverterNullInputThrows() {
        Converter<String> conv = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        conv.convert(null);
    }

    /* ----------------------------------------------------------------------
     *  Tests for minimumValueConverter (inclusive & exclusive)
     * ---------------------------------------------------------------------- */
    @Test
    public void testMinimumValueInclusivePasses() {
        Converter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        assertEquals(Integer.valueOf(10), conv.convert("10"));
        assertEquals(Integer.valueOf(15), conv.convert("15"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumValueInclusiveFailsBelow() {
        Converter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        conv.convert("9");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumValueExclusiveFailsEqual() {
        Converter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        conv.convert("10");
    }

    /* ----------------------------------------------------------------------
     *  Tests for minimumValueStringConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testMinimumValueStringConverterWorks() {
        Converter<Integer> conv = Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, "5", true);
        assertEquals(Integer.valueOf(7), conv.convert("7"));
    }

    @Test(expected = NumberFormatException.class)
    public void testMinimumValueStringConverterInvalidMinimum() {
        // delegate will throw NumberFormatException while converting the minimum string
        Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, "invalid", true);
    }

    /* ----------------------------------------------------------------------
     *  Tests for maximumValueConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testMaximumValueInclusivePasses() {
        Converter<Integer> conv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 20, true);
        assertEquals(Integer.valueOf(20), conv.convert("20"));
        assertEquals(Integer.valueOf(15), conv.convert("15"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumValueInclusiveFailsAbove() {
        Converter<Integer> conv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 20, true);
        conv.convert("21");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumValueExclusiveFailsEqual() {
        Converter<Integer> conv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 20, false);
        conv.convert("20");
    }

    /* ----------------------------------------------------------------------
     *  Tests for maximumValueStringConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testMaximumValueStringConverterWorks() {
        Converter<Integer> conv = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "30", true);
        assertEquals(Integer.valueOf(25), conv.convert("25"));
    }

    @Test(expected = NumberFormatException.class)
    public void testMaximumValueStringConverterInvalidMaximum() {
        Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "bad", true);
    }

    /* ----------------------------------------------------------------------
     *  Tests for rangeValueConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testRangeValueInclusiveBothPass() {
        Converter<Integer> conv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 5, true, 15, true);
        assertEquals(Integer.valueOf(5), conv.convert("5"));
        assertEquals(Integer.valueOf(10), conv.convert("10"));
        assertEquals(Integer.valueOf(15), conv.convert("15"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueFailsBelow() {
        Converter<Integer> conv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 5, true, 15, true);
        conv.convert("4");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueFailsAbove() {
        Converter<Integer> conv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 5, true, 15, true);
        conv.convert("16");
    }

    /* ----------------------------------------------------------------------
     *  Tests for patternValidatingConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testPatternValidatingConverterMatches() {
        Pattern pattern = Pattern.compile("^\\d{3}$");
        Converter<String> conv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, pattern);
        assertEquals("123", conv.convert("123"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternValidatingConverterMismatch() {
        Pattern pattern = Pattern.compile("^\\d{3}$");
        Converter<String> conv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, pattern);
        conv.convert("12a");
    }

    @Test
    public void testPatternValidatingConverterFromStringPattern() {
        Converter<String> conv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, "^a+b+$");
        assertEquals("aaabbb", conv.convert("aaabbb"));
    }

    @Test(expected = PatternSyntaxException.class)
    public void testPatternValidatingConverterInvalidPatternString() {
        // The factory method should throw PatternSyntaxException when compiling the pattern
        Converters.patternValidatingConverter(Converters.STRING_CONVERTER, "*invalid[");
    }

    /* ----------------------------------------------------------------------
     *  Tests for isOptionalConverter utility method
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsOptionalConverterRecognisesOptionalInt() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
    }

    @Test
    public void testIsOptionalConverterRecognisesOptionalLong() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
    }

    @Test
    public void testIsOptionalConverterRecognisesOptionalDouble() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));
    }

    @Test
    public void testIsOptionalConverterRecognisesCustomOptionalConverter() {
        Converter<Optional<String>> conv = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        assertTrue(Converters.isOptionalConverter(conv));
    }

    @Test
    public void testIsOptionalConverterRejectsNonOptional() {
        assertFalse(Converters.isOptionalConverter(Converters.STRING_CONVERTER));
    }

    /* ----------------------------------------------------------------------
     *  Tests for getImplicitConverter (basic happy path)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetImplicitConverterForEnum() {
        // Define a simple enum for the test
        enum Color { RED, GREEN, BLUE }
        Converter<Color> conv = Converters.getImplicitConverter(Color.class);
        assertNotNull(conv);
        // HyphenateEnumConverter lower‑cases and hyphenates; "red" should map to RED
        assertEquals(Color.RED, conv.convert("red"));
        assertEquals(Color.BLUE, conv.convert("blue"));
    }

    @Test
    public void testGetImplicitConverterForStandardTypeViaStaticMethod() {
        // java.time.Duration has a static of(String) method; however we are limited to
        // classes that exist in the JDK and are reachable without additional imports.
        // java.util.UUID provides a static fromString method, which is covered by
        // Implicit.getConverter logic (valueOf). Test that we obtain a non‑null converter.
        Converter<UUID> uuidConv = Converters.getImplicitConverter(UUID.class);
        assertNotNull(uuidConv);
        UUID uuid = uuidConv.convert("123e4567-e89b-12d3-a456-426655440000");
        assertEquals(UUID.fromString("123e4567-e89b-12d3-a456-426655440000"), uuid);
    }

    @Test
    public void testGetImplicitConverterReturnsNullWhenNoConversionAvailable() {
        class NoImplicit { }
        assertNull(Converters.getImplicitConverter(NoImplicit.class));
    }
}
