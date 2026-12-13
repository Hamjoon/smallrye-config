package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.io.*;
import java.net.InetAddress;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    /* ---------- wrapPrimitiveType ---------- */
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

    /* ---------- getConverterType ---------- */
    static class MyStringConverter implements Converter<String> {
        public String convert(String value) { return value; }
    }

    static class SubStringConverter extends MyStringConverter { }

    static class BadConverter implements Converter<String> {
        // Implements Converter but does not declare a generic type argument (raw type)
        public String convert(String value) { return value; }
    }

    @Test
    public void testGetConverterTypeDirect() {
        // Direct implementation
        Type t = Converters.getConverterType(MyStringConverter.class);
        assertEquals(String.class, t);
    }

    @Test
    public void testGetConverterTypeInherited() {
        // Inherited implementation
        Type t = Converters.getConverterType(SubStringConverter.class);
        assertEquals(String.class, t);
    }

    @Test
    public void testGetConverterTypeObjectReturnsNull() {
        assertNull(Converters.getConverterType(Object.class));
    }

    @Test(expected = IllegalStateException.class)
    public void testGetConverterTypeInvalidNumberOfTypeArguments() {
        // A class that implements Converter with a raw type (no generic arguments)
        // The reflection code will find the ParameterizedType but the raw type has no arguments,
        // causing the IllegalStateException defined in ConfigMessages.msg.singleTypeConverter.
        Converters.getConverterType(BadConverter.class);
    }

    /* ---------- newCollectionConverter ---------- */
    @Test
    public void testNewCollectionConverter() {
        Converter<List<Integer>> listConverter = Converters.newCollectionConverter(
                Converters.INTEGER_CONVERTER,
                size -> new ArrayList<>(size));

        List<Integer> list = listConverter.convert("1, 2,3");
        assertEquals(Arrays.asList(1, 2, 3), list);

        // empty string -> null (as per CollectionConverter)
        assertNull(listConverter.convert(""));
    }

    /* ---------- newArrayConverter ---------- */
    @Test
    public void testNewArrayConverter() {
        Converter<Integer[]> arrayConverter = Converters.newArrayConverter(
                Converters.INTEGER_CONVERTER,
                Integer[].class);

        Integer[] result = arrayConverter.convert("4,5,6");
        assertArrayEquals(new Integer[]{4,5,6}, result);

        // empty string -> null
        assertNull(arrayConverter.convert(""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverterNonArrayType() {
        // Passing a non‑array class should raise an IllegalArgumentException
        Converters.newArrayConverter(Converters.INTEGER_CONVERTER, Integer.class);
    }

    /* ---------- newMapConverter ---------- */
    @Test
    public void testNewMapConverterSimple() {
        Converter<Map<String, String>> mapConverter = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                HashMap::new);

        Map<String, String> map = mapConverter.convert("a=1;b=2");
        assertEquals(2, map.size());
        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("b"));
    }

    @Test
    public void testNewMapConverterEscapedCharacters() {
        Converter<Map<String, String>> mapConverter = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                HashMap::new);

        // key contains escaped '=', value contains escaped ';'
        Map<String, String> map = mapConverter.convert("k\\=ey=val\\;ue");
        assertEquals(1, map.size());
        assertEquals("val;ue", map.get("k=ey"));
    }

    /* ---------- Optional converters ---------- */
    @Test
    public void testOptionalConverterEmptyAndNonEmpty() {
        Converter<Optional<String>> optConverter = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        assertFalse(optConverter.convert("").isPresent());
        assertEquals(Optional.of("hello"), optConverter.convert("hello"));
    }

    @Test
    public void testOptionalIntConverter() {
        Converter<OptionalInt> optInt = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        assertFalse(optInt.convert("").isPresent());
        assertEquals(OptionalInt.of(42), optInt.convert("42"));
    }

    @Test
    public void testOptionalLongConverter() {
        Converter<OptionalLong> optLong = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        assertFalse(optLong.convert("").isPresent());
        assertEquals(OptionalLong.of(123456789L), optLong.convert("123456789"));
    }

    @Test
    public void testOptionalDoubleConverter() {
        Converter<OptionalDouble> optDouble = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        assertFalse(optDouble.convert("").isPresent());
        assertEquals(OptionalDouble.of(3.14), optDouble.convert("3.14"));
    }

    /* ---------- EmptyValueConverter ---------- */
    @Test
    public void testEmptyValueConverterWithExplicitEmpty() {
        Converter<Integer> cv = Converters.newEmptyValueConverter(Converters.INTEGER_CONVERTER, 0);
        assertEquals(Integer.valueOf(0), cv.convert(""));
        assertEquals(Integer.valueOf(7), cv.convert("7"));
    }

    @Test
    public void testEmptyValueConverterWithoutExplicitEmpty() {
        // Delegates directly to INTEGER_CONVERTER when not empty
        Converter<Integer> cv = Converters.newEmptyValueConverter(Converters.INTEGER_CONVERTER);
        assertEquals(Integer.valueOf(9), cv.convert("9"));
        // Empty string is delegated to INTEGER_CONVERTER which throws NumberFormatException
        try {
            cv.convert("");
            fail("Expected NumberFormatException");
        } catch (NumberFormatException e) {
            // expected
        }
    }

    /* ---------- TrimmingConverter ---------- */
    @Test
    public void testTrimmingConverter() {
        Converter<String> trim = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        assertEquals("text", trim.convert("  text  "));
    }

    @Test(expected = NullPointerException.class)
    public void testTrimmingConverterNull() {
        Converter<String> trim = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        trim.convert(null);
    }

    /* ---------- Minimum / Maximum / Range converters ---------- */
    @Test
    public void testMinimumValueConverterInclusive() {
        Converter<Integer> minInc = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 5, true);
        assertEquals(Integer.valueOf(5), minInc.convert("5"));
        assertEquals(Integer.valueOf(10), minInc.convert("10"));
    }

    @Test
    public void testMinimumValueConverterExclusive() {
        Converter<Integer> minExc = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 5, false);
        try {
            minExc.convert("5");
            fail("Expected IllegalArgumentException for exclusive minimum");
        } catch (IllegalArgumentException e) {
            // expected
        }
        assertEquals(Integer.valueOf(6), minExc.convert("6"));
    }

    @Test
    public void testMaximumValueConverterInclusive() {
        Converter<Integer> maxInc = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        assertEquals(Integer.valueOf(10), maxInc.convert("10"));
        assertEquals(Integer.valueOf(3), maxInc.convert("3"));
    }

    @Test
    public void testMaximumValueConverterExclusive() {
        Converter<Integer> maxExc = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        try {
            maxExc.convert("10");
            fail("Expected IllegalArgumentException for exclusive maximum");
        } catch (IllegalArgumentException e) {
            // expected
        }
        assertEquals(Integer.valueOf(9), maxExc.convert("9"));
    }

    @Test
    public void testRangeValueConverterBothInclusive() {
        Converter<Integer> range = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 5, true, 10, true);
        assertEquals(Integer.valueOf(5), range.convert("5"));
        assertEquals(Integer.valueOf(10), range.convert("10"));
        assertEquals(Integer.valueOf(7), range.convert("7"));
    }

    @Test
    public void testRangeValueConverterExclusiveBoundaries() {
        Converter<Integer> range = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 5, false, 10, false);
        try {
            range.convert("5");
            fail("Expected exception for value equal to exclusive minimum");
        } catch (IllegalArgumentException ignored) {}
        try {
            range.convert("10");
            fail("Expected exception for value equal to exclusive maximum");
        } catch (IllegalArgumentException ignored) {}
        assertEquals(Integer.valueOf(6), range.convert("6"));
        assertEquals(Integer.valueOf(9), range.convert("9"));
    }

    @Test
    public void testMinimumValueStringConverter() {
        // Uses the string‑based factory; underlying delegate is INTEGER_CONVERTER
        Converter<Integer> minStr = Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, "8", true);
        assertEquals(Integer.valueOf(8), minStr.convert("8"));
        try {
            minStr.convert("7");
            fail("Expected exception for value below string‑based minimum");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testMaximumValueStringConverter() {
        Converter<Integer> maxStr = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "20", true);
        assertEquals(Integer.valueOf(20), maxStr.convert("20"));
        try {
            maxStr.convert("21");
            fail("Expected exception for value above string‑based maximum");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testRangeValueStringConverter() {
        Converter<Integer> rangeStr = Converters.rangeValueStringConverter(
                Converters.INTEGER_CONVERTER, "3", true, "7", true);
        assertEquals(Integer.valueOf(3), rangeStr.convert("3"));
        assertEquals(Integer.valueOf(7), rangeStr.convert("7"));
        try {
            rangeStr.convert("2");
            fail("Expected exception for below range");
        } catch (IllegalArgumentException ignored) {}
        try {
            rangeStr.convert("8");
            fail("Expected exception for above range");
        } catch (IllegalArgumentException ignored) {}
    }

    /* ---------- PatternValidatingConverter ---------- */
    @Test
    public void testPatternValidatingConverterSuccess() {
        Converter<String> patConv = Converters.patternValidatingConverter(
                Converters.STRING_CONVERTER,
                Pattern.compile("[a-z]+"));
        assertEquals("abc", patConv.convert("abc"));
    }

    @Test
    public void testPatternValidatingConverterFailure() {
        Converter<String> patConv = Converters.patternValidatingConverter(
                Converters.STRING_CONVERTER,
                "[0-9]+"); // uses the overload that takes a String pattern
        try {
            patConv.convert("xyz");
            fail("Expected IllegalArgumentException for pattern mismatch");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ---------- isOptionalConverter ---------- */
    @Test
    public void testIsOptionalConverterDetection() {
        Converter<Optional<String>> opt = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        assertTrue(Converters.isOptionalConverter(opt));

        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));

        // Non‑optional converter should return false
        assertFalse(Converters.isOptionalConverter(Converters.INTEGER_CONVERTER));
    }

    /* ---------- BuiltInConverter serialization (Ser) ---------- */
    @Test
    public void testBuiltInConverterSerialization() throws Exception {
        // Serialize INTEGER_CONVERTER (which is a BuiltInConverter)
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(Converters.INTEGER_CONVERTER);
        }

        // Deserialize
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        try (ObjectInputStream ois = new ObjectInputStream(bais)) {
            Object obj = ois.readObject();
            // The deserialized object should be the same static instance
            assertSame(Converters.INTEGER_CONVERTER, obj);
        }
    }

    /* ---------- Direct PatternCheckConverter test ---------- */
    @Test
    public void testDirectPatternCheckConverter() {
        Converters.PatternCheckConverter<String> checker =
                new Converters.PatternCheckConverter<>(Converters.STRING_CONVERTER, Pattern.compile("foo"));
        assertEquals("foo", checker.convert("foo"));
        try {
            checker.convert("bar");
            fail("Expected IllegalArgumentException for non‑matching pattern");
        } catch (IllegalArgumentException ignored) {}
    }

    /* ---------- Direct RangeCheckConverter test ---------- */
    @Test
    public void testDirectRangeCheckConverter() {
        Converters.RangeCheckConverter<Integer> range =
                new Converters.RangeCheckConverter<>(Comparator.naturalOrder(),
                        Converters.INTEGER_CONVERTER,
                        5, true,
                        10, true);
        assertEquals(Integer.valueOf(7), range.convert("7"));
        try {
            range.convert("4");
            fail("Expected exception for below minimum");
        } catch (IllegalArgumentException ignored) {}
        try {
            range.convert("11");
            fail("Expected exception for above maximum");
        } catch (IllegalArgumentException ignored) {}
    }

    /* ---------- ConfigValueConverter behavior (should always throw) ---------- */
    @Test(expected = IllegalStateException.class)
    public void testConfigValueConverterAlwaysThrows() {
        Converters.ConfigValueConverter cvc = new Converters.ConfigValueConverter();
        cvc.convert("any");
    }
}
