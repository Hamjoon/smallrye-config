package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converters.ArrayConverter;
import io.smallrye.config.Converters.BuiltInConverter;
import io.smallrye.config.Converters.CollectionConverter;
import io.smallrye.config.Converters.EmptyValueConverter;
import io.smallrye.config.Converters.MapConverter;
import io.smallrye.config.Converters.OptionalConverter;
import io.smallrye.config.Converters.OptionalIntConverter;
import io.smallrye.config.Converters.OptionalLongConverter;
import io.smallrye.config.Converters.OptionalDoubleConverter;
import io.smallrye.config.Converters.PatternCheckConverter;
import io.smallrye.config.Converters.RangeCheckConverter;
import io.smallrye.config.Converters.TrimmingConverter;
import io.smallrye.config.Converters.Implicit;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.ObjectStreamException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.URI;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    /* --------------------------------------------------------------------- *
     *  getConverterType()                                                   *
     * --------------------------------------------------------------------- */

    public static class MyStringConverter implements Converter<String> {
        public String convert(String s) { return s; }
    }

    @Test
    public void testGetConverterTypeReturnsGenericArgument() {
        Type t = Converters.getConverterType(MyStringConverter.class);
        assertEquals(String.class, t);
    }

    @Test
    public void testGetConverterTypeReturnsNullForNonConverter() {
        assertNull(Converters.getConverterType(Object.class));
    }

    /* --------------------------------------------------------------------- *
     *  getImplicitConverter()                                               *
     * --------------------------------------------------------------------- */

    enum TestEnum {
        FIRST_VALUE,
        SECOND_VALUE
    }

    @Test
    public void testGetImplicitConverterForEnum() {
        Converter<TestEnum> c = Converters.getImplicitConverter(TestEnum.class);
        assertNotNull(c);
        assertEquals(TestEnum.FIRST_VALUE, c.convert("first-value"));
        assertEquals(TestEnum.SECOND_VALUE, c.convert("second-value"));
    }

    /* --------------------------------------------------------------------- *
     *  newCollectionConverter()                                             *
     * --------------------------------------------------------------------- */

    @Test
    public void testNewCollectionConverter() {
        Converter<Collection<Integer>> collConv = Converters.newCollectionConverter(
                Converters.INTEGER_CONVERTER,
                size -> new ArrayList<>(size));

        Collection<Integer> result = collConv.convert("1,2,3");
        assertTrue(result instanceof List);
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(result));

        // empty string should yield null (empty collection)
        assertNull(collConv.convert(""));
    }

    /* --------------------------------------------------------------------- *
     *  newArrayConverter()                                                  *
     * --------------------------------------------------------------------- */

    @Test
    public void testNewArrayConverter() {
        Converter<Integer[]> arrConv = Converters.newArrayConverter(
                Converters.INTEGER_CONVERTER,
                Integer[].class);

        Integer[] arr = arrConv.convert("10,20,30");
        assertArrayEquals(new Integer[]{10, 20, 30}, arr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverterRejectsNonArray() {
        Converters.newArrayConverter(Converters.INTEGER_CONVERTER, String.class);
    }

    /* --------------------------------------------------------------------- *
     *  newMapConverter()                                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void testNewMapConverterSimple() {
        Converter<Map<String, Integer>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                size -> new HashMap<>(size));

        Map<String, Integer> map = mapConv.convert("a=1;b=2");
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    public void testNewMapConverterEscapedSeparators() {
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                size -> new HashMap<>(size));

        // key contains escaped '=', value contains escaped ';'
        Map<String, String> map = mapConv.convert("ke\\=y=val\\;ue");
        assertEquals(1, map.size());
        assertEquals("val;ue", map.get("ke=y"));
    }

    /* --------------------------------------------------------------------- *
     *  newOptionalConverter()                                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testNewOptionalConverterWithInteger() {
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        assertEquals(Optional.of(42), optConv.convert("42"));
        assertEquals(Optional.empty(), optConv.convert(""));
    }

    /* --------------------------------------------------------------------- *
     *  newOptionalIntConverter()                                            *
     * --------------------------------------------------------------------- */

    @Test
    public void testNewOptionalIntConverter() {
        OptionalInt opt = Converters.OPTIONAL_INT_CONVERTER.convert("123");
        assertEquals(123, opt.getAsInt());

        OptionalInt empty = Converters.OPTIONAL_INT_CONVERTER.convert("");
        assertFalse(empty.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  newOptionalLongConverter()                                           *
     * --------------------------------------------------------------------- */

    @Test
    public void testNewOptionalLongConverter() {
        OptionalLong opt = Converters.OPTIONAL_LONG_CONVERTER.convert("9876543210");
        assertEquals(9876543210L, opt.getAsLong());

        OptionalLong empty = Converters.OPTIONAL_LONG_CONVERTER.convert("");
        assertFalse(empty.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  newOptionalDoubleConverter()                                         *
     * --------------------------------------------------------------------- */

    @Test
    public void testNewOptionalDoubleConverter() {
        OptionalDouble opt = Converters.OPTIONAL_DOUBLE_CONVERTER.convert("3.14");
        assertEquals(3.14, opt.getAsDouble(), 0.00001);

        OptionalDouble empty = Converters.OPTIONAL_DOUBLE_CONVERTER.convert("");
        assertFalse(empty.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  newEmptyValueConverter() (with explicit empty value)                *
     * --------------------------------------------------------------------- */

    @Test
    public void testNewEmptyValueConverterWithExplicitEmpty() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<String> evc = Converters.newEmptyValueConverter(delegate, "default");

        assertEquals("default", evc.convert(""));
        assertEquals("hello", evc.convert("hello"));
    }

    @Test
    public void testNewEmptyValueConverterWithoutExplicitEmpty() {
        Converter<String> evc = Converters.newEmptyValueConverter(Converters.STRING_CONVERTER);
        // delegate returns the same string; empty string maps to empty string (not null)
        assertEquals("", evc.convert(""));
        assertEquals("world", evc.convert("world"));
    }

    /* --------------------------------------------------------------------- *
     *  newTrimmingConverter()                                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testNewTrimmingConverter() {
        Converter<String> trim = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        assertEquals("trimmed", trim.convert("   trimmed   "));
    }

    @Test(expected = NullPointerException.class)
    public void testTrimmingConverterRejectsNull() {
        Converter<String> trim = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        trim.convert(null);
    }

    /* --------------------------------------------------------------------- *
     *  minimumValueConverter() (direct)                                     *
     * --------------------------------------------------------------------- */

    @Test
    public void testMinimumValueConverterInclusive() {
        Converter<Integer> minConv = Converters.minimumValueConverter(
                Converters.INTEGER_CONVERTER, 5, true);
        assertEquals(Integer.valueOf(5), minConv.convert("5"));
        assertEquals(Integer.valueOf(6), minConv.convert("6"));
    }

    @Test
    public void testMinimumValueConverterExclusive() {
        Converter<Integer> minConv = Converters.minimumValueConverter(
                Converters.INTEGER_CONVERTER, 5, false);
        assertEquals(Integer.valueOf(6), minConv.convert("6"));
        try {
            minConv.convert("5");
            fail("Expected IllegalArgumentException for exclusive minimum");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* --------------------------------------------------------------------- *
     *  minimumValueStringConverter()                                        *
     * --------------------------------------------------------------------- */

    @Test
    public void testMinimumValueStringConverter() {
        Converter<Integer> minStrConv = Converters.minimumValueStringConverter(
                Converters.INTEGER_CONVERTER, "10", true);
        assertEquals(Integer.valueOf(10), minStrConv.convert("10"));
    }

    /* --------------------------------------------------------------------- *
     *  maximumValueConverter() (direct)                                     *
     * --------------------------------------------------------------------- */

    @Test
    public void testMaximumValueConverterInclusive() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(
                Converters.INTEGER_CONVERTER, 20, true);
        assertEquals(Integer.valueOf(20), maxConv.convert("20"));
        assertEquals(Integer.valueOf(19), maxConv.convert("19"));
    }

    @Test
    public void testMaximumValueConverterExclusive() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(
                Converters.INTEGER_CONVERTER, 20, false);
        assertEquals(Integer.valueOf(19), maxConv.convert("19"));
        try {
            maxConv.convert("20");
            fail("Expected IllegalArgumentException for exclusive maximum");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* --------------------------------------------------------------------- *
     *  maximumValueStringConverter()                                        *
     * --------------------------------------------------------------------- */

    @Test
    public void testMaximumValueStringConverter() {
        Converter<Integer> maxStrConv = Converters.maximumValueStringConverter(
                Converters.INTEGER_CONVERTER, "30", true);
        assertEquals(Integer.valueOf(30), maxStrConv.convert("30"));
    }

    /* --------------------------------------------------------------------- *
     *  rangeValueConverter()                                                *
     * --------------------------------------------------------------------- */

    @Test
    public void testRangeValueConverterInclusive() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(
                Converters.INTEGER_CONVERTER, 5, true, 10, true);
        assertEquals(Integer.valueOf(5), rangeConv.convert("5"));
        assertEquals(Integer.valueOf(10), rangeConv.convert("10"));
        assertEquals(Integer.valueOf(7), rangeConv.convert("7"));
    }

    @Test
    public void testRangeValueConverterExclusiveBoundaries() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(
                Converters.INTEGER_CONVERTER, 5, false, 10, false);
        assertEquals(Integer.valueOf(6), rangeConv.convert("6"));
        assertEquals(Integer.valueOf(9), rangeConv.convert("9"));
        try {
            rangeConv.convert("5");
            fail("Expected exception for lower exclusive bound");
        } catch (IllegalArgumentException ignored) {}
        try {
            rangeConv.convert("10");
            fail("Expected exception for upper exclusive bound");
        } catch (IllegalArgumentException ignored) {}
    }

    /* --------------------------------------------------------------------- *
     *  rangeValueStringConverter()                                          *
     * --------------------------------------------------------------------- */

    @Test
    public void testRangeValueStringConverter() {
        Converter<Integer> rangeStrConv = Converters.rangeValueStringConverter(
                Converters.INTEGER_CONVERTER, "3", true, "8", true);
        assertEquals(Integer.valueOf(3), rangeStrConv.convert("3"));
        assertEquals(Integer.valueOf(8), rangeStrConv.convert("8"));
    }

    /* --------------------------------------------------------------------- *
     *  patternValidatingConverter() (Pattern)                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testPatternValidatingConverterWithPattern() {
        Pattern numPattern = Pattern.compile("^\\d+$");
        Converter<String> patConv = Converters.patternValidatingConverter(
                Converters.STRING_CONVERTER, numPattern);

        assertEquals("12345", patConv.convert("12345"));
        try {
            patConv.convert("abc");
            fail("Expected IllegalArgumentException for non‑matching pattern");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* --------------------------------------------------------------------- *
     *  patternValidatingConverter() (String)                                *
     * --------------------------------------------------------------------- */

    @Test
    public void testPatternValidatingConverterWithString() {
        Converter<String> patConv = Converters.patternValidatingConverter(
                Converters.STRING_CONVERTER, "^a.*z$");

        assertEquals("abcz", patConv.convert("abcz"));
        try {
            patConv.convert("abz");
            fail("Expected IllegalArgumentException for non‑matching pattern");
        } catch (IllegalArgumentException ignored) {}
    }

    /* --------------------------------------------------------------------- *
     *  isOptionalConverter()                                                *
     * --------------------------------------------------------------------- */

    @Test
    public void testIsOptionalConverter() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.newOptionalConverter(Converters.STRING_CONVERTER)));
        assertFalse(Converters.isOptionalConverter(Converters.STRING_CONVERTER));
    }

    /* --------------------------------------------------------------------- *
     *  PatternCheckConverter direct usage                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void testPatternCheckConverterDirect() {
        PatternCheckConverter<String> pcc = new PatternCheckConverter<>(Converters.STRING_CONVERTER, Pattern.compile("foo"));
        assertEquals("foo", pcc.convert("foo"));
        try {
            pcc.convert("bar");
            fail("Expected IllegalArgumentException for pattern mismatch");
        } catch (IllegalArgumentException ignored) {}
    }

    /* --------------------------------------------------------------------- *
     *  RangeCheckConverter direct usage                                      *
     * --------------------------------------------------------------------- */

    @Test
    public void testRangeCheckConverterDirect() {
        // inclusive range [5,10]
        RangeCheckConverter<Integer> rcc = new RangeCheckConverter<>(
                Comparator.naturalOrder(),
                Converters.INTEGER_CONVERTER,
                5, true,
                10, true);
        assertEquals(Integer.valueOf(5), rcc.convert("5"));
        assertEquals(Integer.valueOf(10), rcc.convert("10"));
        try {
            rcc.convert("4");
            fail("Expected IllegalArgumentException for below minimum");
        } catch (IllegalArgumentException ignored) {}
        try {
            rcc.convert("11");
            fail("Expected IllegalArgumentException for above maximum");
        } catch (IllegalArgumentException ignored) {}
    }

    /* --------------------------------------------------------------------- *
     *  ArrayConverter size reduction (copyArray)                             *
     * --------------------------------------------------------------------- */

    @Test
    public void testArrayConverterCopiesWhenElementsAreNull() {
        // INTEGER_CONVERTER returns null for empty strings
        Converter<Integer[]> arrConv = Converters.newArrayConverter(
                Converters.INTEGER_CONVERTER,
                Integer[].class);
        // input has an empty element between commas => only two valid ints
        Integer[] result = arrConv.convert("1,,2");
        assertArrayEquals(new Integer[]{1, 2}, result);
    }

    /* --------------------------------------------------------------------- *
     *  Implicit.getConverter() for static 'of' method                        *
     * --------------------------------------------------------------------- */

    public static class WithOf {
        private final String value;
        private WithOf(String v) { this.value = v; }
        public static WithOf of(String s) { return new WithOf(s); }
        public String get() { return value; }
    }

    @Test
    public void testImplicitConverterFromStaticOfMethod() {
        Converter<WithOf> conv = Implicit.getConverter(WithOf.class);
        assertNotNull(conv);
        WithOf instance = conv.convert("hello");
        assertEquals("hello", instance.get());
    }

    /* --------------------------------------------------------------------- *
     *  Implicit.getConverter() for enum (HyphenateEnumConverter)           *
     * --------------------------------------------------------------------- */

    enum ColorEnum {
        LIGHT_BLUE,
        DARK_RED
    }

    @Test
    public void testImplicitEnumHyphenateConverter() {
        Converter<ColorEnum> conv = Implicit.getConverter(ColorEnum.class);
        assertNotNull(conv);
        assertEquals(ColorEnum.LIGHT_BLUE, conv.convert("light-blue"));
        assertEquals(ColorEnum.DARK_RED, conv.convert("dark-red"));
    }

    /* --------------------------------------------------------------------- *
     *  BuiltInConverter serialization (writeReplace / readResolve)          *
     * --------------------------------------------------------------------- */

    @Test
    public void testBuiltInConverterSerialization() throws Exception {
        BuiltInConverter<String> bc = BuiltInConverter.of(0, Converters.STRING_CONVERTER);
        // simulate the writeReplace/readResolve round‑trip
        Object writeReplace = bc.getClass().getDeclaredMethod("writeReplace").invoke(bc);
        assertTrue(writeReplace instanceof Converters.Ser);
        Method readResolve = writeReplace.getClass().getDeclaredMethod("readResolve");
        Object resolved = readResolve.invoke(writeReplace);
        assertSame(Converters.STRING_CONVERTER, resolved);
    }

    /* --------------------------------------------------------------------- *
     *  EmptyValueConverter behavior                                          *
     * --------------------------------------------------------------------- */

    @Test
    public void testEmptyValueConverterBehaviour() {
        EmptyValueConverter<String> evc = new EmptyValueConverter<>(Converters.STRING_CONVERTER, "empty");
        assertEquals("empty", evc.convert(""));
        assertEquals("value", evc.convert("value"));
    }

    /* --------------------------------------------------------------------- *
     *  TrimmingConverter behaviour                                           *
     * --------------------------------------------------------------------- */

    @Test
    public void testTrimmingConverterBehaviour() {
        TrimmingConverter<String> tc = new TrimmingConverter<>(Converters.STRING_CONVERTER);
        assertEquals("trim", tc.convert("  trim  "));
    }

    /* --------------------------------------------------------------------- *
     *  MapConverter direct usage (complex escaped syntax)                   *
     * --------------------------------------------------------------------- */

    @Test
    public void testMapConverterDirectEscapedParsing() {
        MapConverter<String, String> mc = new MapConverter<>(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                size -> new HashMap<>(size));

        Map<String, String> map = mc.convert("k\\=ey=val\\;ue;simple=plain");
        assertEquals(2, map.size());
        assertEquals("val;ue", map.get("k=ey"));
        assertEquals("plain", map.get("simple"));
    }

    /* --------------------------------------------------------------------- *
     *  Implicit.getConverter fallback to constructor(String)                *
     * --------------------------------------------------------------------- */

    public static class FromStringCtor {
        private final String data;
        public FromStringCtor(String s) { this.data = s; }
        public String get() { return data; }
    }

    @Test
    public void testImplicitConverterFromStringConstructor() {
        Converter<FromStringCtor> conv = Implicit.getConverter(FromStringCtor.class);
        assertNotNull(conv);
        FromStringCtor obj = conv.convert("ctor-test");
        assertEquals("ctor-test", obj.get());
    }
}
