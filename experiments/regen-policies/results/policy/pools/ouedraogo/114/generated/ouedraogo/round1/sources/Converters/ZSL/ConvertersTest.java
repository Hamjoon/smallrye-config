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
import io.smallrye.config.Converters.BuiltInConverter;
import io.smallrye.config.Converters.Ser;
import io.smallrye.config.Converters.Implicit;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConvertersTest {

    // ----------------------------------------------------------------------
    // Helper types used by the tests
    // ----------------------------------------------------------------------
    // A simple enum to test the HyphenateEnumConverter
    private enum TestEnum {
        ONE,
        TWO_THREE
    }

    // A class with a static 'of' method
    public static class StaticOf {
        private final String value;

        private StaticOf(String value) {
            this.value = value;
        }

        public static StaticOf of(String s) {
            return new StaticOf(s);
        }

        public String getValue() {
            return value;
        }
    }

    // A class with a constructor that takes a String
    public static class StringCtor {
        private final String data;

        public StringCtor(String data) {
            this.data = data;
        }

        public String getData() {
            return data;
        }
    }

    // A class implementing Converter<String> directly
    public static class DirectStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return "direct:" + value;
        }
    }

    // ----------------------------------------------------------------------
    // wrapPrimitiveType()
    // ----------------------------------------------------------------------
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

    // ----------------------------------------------------------------------
    // getConverterType()
    // ----------------------------------------------------------------------
    @Test
    public void testGetConverterTypeDirectImplementation() {
        Type type = Converters.getConverterType(DirectStringConverter.class);
        assertNotNull(type);
        assertEquals(String.class, type);
    }

    @Test
    public void testGetConverterTypeViaSuperclass() {
        class SubConverter extends DirectStringConverter {}
        Type type = Converters.getConverterType(SubConverter.class);
        assertEquals(String.class, type);
    }

    @Test
    public void testGetConverterTypeReturnsNullWhenNoConverter() {
        class NoConverter {}
        Type type = Converters.getConverterType(NoConverter.class);
        assertNull(type);
    }

    // ----------------------------------------------------------------------
    // getImplicitConverter() – enum and static method / constructor cases
    // ----------------------------------------------------------------------
    @Test
    public void testGetImplicitConverterEnum() {
        Converter<TestEnum> converter = Converters.getImplicitConverter(TestEnum.class);
        assertNotNull(converter);
        assertEquals(TestEnum.ONE, converter.convert("ONE"));
        // hyphenated form: TWO-THREE (StringUtil.skewer turns '_' into '-')
        assertEquals(TestEnum.TWO_THREE, converter.convert("TWO-THREE"));
    }

    @Test
    public void testGetImplicitConverterStaticOf() {
        Converter<StaticOf> converter = Converters.getImplicitConverter(StaticOf.class);
        assertNotNull(converter);
        StaticOf instance = converter.convert("hello");
        assertEquals("hello", instance.getValue());
    }

    @Test
    public void testGetImplicitConverterStringConstructor() {
        Converter<StringCtor> converter = Converters.getImplicitConverter(StringCtor.class);
        assertNotNull(converter);
        StringCtor instance = converter.convert("data");
        assertEquals("data", instance.getData());
    }

    // ----------------------------------------------------------------------
    // newCollectionConverter()
    // ----------------------------------------------------------------------
    @Test
    public void testNewCollectionConverter() {
        Converter<Collection<Integer>> collConv = Converters.newCollectionConverter(
                Converters.INTEGER_CONVERTER,
                size -> new ArrayList<>(size));

        Collection<Integer> result = collConv.convert("1,2,3");
        assertThat(result, contains(1, 2, 3));
    }

    // ----------------------------------------------------------------------
    // newArrayConverter()
    // ----------------------------------------------------------------------
    @Test
    public void testNewArrayConverterValid() {
        Converter<Integer[]> arrayConv = Converters.newArrayConverter(
                Converters.INTEGER_CONVERTER,
                Integer[].class);

        Integer[] arr = arrayConv.convert("4,5,6");
        assertArrayEquals(new Integer[]{4,5,6}, arr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverterInvalidType() {
        // Should throw because String is not an array type
        Converters.newArrayConverter(Converters.STRING_CONVERTER, String.class);
    }

    // ----------------------------------------------------------------------
    // newMapConverter()
    // ----------------------------------------------------------------------
    @Test
    public void testNewMapConverterSimple() {
        Converter<Map<String, Integer>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                size -> new LinkedHashMap<>());

        Map<String, Integer> map = mapConv.convert("a=1;b=2");
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    public void testNewMapConverterEscaping() {
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                size -> new LinkedHashMap<>());

        // key contains escaped '=', value contains escaped ';'
        Map<String, String> map = mapConv.convert("k\\=ey=10;name=John\\;Doe");
        assertEquals(2, map.size());
        assertEquals("10", map.get("k=ey"));
        assertEquals("John;Doe", map.get("name"));
    }

    // ----------------------------------------------------------------------
    // Optional converters
    // ----------------------------------------------------------------------
    @Test
    public void testOptionalConverterEmptyString() {
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        Optional<Integer> opt = optConv.convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testOptionalConverterNonEmpty() {
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        Optional<Integer> opt = optConv.convert("42");
        assertTrue(opt.isPresent());
        assertEquals(Integer.valueOf(42), opt.get());
    }

    @Test
    public void testOptionalIntConverter() {
        OptionalInt opt = Converters.OPTIONAL_INT_CONVERTER.convert("");
        assertFalse(opt.isPresent());

        opt = Converters.OPTIONAL_INT_CONVERTER.convert("7");
        assertTrue(opt.isPresent());
        assertEquals(7, opt.getAsInt());
    }

    @Test
    public void testOptionalLongConverter() {
        OptionalLong opt = Converters.OPTIONAL_LONG_CONVERTER.convert("");
        assertFalse(opt.isPresent());

        opt = Converters.OPTIONAL_LONG_CONVERTER.convert("123456789");
        assertTrue(opt.isPresent());
        assertEquals(123456789L, opt.getAsLong());
    }

    @Test
    public void testOptionalDoubleConverter() {
        OptionalDouble opt = Converters.OPTIONAL_DOUBLE_CONVERTER.convert("");
        assertFalse(opt.isPresent());

        opt = Converters.OPTIONAL_DOUBLE_CONVERTER.convert("3.14");
        assertTrue(opt.isPresent());
        assertEquals(3.14, opt.getAsDouble(), 0.00001);
    }

    // ----------------------------------------------------------------------
    // EmptyValueConverter
    // ----------------------------------------------------------------------
    @Test
    public void testEmptyValueConverterWithDefaultEmpty() {
        // Empty string should become the supplied empty value (here: -1)
        Converter<Integer> emptyConv = Converters.newEmptyValueConverter(Converters.INTEGER_CONVERTER, -1);
        assertEquals(Integer.valueOf(-1), emptyConv.convert(""));
    }

    @Test
    public void testEmptyValueConverterNullEmpty() {
        // No explicit empty value; empty string propagates conversion exception which is caught by OptionalConverter tests.
        // Here we verify that a non‑empty valid value works.
        Converter<Integer> conv = Converters.newEmptyValueConverter(Converters.INTEGER_CONVERTER);
        assertEquals(Integer.valueOf(10), conv.convert("10"));
    }

    // ----------------------------------------------------------------------
    // TrimmingConverter
    // ----------------------------------------------------------------------
    @Test
    public void testTrimmingConverter() {
        Converter<String> trimConv = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        assertEquals("spaced", trimConv.convert("  spaced  "));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTrimmingConverterNullInput() {
        Converter<String> trimConv = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        trimConv.convert(null);
    }

    // ----------------------------------------------------------------------
    // PatternCheckConverter
    // ----------------------------------------------------------------------
    @Test
    public void testPatternCheckConverterMatches() {
        Pattern pattern = Pattern.compile("^\\d+$");
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        PatternCheckConverter<Integer> pc = new PatternCheckConverter<>(intConv, pattern);
        assertEquals(Integer.valueOf(123), pc.convert("123"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternCheckConverterMismatch() {
        Pattern pattern = Pattern.compile("^\\d+$");
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        PatternCheckConverter<Integer> pc = new PatternCheckConverter<>(intConv, pattern);
        pc.convert("abc");
    }

    // ----------------------------------------------------------------------
    // RangeCheckConverter – minimum / maximum / range
    // ----------------------------------------------------------------------
    @Test
    public void testMinimumValueConverterInclusive() {
        Converter<Integer> minConv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 5, true);
        assertEquals(Integer.valueOf(5), minConv.convert("5"));
        assertEquals(Integer.valueOf(7), minConv.convert("7"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumValueConverterExclusiveFailure() {
        Converter<Integer> minConv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 5, false);
        minConv.convert("5"); // exclusive, should fail
    }

    @Test
    public void testMaximumValueConverterInclusive() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        assertEquals(Integer.valueOf(10), maxConv.convert("10"));
        assertEquals(Integer.valueOf(8), maxConv.convert("8"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumValueConverterExclusiveFailure() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        maxConv.convert("10"); // exclusive, should fail
    }

    @Test
    public void testRangeValueConverterBothInclusive() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 3, true, 8, true);
        assertEquals(Integer.valueOf(3), rangeConv.convert("3"));
        assertEquals(Integer.valueOf(5), rangeConv.convert("5"));
        assertEquals(Integer.valueOf(8), rangeConv.convert("8"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverterBelowMinimum() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 3, true, 8, true);
        rangeConv.convert("2");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverterAboveMaximum() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 3, true, 8, true);
        rangeConv.convert("9");
    }

    // ----------------------------------------------------------------------
    // patternValidatingConverter (factory method)
    // ----------------------------------------------------------------------
    @Test
    public void testPatternValidatingConverterFactory() {
        Converter<Integer> conv = Converters.patternValidatingConverter(Converters.INTEGER_CONVERTER, "^\\d{2}$");
        assertEquals(Integer.valueOf(42), conv.convert("42"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternValidatingConverterFactoryMismatch() {
        Converter<Integer> conv = Converters.patternValidatingConverter(Converters.INTEGER_CONVERTER, "^\\d{2}$");
        conv.convert("7"); // not two digits
    }

    // ----------------------------------------------------------------------
    // isOptionalConverter()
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
    // ConfigValueConverter – should always throw IllegalStateException
    // ----------------------------------------------------------------------
    @Test(expected = IllegalStateException.class)
    public void testConfigValueConverterAlwaysThrows() {
        Converters.CONFIG_VALUE_CONVERTER.convert("anything");
    }

    // ----------------------------------------------------------------------
    // BuiltInConverter serialization via writeReplace / Ser.readResolve
    // ----------------------------------------------------------------------
    @Test
    public void testBuiltInConverterWriteReplaceAndReadResolve() throws Exception {
        // Build a simple BuiltInConverter (id 1 = BOOLEAN_CONVERTER)
        BuiltInConverter<Boolean> builtIn = Converters.BOOLEAN_CONVERTER;

        // Access the private writeReplace method via reflection
        Method writeReplace = BuiltInConverter.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object serObj = writeReplace.invoke(builtIn);
        assertTrue(serObj instanceof Ser);

        // Invoke readResolve on the Ser instance
        Method readResolve = serObj.getClass().getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object resolved = readResolve.invoke(serObj);
        // The resolved object should be the original BOOLEAN_CONVERTER instance
        assertSame(Converters.BOOLEAN_CONVERTER, resolved);
    }

    // ----------------------------------------------------------------------
    // Additional test for ArrayConverter trimming and size handling
    // ----------------------------------------------------------------------
    @Test
    public void testArrayConverterTrimsAndHandlesEmptyItems() {
        // Use a converter that returns null for empty items
        Converter<Integer> nullOnEmpty = new TrimmingConverter<>(value -> {
            if (value.isEmpty()) return null;
            return Integer.valueOf(value);
        });
        ArrayConverter<Integer, Integer[]> arrConv = new ArrayConverter<>(nullOnEmpty, Integer[].class);
        // Input contains empty items between commas
        Integer[] result = arrConv.convert("1,,2, ,3");
        assertArrayEquals(new Integer[]{1,2,3}, result);
    }

    // ----------------------------------------------------------------------
    // Test MapConverter with a key/value that contain escaped delimiters
    // ----------------------------------------------------------------------
    @Test
    public void testMapConverterComplexEscaping() {
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                size -> new LinkedHashMap<>());

        String input = "k\\=ey=va\\;lue;second=2";
        Map<String, String> map = mapConv.convert(input);
        assertEquals(2, map.size());
        assertEquals("va;lue", map.get("k=ey"));
        assertEquals("2", map.get("second"));
    }

    // ----------------------------------------------------------------------
    // Test that getImplicitConverter returns null for a class without implicit conversion
    // ----------------------------------------------------------------------
    @Test
    public void testGetImplicitConverterReturnsNullWhenNoImplicit() {
        class NoImplicit {}
        assertNull(Converters.getImplicitConverter(NoImplicit.class));
    }

    // ----------------------------------------------------------------------
    // Test that newEmptyValueConverter returns the delegate when emptyValue is null
    // ----------------------------------------------------------------------
    @Test
    public void testNewEmptyValueConverterReturnsDelegateWhenEmptyValueIsNull() {
        Converter<String> delegate = value -> "delegate:" + value;
        Converter<String> wrapper = Converters.newEmptyValueConverter(delegate);
        assertSame(delegate, wrapper);
    }

    // ----------------------------------------------------------------------
    // Test that newOptionalIntConverter works with non‑numeric value (should throw NumberFormatException)
    // ----------------------------------------------------------------------
    @Test(expected = NumberFormatException.class)
    public void testOptionalIntConverterInvalidNumber() {
        Converters.OPTIONAL_INT_CONVERTER.convert("notANumber");
    }
}
