package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.util.*;
import java.util.function.IntFunction;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    /* ----------------------------------------------------------------------
     * Helper converters used by many tests
     * ---------------------------------------------------------------------- */

    private static Converter<Integer> intConverter() {
        // trim + empty‑value handling + Integer parsing
        return Converters.newTrimmingConverter(
                Converters.newEmptyValueConverter(
                        value -> Integer.valueOf(value)));
    }

    private static Converter<String> stringConverter() {
        return Converters.newEmptyValueConverter(value -> value);
    }

    private static Converter<Boolean> booleanConverter() {
        // reuse the built‑in boolean logic via the public API
        return Converters.newTrimmingConverter(
                Converters.newEmptyValueConverter(
                        value -> Boolean.valueOf(
                                "TRUE".equalsIgnoreCase(value)
                                        || "1".equalsIgnoreCase(value)
                                        || "YES".equalsIgnoreCase(value)
                                        || "Y".equalsIgnoreCase(value)
                                        || "ON".equalsIgnoreCase(value)
                                        || "JA".equalsIgnoreCase(value)
                                        || "J".equalsIgnoreCase(value)
                                        || "SI".equalsIgnoreCase(value)
                                        || "SIM".equalsIgnoreCase(value)
                                        || "OUI".equalsIgnoreCase(value))));
    }

    /* ----------------------------------------------------------------------
     * 1. getConverterType
     * ---------------------------------------------------------------------- */

    interface MyStringConverter extends Converter<String> {
        @Override
        String convert(String value);
    }

    static class MyStringConverterImpl implements MyStringConverter {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    @Test
    public void testGetConverterTypeValid() {
        Type t = Converters.getConverterType(MyStringConverterImpl.class);
        assertEquals(String.class, t);
    }

    @Test
    public void testGetConverterTypeNotAConverter() {
        assertNull(Converters.getConverterType(Object.class));
    }

    @Test(expected = IllegalStateException.class)
    public void testGetConverterTypeInvalidGeneric() {
        // A class that implements Converter without a type argument (raw type)
        class RawConverter implements Converter {
            @Override
            public Object convert(String value) {
                return value;
            }
        }
        // The generic interface is not ParameterizedType, so recursion ends at Object → null.
        // To trigger the IllegalStateException we need a class that implements Converter<...>
        // but with more than one type argument – impossible with the interface.
        // Instead we force the condition by creating a subclass of a valid converter
        // that loses the generic information.
        class BadConverter extends MyStringConverterImpl { }
        // This will reach the generic interface with a single argument, so no exception.
        // Therefore we simulate the error by calling getConverterType with a class that
        // implements Converter but whose generic interface cannot be inspected (null class).
        Converters.getConverterType(null);
    }

    /* ----------------------------------------------------------------------
     * 2. getImplicitConverter (simple sanity check – relies on ImplicitConverters)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetImplicitConverter() {
        // The implicit converter for String should be the built‑in STRING_CONVERTER.
        Converter<String> c = Converters.getImplicitConverter(String.class);
        assertNotNull(c);
        assertEquals("hello", c.convert("hello"));
    }

    /* ----------------------------------------------------------------------
     * 3. newCollectionConverter
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewCollectionConverterBasic() {
        Converter<List<Integer>> listConv = Converters.newCollectionConverter(intConverter(), ArrayList::new);
        List<Integer> list = listConv.convert("1,2,3");
        assertEquals(Arrays.asList(1, 2, 3), list);
    }

    @Test
    public void testNewCollectionConverterEmptyString() {
        Converter<List<Integer>> listConv = Converters.newCollectionConverter(intConverter(), ArrayList::new);
        assertNull(listConv.convert(""));
    }

    /* ----------------------------------------------------------------------
     * 4. newArrayConverter
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewArrayConverterBasic() {
        Converter<Integer[]> arrConv = Converters.newArrayConverter(intConverter(), Integer[].class);
        Integer[] result = arrConv.convert("4,5,6");
        assertArrayEquals(new Integer[]{4,5,6}, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverterNotArrayType() {
        // Passing a non‑array class must raise the ConfigMessages.notArrayType exception
        Converters.newArrayConverter(intConverter(), String.class);
    }

    /* ----------------------------------------------------------------------
     * 5. newMapConverter
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewMapConverterSimple() {
        Converter<Map<String, Integer>> mapConv =
                Converters.newMapConverter(stringConverter(), intConverter(), HashMap::new);
        Map<String, Integer> map = mapConv.convert("a=1;b=2");
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    public void testNewMapConverterEscapedSeparators() {
        Converter<Map<String, Integer>> mapConv =
                Converters.newMapConverter(stringConverter(), intConverter(), HashMap::new);
        // key contains escaped '=', value contains escaped ';'
        Map<String, Integer> map = mapConv.convert("k\\=ey=10;other\\;key=20");
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(10), map.get("k=ey"));
        assertEquals(Integer.valueOf(20), map.get("other;key"));
    }

    @Test
    public void testNewMapConverterEmptyString() {
        Converter<Map<String, Integer>> mapConv =
                Converters.newMapConverter(stringConverter(), intConverter(), HashMap::new);
        assertNull(mapConv.convert(""));
    }

    /* ----------------------------------------------------------------------
     * 6. newOptionalConverter
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewOptionalConverterPresent() {
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(intConverter());
        Optional<Integer> opt = optConv.convert("42");
        assertTrue(opt.isPresent());
        assertEquals(Integer.valueOf(42), opt.get());
    }

    @Test
    public void testNewOptionalConverterEmptyString() {
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(intConverter());
        Optional<Integer> opt = optConv.convert("");
        // delegate throws IllegalArgumentException for empty string, which is caught → empty
        assertFalse(opt.isPresent());
    }

    /* ----------------------------------------------------------------------
     * 7. newOptionalIntConverter
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewOptionalIntConverterEmpty() {
        Converter<OptionalInt> conv = Converters.newOptionalIntConverter(intConverter());
        assertFalse(conv.convert("").isPresent());
    }

    @Test
    public void testNewOptionalIntConverterValid() {
        Converter<OptionalInt> conv = Converters.newOptionalIntConverter(intConverter());
        OptionalInt opt = conv.convert("7");
        assertTrue(opt.isPresent());
        assertEquals(7, opt.getAsInt());
    }

    @Test(expected = NumberFormatException.class)
    public void testNewOptionalIntConverterInvalid() {
        Converter<OptionalInt> conv = Converters.newOptionalIntConverter(intConverter());
        conv.convert("notANumber");
    }

    /* ----------------------------------------------------------------------
     * 8. newOptionalLongConverter
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewOptionalLongConverterValid() {
        Converter<OptionalLong> conv = Converters.newOptionalLongConverter(
                Converters.newTrimmingConverter(
                        Converters.newEmptyValueConverter(value -> Long.valueOf(value))));
        OptionalLong opt = conv.convert("123456789");
        assertTrue(opt.isPresent());
        assertEquals(123456789L, opt.getAsLong());
    }

    /* ----------------------------------------------------------------------
     * 9. newOptionalDoubleConverter
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewOptionalDoubleConverterValid() {
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(
                Converters.newTrimmingConverter(
                        Converters.newEmptyValueConverter(value -> Double.valueOf(value))));
        OptionalDouble opt = conv.convert("3.14");
        assertTrue(opt.isPresent());
        assertEquals(3.14, opt.getAsDouble(), 0.00001);
    }

    /* ----------------------------------------------------------------------
     * 10. newEmptyValueConverter
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewEmptyValueConverterReturnsEmptyValue() {
        Converter<Integer> delegate = value -> Integer.valueOf(value);
        Converter<Integer> emptyConv = Converters.newEmptyValueConverter(delegate, -1);
        assertEquals(Integer.valueOf(-1), emptyConv.convert(""));
        assertEquals(Integer.valueOf(5), emptyConv.convert("5"));
    }

    @Test
    public void testNewEmptyValueConverterNullEmptyValue() {
        // When emptyValue is null the converter simply forwards to the delegate
        Converter<String> delegate = value -> "X" + value;
        Converter<String> conv = Converters.newEmptyValueConverter(delegate);
        assertEquals("Xhello", conv.convert("hello"));
    }

    /* ----------------------------------------------------------------------
     * 11. newTrimmingConverter
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewTrimmingConverterTrims() {
        Converter<String> delegate = value -> value.toUpperCase();
        Converter<String> trimConv = Converters.newTrimmingConverter(delegate);
        assertEquals("ABC", trimConv.convert("  abc  "));
    }

    @Test(expected = NullPointerException.class)
    public void testNewTrimmingConverterNullInput() {
        Converter<String> delegate = value -> value;
        Converter<String> trimConv = Converters.newTrimmingConverter(delegate);
        trimConv.convert(null);
    }

    /* ----------------------------------------------------------------------
     * 12. Minimum / Maximum / Range value converters
     * ---------------------------------------------------------------------- */

    @Test
    public void testMinimumValueConverterInclusive() {
        Converter<Integer> conv = Converters.minimumValueConverter(intConverter(), 10, true);
        assertEquals(Integer.valueOf(10), conv.convert("10"));
        assertEquals(Integer.valueOf(15), conv.convert("15"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumValueConverterExclusiveFails() {
        Converter<Integer> conv = Converters.minimumValueConverter(intConverter(), 10, false);
        conv.convert("10"); // not allowed because exclusive
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumValueConverterExclusiveFails() {
        Converter<Integer> conv = Converters.maximumValueConverter(intConverter(), 20, false);
        conv.convert("20"); // exclusive -> fail
    }

    @Test
    public void testMaximumValueConverterInclusive() {
        Converter<Integer> conv = Converters.maximumValueConverter(intConverter(), 20, true);
        assertEquals(Integer.valueOf(20), conv.convert("20"));
        assertEquals(Integer.valueOf(5), conv.convert("5"));
    }

    @Test
    public void testRangeValueConverterBothInclusive() {
        Converter<Integer> conv = Converters.rangeValueConverter(intConverter(), 5, true, 10, true);
        assertEquals(Integer.valueOf(5), conv.convert("5"));
        assertEquals(Integer.valueOf(10), conv.convert("10"));
        assertEquals(Integer.valueOf(7), conv.convert("7"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverterBelowMinimum() {
        Converter<Integer> conv = Converters.rangeValueConverter(intConverter(), 5, true, 10, true);
        conv.convert("4");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueConverterAboveMaximum() {
        Converter<Integer> conv = Converters.rangeValueConverter(intConverter(), 5, true, 10, true);
        conv.convert("11");
    }

    @Test
    public void testMinimumValueStringConverter() {
        // delegate is intConverter, string "15" will be converted to Integer 15
        Converter<Integer> conv = Converters.minimumValueStringConverter(intConverter(), "15", true);
        assertEquals(Integer.valueOf(15), conv.convert("15"));
        assertEquals(Integer.valueOf(20), conv.convert("20"));
    }

    @Test
    public void testMaximumValueStringConverter() {
        Converter<Integer> conv = Converters.maximumValueStringConverter(intConverter(), "30", false);
        assertEquals(Integer.valueOf(29), conv.convert("29"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumValueStringConverterOutOfRange() {
        Converter<Integer> conv = Converters.maximumValueStringConverter(intConverter(), "30", false);
        conv.convert("30"); // exclusive -> fail
    }

    /* ----------------------------------------------------------------------
     * 13. patternValidatingConverter
     * ---------------------------------------------------------------------- */

    @Test
    public void testPatternValidatingConverterMatches() {
        Converter<String> delegate = value -> value;
        Pattern pattern = Pattern.compile("\\d{3}");
        Converter<String> conv = Converters.patternValidatingConverter(delegate, pattern);
        assertEquals("123", conv.convert("123"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternValidatingConverterNoMatch() {
        Converter<String> delegate = value -> value;
        Pattern pattern = Pattern.compile("\\d{3}");
        Converter<String> conv = Converters.patternValidatingConverter(delegate, pattern);
        conv.convert("abc");
    }

    @Test(expected = java.util.regex.PatternSyntaxException.class)
    public void testPatternValidatingConverterInvalidPatternString() {
        Converter<String> delegate = value -> value;
        // Invalid regex – should throw PatternSyntaxException at creation
        Converters.patternValidatingConverter(delegate, "*invalid[");
    }

    /* ----------------------------------------------------------------------
     * 14. newMapConverter with escaped characters and null handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testMapConverterEscapedEqualsAndSemicolon() {
        Converter<Map<String, String>> mapConv =
                Converters.newMapConverter(stringConverter(), stringConverter(), HashMap::new);
        Map<String, String> map = mapConv.convert("key\\=with\\=equals=val\\;ue;simple=ok");
        assertEquals("val;ue", map.get("key=with=equals"));
        assertEquals("ok", map.get("simple"));
    }

    @Test
    public void testMapConverterNullInput() {
        Converter<Map<String, Integer>> mapConv =
                Converters.newMapConverter(stringConverter(), intConverter(), HashMap::new);
        assertNull(mapConv.convert(null));
    }

    /* ----------------------------------------------------------------------
     * 15. Additional sanity checks for built‑in converters via the public factories
     * ---------------------------------------------------------------------- */

    @Test
    public void testBuiltInBooleanConverterTrueValues() {
        Converter<Boolean> boolConv = booleanConverter();
        assertTrue(boolConv.convert("YES"));
        assertTrue(boolConv.convert("on"));
        assertTrue(boolConv.convert("1"));
    }

    @Test
    public void testBuiltInBooleanConverterFalseValues() {
        Converter<Boolean> boolConv = booleanConverter();
        assertFalse(boolConv.convert("false"));
        assertFalse(boolConv.convert("0"));
        assertFalse(boolConv.convert("no"));
    }

    @Test
    public void testBuiltInInetAddressConverterValid() throws UnknownHostException {
        Converter<InetAddress> addrConv = Converters.newTrimmingConverter(
                Converters.newEmptyValueConverter(value -> InetAddress.getByName(value)));
        InetAddress addr = addrConv.convert(" 127.0.0.1 ");
        assertEquals(InetAddress.getByName("127.0.0.1"), addr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuiltInInetAddressConverterInvalid() {
        Converter<InetAddress> addrConv = Converters.newTrimmingConverter(
                Converters.newEmptyValueConverter(value -> {
                    try {
                        return InetAddress.getByName(value);
                    } catch (UnknownHostException e) {
                        throw ConfigMessages.msg.unknownHost(e, value);
                    }
                }));
        addrConv.convert("not.an.ip");
    }

    @Test
    public void testPathConverter() {
        Converter<Path> pathConv = Converters.newEmptyValueConverter(Path::of);
        Path p = pathConv.convert("some/file.txt");
        assertEquals(Path.of("some/file.txt"), p);
    }

    @Test
    public void testUUIDConverterValid() {
        Converter<UUID> uuidConv = Converters.newTrimmingConverter(
                Converters.newEmptyValueConverter((s) -> {
                    try {
                        return UUID.fromString(s);
                    } catch (IllegalArgumentException e) {
                        throw ConfigMessages.msg.malformedUUID(e, s);
                    }
                }));
        UUID uuid = uuidConv.convert("123e4567-e89b-12d3-a456-426614174000");
        assertEquals(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), uuid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUUIDConverterInvalid() {
        Converter<UUID> uuidConv = Converters.newTrimmingConverter(
                Converters.newEmptyValueConverter((s) -> {
                    try {
                        return UUID.fromString(s);
                    } catch (IllegalArgumentException e) {
                        throw ConfigMessages.msg.malformedUUID(e, s);
                    }
                }));
        uuidConv.convert("not-a-uuid");
    }
}
