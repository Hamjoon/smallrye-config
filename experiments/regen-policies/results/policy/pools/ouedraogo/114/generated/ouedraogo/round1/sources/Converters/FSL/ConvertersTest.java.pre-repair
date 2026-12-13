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
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.util.*;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConvertersTest {

    /* --------------------------------------------------------------------- */
    /* wrapPrimitiveType                                                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testWrapPrimitiveType() {
        assertEquals(Integer.class, Converters.wrapPrimitiveType(int.class));
        assertEquals(Long.class, Converters.wrapPrimitiveType(long.class));
        assertEquals(Void.class, Converters.wrapPrimitiveType(void.class));
        // non‑primitive should return null (assert is disabled at runtime)
        assertNull(Converters.wrapPrimitiveType(String.class));
    }

    /* --------------------------------------------------------------------- */
    /* getConverterType                                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetConverterTypeForBuiltInConverter() {
        // ConfigValueConverter implements Converter<ConfigValue>
        Type type = Converters.getConverterType(Converters.ConfigValueConverter.class);
        assertNotNull(type);
        assertTrue(type instanceof Class);
        assertEquals(ConfigValue.class, type);
    }

    @Test
    public void testGetConverterTypeReturnsNullWhenNotAConverter() {
        // Object does not implement Converter, should return null
        assertNull(Converters.getConverterType(Object.class));
    }

    @Test
    public void testGetConverterTypeRecursesSuperclass() {
        // Create a subclass of ConfigValueConverter without generic info
        class Sub extends Converters.ConfigValueConverter {}
        Type type = Converters.getConverterType(Sub.class);
        assertEquals(ConfigValue.class, type);
    }

    /* --------------------------------------------------------------------- */
    /* getImplicitConverter (enum)                                           */
    /* --------------------------------------------------------------------- */
    private enum SampleEnum {
        FIRST_VALUE,
        SECOND_VALUE
    }

    @Test
    public void testImplicitEnumConverter() {
        Converter<SampleEnum> conv = Converters.getImplicitConverter(SampleEnum.class);
        assertNotNull(conv);
        // hyphenate turns '_' into '-' and lower‑cases
        assertEquals(SampleEnum.FIRST_VALUE, conv.convert("first-value"));
        assertEquals(SampleEnum.SECOND_VALUE, conv.convert("second-value"));
        // unknown value -> exception
        try {
            conv.convert("unknown");
            fail("Expected IllegalArgumentException for unknown enum value");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    /* --------------------------------------------------------------------- */
    /* getImplicitConverter (static factory method)                           */
    /* --------------------------------------------------------------------- */
    public static class WithStaticOf {
        private final String value;
        private WithStaticOf(String v) { this.value = v; }
        public static WithStaticOf of(String v) { return new WithStaticOf(v); }
        @Override
        public boolean equals(Object o) {
            return (o instanceof WithStaticOf) && Objects.equals(value, ((WithStaticOf) o).value);
        }
    }

    @Test
    public void testImplicitStaticMethodConverter() {
        Converter<WithStaticOf> conv = Converters.getImplicitConverter(WithStaticOf.class);
        assertNotNull(conv);
        WithStaticOf instance = conv.convert("hello");
        assertEquals(new WithStaticOf("hello"), instance);
    }

    /* --------------------------------------------------------------------- */
    /* getImplicitConverter (constructor)                                   */
    /* --------------------------------------------------------------------- */
    public static class WithStringConstructor {
        private final String value;
        public WithStringConstructor(String v) { this.value = v; }
        @Override
        public boolean equals(Object o) {
            return (o instanceof WithStringConstructor) && Objects.equals(value, ((WithStringConstructor) o).value);
        }
    }

    @Test
    public void testImplicitConstructorConverter() {
        Converter<WithStringConstructor> conv = Converters.getImplicitConverter(WithStringConstructor.class);
        assertNotNull(conv);
        WithStringConstructor obj = conv.convert("ctor");
        assertEquals(new WithStringConstructor("ctor"), obj);
    }

    /* --------------------------------------------------------------------- */
    /* newCollectionConverter                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCollectionConverter() {
        Converter<Collection<Integer>> conv = Converters.newCollectionConverter(
                Converters.INTEGER_CONVERTER,
                size -> new ArrayList<>(size));
        Collection<Integer> result = conv.convert("1,2,3");
        assertThat(result, contains(1, 2, 3));
        // empty input returns null
        assertNull(conv.convert(""));
    }

    /* --------------------------------------------------------------------- */
    /* newArrayConverter                                                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testArrayConverter() {
        Converter<Integer[]> conv = Converters.newArrayConverter(
                Converters.INTEGER_CONVERTER,
                Integer[].class);
        Integer[] arr = conv.convert("10,20,30");
        assertArrayEquals(new Integer[]{10,20,30}, arr);
        // empty string => null
        assertNull(conv.convert(""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testArrayConverterWithNonArrayType() {
        // Should throw because String.class is not an array type
        Converters.newArrayConverter(Converters.STRING_CONVERTER, String.class);
    }

    /* --------------------------------------------------------------------- */
    /* newMapConverter                                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMapConverterSimple() {
        Converter<Map<String, Integer>> conv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                HashMap::new);
        Map<String, Integer> map = conv.convert("a=1;b=2;c=3");
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    public void testMapConverterEscapedSeparators() {
        Converter<Map<String, String>> conv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                HashMap::new);
        // key contains escaped '=', value contains escaped ';'
        String src = "k\\=ey=val\\;ue;simple=ok";
        Map<String, String> map = conv.convert(src);
        assertEquals(2, map.size());
        assertEquals("val;ue", map.get("k=ey"));
        assertEquals("ok", map.get("simple"));
    }

    @Test(expected = NoSuchElementException.class)
    public void testMapConverterInvalidFormat() {
        Converter<Map<String, Integer>> conv = Converters.newMapConverter(
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                HashMap::new);
        // missing '='
        conv.convert("invalidEntry");
    }

    /* --------------------------------------------------------------------- */
    /* newOptionalConverter                                                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void testOptionalConverter() {
        OptionalConverter<Integer> conv = (OptionalConverter<Integer>) Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        Optional<Integer> opt = conv.convert("42");
        assertTrue(opt.isPresent());
        assertEquals(Integer.valueOf(42), opt.get());

        // empty string => Optional.empty()
        assertFalse(conv.convert("").isPresent());
    }

    /* --------------------------------------------------------------------- */
    /* newOptionalIntConverter                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testOptionalIntConverter() {
        OptionalIntConverter conv = (OptionalIntConverter) Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        assertEquals(7, conv.convert("7").getAsInt());
        assertTrue(conv.convert("").isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* newOptionalLongConverter                                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testOptionalLongConverter() {
        OptionalLongConverter conv = (OptionalLongConverter) Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        assertEquals(123L, conv.convert("123").getAsLong());
        assertTrue(conv.convert("").isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* newOptionalDoubleConverter                                             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testOptionalDoubleConverter() {
        OptionalDoubleConverter conv = (OptionalDoubleConverter) Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        assertEquals(3.14, conv.convert("3.14").getAsDouble(), 0.00001);
        assertTrue(conv.convert("").isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* newEmptyValueConverter                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEmptyValueConverterWithCustomEmpty() {
        EmptyValueConverter<String> conv = (EmptyValueConverter<String>)
                Converters.newEmptyValueConverter(Converters.STRING_CONVERTER, "EMPTY");
        assertEquals("EMPTY", conv.convert(""));
        assertEquals("value", conv.convert("value"));
    }

    @Test
    public void testEmptyValueConverterPassThroughWhenEmptyValueIsNull() {
        // When emptyValue is null the delegate is used directly
        EmptyValueConverter<String> conv = (EmptyValueConverter<String>)
                Converters.newEmptyValueConverter(Converters.STRING_CONVERTER);
        assertEquals("hello", conv.convert("hello"));
        assertNull(conv.convert(""));
    }

    /* --------------------------------------------------------------------- */
    /* newTrimmingConverter                                                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTrimmingConverter() {
        TrimmingConverter<String> conv = (TrimmingConverter<String>) Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        assertEquals("trimmed", conv.convert("  trimmed  "));
    }

    @Test(expected = NullPointerException.class)
    public void testTrimmingConverterRejectsNull() {
        TrimmingConverter<String> conv = (TrimmingConverter<String>) Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        conv.convert(null);
    }

    /* --------------------------------------------------------------------- */
    /* isOptionalConverter                                                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIsOptionalConverter() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));
        OptionalConverter<String> optConv = (OptionalConverter<String>) Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        assertTrue(Converters.isOptionalConverter(optConv));
        // non‑optional
        assertFalse(Converters.isOptionalConverter(Converters.STRING_CONVERTER));
    }

    /* --------------------------------------------------------------------- */
    /* ConfigValueConverter behavior                                         */
    /* --------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testConfigValueConverterAlwaysThrows() {
        Converters.CONFIG_VALUE_CONVERTER.convert("anything");
    }

    /* --------------------------------------------------------------------- */
    /* PatternCheckConverter                                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPatternCheckConverterMatches() {
        Pattern pattern = Pattern.compile("^\\d{3}$");
        PatternCheckConverter<Integer> conv = new PatternCheckConverter<>(Converters.INTEGER_CONVERTER, pattern);
        assertEquals(Integer.valueOf(123), conv.convert("123"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternCheckConverterRejectsNonMatching() {
        Pattern pattern = Pattern.compile("^\\d{3}$");
        PatternCheckConverter<Integer> conv = new PatternCheckConverter<>(Converters.INTEGER_CONVERTER, pattern);
        conv.convert("12a");
    }

    @Test
    public void testPatternCheckConverterNullInputReturnsNull() {
        Pattern pattern = Pattern.compile(".*");
        PatternCheckConverter<String> conv = new PatternCheckConverter<>(Converters.STRING_CONVERTER, pattern);
        assertNull(conv.convert(null));
    }

    /* --------------------------------------------------------------------- */
    /* RangeCheckConverter (minimum, maximum, range)                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRangeCheckConverterMinimumInclusive() {
        RangeCheckConverter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, 5, true);
        assertEquals(Integer.valueOf(5), conv.convert("5"));
        assertEquals(Integer.valueOf(6), conv.convert("6"));
        try {
            conv.convert("4");
            fail("Expected exception for value below minimum");
        } catch (IllegalArgumentException expected) {
            // ok
        }
    }

    @Test
    public void testRangeCheckConverterMaximumExclusive() {
        RangeCheckConverter<Integer> conv = Converters.maximumValueConverter(Converters.INTEGER_CONVERTER, 10, false);
        assertEquals(Integer.valueOf(9), conv.convert("9"));
        try {
            conv.convert("10");
            fail("Expected exception for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // ok
        }
    }

    @Test
    public void testRangeCheckConverterFullRangeInclusive() {
        RangeCheckConverter<Integer> conv = Converters.rangeValueConverter(
                Converters.INTEGER_CONVERTER, 5, true, 10, true);
        assertEquals(Integer.valueOf(5), conv.convert("5"));
        assertEquals(Integer.valueOf(10), conv.convert("10"));
        assertEquals(Integer.valueOf(7), conv.convert("7"));
        try {
            conv.convert("4");
            fail("Expected exception for below range");
        } catch (IllegalArgumentException ignored) {}
        try {
            conv.convert("11");
            fail("Expected exception for above range");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testRangeCheckConverterFullRangeExclusive() {
        RangeCheckConverter<Integer> conv = Converters.rangeValueConverter(
                Converters.INTEGER_CONVERTER, 5, false, 10, false);
        assertEquals(Integer.valueOf(6), conv.convert("6"));
        try {
            conv.convert("5");
            fail("Expected exception for equal to exclusive minimum");
        } catch (IllegalArgumentException ignored) {}
        try {
            conv.convert("10");
            fail("Expected exception for equal to exclusive maximum");
        } catch (IllegalArgumentException ignored) {}
    }

    /* --------------------------------------------------------------------- */
    /* patternValidatingConverter (string overload)                          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPatternValidatingConverterStringPattern() {
        Converter<String> conv = Converters.patternValidatingConverter(Converters.STRING_CONVERTER, "^[a-z]+$");
        assertEquals("abc", conv.convert("abc"));
        try {
            conv.convert("abc123");
            fail("Expected exception for non‑matching pattern");
        } catch (IllegalArgumentException expected) {
            // ok
        }
    }

    /* --------------------------------------------------------------------- */
    /* newCollectionConverter edge cases (empty items)                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCollectionConverterIgnoresEmptyItems() {
        Converter<Collection<Integer>> conv = Converters.newCollectionConverter(
                Converters.INTEGER_CONVERTER,
                size -> new ArrayList<>(size));
        // The input contains empty items between commas
        Collection<Integer> result = conv.convert("1,,2,,");
        assertThat(result, contains(1, 2));
    }

    /* --------------------------------------------------------------------- */
    /* newArrayConverter edge cases (partial conversion)                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testArrayConverterPartialResult() {
        // Use a delegate that returns null for "x" (invalid integer)
        Converter<Integer> tolerantDelegate = value -> {
            try {
                return Integer.valueOf(value);
            } catch (NumberFormatException e) {
                return null;
            }
        };
        ArrayConverter<Integer, Integer[]> conv = new ArrayConverter<>(tolerantDelegate, Integer[].class);
        Integer[] result = conv.convert("1,x,3");
        // Should contain only the successfully parsed values, length 2
        assertArrayEquals(new Integer[]{1, 3}, result);
    }

    /* --------------------------------------------------------------------- */
    /* newOptionalConverter with empty string handling                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testOptionalConverterEmptyStringAndException() {
        // Use a delegate that throws IllegalArgumentException on empty string
        Converter<String> throwingDelegate = value -> {
            if (value.isEmpty()) throw new IllegalArgumentException("empty");
            return value;
        };
        OptionalConverter<String> conv = (OptionalConverter<String>) Converters.newOptionalConverter(throwingDelegate);
        // Empty string should result in Optional.empty()
        assertFalse(conv.convert("").isPresent());
        // Normal value passes through
        assertEquals("ok", conv.convert("ok").get());
    }

    /* --------------------------------------------------------------------- */
    /* Implicit converter for class with CharSequence static method           */
    /* --------------------------------------------------------------------- */
    public static class WithCharSeqFactory {
        private final String v;
        private WithCharSeqFactory(CharSequence cs) { this.v = cs.toString(); }
        public static WithCharSeqFactory of(CharSequence cs) { return new WithCharSeqFactory(cs); }
        @Override
        public boolean equals(Object o) {
            return (o instanceof WithCharSeqFactory) && Objects.equals(v, ((WithCharSeqFactory) o).v);
        }
    }

    @Test
    public void testImplicitCharSequenceFactory() {
        Converter<WithCharSeqFactory> conv = Converters.getImplicitConverter(WithCharSeqFactory.class);
        assertNotNull(conv);
        WithCharSeqFactory obj = conv.convert("seq");
        assertEquals(new WithCharSeqFactory("seq"), obj);
    }

    /* --------------------------------------------------------------------- */
    /* Ensure that range/value converters created via string overload work   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMinimumValueStringConverter() {
        Converter<Integer> conv = Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, "5", true);
        assertEquals(Integer.valueOf(5), conv.convert("5"));
        try {
            conv.convert("4");
            fail("Expected exception for value below minimum");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testMaximumValueStringConverter() {
        Converter<Integer> conv = Converters.maximumValueStringConverter(Converters.INTEGER_CONVERTER, "10", false);
        assertEquals(Integer.valueOf(9), conv.convert("9"));
        try {
            conv.convert("10");
            fail("Expected exception for exclusive maximum");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testRangeValueStringConverter() {
        Converter<Integer> conv = Converters.rangeValueStringConverter(
                Converters.INTEGER_CONVERTER, "5", true, "10", true);
        assertEquals(Integer.valueOf(7), conv.convert("7"));
        try {
            conv.convert("4");
            fail("Expected exception for below range");
        } catch (IllegalArgumentException ignored) {}
        try {
            conv.convert("11");
            fail("Expected exception for above range");
        } catch (IllegalArgumentException ignored) {}
    }

    /* --------------------------------------------------------------------- */
    /* Verify that the built‑in converters work for a few types            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testBuiltInConverters() throws UnknownHostException {
        assertEquals("text", Converters.STRING_CONVERTER.convert("text"));
        assertTrue(Converters.BOOLEAN_CONVERTER.convert("yes"));
        assertFalse(Converters.BOOLEAN_CONVERTER.convert("no"));
        assertEquals(Double.valueOf(2.5), Converters.DOUBLE_CONVERTER.convert("2.5"));
        assertEquals(Float.valueOf(1.2f), Converters.FLOAT_CONVERTER.convert("1.2"));
        assertEquals(Long.valueOf(123L), Converters.LONG_CONVERTER.convert("123"));
        assertEquals(Integer.valueOf(42), Converters.INTEGER_CONVERTER.convert("42"));
        assertEquals(Character.valueOf('x'), Converters.CHARACTER_CONVERTER.convert("x"));
        assertEquals(Short.valueOf((short)7), Converters.SHORT_CONVERTER.convert("7"));
        assertEquals(Byte.valueOf((byte)9), Converters.BYTE_CONVERTER.convert("9"));
        assertEquals(UUID.fromString("123e4567-e89b-12d3-a456-426655440000"),
                Converters.UUID_CONVERTER.convert("123e4567-e89b-12d3-a456-426655440000"));
        assertEquals(Currency.getInstance("USD"), Converters.CURRENCY_CONVERTER.convert("USD"));
        assertEquals(InetAddress.getByName("127.0.0.1"), Converters.INET_ADDRESS_CONVERTER.convert("127.0.0.1"));
        assertEquals(Path.of("some/path"), Converters.PATH_CONVERTER.convert("some/path"));
        // BitSet from hex string "0F" => bits 0‑3 set
        BitSet bs = Converters.BITSET_CONVERTER.convert("0F");
        for (int i = 0; i < 4; i++) {
            assertTrue(bs.get(i));
        }
        // Pattern conversion
        Pattern p = Converters.PATTERN_CONVERTER.convert("\\d+");
        assertTrue(p.matcher("123").matches());
    }
}
