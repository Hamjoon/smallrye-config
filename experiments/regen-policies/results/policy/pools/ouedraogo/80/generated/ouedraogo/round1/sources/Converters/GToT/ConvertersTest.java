package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.ObjectStreamException;
import java.net.InetAddress;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ConvertersTest {

    /* ----------------------------------------------------------------------
     * Helper converters used throughout the test suite
     * ---------------------------------------------------------------------- */
    private static final Converter<Integer> INT_DELEGATE = Converters.INTEGER_CONVERTER;
    private static final Converter<String> STRING_DELEGATE = Converters.STRING_CONVERTER;
    private static final Converter<Boolean> BOOL_DELEGATE = Converters.BOOLEAN_CONVERTER;

    /* ----------------------------------------------------------------------
     * 1. getConverterType()
     * ---------------------------------------------------------------------- */
    static class StringConv implements Converter<String> {
        public String convert(String value) { return value; }
    }

    static class NoConverter { }

    @Test
    public void testGetConverterTypeValid() {
        // should return java.lang.String because StringConv implements Converter<String>
        Type t = Converters.getConverterType(StringConv.class);
        assertEquals(String.class, t);
    }

    @Test
    public void testGetConverterTypeInvalid() {
        // class does not implement Converter -> should return null
        assertNull(Converters.getConverterType(NoConverter.class));
    }

    @Test(expected = IllegalStateException.class)
    public void testGetConverterTypeBadGeneric() {
        // Create a class that implements raw Converter (no generic) – this triggers the
        // singleTypeConverter exception because ParameterizedType will have length != 1.
        class RawConv implements Converter {
            public Object convert(String value) { return null; }
        }
        Converters.getConverterType(RawConv.class);
    }

    /* ----------------------------------------------------------------------
     * 2. newArrayConverter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewArrayConverterValid() {
        Converter<int[]> conv = Converters.newArrayConverter(INT_DELEGATE, int[].class);
        int[] result = conv.convert("1,2,3");
        assertArrayEquals(new int[]{1, 2, 3}, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewArrayConverterNotArray() {
        // Passing a non‑array class must raise the ConfigMessages.msg.notArrayType()
        Converters.newArrayConverter(INT_DELEGATE, Integer.class);
    }

    @Test
    public void testArrayConverterEmptyStringReturnsNull() {
        Converter<Integer[]> conv = Converters.newArrayConverter(INT_DELEGATE, Integer[].class);
        assertNull(conv.convert(""));
    }

    @Test
    public void testArrayConverterPartialNulls() {
        // Using a delegate that returns null for a specific token
        Converter<Integer> delegate = value -> "null".equals(value) ? null : Integer.valueOf(value);
        Converter<Integer[]> conv = Converters.newArrayConverter(delegate, Integer[].class);
        Integer[] arr = conv.convert("1,null,3");
        // The null entry should be omitted, resulting array size = 2
        assertArrayEquals(new Integer[]{1, 3}, arr);
    }

    /* ----------------------------------------------------------------------
     * 3. newCollectionConverter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewCollectionConverterList() {
        Converter<List<String>> conv = Converters.newCollectionConverter(STRING_DELEGATE, size -> new ArrayList<>(size));
        List<String> list = conv.convert("a,b,c");
        assertEquals(Arrays.asList("a", "b", "c"), list);
    }

    @Test
    public void testNewCollectionConverterEmptyStringReturnsNull() {
        Converter<Set<String>> conv = Converters.newCollectionConverter(STRING_DELEGATE, size -> new HashSet<>(size));
        assertNull(conv.convert(""));
    }

    @Test
    public void testCollectionConverterIgnoresEmptyItems() {
        Converter<List<String>> conv = Converters.newCollectionConverter(STRING_DELEGATE, size -> new ArrayList<>(size));
        List<String> list = conv.convert("a,,c");
        // Empty token should be ignored, resulting list size = 2
        assertEquals(Arrays.asList("a", "c"), list);
    }

    /* ----------------------------------------------------------------------
     * 4. newMapConverter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewMapConverterSimple() {
        Converter<Map<String, String>> conv = Converters.newMapConverter(STRING_DELEGATE, STRING_DELEGATE, size -> new HashMap<>(size));
        Map<String, String> map = conv.convert("k1=v1;k2=v2");
        assertEquals("v1", map.get("k1"));
        assertEquals("v2", map.get("k2"));
    }

    @Test
    public void testNewMapConverterEscapedSeparators() {
        Converter<Map<String, String>> conv = Converters.newMapConverter(STRING_DELEGATE, STRING_DELEGATE, size -> new HashMap<>(size));
        Map<String, String> map = conv.convert("k\\=1=v\\;1;k2=v2");
        // key "k=1" -> value "v;1"
        assertEquals("v;1", map.get("k=1"));
        assertEquals("v2", map.get("k2"));
    }

    @Test
    public void testMapConverterInvalidFormatThrows() {
        Converter<Map<String, String>> conv = Converters.newMapConverter(STRING_DELEGATE, STRING_DELEGATE, HashMap::new);
        try {
            conv.convert("invalidEntryWithoutEquals");
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException e) {
            // expected
        }
    }

    @Test
    public void testMapConverterNullInputReturnsNull() {
        Converter<Map<String, String>> conv = Converters.newMapConverter(STRING_DELEGATE, STRING_DELEGATE, HashMap::new);
        assertNull(conv.convert(null));
    }

    /* ----------------------------------------------------------------------
     * 5. newOptionalConverter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewOptionalConverterPresent() {
        Converter<Optional<String>> conv = Converters.newOptionalConverter(STRING_DELEGATE);
        Optional<String> opt = conv.convert("value");
        assertTrue(opt.isPresent());
        assertEquals("value", opt.get());
    }

    @Test
    public void testNewOptionalConverterEmptyStringReturnsEmpty() {
        // delegate will throw IllegalArgumentException for empty string, which is swallowed
        Converter<Optional<Integer>> conv = Converters.newOptionalConverter(INT_DELEGATE);
        Optional<Integer> opt = conv.convert("");
        assertFalse(opt.isPresent());
    }

    /* ----------------------------------------------------------------------
     * 6. newOptionalInt/Long/DoubleConverter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testOptionalIntEmptyString() {
        Converter<OptionalInt> conv = Converters.newOptionalIntConverter(INT_DELEGATE);
        assertEquals(OptionalInt.empty(), conv.convert(""));
    }

    @Test
    public void testOptionalIntValue() {
        Converter<OptionalInt> conv = Converters.newOptionalIntConverter(INT_DELEGATE);
        assertEquals(OptionalInt.of(42), conv.convert("42"));
    }

    @Test
    public void testOptionalLongEmptyString() {
        Converter<OptionalLong> conv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        assertEquals(OptionalLong.empty(), conv.convert(""));
    }

    @Test
    public void testOptionalLongValue() {
        Converter<OptionalLong> conv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
        assertEquals(OptionalLong.of(123456789L), conv.convert("123456789"));
    }

    @Test
    public void testOptionalDoubleEmptyString() {
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        assertEquals(OptionalDouble.empty(), conv.convert(""));
    }

    @Test
    public void testOptionalDoubleValue() {
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        assertEquals(OptionalDouble.of(3.14), conv.convert("3.14"));
    }

    /* ----------------------------------------------------------------------
     * 7. newEmptyValueConverter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testEmptyValueConverterReplacesEmptyString() {
        Converter<String> conv = Converters.newEmptyValueConverter(STRING_DELEGATE, "EMPTY");
        assertEquals("EMPTY", conv.convert(""));
    }

    @Test
    public void testEmptyValueConverterNullEmptyValueFallsBackToDelegate() {
        Converter<String> conv = Converters.newEmptyValueConverter(STRING_DELEGATE, null);
        assertEquals("test", conv.convert("test"));
    }

    @Test
    public void testEmptyValueConverterDelegateReturnsNull() {
        Converter<String> nullReturning = value -> null;
        Converter<String> conv = Converters.newEmptyValueConverter(nullReturning, "fallback");
        assertEquals("fallback", conv.convert("any"));
    }

    /* ----------------------------------------------------------------------
     * 8. newTrimmingConverter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testTrimmingConverterRemovesSpaces() {
        Converter<String> conv = Converters.newTrimmingConverter(STRING_DELEGATE);
        assertEquals("trimmed", conv.convert("  trimmed  "));
    }

    @Test(expected = NullPointerException.class)
    public void testTrimmingConverterNullInputThrows() {
        Converters.newTrimmingConverter(STRING_DELEGATE).convert(null);
    }

    /* ----------------------------------------------------------------------
     * 9. minimumValueConverter() – object and comparator overloads
     * ---------------------------------------------------------------------- */
    @Test
    public void testMinimumValueInclusivePasses() {
        Converter<Integer> minConv = Converters.minimumValueConverter(INT_DELEGATE, 10, true);
        assertEquals(Integer.valueOf(10), minConv.convert("10"));
        assertEquals(Integer.valueOf(11), minConv.convert("11"));
    }

    @Test
    public void testMinimumValueExclusiveFails() {
        Converter<Integer> minConv = Converters.minimumValueConverter(INT_DELEGATE, 10, false);
        try {
            minConv.convert("10");
            fail("Expected IllegalArgumentException for exclusive minimum");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testMinimumValueComparatorExclusiveFails() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        Converter<Integer> minConv = Converters.minimumValueConverter(reverse, INT_DELEGATE, 10, false);
        // With reverse order, the logic is inverted – still should reject 10 when exclusive
        try {
            minConv.convert("10");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ----------------------------------------------------------------------
     * 10. minimumValueStringConverter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testMinimumValueStringConverterWorks() {
        Converter<Integer> conv = Converters.minimumValueStringConverter(INT_DELEGATE, "5", true);
        assertEquals(Integer.valueOf(6), conv.convert("6"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumValueStringConverterInvalidMinimum() {
        // "abc" cannot be converted to Integer -> IllegalArgumentException from delegate
        Converters.minimumValueStringConverter(INT_DELEGATE, "abc", true);
    }

    /* ----------------------------------------------------------------------
     * 11. maximumValueConverter() – object and comparator overloads
     * ---------------------------------------------------------------------- */
    @Test
    public void testMaximumValueInclusivePasses() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(INT_DELEGATE, 20, true);
        assertEquals(Integer.valueOf(20), maxConv.convert("20"));
        assertEquals(Integer.valueOf(19), maxConv.convert("19"));
    }

    @Test
    public void testMaximumValueExclusiveFails() {
        Converter<Integer> maxConv = Converters.maximumValueConverter(INT_DELEGATE, 20, false);
        try {
            maxConv.convert("20");
            fail("Expected IllegalArgumentException for exclusive maximum");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ----------------------------------------------------------------------
     * 12. maximumValueStringConverter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testMaximumValueStringConverterWorks() {
        Converter<Integer> conv = Converters.maximumValueStringConverter(INT_DELEGATE, "15", true);
        assertEquals(Integer.valueOf(15), conv.convert("15"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumValueStringConverterInvalidMaximum() {
        Converters.maximumValueStringConverter(INT_DELEGATE, "notANumber", true);
    }

    /* ----------------------------------------------------------------------
     * 13. rangeValueConverter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testRangeValueInclusivePasses() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(INT_DELEGATE, 5, true, 10, true);
        assertEquals(Integer.valueOf(5), rangeConv.convert("5"));
        assertEquals(Integer.valueOf(10), rangeConv.convert("10"));
    }

    @Test
    public void testRangeValueExclusiveFails() {
        Converter<Integer> rangeConv = Converters.rangeValueConverter(INT_DELEGATE, 5, false, 10, false);
        try {
            rangeConv.convert("5");
            fail("Expected exception for lower exclusive bound");
        } catch (IllegalArgumentException e) {
            // expected
        }
        try {
            rangeConv.convert("10");
            fail("Expected exception for upper exclusive bound");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ----------------------------------------------------------------------
     * 14. rangeValueStringConverter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testRangeValueStringConverterWorks() {
        Converter<Integer> conv = Converters.rangeValueStringConverter(INT_DELEGATE, "1", true, "3", true);
        assertEquals(Integer.valueOf(2), conv.convert("2"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRangeValueStringConverterInvalidBounds() {
        Converters.rangeValueStringConverter(INT_DELEGATE, "a", true, "b", true);
    }

    /* ----------------------------------------------------------------------
     * 15. patternValidatingConverter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testPatternValidatingConverterMatches() {
        Converter<String> conv = Converters.patternValidatingConverter(STRING_DELEGATE, Pattern.compile("\\d+"));
        assertEquals("12345", conv.convert("12345"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternValidatingConverterNoMatch() {
        Converter<String> conv = Converters.patternValidatingConverter(STRING_DELEGATE, Pattern.compile("\\d+"));
        conv.convert("abc");
    }

    @Test
    public void testPatternValidatingConverterStringPattern() {
        Converter<String> conv = Converters.patternValidatingConverter(STRING_DELEGATE, "\\w{3}");
        assertEquals("abc", conv.convert("abc"));
    }

    @Test(expected = PatternSyntaxException.class)
    public void testPatternValidatingConverterBadPatternString() {
        Converters.patternValidatingConverter(STRING_DELEGATE, "[unclosed");
    }

    /* ----------------------------------------------------------------------
     * 16. isOptionalConverter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsOptionalConverterRecognisesStandardOptional() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));
        // a custom OptionalConverter also counts as optional
        assertTrue(Converters.isOptionalConverter(Converters.newOptionalConverter(STRING_DELEGATE)));
    }

    @Test
    public void testIsOptionalConverterRejectsNonOptional() {
        assertFalse(Converters.isOptionalConverter(STRING_DELEGATE));
    }

    /* ----------------------------------------------------------------------
     * 17. ConfigValueConverter – should always throw IllegalStateException
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testConfigValueConverterAlwaysThrows() {
        Converters.CONFIG_VALUE_CONVERTER.convert("any");
    }

    /* ----------------------------------------------------------------------
     * 18. BuiltInConverter serialization proxy (writeReplace / readResolve)
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuiltInConverterSerializationProxy() throws ObjectStreamException {
        // The writeReplace method returns a proxy (Ser). We can trigger readResolve manually.
        Converters.BuiltInConverter<Integer> builtIn = Converters.BuiltInConverter.of(5, INT_DELEGATE);
        // Use reflection to call private writeReplace
        try {
            java.lang.reflect.Method m = builtIn.getClass().getDeclaredMethod("writeReplace");
            m.setAccessible(true);
            Object proxy = m.invoke(builtIn);
            assertTrue(proxy instanceof Converters.Ser);
            // Now call readResolve on the proxy
            java.lang.reflect.Method rr = proxy.getClass().getDeclaredMethod("readResolve");
            rr.setAccessible(true);
            Object restored = rr.invoke(proxy);
            assertSame(Converters.INTEGER_CONVERTER, restored);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /* ----------------------------------------------------------------------
     * 19. TrimmingConverter null handling – already covered, but also test with empty string
     * ---------------------------------------------------------------------- */
    @Test
    public void testTrimmingConverterEmptyString() {
        Converter<String> conv = Converters.newTrimmingConverter(STRING_DELEGATE);
        assertEquals("", conv.convert("   "));
    }

    /* ----------------------------------------------------------------------
     * 20. EmptyValueConverter with null emptyValue (delegates to delegate)
     * ---------------------------------------------------------------------- */
    @Test
    public void testEmptyValueConverterWithNullEmptyValueDelegates() {
        Converter<String> conv = Converters.newEmptyValueConverter(STRING_DELEGATE, null);
        assertEquals("foo", conv.convert("foo"));
    }

    /* ----------------------------------------------------------------------
     * 21. RangeCheckConverter direct usage (edge cases)
     * ---------------------------------------------------------------------- */
    @Test
    public void testRangeCheckConverterWithinBounds() {
        Converters.RangeCheckConverter<Integer> range = new Converters.RangeCheckConverter<>(
                Comparator.naturalOrder(),
                INT_DELEGATE,
                1, true,
                5, true);
        assertEquals(Integer.valueOf(3), range.convert("3"));
    }

    @Test
    public void testRangeCheckConverterBelowMinimumThrows() {
        Converters.RangeCheckConverter<Integer> range = new Converters.RangeCheckConverter<>(
                Comparator.naturalOrder(),
                INT_DELEGATE,
                10, true,
                null, false);
        try {
            range.convert("5");
            fail("Expected lessThanMinimumValue exception");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testRangeCheckConverterAboveMaximumThrows() {
        Converters.RangeCheckConverter<Integer> range = new Converters.RangeCheckConverter<>(
                Comparator.naturalOrder(),
                INT_DELEGATE,
                null, false,
                20, true);
        try {
            range.convert("30");
            fail("Expected greaterThanMaximumValue exception");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ----------------------------------------------------------------------
     * 22. PatternCheckConverter direct usage
     * ---------------------------------------------------------------------- */
    @Test
    public void testPatternCheckConverterMatches() {
        Converters.PatternCheckConverter<String> pc = new Converters.PatternCheckConverter<>(STRING_DELEGATE, Pattern.compile("[a-z]+"));
        assertEquals("hello", pc.convert("hello"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPatternCheckConverterNoMatch() {
        Converters.PatternCheckConverter<String> pc = new Converters.PatternCheckConverter<>(STRING_DELEGATE, Pattern.compile("[0-9]+"));
        pc.convert("abc");
    }

    @Test
    public void testPatternCheckConverterNullInputReturnsNull() {
        Converters.PatternCheckConverter<String> pc = new Converters.PatternCheckConverter<>(STRING_DELEGATE, Pattern.compile(".*"));
        assertNull(pc.convert(null));
    }

    /* ----------------------------------------------------------------------
     * 23. OptionalConverter edge cases
     * ---------------------------------------------------------------------- */
    @Test
    public void testOptionalConverterDelegateThrowsHandled() {
        // Delegate that throws IllegalArgumentException for empty string
        Converter<String> throwing = value -> { throw new IllegalArgumentException(); };
        Converter<Optional<String>> conv = Converters.newOptionalConverter(throwing);
        Optional<String> opt = conv.convert("");
        assertFalse(opt.isPresent());
    }

    @Test
    public void testOptionalConverterNonEmptyString() {
        Converter<Optional<String>> conv = Converters.newOptionalConverter(STRING_DELEGATE);
        Optional<String> opt = conv.convert("nonEmpty");
        assertTrue(opt.isPresent());
        assertEquals("nonEmpty", opt.get());
    }

    /* ----------------------------------------------------------------------
     * 24. Miscellaneous – wrapPrimitiveType (package‑private, accessed via reflection)
     * ---------------------------------------------------------------------- */
    @Test
    public void testWrapPrimitiveTypeViaReflection() throws Exception {
        java.lang.reflect.Method m = Converters.class.getDeclaredMethod("wrapPrimitiveType", Class.class);
        m.setAccessible(true);
        assertEquals(Integer.class, m.invoke(null, int.class));
        assertEquals(Boolean.class, m.invoke(null, boolean.class));
    }

    /* ----------------------------------------------------------------------
     * 25. getImplicitConverter – uses ImplicitConverters (cannot be mocked)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetImplicitConverterReturnsNullWhenNotPresent() {
        // Most types are not registered as implicit; e.g., UUID is not implicit
        assertNull(Converters.getImplicitConverter(UUID.class));
    }

    @Test
    public void testGetImplicitConverterForString() {
        // String has an implicit converter
        Converter<String> conv = Converters.getImplicitConverter(String.class);
        assertNotNull(conv);
        assertEquals("test", conv.convert("test"));
    }
}
