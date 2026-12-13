package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.io.ObjectStreamException;
import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.util.*;
import java.util.function.IntFunction;
import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConvertersTest {

    /* ----------------------------------------------------------------------
     * Helper converter classes used for getConverterType tests
     * ---------------------------------------------------------------------- */
    public static class SimpleStringConverter implements Converter<String> {
        public String convert(String value) { return value; }
    }

    public static class NoConverter implements Serializable { }

    public static class RawConverter implements Converter {
        public Object convert(String value) { return value; }
    }

    /* ----------------------------------------------------------------------
     * wrapPrimitiveType
     * ---------------------------------------------------------------------- */
    @Test
    public void testWrapPrimitiveType() {
        assertEquals(Byte.class, Converters.wrapPrimitiveType(byte.class));
        assertEquals(Short.class, Converters.wrapPrimitiveType(short.class));
        assertEquals(Integer.class, Converters.wrapPrimitiveType(int.class));
        assertEquals(Long.class, Converters.wrapPrimitiveType(long.class));
        assertEquals(Float.class, Converters.wrapPrimitiveType(float.class));
        assertEquals(Double.class, Converters.wrapPrimitiveType(double.class));
        assertEquals(Character.class, Converters.wrapPrimitiveType(char.class));
        assertEquals(Boolean.class, Converters.wrapPrimitiveType(boolean.class));
        assertEquals(Void.class, Converters.wrapPrimitiveType(void.class));
    }

    /* ----------------------------------------------------------------------
     * getConverterType
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetConverterTypeValid() {
        Type type = Converters.getConverterType(SimpleStringConverter.class);
        assertNotNull(type);
        assertEquals(String.class, type);
    }

    @Test
    public void testGetConverterTypeObjectReturnsNull() {
        assertNull(Converters.getConverterType(Object.class));
    }

    @Test
    public void testGetConverterTypeNonConverterReturnsNull() {
        assertNull(Converters.getConverterType(NoConverter.class));
    }

    @Test
    public void testGetConverterTypeRawConverterReturnsNull() {
        // Raw implementation does not expose a ParameterizedType, so result should be null
        assertNull(Converters.getConverterType(RawConverter.class));
    }

    /* ----------------------------------------------------------------------
     * newCollectionConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewCollectionConverter() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        IntFunction<List<Integer>> factory = size -> new ArrayList<>(size);
        Converters.CollectionConverter<Integer, List<Integer>> collConv =
                (Converters.CollectionConverter<Integer, List<Integer>>) Converters.newCollectionConverter(intConv, factory);

        List<Integer> result = collConv.convert("1, 2, 3");
        assertThat(result, contains(1, 2, 3));

        // Empty string should produce null (empty collection)
        assertNull(collConv.convert(""));
    }

    /* ----------------------------------------------------------------------
     * newArrayConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewArrayConverter() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converters.ArrayConverter<Integer, Integer[]> arrayConv =
                (Converters.ArrayConverter<Integer, Integer[]>) Converters.newArrayConverter(intConv, Integer[].class);

        Integer[] arr = arrayConv.convert("10,20,30");
        assertArrayEquals(new Integer[]{10, 20, 30}, arr);

        // Test with empty entries that become null and are skipped
        Integer[] arr2 = arrayConv.convert("5,,7,");
        // Expected array length = 2 (5 and 7) because empty strings are ignored
        assertArrayEquals(new Integer[]{5, 7}, arr2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverterWithNonArrayType() {
        Converters.newArrayConverter(Converters.INTEGER_CONVERTER, String.class);
    }

    /* ----------------------------------------------------------------------
     * newMapConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewMapConverterSimple() {
        Converter<String> keyConv = Converters.STRING_CONVERTER;
        Converter<Integer> valConv = Converters.INTEGER_CONVERTER;
        IntFunction<Map<String, Integer>> mapFactory = size -> new HashMap<>(size);
        Converters.MapConverter<String, Integer> mapConv =
                (Converters.MapConverter<String, Integer>) Converters.newMapConverter(keyConv, valConv, mapFactory);

        Map<String, Integer> map = mapConv.convert("a=1;b=2;c=3");
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));
    }

    @Test
    public void testNewMapConverterEscapedCharacters() {
        Converter<String> keyConv = Converters.STRING_CONVERTER;
        Converter<String> valConv = Converters.STRING_CONVERTER;
        IntFunction<Map<String, String>> mapFactory = size -> new LinkedHashMap<>(size);
        Converters.MapConverter<String, String> mapConv =
                (Converters.MapConverter<String, String>) Converters.newMapConverter(keyConv, valConv, mapFactory);

        // key contains escaped '=', value contains escaped ';'
        String source = "ke\\=y=val\\;ue;plain=plainValue";
        Map<String, String> map = mapConv.convert(source);
        assertEquals(2, map.size());
        assertEquals("val;ue", map.get("ke=y"));
        assertEquals("plainValue", map.get("plain"));
    }

    @Test(expected = NoSuchElementException.class)
    public void testMapConverterInvalidFormat() {
        Converter<String> keyConv = Converters.STRING_CONVERTER;
        Converter<String> valConv = Converters.STRING_CONVERTER;
        Converters.MapConverter<String, String> mapConv =
                (Converters.MapConverter<String, String>) Converters.newMapConverter(keyConv, valConv, size -> new HashMap<>());
        // Missing '=' separator
        mapConv.convert("invalidEntry");
    }

    /* ----------------------------------------------------------------------
     * newOptionalConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewOptionalConverterPresent() {
        Converters.OptionalConverter<Integer> optConv =
                (Converters.OptionalConverter<Integer>) Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        Optional<Integer> opt = optConv.convert("42");
        assertTrue(opt.isPresent());
        assertEquals(Integer.valueOf(42), opt.get());
    }

    @Test
    public void testNewOptionalConverterEmptyString() {
        Converters.OptionalConverter<Integer> optConv =
                (Converters.OptionalConverter<Integer>) Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        Optional<Integer> opt = optConv.convert("");
        // Empty string is treated as a value that may be converted; conversion succeeds (empty string -> NumberFormatException)
        // The implementation catches IllegalArgumentException and returns Optional.empty()
        assertFalse(opt.isPresent());
    }

    /* ----------------------------------------------------------------------
     * newOptionalInt/Long/Double converters
     * ---------------------------------------------------------------------- */
    @Test
    public void testOptionalIntConverter() {
        Converters.OptionalIntConverter conv = (Converters.OptionalIntConverter) Converters.OPTIONAL_INT_CONVERTER;
        assertEquals(OptionalInt.empty(), conv.convert(""));
        assertEquals(OptionalInt.of(123), conv.convert("123"));
    }

    @Test
    public void testOptionalLongConverter() {
        Converters.OptionalLongConverter conv = (Converters.OptionalLongConverter) Converters.OPTIONAL_LONG_CONVERTER;
        assertEquals(OptionalLong.empty(), conv.convert(""));
        assertEquals(OptionalLong.of(9876543210L), conv.convert("9876543210"));
    }

    @Test
    public void testOptionalDoubleConverter() {
        Converters.OptionalDoubleConverter conv = (Converters.OptionalDoubleConverter) Converters.OPTIONAL_DOUBLE_CONVERTER;
        assertEquals(OptionalDouble.empty(), conv.convert(""));
        assertEquals(OptionalDouble.of(3.14), conv.convert("3.14"));
    }

    /* ----------------------------------------------------------------------
     * newEmptyValueConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testEmptyValueConverterReplacesEmptyString() {
        Converters.EmptyValueConverter<String> evc =
                new Converters.EmptyValueConverter<>(Converters.STRING_CONVERTER, "DEFAULT");
        assertEquals("DEFAULT", evc.convert(""));
        // Non‑empty string passes through delegate
        assertEquals("hello", evc.convert("hello"));
    }

    /* ----------------------------------------------------------------------
     * newTrimmingConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void testTrimmingConverter() {
        Converters.TrimmingConverter<String> tc = new Converters.TrimmingConverter<>(Converters.STRING_CONVERTER);
        assertEquals("trimmed", tc.convert("   trimmed   "));
    }

    @Test(expected = NullPointerException.class)
    public void testTrimmingConverterNullValue() {
        Converters.TrimmingConverter<String> tc = new Converters.TrimmingConverter<>(Converters.STRING_CONVERTER);
        tc.convert(null);
    }

    /* ----------------------------------------------------------------------
     * Minimum / Maximum / Range converters
     * ---------------------------------------------------------------------- */
    @Test
    public void testMinimumValueConverterInclusive() {
        Converter<Integer> minInc = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        assertEquals(Integer.valueOf(10), minInc.convert("10"));
        assertEquals(Integer.valueOf(20), minInc.convert("20"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumValueConverterExclusiveFails() {
        Converter<Integer> minExc = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        minExc.convert("10"); // should fail because exclusive
    }

    @Test
    public void testMaximumValueConverterInclusive() {
        Converter<Integer> maxInc = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 100, true);
        assertEquals(Integer.valueOf(100), maxInc.convert("100"));
        assertEquals(Integer.valueOf(99), maxInc.convert("99"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumValueConverterExclusiveFails() {
        Converter<Integer> maxExc = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 100, false);
        maxExc.convert("100"); // exclusive, should fail
    }

    @Test
    public void testRangeValueConverterBothInclusive() {
        Converter<Integer> range = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 5, true, 15, true);
        assertEquals(Integer.valueOf(5), range.convert("5"));
        assertEquals(Integer.valueOf(15), range.convert("15"));
        assertEquals(Integer.valueOf(10), range.convert("10"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverterOutOfRange() {
        Converter<Integer> range = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 5, true, 15, true);
        range.convert("4");
    }

    /* ----------------------------------------------------------------------
     * Pattern validating converter
     * ---------------------------------------------------------------------- */
    @Test
    public void testPatternValidatingConverterMatches() {
        Pattern pat = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
        Converters.PatternCheckConverter<String> pc = new Converters.PatternCheckConverter<>(Converters.STRING_CONVERTER, pat);
        assertEquals("2023-01-01", pc.convert("2023-01-01"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternValidatingConverterMismatch() {
        Pattern pat = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
        Converters.PatternCheckConverter<String> pc = new Converters.PatternCheckConverter<>(Converters.STRING_CONVERTER, pat);
        pc.convert("01/01/2023");
    }

    /* ----------------------------------------------------------------------
     * isOptionalConverter detection
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsOptionalConverterDetection() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));

        Converters.OptionalConverter<String> optConv =
                (Converters.OptionalConverter<String>) Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        assertTrue(Converters.isOptionalConverter(optConv));

        assertFalse(Converters.isOptionalConverter(Converters.INTEGER_CONVERTER));
    }

    /* ----------------------------------------------------------------------
     * BuiltInConverter and Ser serialization logic
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuiltInConverterFunctionality() {
        // BuiltInConverter simply delegates to the supplied function
        Converter<String> upper = Converters.BuiltInConverter.of(99, s -> s.toUpperCase());
        assertEquals("HELLO", upper.convert("hello"));
    }

    @Test
    public void testSerReadResolveMapsIdsToConverters() throws Exception {
        // The writeReplace method of BuiltInConverter returns a Ser instance.
        // We invoke it via reflection to obtain the Ser and then call readResolve.
        Converters.BuiltInConverter<String> bc = Converters.BuiltInConverter.of(0, Converters.STRING_CONVERTER);
        java.lang.reflect.Method writeReplace = Converters.BuiltInConverter.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object serObj = writeReplace.invoke(bc);
        assertTrue(serObj instanceof Converters.Ser);

        // invoke readResolve
        java.lang.reflect.Method readResolve = Converters.Ser.class.getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object resolved = readResolve.invoke(serObj);
        // id 0 corresponds to STRING_CONVERTER
        assertSame(Converters.STRING_CONVERTER, resolved);
    }

    /* ----------------------------------------------------------------------
     * getImplicitConverter – basic sanity (implementation may return null)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetImplicitConverterReturnsNullForUnknown() {
        // The small test environment does not register implicit converters,
        // so we expect null for a type that is unlikely to be implicit.
        assertNull(Converters.getImplicitConverter(UUID.class));
    }

    /* ----------------------------------------------------------------------
     * getConverterType with inheritance chain
     * ---------------------------------------------------------------------- */
    public static class BaseConverter implements Converter<String> {
        public String convert(String value) { return value; }
    }

    public static class DerivedConverter extends BaseConverter { }

    @Test
    public void testGetConverterTypeThroughSuperclass() {
        Type t = Converters.getConverterType(DerivedConverter.class);
        assertEquals(String.class, t);
    }

    /* ----------------------------------------------------------------------
     * newCollectionConverter with custom delegate (EmptyValueConverter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCollectionConverterSkipsNullsFromDelegate() {
        // Delegate that returns null for the value "null"
        Converter<String> delegate = new Converters.EmptyValueConverter<>(Converters.STRING_CONVERTER, null);
        Converters.CollectionConverter<String, List<String>> collConv =
                (Converters.CollectionConverter<String, List<String>>) Converters.newCollectionConverter(delegate, ArrayList::new);
        List<String> result = collConv.convert("a,null,b");
        // "null" is converted to null and thus skipped; result should contain only a and b
        assertThat(result, contains("a", "b"));
    }

    /* ----------------------------------------------------------------------
     * newArrayConverter with primitive array type (int[])
     * ---------------------------------------------------------------------- */
    @Test
    public void testArrayConverterWithPrimitiveIntArray() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converters.ArrayConverter<Integer, int[]> arrayConv =
                (Converters.ArrayConverter<Integer, int[]>) Converters.newArrayConverter(intConv, int[].class);
        int[] result = arrayConv.convert("1,2,3");
        assertArrayEquals(new int[]{1, 2, 3}, result);
    }

    /* ----------------------------------------------------------------------
     * Ensure that RangeCheckConverter correctly handles null delegate result
     * ---------------------------------------------------------------------- */
    @Test
    public void testRangeCheckConverterPassesThroughNull() {
        // Delegate that always returns null
        Converter<String> nullDelegate = value -> null;
        Converters.RangeCheckConverter<String> rc = new Converters.RangeCheckConverter<>(Comparator.naturalOrder(),
                nullDelegate, "a", true, "z", true);
        assertNull(rc.convert("anything"));
    }
}
