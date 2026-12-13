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
import io.smallrye.config.Converters.MapConverter;
import io.smallrye.config.Converters.Implicit;
import io.smallrye.config.Converters.Implicit.HyphenateEnumConverter;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    /* ---------------------------------------------------------------------- */
    /*  wrapPrimitiveType                                                      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testWrapPrimitiveType() {
        assertEquals(Integer.class, Converters.wrapPrimitiveType(int.class));
        assertEquals(Boolean.class, Converters.wrapPrimitiveType(boolean.class));
        assertEquals(void.class, Converters.PRIMITIVE_TYPES.get(void.class).getClass().getPrimitiveClass()); // sanity
    }

    /* ---------------------------------------------------------------------- */
    /*  getConverterType                                                       */
    /* ---------------------------------------------------------------------- */
    public static class StringConverter implements Converter<String> {
        public String convert(String value) {
            return value;
        }
    }

    public static class NoConverter implements Runnable {
        public void run() {}
    }

    @Test
    public void testGetConverterTypeValid() {
        Type t = Converters.getConverterType(StringConverter.class);
        assertNotNull(t);
        assertTrue(t instanceof Class);
        assertEquals(String.class, t);
    }

    @Test
    public void testGetConverterTypeInvalidReturnsNull() {
        assertNull(Converters.getConverterType(NoConverter.class));
        assertNull(Converters.getConverterType(Object.class));
    }

    /* ---------------------------------------------------------------------- */
    /*  getImplicitConverter (enum handling)                                   */
    /* ---------------------------------------------------------------------- */
    private enum SampleEnum { FIRST_VALUE, SECOND_VALUE }

    @Test
    public void testGetImplicitConverterEnum() {
        Converter<SampleEnum> conv = Converters.getImplicitConverter(SampleEnum.class);
        assertNotNull(conv);
        assertEquals(SampleEnum.FIRST_VALUE, conv.convert("first-value"));
        assertEquals(SampleEnum.SECOND_VALUE, conv.convert("second-value"));
    }

    /* ---------------------------------------------------------------------- */
    /*  newCollectionConverter                                                  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testNewCollectionConverter() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<List<String>> collConv = Converters.newCollectionConverter(delegate, ArrayList::new);
        List<String> result = collConv.convert("a,b,,c");
        assertEquals(Arrays.asList("a", "b", "c"), result);

        // empty input should yield null (as per implementation)
        assertNull(collConv.convert(""));
    }

    /* ---------------------------------------------------------------------- */
    /*  newArrayConverter                                                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testNewArrayConverterSuccess() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<String[]> arrConv = Converters.newArrayConverter(delegate, String[].class);
        String[] arr = arrConv.convert("x,y,,z");
        assertArrayEquals(new String[]{"x", "y", "z"}, arr);
    }

    @Test
    public void testNewArrayConverterRejectsNonArray() {
        try {
            Converters.newArrayConverter(Converters.STRING_CONVERTER, List.class);
            fail("Expected IllegalArgumentException for non‑array type");
        } catch (IllegalArgumentException e) {
            // message comes from ConfigMessages.msg.notArrayType(...)
            assertTrue(e.getMessage().contains("List"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  newMapConverter                                                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testNewMapConverterSimple() {
        Converter<String> s = Converters.STRING_CONVERTER;
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(s, s, HashMap::new);
        Map<String, String> map = mapConv.convert("k1=v1;k2=v2");
        assertEquals(2, map.size());
        assertEquals("v1", map.get("k1"));
        assertEquals("v2", map.get("k2"));
    }

    @Test
    public void testNewMapConverterEscapedCharacters() {
        Converter<String> s = Converters.STRING_CONVERTER;
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(s, s, HashMap::new);
        // key with escaped '=', value with escaped ';'
        String input = "key\\=equals=val\\;semicolon;normal=ok";
        Map<String, String> map = mapConv.convert(input);
        assertEquals(2, map.size());
        assertEquals("val;semicolon", map.get("key=equals"));
        assertEquals("ok", map.get("normal"));
    }

    @Test
    public void testNewMapConverterIgnoresNull() {
        Converter<String> s = Converters.STRING_CONVERTER;
        Converter<Map<String, String>> mapConv = Converters.newMapConverter(s, s, HashMap::new);
        assertNull(mapConv.convert(null));
    }

    /* ---------------------------------------------------------------------- */
    /*  newOptionalConverter                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testNewOptionalConverterEmptyString() {
        // INTEGER_CONVERTER returns null for empty string (via EmptyValueConverter)
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        Optional<Integer> opt = optConv.convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testNewOptionalConverterNonEmpty() {
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        Optional<Integer> opt = optConv.convert("42");
        assertTrue(opt.isPresent());
        assertEquals(Integer.valueOf(42), opt.get());
    }

    /* ---------------------------------------------------------------------- */
    /*  newOptionalInt/Long/Double converters                                   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testOptionalIntConverter() {
        Converter<OptionalInt> conv = Converters.OPTIONAL_INT_CONVERTER;
        assertEquals(OptionalInt.empty(), conv.convert(""));
        assertEquals(OptionalInt.of(7), conv.convert("7"));
    }

    @Test
    public void testOptionalLongConverter() {
        Converter<OptionalLong> conv = Converters.OPTIONAL_LONG_CONVERTER;
        assertEquals(OptionalLong.empty(), conv.convert(""));
        assertEquals(OptionalLong.of(123456789L), conv.convert("123456789"));
    }

    @Test
    public void testOptionalDoubleConverter() {
        Converter<OptionalDouble> conv = Converters.OPTIONAL_DOUBLE_CONVERTER;
        assertEquals(OptionalDouble.empty(), conv.convert(""));
        assertEquals(OptionalDouble.of(3.14), conv.convert("3.14"));
    }

    /* ---------------------------------------------------------------------- */
    /*  newEmptyValueConverter (both overloads)                                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testNewEmptyValueConverterWithEmptyValue() {
        Converter<String> delegate = Converters.STRING_CONVERTER;
        Converter<String> emptyConv = Converters.newEmptyValueConverter(delegate, "EMPTY");
        assertEquals("EMPTY", emptyConv.convert(""));
        assertEquals("hello", emptyConv.convert("hello"));
    }

    @Test
    public void testNewEmptyValueConverterDefault() {
        // delegate that returns null for empty strings (INTEGER_CONVERTER)
        Converter<Integer> conv = Converters.newEmptyValueConverter(Converters.INTEGER_CONVERTER);
        assertNull(conv.convert(""));
        assertEquals(Integer.valueOf(10), conv.convert("10"));
    }

    /* ---------------------------------------------------------------------- */
    /*  newTrimmingConverter                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testNewTrimmingConverter() {
        Converter<String> trim = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        assertEquals("trimmed", trim.convert("  trimmed  "));
    }

    @Test(expected = NullPointerException.class)
    public void testTrimmingConverterNullInput() {
        Converter<String> trim = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        trim.convert(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  PatternCheckConverter                                                   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testPatternCheckConverterMatches() {
        Pattern p = Pattern.compile("\\d+");
        PatternCheckConverter<String> pc = new PatternCheckConverter<>(Converters.STRING_CONVERTER, p);
        assertEquals("12345", pc.convert("12345"));
    }

    @Test
    public void testPatternCheckConverterRejects() {
        Pattern p = Pattern.compile("\\d+");
        PatternCheckConverter<String> pc = new PatternCheckConverter<>(Converters.STRING_CONVERTER, p);
        try {
            pc.convert("abc");
            fail("Expected IllegalArgumentException for non‑matching pattern");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("valueNotMatchPattern"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  RangeCheckConverter (minimum / maximum / range)                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testRangeCheckMinimumInclusive() {
        RangeCheckConverter<Integer> rc = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, true);
        assertEquals(Integer.valueOf(10), rc.convert("10"));
        assertEquals(Integer.valueOf(11), rc.convert("11"));
    }

    @Test
    public void testRangeCheckMinimumExclusiveFails() {
        RangeCheckConverter<Integer> rc = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        try {
            rc.convert("10");
            fail("Expected IllegalArgumentException for exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("lessThanEqualToMinimumValue"));
        }
    }

    @Test
    public void testRangeCheckMaximumInclusive() {
        RangeCheckConverter<Integer> rc = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 20, true);
        assertEquals(Integer.valueOf(20), rc.convert("20"));
        assertEquals(Integer.valueOf(19), rc.convert("19"));
    }

    @Test
    public void testRangeCheckMaximumExclusiveFails() {
        RangeCheckConverter<Integer> rc = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 20, false);
        try {
            rc.convert("20");
            fail("Expected IllegalArgumentException for exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("greaterThanEqualToMaximumValue"));
        }
    }

    @Test
    public void testRangeCheckFullRange() {
        RangeCheckConverter<Integer> rc = Converters.rangeValueConverter(Converters.INTEGER_CONVERTER, 5, true, 15, false);
        assertEquals(Integer.valueOf(5), rc.convert("5"));
        assertEquals(Integer.valueOf(14), rc.convert("14"));
        try {
            rc.convert("15");
            fail("Expected exception for exclusive upper bound");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("greaterThanEqualToMaximumValue"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  isOptionalConverter                                                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIsOptionalConverter() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));
        // wrapper created via newOptionalConverter
        Converter<Optional<String>> opt = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        assertTrue(Converters.isOptionalConverter(opt));
        assertFalse(Converters.isOptionalConverter(Converters.STRING_CONVERTER));
    }

    /* ---------------------------------------------------------------------- */
    /*  ConfigValueConverter – should always throw IllegalStateException        */
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testConfigValueConverterAlwaysThrows() {
        Converters.CONFIG_VALUE_CONVERTER.convert("anything");
    }

    /* ---------------------------------------------------------------------- */
    /*  Built‑in Boolean converter – various true values                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testBooleanConverterTrueValues() {
        String[] trueVals = {"true", "TRUE", "1", "yes", "Y", "on", "JA", "J", "SI", "SIM", "OUI"};
        for (String val : trueVals) {
            assertTrue(Converters.BOOLEAN_CONVERTER.convert(val));
        }
    }

    @Test
    public void testBooleanConverterFalseValues() {
        String[] falseVals = {"false", "0", "no", "n", "off", "maybe"};
        for (String val : falseVals) {
            assertFalse(Converters.BOOLEAN_CONVERTER.convert(val));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Implicit static method / constructor discovery                         */
    /* ---------------------------------------------------------------------- */
    public static class StaticOf {
        public static StaticOf of(String s) { return new StaticOf(); }
    }

    public static class ConstructorString {
        public ConstructorString(String s) {}
    }

    @Test
    public void testImplicitStaticMethodFound() {
        Converter<StaticOf> conv = Implicit.getConverter(StaticOf.class);
        assertNotNull(conv);
        assertNotNull(conv.convert("any"));
    }

    @Test
    public void testImplicitConstructorFound() {
        Converter<ConstructorString> conv = Implicit.getConverter(ConstructorString.class);
        assertNotNull(conv);
        assertNotNull(conv.convert("value"));
    }

    /* ---------------------------------------------------------------------- */
    /*  HyphenateEnumConverter – case and hyphen handling                      */
    /* ---------------------------------------------------------------------- */
    private enum HyphenEnum { ONE_TWO, THREE }

    @Test
    public void testHyphenateEnumConverter() {
        HyphenateEnumConverter<HyphenEnum> conv = new HyphenateEnumConverter<>(HyphenEnum.class);
        assertEquals(HyphenEnum.ONE_TWO, conv.convert("one-two"));
        assertEquals(HyphenEnum.THREE, conv.convert("three"));
    }

    @Test
    public void testHyphenateEnumConverterInvalid() {
        HyphenateEnumConverter<HyphenEnum> conv = new HyphenateEnumConverter<>(HyphenEnum.class);
        try {
            conv.convert("invalid");
            fail("Expected IllegalArgumentException for unknown enum value");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("cannotConvertEnum"));
        }
    }
}
