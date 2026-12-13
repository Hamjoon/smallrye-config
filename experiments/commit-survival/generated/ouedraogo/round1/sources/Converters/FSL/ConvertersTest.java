package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.InetAddress;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    // ----------------------------------------------------------------------
    // Helper converter used for getConverterType tests
    // ----------------------------------------------------------------------
    public static class StringConverter implements Converter<String>, Serializable {
        public String convert(String value) {
            return value;
        }
    }

    public static class RawConverter implements Converter, Serializable {
        public Object convert(Object value) {
            return value;
        }
    }

    // ----------------------------------------------------------------------
    // getConverterType
    // ----------------------------------------------------------------------
    @Test
    public void testGetConverterTypeValid() {
        Type type = Converters.getConverterType(StringConverter.class);
        assertEquals(String.class, type);
    }

    @Test
    public void testGetConverterTypeRaw() {
        // Raw implementation does not carry generic information – should return null
        Type type = Converters.getConverterType(RawConverter.class);
        assertNull(type);
    }

    @Test
    public void testGetConverterTypeObjectReturnsNull() {
        assertNull(Converters.getConverterType(Object.class));
    }

    // ----------------------------------------------------------------------
    // wrapPrimitiveType
    // ----------------------------------------------------------------------
    @Test
    public void testWrapPrimitiveType() {
        assertEquals(Integer.class, Converters.wrapPrimitiveType(int.class));
        assertEquals(Boolean.class, Converters.wrapPrimitiveType(boolean.class));
        assertEquals(Void.class, Converters.wrapPrimitiveType(void.class));
    }

    // ----------------------------------------------------------------------
    // isOptionalConverter
    // ----------------------------------------------------------------------
    @Test
    public void testIsOptionalConverter() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.newOptionalConverter(Converters.STRING_CONVERTER)));
        assertFalse(Converters.isOptionalConverter(Converters.STRING_CONVERTER));
    }

    // ----------------------------------------------------------------------
    // newCollectionConverter
    // ----------------------------------------------------------------------
    @Test
    public void testNewCollectionConverter() {
        Converter<List<Integer>> listConverter = Converters.newCollectionConverter(Converters.INTEGER_CONVERTER,
                size -> new ArrayList<>(size));
        List<Integer> list = listConverter.convert("1,2,3");
        assertEquals(Arrays.asList(1, 2, 3), list);
    }

    // ----------------------------------------------------------------------
    // newArrayConverter – happy path and error path
    // ----------------------------------------------------------------------
    @Test
    public void testNewArrayConverterHappyPath() {
        Converter<int[]> intArrayConverter = Converters.newArrayConverter(Converters.INTEGER_CONVERTER, int[].class);
        int[] result = intArrayConverter.convert("10,20,30");
        assertArrayEquals(new int[]{10, 20, 30}, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverterNotArray() {
        // String.class is not an array – should throw the ConfigMessages exception wrapped as IllegalArgumentException
        Converters.newArrayConverter(Converters.STRING_CONVERTER, String.class);
    }

    // ----------------------------------------------------------------------
    // newMapConverter – simple map parsing with escaped characters
    // ----------------------------------------------------------------------
    @Test
    public void testNewMapConverterSimple() {
        Converter<Map<String, Integer>> mapConverter = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                HashMap::new);
        Map<String, Integer> map = mapConverter.convert("a=1;b=2;c=3");
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));
    }

    @Test
    public void testNewMapConverterEscapedSeparators() {
        Converter<Map<String, String>> mapConverter = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                HashMap::new);
        // key contains an escaped '=', value contains an escaped ';'
        Map<String, String> map = mapConverter.convert("k\\=ey=val\\;ue;simple=ok");
        assertEquals(2, map.size());
        assertEquals("val;ue", map.get("k=ey"));
        assertEquals("ok", map.get("simple"));
    }

    // ----------------------------------------------------------------------
    // newOptionalConverter – empty string handling
    // ----------------------------------------------------------------------
    @Test
    public void testNewOptionalConverterEmptyString() {
        Converter<Optional<String>> optConverter = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        Optional<String> empty = optConverter.convert("");
        // String converter returns the empty string, thus Optional contains "" (not empty)
        assertTrue(empty.isPresent());
        assertEquals("", empty.get());
    }

    @Test
    public void testNewOptionalConverterNonEmpty() {
        Converter<Optional<String>> optConverter = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        Optional<String> value = optConverter.convert("hello");
        assertTrue(value.isPresent());
        assertEquals("hello", value.get());
    }

    // ----------------------------------------------------------------------
    // OptionalIntConverter – empty and non‑empty
    // ----------------------------------------------------------------------
    @Test
    public void testOptionalIntConverterEmpty() {
        OptionalInt opt = Converters.OPTIONAL_INT_CONVERTER.convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testOptionalIntConverterValue() {
        OptionalInt opt = Converters.OPTIONAL_INT_CONVERTER.convert("42");
        assertTrue(opt.isPresent());
        assertEquals(42, opt.getAsInt());
    }

    // ----------------------------------------------------------------------
    // EmptyValueConverter – replacement of empty input
    // ----------------------------------------------------------------------
    @Test
    public void testEmptyValueConverterReplacesEmpty() {
        Converters.EmptyValueConverter<String> evc = new Converters.EmptyValueConverter<>(Converters.STRING_CONVERTER, "default");
        assertEquals("default", evc.convert(""));
        assertEquals("default", evc.convert(null)); // null is not allowed by contract, but delegate will not be called; we test empty case only
    }

    @Test
    public void testEmptyValueConverterPassesThrough() {
        Converters.EmptyValueConverter<String> evc = new Converters.EmptyValueConverter<>(Converters.STRING_CONVERTER, "default");
        assertEquals("hello", evc.convert("hello"));
    }

    // ----------------------------------------------------------------------
    // TrimmingConverter – trimming and null handling
    // ----------------------------------------------------------------------
    @Test
    public void testTrimmingConverterTrims() {
        Converters.TrimmingConverter<String> tc = new Converters.TrimmingConverter<>(Converters.STRING_CONVERTER);
        assertEquals("trimmed", tc.convert("  trimmed  "));
    }

    @Test(expected = NullPointerException.class)
    public void testTrimmingConverterNullInput() {
        Converters.TrimmingConverter<String> tc = new Converters.TrimmingConverter<>(Converters.STRING_CONVERTER);
        tc.convert(null);
    }

    // ----------------------------------------------------------------------
    // PatternCheckConverter – matching and non‑matching cases
    // ----------------------------------------------------------------------
    @Test
    public void testPatternCheckConverterMatches() {
        Pattern pattern = Pattern.compile("a.*");
        Converters.PatternCheckConverter<String> pc = new Converters.PatternCheckConverter<>(Converters.STRING_CONVERTER, pattern);
        assertEquals("abc", pc.convert("abc"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternCheckConverterDoesNotMatch() {
        Pattern pattern = Pattern.compile("a.*");
        Converters.PatternCheckConverter<String> pc = new Converters.PatternCheckConverter<>(Converters.STRING_CONVERTER, pattern);
        pc.convert("bbb");
    }

    // ----------------------------------------------------------------------
    // RangeCheckConverter – min / max inclusive / exclusive
    // ----------------------------------------------------------------------
    @Test
    public void testRangeCheckConverterWithinBounds() {
        Converters.RangeCheckConverter<Integer> rc = Converters.rangeValueConverter(
                Converters.INTEGER_CONVERTER,
                10, false,   // min exclusive
                20, true);   // max inclusive
        // 15 is inside the range
        assertEquals(Integer.valueOf(15), rc.convert("15"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeCheckConverterBelowMinExclusive() {
        Converters.RangeCheckConverter<Integer> rc = Converters.rangeValueConverter(
                Converters.INTEGER_CONVERTER,
                10, false,
                20, true);
        rc.convert("10"); // equal to min but exclusive → exception
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeCheckConverterAboveMaxInclusive() {
        Converters.RangeCheckConverter<Integer> rc = Converters.rangeValueConverter(
                Converters.INTEGER_CONVERTER,
                10, false,
                20, true);
        rc.convert("21"); // greater than inclusive max → exception
    }

    // ----------------------------------------------------------------------
    // newOptionalIntConverter / newOptionalLongConverter / newOptionalDoubleConverter factories
    // ----------------------------------------------------------------------
    @Test
    public void testFactoryOptionalIntConverter() {
        Converter<OptionalInt> factory = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        OptionalInt opt = factory.convert("7");
        assertTrue(opt.isPresent());
        assertEquals(7, opt.getAsInt());
    }

    @Test
    public void testFactoryOptionalLongConverter() {
        Converter<OptionalLong> factory = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        OptionalLong opt = factory.convert("1234567890123");
        assertTrue(opt.isPresent());
        assertEquals(1234567890123L, opt.getAsLong());
    }

    @Test
    public void testFactoryOptionalDoubleConverter() {
        Converter<OptionalDouble> factory = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        OptionalDouble opt = factory.convert("3.14");
        assertTrue(opt.isPresent());
        assertEquals(3.14, opt.getAsDouble(), 0.00001);
    }

    // ----------------------------------------------------------------------
    // getImplicitConverter – the default implementation returns null (no implicit converters in this test environment)
    // ----------------------------------------------------------------------
    @Test
    public void testGetImplicitConverterReturnsNull() {
        assertNull(Converters.getImplicitConverter(String.class));
    }

    // ----------------------------------------------------------------------
    // ConfigValueConverter – verify that calling convert throws IllegalStateException
    // ----------------------------------------------------------------------
    @Test(expected = IllegalStateException.class)
    public void testConfigValueConverterThrows() {
        Converters.ConfigValueConverter cvc = new Converters.ConfigValueConverter();
        cvc.convert("any");
    }

    // ----------------------------------------------------------------------
    // Ser serialization proxy – basic sanity check via writeReplace()
    // ----------------------------------------------------------------------
    @Test
    public void testBuiltInConverterWriteReplace() {
        Converters.BuiltInConverter<String> bc = Converters.BuiltInConverter.of(0, Converters.STRING_CONVERTER);
        // writeReplace returns a Ser instance; invoking readResolve should give back the original converter
        Object ser = bc.writeReplace();
        assertTrue(ser instanceof Converters.Ser);
        // simulate deserialization
        Object resolved = ((Converters.Ser) ser).readResolve();
        assertSame(Converters.STRING_CONVERTER, resolved);
    }
}
