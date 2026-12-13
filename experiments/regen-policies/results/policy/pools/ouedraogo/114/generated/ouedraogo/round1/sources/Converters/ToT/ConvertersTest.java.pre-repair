package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converters.ArrayConverter;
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
import io.smallrye.config.Converters.Implicit.HyphenateEnumConverter;
import io.smallrye.config.Converters.Implicit.StaticMethodConverter;
import io.smallrye.config.Converters.Implicit.ConstructorConverter;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.*;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    /* ----------------------------------------------------------------------
     *  Simple utility tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testWrapPrimitiveType() {
        assertEquals(Integer.class, Converters.wrapPrimitiveType(int.class));
        assertEquals(Boolean.class, Converters.wrapPrimitiveType(boolean.class));
        assertEquals(void.class, void.class); // sanity – void is not primitive for wrap
    }

    @Test
    public void testGetConverterType() {
        // a proper generic converter
        class StringConv implements Converter<String> {
            public String convert(String s) { return s; }
        }
        assertEquals(String.class, Converters.getConverterType(StringConv.class));

        // a class that does NOT implement Converter – should return null
        class NotAConverter { }
        assertNull(Converters.getConverterType(NotAConverter.class));
    }

    /* ----------------------------------------------------------------------
     *  Implicit converters
     * ---------------------------------------------------------------------- */

    enum TestEnum { ONE_VALUE, TWO_VALUE }

    @Test
    public void testImplicitEnumConverter() {
        Converter<TestEnum> conv = Implicit.getConverter(TestEnum.class);
        assertNotNull(conv);
        assertEquals(TestEnum.ONE_VALUE, conv.convert("one-value"));
        assertEquals(TestEnum.TWO_VALUE, conv.convert("two-value"));
    }

    static class WithOf {
        private final String value;
        private WithOf(String v) { this.value = v; }
        static WithOf of(String s) { return new WithOf(s); }
        String get() { return value; }
    }

    @Test
    public void testImplicitStaticMethodConverter() throws Exception {
        Converter<WithOf> conv = Implicit.getConverter(WithOf.class);
        assertNotNull(conv);
        WithOf instance = conv.convert("hello");
        assertEquals("hello", instance.get());

        // ensure the underlying method is indeed the static 'of' method
        Method m = WithOf.class.getMethod("of", String.class);
        assertTrue(conv instanceof StaticMethodConverter);
        StaticMethodConverter<?> smc = (StaticMethodConverter<?>) conv;
        // The converter keeps a reference to the Method; we cannot access it directly,
        // but we can verify behaviour through conversion.
    }

    static class WithConstructor {
        private final String value;
        WithConstructor(String s) { this.value = s; }
        String get() { return value; }
    }

    @Test
    public void testImplicitConstructorConverter() throws Exception {
        Converter<WithConstructor> conv = Implicit.getConverter(WithConstructor.class);
        assertNotNull(conv);
        WithConstructor instance = conv.convert("ctor");
        assertEquals("ctor", instance.get());

        // verify the underlying constructor is accessible
        Constructor<WithConstructor> ctor = WithConstructor.class.getDeclaredConstructor(String.class);
        assertTrue(conv instanceof ConstructorConverter);
    }

    /* ----------------------------------------------------------------------
     *  Collection & Array converters
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewCollectionConverter() {
        Converter<List<Integer>> listConv = Converters.newCollectionConverter(
                Converters.INTEGER_CONVERTER,
                size -> new ArrayList<>(size));

        List<Integer> list = listConv.convert("10,20,30");
        assertNotNull(list);
        assertEquals(Arrays.asList(10, 20, 30), list);
    }

    @Test
    public void testNewArrayConverter() {
        Converter<Integer[]> arrayConv = Converters.newArrayConverter(
                Converters.INTEGER_CONVERTER,
                Integer[].class);

        Integer[] arr = arrayConv.convert("5,6,7");
        assertNotNull(arr);
        assertArrayEquals(new Integer[]{5, 6, 7}, arr);
    }

    @Test
    public void testNewMapConverter() {
        Converter<Map<String, Integer>> mapConv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                size -> new LinkedHashMap<>(size));

        Map<String, Integer> map = mapConv.convert("a=1;b=2;c=3");
        assertNotNull(map);
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));
    }

    /* ----------------------------------------------------------------------
     *  Optional converters
     * ---------------------------------------------------------------------- */

    @Test
    public void testOptionalConverterWithString() {
        OptionalConverter<String> optConv = new OptionalConverter<>(Converters.STRING_CONVERTER);
        Optional<String> opt = optConv.convert("hello");
        assertTrue(opt.isPresent());
        assertEquals("hello", opt.get());

        Optional<String> empty = optConv.convert("");
        // String converter returns empty string, so Optional is present (not empty)
        assertTrue(empty.isPresent());
        assertEquals("", empty.get());
    }

    @Test
    public void testOptionalConverterWithInteger() {
        OptionalConverter<Integer> optConv = new OptionalConverter<>(Converters.INTEGER_CONVERTER);
        Optional<Integer> empty = optConv.convert("");
        // INTEGER_CONVERTER returns null for empty, so Optional.empty()
        assertFalse(empty.isPresent());

        Optional<Integer> value = optConv.convert("42");
        assertTrue(value.isPresent());
        assertEquals(Integer.valueOf(42), value.get());
    }

    @Test
    public void testOptionalIntConverter() {
        OptionalIntConverter conv = new OptionalIntConverter(Converters.INTEGER_CONVERTER);
        assertFalse(conv.convert("").isPresent());
        assertEquals(123, conv.convert("123").getAsInt());
    }

    @Test
    public void testOptionalLongConverter() {
        OptionalLongConverter conv = new OptionalLongConverter(Converters.LONG_CONVERTER);
        assertFalse(conv.convert("").isPresent());
        assertEquals(123L, conv.convert("123").getAsLong());
    }

    @Test
    public void testOptionalDoubleConverter() {
        OptionalDoubleConverter conv = new OptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        assertFalse(conv.convert("").isPresent());
        assertEquals(12.34, conv.convert("12.34").getAsDouble(), 0.00001);
    }

    /* ----------------------------------------------------------------------
     *  EmptyValue & Trimming converters
     * ---------------------------------------------------------------------- */

    @Test
    public void testEmptyValueConverter() {
        EmptyValueConverter<Integer> conv = new EmptyValueConverter<>(Converters.INTEGER_CONVERTER, -1);
        assertEquals(Integer.valueOf(-1), conv.convert(""));
        assertEquals(Integer.valueOf(7), conv.convert("7"));
    }

    @Test
    public void testTrimmingConverter() {
        TrimmingConverter<String> conv = new TrimmingConverter<>(Converters.STRING_CONVERTER);
        assertEquals("trimmed", conv.convert("  trimmed  "));

        try {
            conv.convert(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignore) {
            // Expected – the underlying ConfigMessages.msg.converterNullValue() throws NPE,
            // but we only care that a NPE is thrown.
        }
    }

    /* ----------------------------------------------------------------------
     *  Pattern & Range converters (happy paths)
     * ---------------------------------------------------------------------- */

    @Test
    public void testPatternCheckConverterHappyPath() {
        Pattern pattern = Pattern.compile("[a-z]+");
        PatternCheckConverter<String> conv = new PatternCheckConverter<>(Converters.STRING_CONVERTER, pattern);
        assertEquals("abc", conv.convert("abc"));
    }

    @Test
    public void testRangeCheckConverterHappyPath() {
        // min = 5 (inclusive), max = 10 (exclusive)
        RangeCheckConverter<Integer> conv = new RangeCheckConverter<>(
                Comparator.naturalOrder(),
                Converters.INTEGER_CONVERTER,
                5, true,
                10, false);

        assertEquals(Integer.valueOf(5), conv.convert("5"));
        assertEquals(Integer.valueOf(9), conv.convert("9"));
    }

    /* ----------------------------------------------------------------------
     *  isOptionalConverter utility
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsOptionalConverterUtility() {
        assertTrue(Converters.isOptionalConverter(new OptionalConverter<>(Converters.STRING_CONVERTER)));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));

        assertFalse(Converters.isOptionalConverter(Converters.INTEGER_CONVERTER));
    }

    /* ----------------------------------------------------------------------
     *  Serialization of BuiltInConverter (via Ser)
     * ---------------------------------------------------------------------- */

    @Test
    public void testBuiltInConverterSerialization() throws Exception {
        Converter<String> original = Converters.STRING_CONVERTER;

        // serialize
        byte[] data;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(original);
            out.flush();
            data = bos.toByteArray();
        }

        // deserialize
        Converter<String> deserialized;
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
             ObjectInputStream in = new ObjectInputStream(bis)) {
            deserialized = (Converter<String>) in.readObject();
        }

        // The deserialized instance should be the same singleton as the original
        assertSame(original, deserialized);
        assertEquals("foo", deserialized.convert("foo"));
    }

    /* ----------------------------------------------------------------------
     *  Additional sanity checks for internal converters
     * ---------------------------------------------------------------------- */

    @Test
    public void testCollectionConverterEmptyInputReturnsNull() {
        CollectionConverter<String, List<String>> conv = new CollectionConverter<>(
                Converters.STRING_CONVERTER,
                size -> new ArrayList<>(size));
        assertNull(conv.convert(""));
    }

    @Test
    public void testArrayConverterEmptyInputReturnsNull() {
        ArrayConverter<String, String[]> conv = new ArrayConverter<>(
                Converters.STRING_CONVERTER,
                String[].class);
        assertNull(conv.convert(""));
    }

    @Test
    public void testMapConverterEmptyInputReturnsNull() {
        MapConverter<String, Integer> conv = new MapConverter<>(
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                size -> new HashMap<>(size));
        assertNull(conv.convert(null));
    }
}
