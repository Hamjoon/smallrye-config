package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    /* ---------- wrapPrimitiveType ---------- */

    @Test
    public void testWrapPrimitiveType() {
        assertEquals(Integer.class, Converters.wrapPrimitiveType(int.class));
        assertEquals(Boolean.class, Converters.wrapPrimitiveType(boolean.class));
        assertEquals(Void.class, Converters.wrapPrimitiveType(void.class));
    }

    /* ---------- getConverterType ---------- */

    // simple generic converter
    public static class StringConv implements Converter<String> {
        public String convert(String value) { return value; }
    }

    // raw (non‑generic) converter
    public static class RawConv implements Converter {
        public Object convert(Object value) { return value; }
    }

    @Test
    public void testGetConverterType() {
        // generic implementation – should return java.lang.String
        assertEquals(String.class, Converters.getConverterType(StringConv.class));

        // raw implementation – should walk up hierarchy and finally return null
        assertNull(Converters.getConverterType(RawConv.class));

        // Object.class is a special case that returns null directly
        assertNull(Converters.getConverterType(Object.class));
    }

    @Test(expected = IllegalStateException.class)
    public void testGetConverterTypeInvalidParameterized() {
        // a converter that implements Converter with two type arguments (synthetic for the test)
        class BadConverter implements Converter<String>, Converter<Integer> {
            public String convert(String v) { return v; }
            public Integer convert(Integer v) { return v; }
        }
        // The above class is illegal for the library – the method will eventually hit the
        // ConfigMessages.msg.singleTypeConverter() path and throw IllegalStateException.
        Converters.getConverterType(BadConverter.class);
    }

    /* ---------- newCollectionConverter ---------- */

    @Test
    public void testNewCollectionConverter() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<Collection<Integer>> colConv = Converters.newCollectionConverter(intConv, size -> new ArrayList<>(size));

        Collection<Integer> result = colConv.convert(" 1 , 2 ,3 ");
        assertNotNull(result);
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(result));

        // empty input yields null (as per implementation)
        assertNull(colConv.convert(""));
    }

    /* ---------- newArrayConverter ---------- */

    @Test
    public void testNewArrayConverter() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<Integer[]> arrConv = Converters.newArrayConverter(intConv, Integer[].class);

        Integer[] arr = arrConv.convert("10,20,30");
        assertArrayEquals(new Integer[]{10, 20, 30}, arr);

        // empty string → null
        assertNull(arrConv.convert(""));
    }

    @Test
    public void testNewArrayConverterWithPrimitiveArray() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<int[]> intArrayConv = Converters.newArrayConverter(intConv, int[].class);

        int[] arr = intArrayConv.convert("5,6,7");
        assertArrayEquals(new int[]{5, 6, 7}, arr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverterInvalidType() {
        Converter<String> strConv = Converters.newTrimmingConverter(value -> value);
        // String.class is not an array – should throw the configured IllegalArgumentException
        Converters.newArrayConverter(strConv, String.class);
    }

    /* ---------- newMapConverter ---------- */

    @Test
    public void testNewMapConverterSimple() {
        Converter<String> strConv = Converters.newTrimmingConverter(value -> value);
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<Map<String, Integer>> mapConv = Converters.newMapConverter(strConv, intConv, HashMap::new);

        Map<String, Integer> map = mapConv.convert("a=1;b=2;c=3");
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));
    }

    @Test
    public void testNewMapConverterEscaping() {
        Converter<String> strConv = Converters.newTrimmingConverter(value -> value);
        Converter<String> valConv = Converters.newTrimmingConverter(value -> value);
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(strConv, valConv, HashMap::new);

        // key contains an escaped '=', value contains an escaped ';'
        String src = "k\\=ey=val\\;ue;normal=ok";
        Map<String, String> map = mapConv.convert(src);
        assertEquals(2, map.size());
        assertEquals("val;ue", map.get("k=ey"));
        assertEquals("ok", map.get("normal"));
    }

    /* ---------- Optional converters ---------- */

    @Test
    public void testOptionalConverter() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(intConv);

        assertEquals(Optional.empty(), optConv.convert(""));
        assertEquals(Optional.of(42), optConv.convert("42"));
    }

    @Test
    public void testOptionalIntConverter() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converters.OptionalIntConverter optIntConv = (Converters.OptionalIntConverter) Converters.newOptionalIntConverter(intConv);

        assertEquals(OptionalInt.empty(), optIntConv.convert(""));
        assertEquals(OptionalInt.of(7), optIntConv.convert("7"));
    }

    @Test
    public void testOptionalLongConverter() {
        Converter<Long> longConv = Converters.newTrimmingConverter(value -> Long.valueOf(value));
        Converters.OptionalLongConverter optLongConv = (Converters.OptionalLongConverter) Converters.newOptionalLongConverter(longConv);

        assertEquals(OptionalLong.empty(), optLongConv.convert(""));
        assertEquals(OptionalLong.of(123L), optLongConv.convert("123"));
    }

    @Test
    public void testOptionalDoubleConverter() {
        Converter<Double> doubleConv = Converters.newTrimmingConverter(value -> Double.valueOf(value));
        Converters.OptionalDoubleConverter optDoubleConv = (Converters.OptionalDoubleConverter) Converters.newOptionalDoubleConverter(doubleConv);

        assertEquals(OptionalDouble.empty(), optDoubleConv.convert(""));
        assertEquals(OptionalDouble.of(3.14), optDoubleConv.convert("3.14"));
    }

    /* ---------- EmptyValueConverter ---------- */

    @Test
    public void testEmptyValueConverter() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converters.EmptyValueConverter<Integer> evc = new Converters.EmptyValueConverter<>(intConv, -1);

        // empty string → emptyValue
        assertEquals(Integer.valueOf(-1), evc.convert(""));

        // normal conversion
        assertEquals(Integer.valueOf(5), evc.convert("5"));

        // delegate returns null → emptyValue
        Converter<Integer> nullReturning = v -> null;
        Converters.EmptyValueConverter<Integer> evc2 = new Converters.EmptyValueConverter<>(nullReturning, 99);
        assertEquals(Integer.valueOf(99), evc2.convert("anything"));
    }

    /* ---------- TrimmingConverter ---------- */

    @Test
    public void testTrimmingConverter() {
        Converter<String> identity = value -> value;
        Converters.TrimmingConverter<String> tc = new Converters.TrimmingConverter<>(identity);

        assertEquals("trimmed", tc.convert("  trimmed  "));
    }

    @Test(expected = NullPointerException.class)
    public void testTrimmingConverterNullInput() {
        Converter<String> identity = value -> value;
        Converters.TrimmingConverter<String> tc = new Converters.TrimmingConverter<>(identity);
        tc.convert(null); // should throw ConfigMessages.msg.converterNullValue()
    }

    /* ---------- PatternCheckConverter ---------- */

    @Test
    public void testPatternCheckConverterMatches() {
        Converter<String> identity = v -> v;
        Pattern pattern = Pattern.compile("\\d+");
        Converters.PatternCheckConverter<String> pcc = new Converters.PatternCheckConverter<>(identity, pattern);

        assertEquals("12345", pcc.convert("12345"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternCheckConverterNoMatch() {
        Converter<String> identity = v -> v;
        Pattern pattern = Pattern.compile("\\d+");
        Converters.PatternCheckConverter<String> pcc = new Converters.PatternCheckConverter<>(identity, pattern);
        pcc.convert("abc"); // should raise ConfigMessages.msg.valueNotMatchPattern(...)
    }

    /* ---------- RangeCheckConverter (minimum / maximum / range) ---------- */

    @Test
    public void testMinimumValueConverterInclusive() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<Integer> minConv = Converters.minimumValueConverter(intConv, 10, true);
        assertEquals(Integer.valueOf(10), minConv.convert("10"));
        assertEquals(Integer.valueOf(15), minConv.convert("15"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumValueConverterExclusive() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<Integer> minConv = Converters.minimumValueConverter(intConv, 10, false);
        // 10 is not allowed because exclusive
        minConv.convert("10");
    }

    @Test
    public void testMaximumValueConverterInclusive() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<Integer> maxConv = Converters.maximumValueConverter(intConv, 20, true);
        assertEquals(Integer.valueOf(20), maxConv.convert("20"));
        assertEquals(Integer.valueOf(5), maxConv.convert("5"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumValueConverterExclusive() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<Integer> maxConv = Converters.maximumValueConverter(intConv, 20, false);
        // 20 is not allowed because exclusive
        maxConv.convert("20");
    }

    @Test
    public void testRangeValueConverterBothInclusive() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<Integer> rangeConv = Converters.rangeValueConverter(intConv, 5, true, 15, true);
        assertEquals(Integer.valueOf(5), rangeConv.convert("5"));
        assertEquals(Integer.valueOf(15), rangeConv.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConv.convert("10"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverterOutOfRange() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<Integer> rangeConv = Converters.rangeValueConverter(intConv, 5, true, 15, true);
        rangeConv.convert("4"); // below minimum
    }

    @Test
    public void testMinimumValueStringConverter() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<Integer> minStrConv = Converters.minimumValueStringConverter(intConv, "100", true);
        assertEquals(Integer.valueOf(100), minStrConv.convert("100"));
    }

    @Test
    public void testMaximumValueStringConverter() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<Integer> maxStrConv = Converters.maximumValueStringConverter(intConv, "200", false);
        assertEquals(Integer.valueOf(199), maxStrConv.convert("199"));
    }

    @Test
    public void testRangeValueStringConverter() {
        Converter<Integer> intConv = Converters.newTrimmingConverter(value -> Integer.valueOf(value));
        Converter<Integer> rangeStrConv = Converters.rangeValueStringConverter(intConv, "10", true, "20", true);
        assertEquals(Integer.valueOf(15), rangeStrConv.convert("15"));
    }

    /* ---------- isOptionalConverter ---------- */

    @Test
    public void testIsOptionalConverter() {
        // OptionalConverter instance
        Converter<String> strConv = Converters.newTrimmingConverter(v -> v);
        Converter<Optional<String>> optConv = Converters.newOptionalConverter(strConv);
        assertTrue(Converters.isOptionalConverter(optConv));

        // Non‑optional converter
        assertFalse(Converters.isOptionalConverter(strConv));
    }

    /* ---------- ConfigValueConverter (exception path) ---------- */

    @Test(expected = IllegalStateException.class)
    public void testConfigValueConverterThrows() {
        Converters.ConfigValueConverter cvc = new Converters.ConfigValueConverter();
        cvc.convert("any");
    }

    /* ---------- BuiltInConverter serialization via Ser ---------- */

    @Test
    public void testBuiltInConverterSerialization() throws Exception {
        // Build a simple BuiltInConverter that returns the trimmed string
        Converter<String> delegate = Converters.newTrimmingConverter(value -> value);
        Converters.BuiltInConverter<String> builtin = Converters.BuiltInConverter.of(0, delegate);

        // Serialize
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(builtin);
        }

        // Deserialize – the Ser readResolve should give us back the original converter (STRING_CONVERTER)
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        Converter<?> deserialized;
        try (ObjectInputStream in = new ObjectInputStream(bis)) {
            deserialized = (Converter<?>) in.readObject();
        }

        // The deserialized converter should behave like the original – trimming is applied
        assertEquals("trim", deserialized.convert("  trim  "));
    }

    /* ---------- Additional sanity checks for primitive wrappers ---------- */

    @Test
    public void testWrapPrimitiveTypeAllSupported() {
        Map<Class<?>, Class<?>> expected = new HashMap<>();
        expected.put(byte.class, Byte.class);
        expected.put(short.class, Short.class);
        expected.put(int.class, Integer.class);
        expected.put(long.class, Long.class);
        expected.put(float.class, Float.class);
        expected.put(double.class, Double.class);
        expected.put(char.class, Character.class);
        expected.put(boolean.class, Boolean.class);
        expected.put(void.class, Void.class);

        for (Map.Entry<Class<?>, Class<?>> e : expected.entrySet()) {
            assertEquals(e.getValue(), Converters.wrapPrimitiveType(e.getKey()));
        }
    }

    /* ---------- Test that newTrimmingConverter rejects null delegate (defensive) ---------- */

    @Test(expected = NullPointerException.class)
    public void testNewTrimmingConverterNullDelegate() {
        // The constructor of TrimmingConverter will call the super constructor which checks for null.
        new Converters.TrimmingConverter<>(null);
    }

    /* ---------- Test newEmptyValueConverter overload with non‑null empty value ---------- */

    @Test
    public void testNewEmptyValueConverterWithNonNullEmptyValue() {
        Converter<Integer> delegate = value -> Integer.valueOf(value);
        Converter<Integer> evc = Converters.newEmptyValueConverter(delegate, 0);
        // Empty string → 0 (empty value)
        assertEquals(Integer.valueOf(0), evc.convert(""));
        // Normal conversion
        assertEquals(Integer.valueOf(42), evc.convert("42"));
    }
}
