package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.*;
import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConvertersTest {

    /* ---------- wrapPrimitiveType ---------- */
    @Test
    public void testWrapPrimitiveType() {
        assertEquals(Integer.class, Converters.wrapPrimitiveType(int.class));
        assertEquals(Long.class, Converters.wrapPrimitiveType(long.class));
        assertEquals(Boolean.class, Converters.wrapPrimitiveType(boolean.class));
        assertEquals(Void.class, Converters.wrapPrimitiveType(void.class));
    }

    /* ---------- getConverterType ---------- */
    @Test
    public void testGetConverterTypeSimple() {
        class StringConv implements Converter<String> {
            public String convert(String value) { return value; }
        }
        Type t = Converters.getConverterType(StringConv.class);
        assertTrue(t instanceof Class);
        assertEquals(String.class, t);
    }

    @Test
    public void testGetConverterTypeInheritance() {
        class Base<T> implements Converter<T> {
            public T convert(String value) { return null; }
        }
        class Derived extends Base<Integer> {}
        Type t = Converters.getConverterType(Derived.class);
        assertTrue(t instanceof Class);
        assertEquals(Integer.class, t);
    }

    @Test
    public void testGetConverterTypeObjectReturnsNull() {
        assertNull(Converters.getConverterType(Object.class));
    }

    @Test(expected = IllegalStateException.class)
    public void testGetConverterTypeInvalidParameterizedCount() {
        class Bad implements Converter<String>, Converter<Integer> {
            public String convert(String value) { return value; }
            public Integer convert(String value) { return null; }
        }
        // This class does not actually compile because of duplicate method signatures,
        // so we simulate the situation by creating a class that implements Converter but
        // with a raw type (no generic information). The method will reach the
        // IllegalStateException path because typeArguments length != 1.
        class Raw implements Converter {
            public Object convert(String value) { return value; }
        }
        Converters.getConverterType(Raw.class);
    }

    /* ---------- getImplicitConverter ---------- */
    @Test
    public void testGetImplicitConverterEnum() {
        enum TestEnum { FOO_BAR, BAZ_QUX }
        Converter<TestEnum> conv = Converters.getImplicitConverter(TestEnum.class);
        assertNotNull(conv);
        assertEquals(TestEnum.FOO_BAR, conv.convert("foo-bar"));
        assertEquals(TestEnum.BAZ_QUX, conv.convert("baz-qux"));
        assertNull(conv.convert("unknown"));
    }

    @Test
    public void testGetImplicitConverterStaticMethod() {
        // Integer has valueOf(String) static method
        Converter<Integer> conv = Converters.getImplicitConverter(Integer.class);
        assertNotNull(conv);
        assertEquals(Integer.valueOf(42), conv.convert("42"));
    }

    @Test
    public void testGetImplicitConverterNone() {
        // A class with no static factory nor constructor taking String
        class NoImplicit { }
        Converter<NoImplicit> conv = Converters.getImplicitConverter(NoImplicit.class);
        assertNull(conv);
    }

    /* ---------- newCollectionConverter ---------- */
    @Test
    public void testCollectionConverter() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converter<Collection<Integer>> collConv = Converters.newCollectionConverter(intConv, ArrayList::new);
        Collection<Integer> result = collConv.convert("1,2,3");
        assertThat(result, contains(1, 2, 3));
    }

    @Test
    public void testCollectionConverterEmptyString() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converter<Collection<Integer>> collConv = Converters.newCollectionConverter(intConv, ArrayList::new);
        assertNull(collConv.convert(""));
    }

    /* ---------- newArrayConverter ---------- */
    @Test
    public void testArrayConverter() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converter<int[]> arrConv = Converters.newArrayConverter(intConv, int[].class);
        int[] arr = arrConv.convert("4,5,6");
        assertArrayEquals(new int[]{4,5,6}, arr);
    }

    @Test
    public void testArrayConverterEmptyString() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converter<int[]> arrConv = Converters.newArrayConverter(intConv, int[].class);
        assertNull(arrConv.convert(""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testArrayConverterNonArrayType() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converters.newArrayConverter(intConv, List.class);
    }

    /* ---------- newMapConverter ---------- */
    @Test
    public void testMapConverterSimple() {
        Converter<String> keyConv = Converters.STRING_CONVERTER;
        Converter<Integer> valConv = Converters.INTEGER_CONVERTER;
        Converter<Map<String, Integer>> mapConv = Converters.newMapConverter(keyConv, valConv, HashMap::new);
        Map<String, Integer> map = mapConv.convert("a=1;b=2");
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    public void testMapConverterEscapedCharacters() {
        Converter<String> keyConv = Converters.STRING_CONVERTER;
        Converter<String> valConv = Converters.STRING_CONVERTER;
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(keyConv, valConv, HashMap::new);
        // key contains escaped '=', value contains escaped ';'
        Map<String, String> map = mapConv.convert("k\\=ey=v\\;alue");
        assertEquals("v;alue", map.get("k=ey"));
    }

    @Test
    public void testMapConverterEmptyResult() {
        Converter<String> keyConv = Converters.STRING_CONVERTER;
        Converter<Integer> valConv = Converters.INTEGER_CONVERTER;
        Converter<Map<String, Integer>> mapConv = Converters.newMapConverter(keyConv, valConv, HashMap::new);
        assertNull(mapConv.convert(""));
    }

    /* ---------- newOptionalConverter ---------- */
    @Test
    public void testOptionalConverterEmpty() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(intConv);
        Optional<Integer> opt = optConv.convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testOptionalConverterValue() {
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(intConv);
        Optional<Integer> opt = optConv.convert("7");
        assertTrue(opt.isPresent());
        assertEquals(Integer.valueOf(7), opt.get());
    }

    /* ---------- newOptionalIntConverter ---------- */
    @Test
    public void testOptionalIntConverterEmpty() {
        Converter<OptionalInt> optIntConv = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        OptionalInt opt = optIntConv.convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testOptionalIntConverterValue() {
        Converter<OptionalInt> optIntConv = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        OptionalInt opt = optIntConv.convert("42");
        assertTrue(opt.isPresent());
        assertEquals(42, opt.getAsInt());
    }

    /* ---------- newOptionalLongConverter ---------- */
    @Test
    public void testOptionalLongConverterEmpty() {
        Converter<OptionalLong> optLongConv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        OptionalLong opt = optLongConv.convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testOptionalLongConverterValue() {
        Converter<OptionalLong> optLongConv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        OptionalLong opt = optLongConv.convert("123456789");
        assertTrue(opt.isPresent());
        assertEquals(123456789L, opt.getAsLong());
    }

    /* ---------- newOptionalDoubleConverter ---------- */
    @Test
    public void testOptionalDoubleConverterEmpty() {
        Converter<OptionalDouble> optDoubleConv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        OptionalDouble opt = optDoubleConv.convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testOptionalDoubleConverterValue() {
        Converter<OptionalDouble> optDoubleConv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        OptionalDouble opt = optDoubleConv.convert("3.14");
        assertTrue(opt.isPresent());
        assertEquals(3.14, opt.getAsDouble(), 0.0001);
    }

    /* ---------- newEmptyValueConverter (with empty value) ---------- */
    @Test
    public void testEmptyValueConverterWithDefault() {
        Converter<String> delegate = value -> value.isEmpty() ? null : value.toUpperCase();
        Converter<String> emptyConv = Converters.newEmptyValueConverter(delegate, "DEFAULT");
        assertEquals("DEFAULT", emptyConv.convert(""));
        assertEquals("HELLO", emptyConv.convert("hello"));
    }

    @Test
    public void testEmptyValueConverterNullEmptyValueBehavesLikeDelegate() {
        Converter<String> delegate = value -> value.isEmpty() ? null : value.toUpperCase();
        Converter<String> emptyConv = Converters.newEmptyValueConverter(delegate);
        assertNull(emptyConv.convert(""));
        assertEquals("WORLD", emptyConv.convert("world"));
    }

    /* ---------- newTrimmingConverter ---------- */
    @Test
    public void testTrimmingConverter() {
        Converter<String> trimmed = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        assertEquals("trimmed", trimmed.convert("   trimmed   "));
    }

    @Test(expected = NullPointerException.class)
    public void testTrimmingConverterNullInput() {
        Converter<String> trimmed = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        trimmed.convert(null);
    }

    /* ---------- minimumValueConverter ---------- */
    @Test
    public void testMinimumValueInclusivePass() {
        Converter<Integer> minConv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        assertEquals(Integer.valueOf(10), minConv.convert("10"));
        assertEquals(Integer.valueOf(15), minConv.convert("15"));
    }

    @Test
    public void testMinimumValueInclusiveFail() {
        Converter<Integer> minConv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        try {
            minConv.convert("5");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("lessThanMinimumValue"));
        }
    }

    @Test
    public void testMinimumValueExclusiveFailOnEqual() {
        Converter<Integer> minConv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        try {
            minConv.convert("10");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("lessThanEqualToMinimumValue"));
        }
    }

    /* ---------- maximumValueConverter ---------- */
    @Test
    public void testMaximumValueInclusivePass() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 20, true);
        assertEquals(Integer.valueOf(20), maxConv.convert("20"));
        assertEquals(Integer.valueOf(15), maxConv.convert("15"));
    }

    @Test
    public void testMaximumValueInclusiveFail() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 20, true);
        try {
            maxConv.convert("30");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("greaterThanMaximumValue"));
        }
    }

    @Test
    public void testMaximumValueExclusiveFailOnEqual() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 20, false);
        try {
            maxConv.convert("20");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("greaterThanEqualToMaximumValue"));
        }
    }

    /* ---------- rangeValueConverter ---------- */
    @Test
    public void testRangeValuePass() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER,
                10, true, 20, true);
        assertEquals(Integer.valueOf(10), rangeConv.convert("10"));
        assertEquals(Integer.valueOf(15), rangeConv.convert("15"));
        assertEquals(Integer.valueOf(20), rangeConv.convert("20"));
    }

    @Test
    public void testRangeValueFailBelowMin() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER,
                10, true, 20, true);
        try {
            rangeConv.convert("5");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("lessThanMinimumValue"));
        }
    }

    @Test
    public void testRangeValueFailAboveMax() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER,
                10, true, 20, true);
        try {
            rangeConv.convert("25");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("greaterThanMaximumValue"));
        }
    }

    /* ---------- patternValidatingConverter ---------- */
    @Test
    public void testPatternValidatingConverterPass() {
        Pattern pat = Pattern.compile("\\d{3}");
        Converter<String> patConv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, pat);
        assertEquals("123", patConv.convert("123"));
    }

    @Test
    public void testPatternValidatingConverterFail() {
        Pattern pat = Pattern.compile("\\d{3}");
        Converter<String> patConv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, pat);
        try {
            patConv.convert("abc");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("valueNotMatchPattern"));
        }
    }

    @Test
    public void testPatternValidatingConverterFromString() {
        Converter<String> patConv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, "\\w+");
        assertEquals("hello", patConv.convert("hello"));
    }

    /* ---------- isOptionalConverter ---------- */
    @Test
    public void testIsOptionalConverterTrue() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));
    }

    @Test
    public void testIsOptionalConverterFalse() {
        assertFalse(Converters.isOptionalConverter(Converters.STRING_CONVERTER));
        assertFalse(Converters.isOptionalConverter(Converters.INTEGER_CONVERTER));
    }

    /* ---------- CollectionConverter internal behavior ---------- */
    @Test
    public void testCollectionConverterNullResultWhenAllItemsFiltered() {
        // Delegate that returns null for any input
        Converter<String> nullDelegate = v -> null;
        Converter<Collection<String>> collConv = Converters.newCollectionConverter(nullDelegate, ArrayList::new);
        assertNull(collConv.convert("a,b,c"));
    }

    /* ---------- ArrayConverter shrinking behavior ---------- */
    @Test
    public void testArrayConverterShrinksWhenSomeItemsNull() {
        // Delegate that returns null for the string "null", otherwise Integer
        Converter<Integer> delegate = v -> "null".equals(v) ? null : Integer.valueOf(v);
        Converter<Integer[]> arrConv = Converters.newArrayConverter(delegate, Integer[].class);
        Integer[] result = arrConv.convert("1,null,3");
        // Expected array length 2 (1 and 3)
        assertArrayEquals(new Integer[]{1,3}, result);
    }

    /* ---------- BuiltInConverter serialization proxy ---------- */
    @Test
    public void testBuiltInConverterWriteReplace() throws Exception {
        // Using the SERIALIZED proxy indirectly via writeReplace
        // The writeReplace method returns a Ser instance; we can trigger it via reflection.
        java.lang.reflect.Method writeReplace = Converters.BuiltInConverter.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object proxy = writeReplace.invoke(Converters.INTEGER_CONVERTER);
        assertTrue(proxy instanceof Converters.Ser);
    }

    /* ---------- MapConverter with complex escaped separators ---------- */
    @Test
    public void testMapConverterComplexEscapes() {
        Converter<String> keyConv = Converters.STRING_CONVERTER;
        Converter<String> valConv = Converters.STRING_CONVERTER;
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(keyConv, valConv, HashMap::new);
        // key contains escaped '=', value contains escaped ';' and escaped '='
        String input = "k\\=ey=val\\;ue\\=extra;simple=plain";
        Map<String, String> map = mapConv.convert(input);
        assertEquals("val;ue=extra", map.get("k=ey"));
        assertEquals("plain", map.get("simple"));
    }

    /* ---------- RangeCheckConverter direct usage ---------- */
    @Test
    public void testRangeCheckConverterDirect() {
        // Directly instantiate to ensure internal logic works as expected
        Converters.RangeCheckConverter<Integer> rangeConv =
                new Converters.RangeCheckConverter<>(Comparator.naturalOrder(),
                        Converters.INTEGER_CONVERTER, 5, true, 10, false);
        assertEquals(Integer.valueOf(5), rangeConv.convert("5"));
        try {
            rangeConv.convert("10");
            fail("Expected IllegalArgumentException for exclusive max");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("greaterThanEqualToMaximumValue"));
        }
    }

    /* ---------- PatternCheckConverter direct usage ---------- */
    @Test
    public void testPatternCheckConverterDirect() {
        Pattern pat = Pattern.compile("a.*");
        Converters.PatternCheckConverter<String> pc =
                new Converters.PatternCheckConverter<>(Converters.STRING_CONVERTER, pat);
        assertEquals("abc", pc.convert("abc"));
        try {
            pc.convert("xyz");
            fail("Expected IllegalArgumentException for pattern mismatch");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("valueNotMatchPattern"));
        }
    }

    /* ---------- ConfigValueConverter should throw IllegalStateException ---------- */
    @Test(expected = IllegalStateException.class)
    public void testConfigValueConverterThrows() {
        Converters.CONFIG_VALUE_CONVERTER.convert("any");
    }

    /* ---------- URI converter trimming behavior ---------- */
    @Test
    public void testURIConverterTrimsAndCreates() {
        Converter<URI> uriConv = Converters.URI_CONVERTER;
        URI uri = uriConv.convert("   http://example.com/path  ");
        assertEquals("http://example.com/path", uri.toString());
    }

    /* ---------- InetAddress converter error handling --- */
    @Test
    public void testInetAddressConverterUnknownHost() {
        Converter<InetAddress> inetConv = Converters.INET_ADDRESS_CONVERTER;
        try {
            inetConv.convert("non.existent.host.name");
            fail("Expected IllegalArgumentException from unknown host");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("unknownHost"));
        }
    }

    /* ---------- UUID converter malformed handling --- */
    @Test
    public void testUUIDConverterMalformed() {
        Converter<UUID> uuidConv = Converters.UUID_CONVERTER;
        try {
            uuidConv.convert("not-a-uuid");
            fail("Expected IllegalArgumentException for malformed UUID");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("malformedUUID"));
        }
    }
}
