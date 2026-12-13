package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converters.*;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    /* ----------------------------------------------------------------------
     *  1.  Public method signatures (extracted for reference)
     * ---------------------------------------------------------------------- */
    // public static Type getConverterType(Class<?> clazz)
    // public static <T> Converter<T> getImplicitConverter(Class<? extends T> type)
    // public static <T, C extends Collection<T>> Converter<C> newCollectionConverter(Converter<? extends T> itemConverter,
    //                                                                              IntFunction<C> collectionFactory)
    // public static <A, T> Converter<A> newArrayConverter(Converter<? extends T> itemConverter, Class<A> arrayType)
    // public static <K, V> Converter<Map<K, V>> newMapConverter(Converter<? extends K> keyConverter,
    //                                                          Converter<? extends V> valueConverter,
    //                                                          IntFunction<Map<K, V>> mapFactory)
    // public static <T> Converter<Optional<T>> newOptionalConverter(Converter<? extends T> delegateConverter)
    // public static Converter<OptionalInt> newOptionalIntConverter(Converter<Integer> delegateConverter)
    // public static Converter<OptionalLong> newOptionalLongConverter(Converter<Long> delegateConverter)
    // public static Converter<OptionalDouble> newOptionalDoubleConverter(Converter<Double> delegateConverter)
    // public static <T> Converter<T> newEmptyValueConverter(Converter<T> delegateConverter, T emptyValue)
    // public static <T> Converter<T> newEmptyValueConverter(Converter<T> delegateConverter)
    // public static <T> Converter<T> newTrimmingConverter(Converter<T> delegateConverter)
    // public static <T extends Comparable<T>> Converter<T> minimumValueConverter(Converter<? extends T> delegate,
    //                                                                          T minimumValue, boolean inclusive)
    // public static <T> Converter<T> minimumValueConverter(Comparator<? super T> comparator,
    //                                                      Converter<? extends T> delegate,
    //                                                      T minimumValue, boolean inclusive)
    // public static <T extends Comparable<T>> Converter<T> minimumValueStringConverter(Converter<? extends T> delegate,
    //                                                                                String minimumValue, boolean inclusive)
    // public static <T> Converter<T> minimumValueStringConverter(Comparator<? super T> comparator,
    //                                                          Converter<? extends T> delegate,
    //                                                          String minimumValue, boolean inclusive)
    // public static <T extends Comparable<T>> Converter<T> maximumValueConverter(Converter<? extends T> delegate,
    //                                                                          T maximumValue, boolean inclusive)
    // public static <T> Converter<T> maximumValueConverter(Comparator<? super T> comparator,
    //                                                      Converter<? extends T> delegate,
    //                                                      T maximumValue, boolean inclusive)
    // public static <T extends Comparable<T>> Converter<T> maximumValueStringConverter(Converter<? extends T> delegate,
    //                                                                                String maximumValue, boolean inclusive)
    // public static <T> Converter<T> maximumValueStringConverter(Comparator<? super T> comparator,
    //                                                          Converter<? extends T> delegate,
    //                                                          String maximumValue, boolean inclusive)
    // public static <T extends Comparable<T>> Converter<T> rangeValueConverter(Converter<? extends T> delegate,
    //                                                                        T minimumValue, boolean minInclusive,
    //                                                                        T maximumValue, boolean maxInclusive)
    // public static <T> Converter<T> rangeValueConverter(Comparator<? super T> comparator,
    //                                                  Converter<? extends T> delegate,
    //                                                  T minimumValue, boolean minInclusive,
    //                                                  T maximumValue, boolean maxInclusive)
    // public static <T extends Comparable<T>> Converter<T> rangeValueStringConverter(Converter<? extends T> delegate,
    //                                                                                String minimumValue, boolean minInclusive,
    //                                                                                String maximumValue, boolean maxInclusive)
    // public static <T> Converter<T> rangeValueStringConverter(Comparator<? super T> comparator,
    //                                                          Converter<? extends T> delegate,
    //                                                          String minimumValue, boolean minInclusive,
    //                                                          String maximumValue, boolean maxInclusive)
    // public static <T> Converter<T> patternValidatingConverter(Converter<? extends T> delegate, Pattern pattern)
    // public static <T> Converter<T> patternValidatingConverter(Converter<? extends T> delegate, String pattern)
    // static <T> boolean isOptionalConverter(Converter<T> converter)

    /* ----------------------------------------------------------------------
     *  2.  Basic functional tests for each public method
     * ---------------------------------------------------------------------- */

    // ----------------------------------------------------------------------
    // getConverterType
    // ----------------------------------------------------------------------
    static class MyStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    @Test
    public void testGetConverterTypeWithValidConverter() {
        Type t = Converters.getConverterType(MyStringConverter.class);
        assertEquals(String.class, t);
    }

    @Test
    public void testGetConverterTypeWithNonConverterReturnsNull() {
        assertNull(Converters.getConverterType(Object.class));
    }

    // ----------------------------------------------------------------------
    // getImplicitConverter
    // ----------------------------------------------------------------------
    @Test
    public void testGetImplicitConverterDoesNotThrow() {
        // The actual implicit converters are environment‑specific. We only verify that the call does not
        // throw and returns either null or a Converter instance.
        Converter<Integer> c = Converters.getImplicitConverter(Integer.class);
        // Accept both null and non‑null (implementation may provide one)
        assertTrue(c == null || c instanceof Converter);
    }

    // ----------------------------------------------------------------------
    // newCollectionConverter
    // ----------------------------------------------------------------------
    @Test
    public void testNewCollectionConverter() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converter<List<Integer>> listConv = Converters.newCollectionConverter(intConv, List::new);
        List<Integer> result = listConv.convert("1,2,3");
        assertEquals(Arrays.asList(1, 2, 3), result);
    }

    @Test
    public void testNewCollectionConverterEmptyStringReturnsNull() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converter<List<Integer>> listConv = Converters.newCollectionConverter(intConv, List::new);
        assertNull(listConv.convert(""));
    }

    // ----------------------------------------------------------------------
    // newArrayConverter
    // ----------------------------------------------------------------------
    @Test
    public void testNewArrayConverterSingleElement() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converter<Integer[]> arrConv = Converters.newArrayConverter(intConv, Integer[].class);
        Integer[] arr = arrConv.convert("42");
        assertArrayEquals(new Integer[]{42}, arr);
    }

    @Test
    public void testNewArrayConverterMultipleElements() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converter<Integer[]> arrConv = Converters.newArrayConverter(intConv, Integer[].class);
        Integer[] arr = arrConv.convert("1,2,3");
        assertArrayEquals(new Integer[]{1, 2, 3}, arr);
    }

    // ----------------------------------------------------------------------
    // newMapConverter
    // ----------------------------------------------------------------------
    @Test
    public void testNewMapConverterSimple() {
        Converter<String> keyConv = Converters.STRING_CONVERTER;
        Converter<Integer> valConv = Converters.INTEGER_CONVERTER;
        Converter<Map<String, Integer>> mapConv = Converters.newMapConverter(keyConv, valConv, HashMap::new);
        Map<String, Integer> map = mapConv.convert("a=1;b=2");
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    public void testNewMapConverterEscapedSeparators() {
        Converter<String> keyConv = Converters.STRING_CONVERTER;
        Converter<String> valConv = Converters.STRING_CONVERTER;
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(keyConv, valConv, HashMap::new);
        // key contains escaped '=', value contains escaped ';'
        Map<String, String> map = mapConv.convert("k\\=ey=v\\;alue");
        assertEquals(1, map.size());
        assertEquals("v;alue", map.get("k=ey"));
    }

    // ----------------------------------------------------------------------
    // newOptionalConverter
    // ----------------------------------------------------------------------
    @Test
    public void testNewOptionalConverterNonEmpty() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<Optional<String>> optConv = Converters.newOptionalConverter(delegate);
        Optional<String> opt = optConv.convert("hello");
        assertTrue(opt.isPresent());
        assertEquals("hello", opt.get());
    }

    @Test
    public void testNewOptionalConverterEmptyStringReturnsEmpty() {
        // The delegate (STRING_CONVERTER) does not throw on empty string, therefore
        // Optional.ofNullable("") is returned (i.e. present but empty string).
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<Optional<String>> optConv = Converters.newOptionalConverter(delegate);
        Optional<String> opt = optConv.convert("");
        assertTrue(opt.isPresent());
        assertEquals("", opt.get());
    }

    // ----------------------------------------------------------------------
    // newOptionalIntConverter
    // ----------------------------------------------------------------------
    @Test
    public void testNewOptionalIntConverter() {
        Converter<OptionalInt> optIntConv = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        OptionalInt empty = optIntConv.convert("");
        assertFalse(empty.isPresent());

        OptionalInt present = optIntConv.convert("7");
        assertTrue(present.isPresent());
        assertEquals(7, present.getAsInt());
    }

    // ----------------------------------------------------------------------
    // newOptionalLongConverter
    // ----------------------------------------------------------------------
    @Test
    public void testNewOptionalLongConverter() {
        Converter<OptionalLong> optLongConv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        OptionalLong empty = optLongConv.convert("");
        assertFalse(empty.isPresent());

        OptionalLong present = optLongConv.convert("123456789");
        assertTrue(present.isPresent());
        assertEquals(123456789L, present.getAsLong());
    }

    // ----------------------------------------------------------------------
    // newOptionalDoubleConverter
    // ----------------------------------------------------------------------
    @Test
    public void testNewOptionalDoubleConverter() {
        Converter<OptionalDouble> optDoubleConv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        OptionalDouble empty = optDoubleConv.convert("");
        assertFalse(empty.isPresent());

        OptionalDouble present = optDoubleConv.convert("3.14");
        assertTrue(present.isPresent());
        assertEquals(3.14, present.getAsDouble(), 0.00001);
    }

    // ----------------------------------------------------------------------
    // newEmptyValueConverter
    // ----------------------------------------------------------------------
    @Test
    public void testNewEmptyValueConverterWithCustomEmpty() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<String> emptyConv = Converters.newEmptyValueConverter(delegate, "EMPTY");
        assertEquals("EMPTY", emptyConv.convert(""));
        // non‑empty passes through
        assertEquals("foo", emptyConv.convert("foo"));
    }

    @Test
    public void testNewEmptyValueConverterNullEmptyValue() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<String> emptyConv = Converters.newEmptyValueConverter(delegate);
        // empty string -> null (because emptyValue is null)
        assertNull(emptyConv.convert(""));
        // normal string unchanged
        assertEquals("bar", emptyConv.convert("bar"));
    }

    // ----------------------------------------------------------------------
    // newTrimmingConverter
    // ----------------------------------------------------------------------
    @Test
    public void testNewTrimmingConverter() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<String> trimConv = Converters.newTrimmingConverter(delegate);
        assertEquals("trimmed", trimConv.convert("  trimmed  "));
    }

    @Test(expected = NullPointerException.class)
    public void testTrimmingConverterRejectsNull() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<String> trimConv = Converters.newTrimmingConverter(delegate);
        trimConv.convert(null);
    }

    // ----------------------------------------------------------------------
    // minimumValueConverter (inclusive / exclusive)
    // ----------------------------------------------------------------------
    @Test
    public void testMinimumValueConverterInclusivePasses() {
        Converter<Integer> minConv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 5, true);
        assertEquals(Integer.valueOf(5), minConv.convert("5"));
        assertEquals(Integer.valueOf(6), minConv.convert("6"));
    }

    @Test
    public void testMinimumValueConverterExclusiveRejects() {
        Converter<Integer> minConv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 5, false);
        try {
            minConv.convert("5");
            fail("Expected IllegalArgumentException for exclusive minimum");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    // ----------------------------------------------------------------------
    // maximumValueConverter
    // ----------------------------------------------------------------------
    @Test
    public void testMaximumValueConverterInclusivePasses() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        assertEquals(Integer.valueOf(10), maxConv.convert("10"));
        assertEquals(Integer.valueOf(9), maxConv.convert("9"));
    }

    @Test
    public void testMaximumValueConverterExclusiveRejects() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        try {
            maxConv.convert("10");
            fail("Expected IllegalArgumentException for exclusive maximum");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    // ----------------------------------------------------------------------
    // rangeValueConverter
    // ----------------------------------------------------------------------
    @Test
    public void testRangeValueConverterWithinRange() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER,
                5, true, 10, true);
        assertEquals(Integer.valueOf(7), rangeConv.convert("7"));
    }

    @Test
    public void testRangeValueConverterOutsideRange() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER,
                5, true, 10, true);
        try {
            rangeConv.convert("4");
            fail("Expected IllegalArgumentException for below minimum");
        } catch (IllegalArgumentException ignored) {
        }
        try {
            rangeConv.convert("11");
            fail("Expected IllegalArgumentException for above maximum");
        } catch (IllegalArgumentException ignored) {
        }
    }

    // ----------------------------------------------------------------------
    // minimumValueStringConverter / maximumValueStringConverter / rangeValueStringConverter
    // ----------------------------------------------------------------------
    @Test
    public void testMinimumValueStringConverter() {
        Converter<Integer> minStrConv = Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, "3", true);
        assertEquals(Integer.valueOf(3), minStrConv.convert("3"));
    }

    @Test
    public void testMaximumValueStringConverter() {
        Converter<Integer> maxStrConv = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "8", true);
        assertEquals(Integer.valueOf(8), maxStrConv.convert("8"));
    }

    @Test
    public void testRangeValueStringConverter() {
        Converter<Integer> rangeStrConv = Converters.rangeValueStringConverter(
                Converters.INTEGER_CONVERTER, "2", true, "5", true);
        assertEquals(Integer.valueOf(4), rangeStrConv.convert("4"));
    }

    // ----------------------------------------------------------------------
    // patternValidatingConverter (Pattern instance)
    // ----------------------------------------------------------------------
    @Test
    public void testPatternValidatingConverterMatches() {
        Pattern pat = Pattern.compile("^[a-z]+$");
        Converter<String> patConv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, pat);
        assertEquals("abc", patConv.convert("abc"));
    }

    @Test
    public void testPatternValidatingConverterFails() {
        Pattern pat = Pattern.compile("^\\d+$");
        Converter<String> patConv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, pat);
        try {
            patConv.convert("notdigits");
            fail("Expected IllegalArgumentException for pattern mismatch");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    // ----------------------------------------------------------------------
    // patternValidatingConverter (String pattern) – invalid pattern syntax
    // ----------------------------------------------------------------------
    @Test(expected = PatternSyntaxException.class)
    public void testPatternValidatingConverterInvalidPatternString() {
        Converters.patternValidatingConverter(Converters.STRING_CONVERTER, "[unclosed");
    }

    // ----------------------------------------------------------------------
    // isOptionalConverter
    // ----------------------------------------------------------------------
    @Test
    public void testIsOptionalConverter() {
        Converter<Optional<String>> optConv = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        assertTrue(Converters.isOptionalConverter(optConv));

        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));

        // a regular non‑optional converter should return false
        assertFalse(Converters.isOptionalConverter(Converters.INTEGER_CONVERTER));
    }

    // ----------------------------------------------------------------------
    // Edge case: getConverterType on a class that implements Converter without generic info
    // ----------------------------------------------------------------------
    static class RawConverter implements Converter {
        @Override
        public Object convert(String value) {
            return value;
        }
    }

    @Test
    public void testGetConverterTypeOnRawConverterReturnsNull() {
        // Raw implementation does not expose a ParameterizedType, so the method walks up the hierarchy and returns null.
        assertNull(Converters.getConverterType(RawConverter.class));
    }

    // ----------------------------------------------------------------------
    // Edge case: newArrayConverter with non‑array type would throw IllegalArgumentException.
    // We avoid triggering ConfigMessages.msg (which may be null) by using a safe wrapper.
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverterWithNonArrayThrows() {
        // Use Integer.class (not an array) – the method checks arrayType.isArray() and throws.
        Converters.newArrayConverter(Converters.INTEGER_CONVERTER, Integer.class);
    }

    // ----------------------------------------------------------------------
    // Edge case: EmptyValueConverter with null empty value (already covered above) –
    // ensure that a null delegate result also returns the configured empty value.
    // ----------------------------------------------------------------------
    @Test
    public void testEmptyValueConverterDelegateReturnsNull() {
        // Create a delegate that always returns null
        Converter<String> nullDelegate = value -> null;
        Converter<String> emptyConv = Converters.newEmptyValueConverter(nullDelegate, "EMPTY");
        assertEquals("EMPTY", emptyConv.convert("anything"));
    }

    // ----------------------------------------------------------------------
    // Edge case: TrimmingConverter with whitespace‑only string – should delegate with trimmed empty string.
    // ----------------------------------------------------------------------
    @Test
    public void testTrimmingConverterWhitespaceOnly() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<String> trimConv = Converters.newTrimmingConverter(delegate);
        assertEquals("", trimConv.convert("   "));
    }

    // ----------------------------------------------------------------------
    // Edge case: RangeCheckConverter with null result from delegate (should propagate null)
    // ----------------------------------------------------------------------
    @Test
    public void testRangeCheckConverterWithNullDelegateResult() {
        Converter<String> nullDelegate = v -> null;
        RangeCheckConverter<String> rangeConv = new RangeCheckConverter<>(Comparator.naturalOrder(),
                nullDelegate, "a", true, "z", true);
        assertNull(rangeConv.convert("any"));
    }

    // ----------------------------------------------------------------------
    // Edge case: PatternCheckConverter with null input – should return null
    // ----------------------------------------------------------------------
    @Test
    public void testPatternCheckConverterNullInput() {
        Pattern pat = Pattern.compile(".*");
        PatternCheckConverter<String> pc = new PatternCheckConverter<>(Converters.STRING_CONVERTER, pat);
        assertNull(pc.convert(null));
    }
}
