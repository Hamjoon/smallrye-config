package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import io.smallrye.config.ImplicitConverters.ConstructorConverter;
import io.smallrye.config.ImplicitConverters.HyphenateEnumConverter;
import io.smallrye.config.ImplicitConverters.StaticMethodConverter;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.ObjectStreamException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ImplicitConvertersTest {

    /* -------------------------------------------------------------
     * Helper types used by the tests
     * ------------------------------------------------------------- */

    // Enum used to test HyphenateEnumConverter
    enum TestEnum {
        ONE_TWO,
        THREE_FOUR
    }

    // Class with a static "of(String)" method – should be picked up as a StaticMethodConverter
    public static class WithStaticOf {
        public static Integer of(String s) {
            return Integer.valueOf(s);
        }
    }

    // Class with a static "valueOf(CharSequence)" method – another possible static‑method path
    public static class WithStaticValueOfCharSeq {
        public static Double valueOf(CharSequence cs) {
            return Double.valueOf(cs.toString());
        }
    }

    // Class with a public constructor taking a String – should be turned into a ConstructorConverter
    public static class WithStringConstructor {
        public final String value;

        public WithStringConstructor(String v) {
            this.value = v;
        }
    }

    // Class that provides none of the implicit‑converter entry points – getConverter must return null
    public static class NoConverter {
    }

    // Public nested class used to test the private isAccessible() logic indirectly
    public static class PublicStaticMethod {
        public static String of(String s) {
            return s.toUpperCase();
        }
    }

    /* -------------------------------------------------------------
     * Tests for getConverter() – enum handling
     * ------------------------------------------------------------- */
    @Test
    public void testGetConverterEnum() throws Exception {
        Converter<TestEnum> conv = ImplicitConverters.getConverter(TestEnum.class);
        assertNotNull("Converter for enum should not be null", conv);
        assertTrue("Converter should be an instance of HyphenateEnumConverter",
                conv instanceof HyphenateEnumConverter);

        // Use reflection to obtain the private hyphenate() method so we can build the exact key
        Method hyphenateMethod = HyphenateEnumConverter.class.getDeclaredMethod("hyphenate", String.class);
        hyphenateMethod.setAccessible(true);
        String hyphenated = (String) hyphenateMethod.invoke(null, TestEnum.ONE_TWO.name());

        // Valid conversion – should return the enum constant
        assertEquals(TestEnum.ONE_TWO, conv.convert(hyphenated));

        // Empty string yields null
        assertNull(conv.convert("   "));

        // Unknown value must raise the ConfigMessages.exception
        try {
            conv.convert("does-not-exist");
            fail("Expected IllegalArgumentException for unknown enum value");
        } catch (IllegalArgumentException e) {
            // The message comes from ConfigMessages.cannotConvertEnum – we just verify the type
            assertTrue(e.getMessage().contains("cannotConvertEnum"));
        }
    }

    /* -------------------------------------------------------------
     * Tests for getConverter() – static “of(String)” method
     * ------------------------------------------------------------- */
    @Test
    public void testGetConverterStaticOf() {
        Converter<Integer> conv = ImplicitConverters.getConverter(WithStaticOf.class);
        assertNotNull(conv);
        assertTrue(conv instanceof StaticMethodConverter);

        // Normal conversion
        assertEquals(Integer.valueOf(123), conv.convert("123"));

        // Empty string should produce null
        assertNull(conv.convert(""));
    }

    /* -------------------------------------------------------------
     * Tests for getConverter() – static “valueOf(CharSequence)” method
     * ------------------------------------------------------------- */
    @Test
    public void testGetConverterStaticValueOfCharSeq() {
        Converter<Double> conv = ImplicitConverters.getConverter(WithStaticValueOfCharSeq.class);
        assertNotNull(conv);
        assertTrue(conv instanceof StaticMethodConverter);

        assertEquals(Double.valueOf(3.14), conv.convert("3.14"));
        assertNull(conv.convert(""));
    }

    /* -------------------------------------------------------------
     * Tests for getConverter() – constructor(String) path
     * ------------------------------------------------------------- */
    @Test
    public void testGetConverterConstructor() {
        @SuppressWarnings("unchecked")
        Converter<WithStringConstructor> conv = (Converter<WithStringConstructor>) ImplicitConverters.getConverter(WithStringConstructor.class);
        assertNotNull(conv);
        assertTrue(conv instanceof ConstructorConverter);

        WithStringConstructor instance = conv.convert("test-value");
        assertNotNull(instance);
        assertEquals("test-value", instance.value);
        assertNull(conv.convert(""));
    }

    /* -------------------------------------------------------------
     * Tests for getConverter() – no implicit converter available
     * ------------------------------------------------------------- */
    @Test
    public void testGetConverterNone() {
        Converter<NoConverter> conv = ImplicitConverters.getConverter(NoConverter.class);
        assertNull("No implicit converter should be found", conv);
    }

    /* -------------------------------------------------------------
     * Tests for the private isAccessible() logic (indirectly)
     * ------------------------------------------------------------- */
    @Test
    public void testIsAccessibleViaPublicStaticMethod() throws Exception {
        // The class PublicStaticMethod is public and its method is public static,
        // therefore getConverter should succeed and return a StaticMethodConverter.
        Converter<String> conv = ImplicitConverters.getConverter(PublicStaticMethod.class);
        assertNotNull(conv);
        assertTrue(conv instanceof StaticMethodConverter);
        assertEquals("HELLO", conv.convert("hello"));
    }

    /* -------------------------------------------------------------
     * Tests for StaticMethodConverter serialization proxy
     * ------------------------------------------------------------- */
    @Test
    public void testStaticMethodConverterSerializationProxy() throws Exception {
        Converter<Integer> original = ImplicitConverters.getConverter(WithStaticOf.class);
        assertTrue(original instanceof StaticMethodConverter);
        StaticMethodConverter<Integer> smc = (StaticMethodConverter<Integer>) original;

        // Obtain the serialization proxy via writeReplace()
        Method writeReplace = StaticMethodConverter.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object proxy = writeReplace.invoke(smc);
        assertNotNull(proxy);
        assertEquals(ImplicitConverters.StaticMethodConverter.Serialized.class, proxy.getClass());

        // Resolve the proxy (readResolve) and verify we get a functional converter back
        Method readResolve = proxy.getClass().getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object restored = readResolve.invoke(proxy);
        assertNotNull(restored);
        assertTrue(restored instanceof StaticMethodConverter);
        @SuppressWarnings("unchecked")
        Converter<Integer> restoredConv = (Converter<Integer>) restored;
        assertEquals(Integer.valueOf(777), restoredConv.convert("777"));
    }

    /* -------------------------------------------------------------
     * Tests for ConstructorConverter serialization proxy
     * ------------------------------------------------------------- */
    @Test
    public void testConstructorConverterSerializationProxy() throws Exception {
        @SuppressWarnings("unchecked")
        Converter<WithStringConstructor> original = (Converter<WithStringConstructor>) ImplicitConverters.getConverter(WithStringConstructor.class);
        assertTrue(original instanceof ConstructorConverter);
        ConstructorConverter<WithStringConstructor> cc = (ConstructorConverter<WithStringConstructor>) original;

        // Obtain the serialization proxy via writeReplace()
        Method writeReplace = ConstructorConverter.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object proxy = writeReplace.invoke(cc);
        assertNotNull(proxy);
        assertEquals(ImplicitConverters.ConstructorConverter.Serialized.class, proxy.getClass());

        // Resolve the proxy (readResolve) and verify a working converter
        Method readResolve = proxy.getClass().getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object restored = readResolve.invoke(proxy);
        assertNotNull(restored);
        assertTrue(restored instanceof ConstructorConverter);
        @SuppressWarnings("unchecked")
        Converter<WithStringConstructor> restoredConv = (Converter<WithStringConstructor>) restored;
        WithStringConstructor instance = restoredConv.convert("restored-value");
        assertNotNull(instance);
        assertEquals("restored-value", instance.value);
    }

    /* -------------------------------------------------------------
     * Tests for HyphenateEnumConverter edge cases (null & whitespace)
     * ------------------------------------------------------------- */
    @Test
    public void testHyphenateEnumConverterNullAndWhitespace() {
        HyphenateEnumConverter<TestEnum> conv = new HyphenateEnumConverter<>(TestEnum.class);
        // Null is allowed – should throw NullPointerException as per method contract
        try {
            conv.convert(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
        }

        // Whitespace only should be treated as empty and return null
        assertNull(conv.convert("   "));
    }

    /* -------------------------------------------------------------
     * Verify that getConverter respects the order of lookup:
     * static “of(String)”, static “valueOf(String)”, constructor(String) …
     * ------------------------------------------------------------- */
    @Test
    public void testLookupOrderPreference() {
        // Class that defines both a static of(String) and a constructor(String);
        // the static method should win because it is looked up first.
        class BothOfAndCtor {
            public BothOfAndCtor(String s) {
                // never called in this test
            }

            public static String of(String s) {
                return "static-" + s;
            }
        }

        @SuppressWarnings("unchecked")
        Converter<String> conv = (Converter<String>) ImplicitConverters.getConverter(BothOfAndCtor.class);
        assertTrue(conv instanceof StaticMethodConverter);
        assertEquals("static-test", conv.convert("test"));
    }
}
