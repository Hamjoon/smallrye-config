package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converters.ArrayConverter;
import io.smallrye.config.Converters.CollectionConverter;
import io.smallrye.config.Converters.MapConverter;
import io.smallrye.config.Converters.OptionalConverter;
import io.smallrye.config.Converters.OptionalIntConverter;
import io.smallrye.config.Converters.OptionalLongConverter;
import io.smallrye.config.Converters.OptionalDoubleConverter;
import io.smallrye.config.Converters.PatternCheckConverter;
import io.smallrye.config.Converters.RangeCheckConverter;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.InetAddress;
import java.net.URI;
import java.nio.file.Path;
import java.util.*;
import java.util.function.IntFunction;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    /* -------------------------------------------------
     *  Helper converters used throughout the test suite
     * ------------------------------------------------- */
    private static final Converter<String> IDENTITY_STRING = value -> value;
    private static final Converter<Integer> IDENTITY_INTEGER = Integer::valueOf;
    private static final Converter<Long> IDENTITY_LONG = Long::valueOf;

    /* -------------------------------------------------
     *  1. getConverterType
     * ------------------------------------------------- */

    // a simple class that implements Converter<String>
    public static class StringConverter implements Converter<String> {
        public String convert(String value) {
            return value;
        }
    }

    // a class that implements Converter but does NOT specify a generic argument (raw)
    public static class RawConverter implements Converter {
        public Object convert(String value) {
            return value;
        }
    }

    @Test
    public void testGetConverterType_validConverter() {
        Type t = Converters.getConverterType(StringConverter.class);
        assertTrue(t instanceof ParameterizedType);
        ParameterizedType pt = (ParameterizedType) t;
        assertEquals(String.class, pt.getActualTypeArguments()[0]);
    }

    @Test
    public void testGetConverterType_objectClassReturnsNull() {
        assertNull(Converters.getConverterType(Object.class));
    }

    @Test
    public void testGetConverterType_noConverterReturnsNull() {
        class NoConverter {}
        assertNull(Converters.getConverterType(NoConverter.class));
    }

    @Test(expected = IllegalStateException.class)
    public void testGetConverterType_invalidParameterized() {
        // RawConverter implements Converter (raw) => typeArguments length != 1 -> IllegalStateException
        Converters.getConverterType(RawConverter.class);
    }

    /* -------------------------------------------------
     *  2. getImplicitConverter
     * ------------------------------------------------- */

    enum SampleEnum { ONE, TWO_THREE }

    @Test
    public void testGetImplicitConverter_enum() {
        Converter<SampleEnum> c = Converters.getImplicitConverter(SampleEnum.class);
        assertNotNull(c);
        assertEquals(SampleEnum.ONE, c.convert("ONE"));
        // hyphenated name should also work (TWO-THREE)
        assertEquals(SampleEnum.TWO_THREE, c.convert("two-three"));
    }

    @Test
    public void testGetImplicitConverter_staticValueOf() {
        // Integer has static valueOf(String) method
        Converter<Integer> c = Converters.getImplicitConverter(Integer.class);
        assertNotNull(c);
        assertEquals(Integer.valueOf(42), c.convert("42"));
    }

    @Test
    public void testGetImplicitConverter_constructorString() {
        // java.net.URI has a constructor URI(String)
        Converter<URI> c = Converters.getImplicitConverter(URI.class);
        assertNotNull(c);
        URI uri = c.convert("http://example.com");
        assertEquals("http", uri.getScheme());
        assertEquals("example.com", uri.getHost());
    }

    /* -------------------------------------------------
     *  3. newCollectionConverter
     * ------------------------------------------------- */

    @Test
    public void testNewCollectionConverter_basicList() {
        Converter<Collection<Integer>> collConv =
                Converters.newCollectionConverter(IDENTITY_INTEGER, size -> new ArrayList<>(size));

        Collection<Integer> result = collConv.convert("1,2,3");
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(result));
    }

    @Test
    public void testNewCollectionConverter_emptyStringReturnsNull() {
        Converter<Collection<Integer>> collConv =
                Converters.newCollectionConverter(IDENTITY_INTEGER, size -> new ArrayList<>(size));

        assertNull(collConv.convert(""));
    }

    /* -------------------------------------------------
     *  4. newArrayConverter
     * ------------------------------------------------- */

    @Test
    public void testNewArrayConverter_basicIntArray() {
        Converter<Integer[]> arrConv =
                Converters.newArrayConverter(IDENTITY_INTEGER, Integer[].class);
        Integer[] arr = arrConv.convert("10,20,30");
        assertArrayEquals(new Integer[]{10, 20, 30}, arr);
    }

    @Test
    public void testNewArrayConverter_primitiveIntArray() {
        Converter<int[]> arrConv =
                Converters.newArrayConverter(IDENTITY_INTEGER, int[].class);
        int[] arr = arrConv.convert("5,6");
        assertArrayEquals(new int[]{5, 6}, arr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverter_notArrayType() {
        // String.class is not an array -> should throw
        Converters.newArrayConverter(IDENTITY_STRING, String.class);
    }

    /* -------------------------------------------------
     *  5. newMapConverter
     * ------------------------------------------------- */

    @Test
    public void testNewMapConverter_basicMap() {
        Converter<Map<String, Integer>> mapConv =
                Converters.newMapConverter(IDENTITY_STRING, IDENTITY_INTEGER, HashMap::new);
        Map<String, Integer> map = mapConv.convert("a=1;b=2;c=3");
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    public void testNewMapConverter_escapedSeparators() {
        Converter<Map<String, String>> mapConv =
                Converters.newMapConverter(IDENTITY_STRING, IDENTITY_STRING, HashMap::new);
        // key contains escaped '=', value contains escaped ';'
        Map<String, String> map = mapConv.convert("k\\=ey=val\\;ue");
        assertEquals(1, map.size());
        assertEquals("val;ue", map.get("k=ey"));
    }

    @Test(expected = NoSuchElementException.class)
    public void testNewMapConverter_invalidFormatThrows() {
        Converter<Map<String, Integer>> mapConv =
                Converters.newMapConverter(IDENTITY_STRING, IDENTITY_INTEGER, HashMap::new);
        // Missing '=' separator
        mapConv.convert("invalidEntry");
    }

    /* -------------------------------------------------
     *  6. newOptionalConverter
     * ------------------------------------------------- */

    @Test
    public void testNewOptionalConverter_presentValue() {
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(IDENTITY_INTEGER);
        Optional<Integer> opt = optConv.convert("123");
        assertTrue(opt.isPresent());
        assertEquals(Integer.valueOf(123), opt.get());
    }

    @Test
    public void testNewOptionalConverter_emptyStringReturnsEmpty() {
        // delegate that would throw if called with empty string
        Converter<Integer> throwing = s -> {
            throw new IllegalArgumentException("should not be called");
        };
        Converter<Optional<Integer>> optConv = Converters.newOptionalConverter(throwing);
        Optional<Integer> opt = optConv.convert("");
        assertFalse(opt.isPresent());
    }

    /* -------------------------------------------------
     *  7. newOptionalInt/Long/Double converters
     * ------------------------------------------------- */

    @Test
    public void testNewOptionalIntConverter() {
        OptionalInt opt = Converters.newOptionalIntConverter(IDENTITY_INTEGER).convert("7");
        assertTrue(opt.isPresent());
        assertEquals(7, opt.getAsInt());
    }

    @Test
    public void testNewOptionalIntConverter_emptyString() {
        OptionalInt opt = Converters.newOptionalIntConverter(IDENTITY_INTEGER).convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testNewOptionalLongConverter() {
        OptionalLong opt = Converters.newOptionalLongConverter(IDENTITY_LONG).convert("123456789");
        assertTrue(opt.isPresent());
        assertEquals(123456789L, opt.getAsLong());
    }

    @Test
    public void testNewOptionalDoubleConverter() {
        OptionalDouble opt = Converters.newOptionalDoubleConverter(Double::valueOf).convert("3.14");
        assertTrue(opt.isPresent());
        assertEquals(3.14, opt.getAsDouble(), 0.00001);
    }

    /* -------------------------------------------------
     *  8. newEmptyValueConverter (two overloads)
     * ------------------------------------------------- */

    @Test
    public void testNewEmptyValueConverter_nullEmptyValue() {
        Converter<String> conv = Converters.newEmptyValueConverter(IDENTITY_STRING);
        assertEquals("value", conv.convert("value"));
        assertNull(conv.convert(""));
    }

    @Test
    public void testNewEmptyValueConverter_nonNullEmptyValue() {
        Converter<String> conv = Converters.newEmptyValueConverter(IDENTITY_STRING, "EMPTY");
        assertEquals("EMPTY", conv.convert(""));
        assertEquals("value", conv.convert("value"));
    }

    /* -------------------------------------------------
     *  9. newTrimmingConverter
     * ------------------------------------------------- */

    @Test
    public void testNewTrimmingConverter_trimsInput() {
        Converter<String> conv = Converters.newTrimmingConverter(IDENTITY_STRING);
        assertEquals("trimmed", conv.convert("   trimmed   "));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTrimmingConverter_nullInputThrows() {
        Converters.newTrimmingConverter(IDENTITY_STRING).convert(null);
    }

    /* -------------------------------------------------
     * 10. Minimum / Maximum / Range value converters
     * ------------------------------------------------- */

    @Test
    public void testMinimumValueConverter_exclusive() {
        Converter<Integer> minConv = Converters.minimumValueConverter(IDENTITY_INTEGER, 10, false);
        // value equal to minimum should fail
        try {
            minConv.convert("10");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
        // value greater than minimum succeeds
        assertEquals(Integer.valueOf(11), minConv.convert("11"));
    }

    @Test
    public void testMaximumValueConverter_inclusive() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(IDENTITY_INTEGER, 20, true);
        // value equal to maximum succeeds
        assertEquals(Integer.valueOf(20), maxConv.convert("20"));
        // value greater than maximum fails
        try {
            maxConv.convert("21");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testRangeValueConverter_bothBounds() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(IDENTITY_INTEGER, 5, true, 15, false);
        // lower inclusive, upper exclusive
        assertEquals(Integer.valueOf(5), rangeConv.convert("5"));
        try {
            rangeConv.convert("15");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testMinimumValueStringConverter_invalidStringThrows() {
        // delegate will throw NumberFormatException for "abc"
        try {
            Converters.minimumValueStringConverter(IDENTITY_INTEGER, "abc", true);
            fail("Expected NumberFormatException");
        } catch (NumberFormatException e) {
            // expected
        }
    }

    @Test
    public void testMaximumValueStringConverter_invalidStringThrows() {
        try {
            Converters.maximumValueStringConverter(IDENTITY_INTEGER, "xyz", true);
            fail("Expected NumberFormatException");
        } catch (NumberFormatException e) {
            // expected
        }
    }

    @Test
    public void testRangeValueStringConverter_invalidBoundsThrows() {
        try {
            Converters.rangeValueStringConverter(IDENTITY_INTEGER, "10", true, "5", true);
            fail("Expected IllegalArgumentException from RangeCheckConverter");
        } catch (IllegalArgumentException e) {
            // expected (min > max)
        }
    }

    /* -------------------------------------------------
     * 11. Pattern validating converters
     * ------------------------------------------------- */

    @Test
    public void testPatternValidatingConverter_match() {
        Pattern pattern = Pattern.compile("\\d+");
        Converter<String> conv = Converters.patternValidatingConverter(IDENTITY_STRING, pattern);
        assertEquals("12345", conv.convert("12345"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternValidatingConverter_noMatch() {
        Pattern pattern = Pattern.compile("\\d+");
        Converters.patternValidatingConverter(IDENTITY_STRING, pattern).convert("abc");
    }

    @Test
    public void testPatternValidatingConverter_stringPattern() {
        Converter<String> conv = Converters.patternValidatingConverter(IDENTITY_STRING, "\\w{3}");
        assertEquals("cat", conv.convert("cat"));
    }

    @Test(expected = PatternSyntaxException.class)
    public void testPatternValidatingConverter_invalidPatternString() {
        Converters.patternValidatingConverter(IDENTITY_STRING, "[unclosed");
    }

    /* -------------------------------------------------
     * 12. isOptionalConverter utility
     * ------------------------------------------------- */

    @Test
    public void testIsOptionalConverter_builtinOptional() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));
    }

    @Test
    public void testIsOptionalConverter_customOptional() {
        Converter<Optional<String>> custom = Converters.newOptionalConverter(IDENTITY_STRING);
        assertTrue(Converters.isOptionalConverter(custom));
    }

    @Test
    public void testIsOptionalConverter_nonOptional() {
        assertFalse(Converters.isOptionalConverter(IDENTITY_STRING));
    }

    /* -------------------------------------------------
     * 13. Internal converters (PatternCheckConverter, RangeCheckConverter,
     *     CollectionConverter, ArrayConverter, Optional* converters)
     * ------------------------------------------------- */

    @Test
    public void testPatternCheckConverter_delegatesOnMatch() {
        Pattern pattern = Pattern.compile("foo.*");
        PatternCheckConverter<String> pc = new PatternCheckConverter<>(IDENTITY_STRING, pattern);
        assertEquals("foobar", pc.convert("foobar"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternCheckConverter_throwsWhenNoMatch() {
        Pattern pattern = Pattern.compile("foo.*");
        new PatternCheckConverter<>(IDENTITY_STRING, pattern).convert("bar");
    }

    @Test
    public void testRangeCheckConverter_withinRange() {
        RangeCheckConverter<Integer> rc = new RangeCheckConverter<>(Comparator.naturalOrder(),
                IDENTITY_INTEGER, 1, true, 10, true);
        assertEquals(Integer.valueOf(5), rc.convert("5"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeCheckConverter_belowMinimum() {
        new RangeCheckConverter<>(Comparator.naturalOrder(),
                IDENTITY_INTEGER, 10, true, null, false).convert("5");
    }

    @Test
    public void testCollectionConverter_nullOrEmpty() {
        CollectionConverter<Integer, List<Integer>> cc =
                new CollectionConverter<>(IDENTITY_INTEGER, size -> new ArrayList<>(size));
        assertNull(cc.convert(""));
    }

    @Test
    public void testArrayConverter_nullOrEmpty() {
        ArrayConverter<Integer, int[]> ac =
                new ArrayConverter<>(IDENTITY_INTEGER, int[].class);
        assertNull(ac.convert(""));
    }

    @Test
    public void testOptionalIntConverter_nullInput() {
        OptionalIntConverter oic = new OptionalIntConverter(IDENTITY_INTEGER);
        // According to implementation, null input leads to delegate.convert(null) -> NPE
        try {
            oic.convert(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testOptionalLongConverter_emptyString() {
        OptionalLongConverter olc = new OptionalLongConverter(IDENTITY_LONG);
        assertFalse(olc.convert("").isPresent());
    }

    @Test
    public void testOptionalDoubleConverter_valid() {
        OptionalDoubleConverter odc = new OptionalDoubleConverter(Double::valueOf);
        OptionalDouble od = odc.convert("2.718");
        assertTrue(od.isPresent());
        assertEquals(2.718, od.getAsDouble(), 0.00001);
    }

    /* -------------------------------------------------
     * 14. BuiltInConverter serialization (indirectly via writeReplace)
     * ------------------------------------------------- */

    @Test
    public void testBuiltInConverter_writeReplace_returnsSer() throws Exception {
        // Access a built‑in converter via public factory method
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        // The writeReplace method is package‑private; we can invoke via reflection
        java.lang.reflect.Method wr = intConv.getClass().getDeclaredMethod("writeReplace");
        wr.setAccessible(true);
        Object ser = wr.invoke(intConv);
        assertNotNull(ser);
        assertTrue(ser instanceof Converters.Ser);
    }
}
