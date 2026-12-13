package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.io.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.util.*;
import java.util.function.IntFunction;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    /* -------------------------------------------------------
     *  Helper converter used for generic getConverterType tests
     * ------------------------------------------------------- */
    public static class StringMyConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /* -------------------------------------------------------
     *  getConverterType()
     * ------------------------------------------------------- */
    @Test
    public void testGetConverterTypeDirect() {
        // class directly implements Converter<String>
        Type type = Converters.getConverterType(StringMyConverter.class);
        assertEquals(String.class, type);
    }

    @Test
    public void testGetConverterTypeInheritance() {
        // subclass does not declare the generic interface itself
        class Sub extends StringMyConverter {}
        Type type = Converters.getConverterType(Sub.class);
        assertEquals(String.class, type);
    }

    @Test
    public void testGetConverterTypeNoConverter() {
        // Object does not implement Converter
        assertNull(Converters.getConverterType(Object.class));
    }

    /* -------------------------------------------------------
     *  wrapPrimitiveType()
     * ------------------------------------------------------- */
    @Test
    public void testWrapPrimitiveType() {
        assertEquals(Byte.class, Converters.wrapPrimitiveType(byte.class));
        assertEquals(Void.class, Converters.wrapPrimitiveType(void.class));
        assertNull(Converters.wrapPrimitiveType(String.class)); // not primitive
    }

    /* -------------------------------------------------------
     *  newArrayConverter()
     * ------------------------------------------------------- */
    @Test
    public void testNewArrayConverterHappyPath() {
        Converter<Integer[]> arrayConv = Converters.newArrayConverter(Converters.INTEGER_CONVERTER, Integer[].class);
        Integer[] result = arrayConv.convert("1,2,3");
        assertArrayEquals(new Integer[]{1, 2, 3}, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverterNotArray() {
        // Should throw because List.class is not an array type
        Converters.newArrayConverter(Converters.INTEGER_CONVERTER, List.class);
    }

    @Test
    public void testArrayConverterEmptyStringReturnsNull() {
        Converter<Integer[]> arrayConv = Converters.newArrayConverter(Converters.INTEGER_CONVERTER, Integer[].class);
        assertNull(arrayConv.convert(""));
    }

    /* -------------------------------------------------------
     *  newCollectionConverter()
     * ------------------------------------------------------- */
    @Test
    public void testNewCollectionConverterList() {
        Converter<List<Integer>> collConv = Converters.newCollectionConverter(Converters.INTEGER_CONVERTER, size -> new ArrayList<>(size));
        List<Integer> list = collConv.convert("10,20,30");
        assertEquals(Arrays.asList(10, 20, 30), list);
    }

    @Test
    public void testCollectionConverterEmptyStringReturnsNull() {
        Converter<List<Integer>> collConv = Converters.newCollectionConverter(Converters.INTEGER_CONVERTER, size -> new ArrayList<>(size));
        assertNull(collConv.convert(""));
    }

    /* -------------------------------------------------------
     *  newMapConverter()
     * ------------------------------------------------------- */
    @Test
    public void testNewMapConverterSimple() {
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                size -> new HashMap<>(size));

        Map<String, String> map = mapConv.convert("k1=v1;k2=v2");
        assertEquals(2, map.size());
        assertEquals("v1", map.get("k1"));
        assertEquals("v2", map.get("k2"));
    }

    @Test
    public void testMapConverterEscapedSeparators() {
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                size -> new HashMap<>(size));

        // key contains escaped '=', value contains escaped ';'
        Map<String, String> map = mapConv.convert("k\\=ey=va\\;lue");
        assertEquals(1, map.size());
        assertEquals("va;lue", map.get("k=ey"));
    }

    @Test
    public void testMapConverterEmptyReturnsNull() {
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                size -> new HashMap<>(size));

        assertNull(mapConv.convert(""));
    }

    /* -------------------------------------------------------
     *  Optional converters
     * ------------------------------------------------------- */
    @Test
    public void testOptionalConverterEmptyString() {
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        Optional<Integer> result = optConv.convert("");
        assertFalse(result.isPresent());
    }

    @Test
    public void testOptionalConverterNonEmpty() {
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        Optional<Integer> result = optConv.convert("42");
        assertTrue(result.isPresent());
        assertEquals(Integer.valueOf(42), result.get());
    }

    @Test
    public void testOptionalIntConverter() {
        Converter<OptionalInt> optInt = Converters.OPTIONAL_INT_CONVERTER;
        assertFalse(optInt.convert("").isPresent());
        assertEquals(7, optInt.convert("7").getAsInt());
    }

    @Test
    public void testOptionalLongConverter() {
        Converter<OptionalLong> optLong = Converters.OPTIONAL_LONG_CONVERTER;
        assertFalse(optLong.convert("").isPresent());
        assertEquals(123456789L, optLong.convert("123456789").getAsLong());
    }

    @Test
    public void testOptionalDoubleConverter() {
        Converter<OptionalDouble> optDouble = Converters.OPTIONAL_DOUBLE_CONVERTER;
        assertFalse(optDouble.convert("").isPresent());
        assertEquals(3.14, optDouble.convert("3.14").getAsDouble(), 0.00001);
    }

    /* -------------------------------------------------------
     *  EmptyValueConverter
     * ------------------------------------------------------- */
    @Test
    public void testEmptyValueConverterReplacesEmptyWithDefault() {
        Converter<String> emptyConv = Converters.newEmptyValueConverter(Converters.STRING_CONVERTER, "default");
        assertEquals("default", emptyConv.convert(""));
        assertEquals("value", emptyConv.convert("value"));
    }

    @Test
    public void testEmptyValueConverterNullEmptyValueActsAsDelegate() {
        Converter<String> conv = Converters.newEmptyValueConverter(Converters.STRING_CONVERTER);
        assertEquals("foo", conv.convert("foo"));
        assertEquals("", conv.convert(""));
    }

    /* -------------------------------------------------------
     *  TrimmingConverter
     * ------------------------------------------------------- */
    @Test
    public void testTrimmingConverterRemovesWhitespace() {
        Converter<String> trimConv = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        assertEquals("abc", trimConv.convert("  abc  "));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTrimmingConverterNullInputThrows() {
        Converter<String> trimConv = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        trimConv.convert(null);
    }

    /* -------------------------------------------------------
     *  PatternCheckConverter
     * ------------------------------------------------------- */
    @Test
    public void testPatternCheckConverterMatches() {
        Pattern pattern = Pattern.compile("\\d+");
        Converter<String> patConv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, pattern);
        assertEquals("12345", patConv.convert("12345"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternCheckConverterMismatch() {
        Pattern pattern = Pattern.compile("\\d+");
        Converter<String> patConv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, pattern);
        patConv.convert("abc");
    }

    @Test
    public void testPatternValidatingConverterStringOverload() {
        Converter<String> patConv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, "\\w+");
        assertEquals("hello", patConv.convert("hello"));
    }

    /* -------------------------------------------------------
     *  RangeCheckConverter (minimum / maximum / range)
     * ------------------------------------------------------- */
    @Test
    public void testMinimumValueConverterInclusive() {
        Converter<Integer> minConv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        assertEquals(Integer.valueOf(10), minConv.convert("10"));
        assertEquals(Integer.valueOf(15), minConv.convert("15"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumValueConverterExclusiveFailure() {
        Converter<Integer> minConv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        minConv.convert("10"); // should fail because exclusive
    }

    @Test
    public void testMaximumValueConverterInclusive() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 20, true);
        assertEquals(Integer.valueOf(20), maxConv.convert("20"));
        assertEquals(Integer.valueOf(5), maxConv.convert("5"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumValueConverterExclusiveFailure() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 20, false);
        maxConv.convert("20"); // exclusive failure
    }

    @Test
    public void testRangeValueConverterBothInclusive() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 5, true, 15, true);
        assertEquals(Integer.valueOf(5), rangeConv.convert("5"));
        assertEquals(Integer.valueOf(15), rangeConv.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConv.convert("10"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverterBelowMinimum() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 5, true, 15, true);
        rangeConv.convert("4");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverterAboveMaximum() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 5, true, 15, true);
        rangeConv.convert("16");
    }

    @Test
    public void testMinimumValueStringConverter() {
        // delegate is Integer converter, string "10" parsed to Integer 10
        Converter<Integer> minStrConv = Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, "10", true);
        assertEquals(Integer.valueOf(12), minStrConv.convert("12"));
    }

    @Test
    public void testMaximumValueStringConverter() {
        Converter<Integer> maxStrConv = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "30", false);
        assertEquals(Integer.valueOf(29), maxStrConv.convert("29"));
    }

    @Test
    public void testRangeValueStringConverter() {
        Converter<Integer> rangeStrConv = Converters.rangeValueStringConverter(Converters.INTEGER_CONVERTER,
                "5", true, "10", true);
        assertEquals(Integer.valueOf(7), rangeStrConv.convert("7"));
    }

    /* -------------------------------------------------------
     *  isOptionalConverter()
     * ------------------------------------------------------- */
    @Test
    public void testIsOptionalConverterDetection() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));

        Converter<Optional<String>> optStr = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        assertTrue(Converters.isOptionalConverter(optStr));

        assertFalse(Converters.isOptionalConverter(Converters.INTEGER_CONVERTER));
    }

    /* -------------------------------------------------------
     *  ConfigValueConverter (should always throw)
     * ------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testConfigValueConverterAlwaysThrows() {
        Converters.CONFIG_VALUE_CONVERTER.convert("any");
    }

    /* -------------------------------------------------------
     *  BuiltInConverter serialization (writeReplace / readResolve)
     * ------------------------------------------------------- */
    @Test
    public void testBuiltInConverterSerializationIdentity() throws Exception {
        // Serialize STRING_CONVERTER and deserialize
        BuiltInConverter<String> original = (BuiltInConverter<String>) Converters.STRING_CONVERTER;

        byte[] data;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(original);
            out.flush();
            data = bos.toByteArray();
        }

        Object deserialized;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(data))) {
            deserialized = in.readObject();
        }

        // The deserialized object should be the same static instance
        assertSame(Converters.STRING_CONVERTER, deserialized);
    }

    /* -------------------------------------------------------
     *  ArrayConverter internal copyArray handling (primitive array)
     * ------------------------------------------------------- */
    @Test
    public void testArrayConverterWithEmptyElements() {
        // Input contains empty items, they should be ignored and array size reduced
        Converter<int[]> intArrayConv = Converters.newArrayConverter(Converters.INTEGER_CONVERTER, int[].class);
        int[] result = intArrayConv.convert("1,,2, ,3");
        assertArrayEquals(new int[]{1, 2, 3}, result);
    }

    /* -------------------------------------------------------
     *  MapConverter ignores malformed entries (throws)
     * ------------------------------------------------------- */
    @Test(expected = NoSuchElementException.class)
    public void testMapConverterMalformedInputThrows() {
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                size -> new HashMap<>(size));
        // Missing '=' separator
        mapConv.convert("invalidEntry");
    }

    /* -------------------------------------------------------
     *  TrimmingConverter combined with EmptyValueConverter
     * ------------------------------------------------------- */
    @Test
    public void testCombinedTrimmingAndEmptyValueConverter() {
        // Empty after trimming should yield default value
        Converter<String> combined = Converters.newTrimmingConverter(
                Converters.newEmptyValueConverter(Converters.STRING_CONVERTER, "default"));
        assertEquals("default", combined.convert("   "));
        assertEquals("value", combined.convert("  value  "));
    }

    /* -------------------------------------------------------
     *  Ensure that the built‑in primitive wrappers work as expected
     * ------------------------------------------------------- */
    @Test
    public void testPrimitiveWrapperMapContainsAllEntries() {
        Map<Class<?>, Class<?>> primitiveMap = Converters.PRIMITIVE_TYPES;
        assertEquals(Byte.class, primitiveMap.get(byte.class));
        assertEquals(Short.class, primitiveMap.get(short.class));
        assertEquals(Integer.class, primitiveMap.get(int.class));
        assertEquals(Long.class, primitiveMap.get(long.class));
        assertEquals(Float.class, primitiveMap.get(float.class));
        assertEquals(Double.class, primitiveMap.get(double.class));
        assertEquals(Character.class, primitiveMap.get(char.class));
        assertEquals(Boolean.class, primitiveMap.get(boolean.class));
        assertEquals(Void.class, primitiveMap.get(void.class));
        assertEquals(9, primitiveMap.size());
    }

    /* -------------------------------------------------------
     *  Verify that newOptionalIntConverter returns the same static instance
     * ------------------------------------------------------- */
    @Test
    public void testNewOptionalIntConverterReturnsStaticInstance() {
        Converter<OptionalInt> created = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        assertSame(Converters.OPTIONAL_INT_CONVERTER, created);
    }

    /* -------------------------------------------------------
     *  Verify that newOptionalLongConverter returns the same static instance
     * ------------------------------------------------------- */
    @Test
    public void testNewOptionalLongConverterReturnsStaticInstance() {
        Converter<OptionalLong> created = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        assertSame(Converters.OPTIONAL_LONG_CONVERTER, created);
    }

    /* -------------------------------------------------------
     *  Verify that newOptionalDoubleConverter returns the same static instance
     * ------------------------------------------------------- */
    @Test
    public void testNewOptionalDoubleConverterReturnsStaticInstance() {
        Converter<OptionalDouble> created = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        assertSame(Converters.OPTIONAL_DOUBLE_CONVERTER, created);
    }

    /* -------------------------------------------------------
     *  Verify that Class converter works for known class
     * ------------------------------------------------------- */
    @Test
    public void testClassConverterValidClass() {
        Converter<Class<?>> classConv = Converters.CLASS_CONVERTER;
        Class<?> result = classConv.convert("java.lang.String");
        assertEquals(String.class, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testClassConverterInvalidClass() {
        Converters.CLASS_CONVERTER.convert("non.existing.ClassName");
    }

    /* -------------------------------------------------------
     *  Verify Boolean converter accepts various true values
     * ------------------------------------------------------- */
    @Test
    public void testBooleanConverterTrueVariants() {
        Converter<Boolean> boolConv = Converters.BOOLEAN_CONVERTER;
        assertTrue(boolConv.convert("TRUE"));
        assertTrue(boolConv.convert("yes"));
        assertTrue(boolConv.convert("1"));
        assertTrue(boolConv.convert("on"));
        assertTrue(boolConv.convert("JA"));
        assertTrue(boolConv.convert("j"));
        assertTrue(boolConv.convert("si"));
        assertTrue(boolConv.convert("OUI"));
    }

    @Test
    public void testBooleanConverterFalseVariants() {
        Converter<Boolean> boolConv = Converters.BOOLEAN_CONVERTER;
        assertFalse(boolConv.convert("false"));
        assertFalse(boolConv.convert("0"));
        assertFalse(boolConv.convert("no"));
        assertFalse(boolConv.convert("off"));
    }

    /* -------------------------------------------------------
     *  Verify UUID converter parses valid UUID and rejects malformed
     * ------------------------------------------------------- */
    @Test
    public void testUuidConverterValid() {
        UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        assertEquals(expected, Converters.UUID_CONVERTER.convert("123e4567-e89b-12d3-a456-426655440000"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUuidConverterInvalid() {
        Converters.UUID_CONVERTER.convert("not-a-uuid");
    }

    /* -------------------------------------------------------
     *  Verify InetAddress converter works for localhost
     * ------------------------------------------------------- */
    @Test
    public void testInetAddressConverter() throws UnknownHostException {
        InetAddress addr = Converters.INET_ADDRESS_CONVERTER.convert("127.0.0.1");
        assertEquals(InetAddress.getByName("127.0.0.1"), addr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInetAddressConverterUnknownHost() {
        Converters.INET_ADDRESS_CONVERTER.convert("non.existent.host");
    }

    /* -------------------------------------------------------
     *  Verify BitSet converter parses hex string correctly
     * ------------------------------------------------------- */
    @Test
    public void testBitSetConverter() {
        // hex "0F" => bits 0-3 set
        BitSet bs = Converters.BITSET_CONVERTER.convert("0F");
        BitSet expected = new BitSet();
        expected.set(0, 4);
        assertEquals(expected, bs);
    }

    /* -------------------------------------------------------
     *  Verify Currency converter
     * ------------------------------------------------------- */
    @Test
    public void testCurrencyConverter() {
        Currency usd = Converters.CURRENCY_CONVERTER.convert("USD");
        assertEquals(Currency.getInstance("USD"), usd);
    }

    /* -------------------------------------------------------
     *  Verify Path converter
     * ------------------------------------------------------- */
    @Test
    public void testPathConverter() {
        Path p = Converters.PATH_CONVERTER.convert("some/file.txt");
        assertEquals(Path.of("some/file.txt"), p);
    }

    /* -------------------------------------------------------
     *  Verify Character converter
     * ------------------------------------------------------- */
    @Test
    public void testCharacterConverterValid() {
        assertEquals(Character.valueOf('x'), Converters.CHARACTER_CONVERTER.convert("x"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCharacterConverterInvalid() {
        Converters.CHARACTER_CONVERTER.convert("ab");
    }

    /* -------------------------------------------------------
     *  Verify Short and Byte converters
     * ------------------------------------------------------- */
    @Test
    public void testShortConverter() {
        assertEquals(Short.valueOf((short) 123), Converters.SHORT_CONVERTER.convert("123"));
    }

    @Test
    public void testByteConverter() {
        assertEquals(Byte.valueOf((byte) 7), Converters.BYTE_CONVERTER.convert("7"));
    }

    /* -------------------------------------------------------
     *  Verify Float and Double converters
     * ------------------------------------------------------- */
    @Test
    public void testFloatConverter() {
        assertEquals(Float.valueOf(1.5f), Converters.FLOAT_CONVERTER.convert("1.5"));
    }

    @Test
    public void testDoubleConverter() {
        assertEquals(Double.valueOf(2.718), Converters.DOUBLE_CONVERTER.convert("2.718"));
    }

    /* -------------------------------------------------------
     *  Verify that getImplicitConverter delegates to ImplicitConverters
     *  (Indirect test – we just ensure the method returns null for unknown type)
     * ------------------------------------------------------- */
    @Test
    public void testGetImplicitConverterUnknown() {
        assertNull(Converters.getImplicitConverter(String.class)); // Assuming no implicit converter registered for String
    }
}
