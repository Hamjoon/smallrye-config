package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import io.smallrye.config.ImplicitConverters.ConstructorConverter;
import io.smallrye.config.ImplicitConverters.HyphenateEnumConverter;
import io.smallrye.config.ImplicitConverters.StaticMethodConverter;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ImplicitConvertersTest {

    /* ---------------------------------------------------------------------- */
    /* 1.  getConverter – basic scenarios                                      */
    /* ---------------------------------------------------------------------- */

    /** Enum used for testing the HyphenateEnumConverter */
    private enum SampleEnum {
        FIRST_VALUE,
        SECOND_VALUE
    }

    /** Class with a public static of(String) method */
    public static class StaticOfString {
        private final String value;

        private StaticOfString(String value) {
            this.value = value;
        }

        public static StaticOfString of(String s) {
            return new StaticOfString(s);
        }

        public String getValue() {
            return value;
        }
    }

    /** Class with a public static valueOf(CharSequence) method */
    public static class StaticValueOfCharSeq {
        private final String value;

        private StaticValueOfCharSeq(String value) {
            this.value = value;
        }

        public static StaticValueOfCharSeq valueOf(CharSequence cs) {
            return new StaticValueOfCharSeq(cs.toString());
        }

        public String getValue() {
            return value;
        }
    }

    /** Class with a public constructor(String) */
    public static class StringConstructor {
        private final String value;

        public StringConstructor(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /** Class with a public constructor(CharSequence) */
    public static class CharSeqConstructor {
        private final String value;

        public CharSeqConstructor(CharSequence cs) {
            this.value = cs.toString();
        }

        public String getValue() {
            return value;
        }
    }

    /** Class that does NOT provide any implicit converter */
    public static class NoConverter {
        private final String value;

        public NoConverter(String value) {
            this.value = value;
        }
    }

    @Test
    public void testGetConverterEnum() {
        Converter<SampleEnum> conv = ImplicitConverters.getConverter(SampleEnum.class);
        assertNotNull("Converter for enum must not be null", conv);
        assertTrue("Should be an instance of HyphenateEnumConverter",
                conv instanceof HyphenateEnumConverter);

        // hyphenated form of FIRST_VALUE is "first-value"
        SampleEnum result = conv.convert("first-value");
        assertEquals(SampleEnum.FIRST_VALUE, result);
    }

    @Test
    public void testGetConverterStaticOfString() {
        Converter<StaticOfString> conv = ImplicitConverters.getConverter(StaticOfString.class);
        assertNotNull(conv);
        assertTrue(conv instanceof StaticMethodConverter);

        StaticOfString instance = conv.convert("hello");
        assertNotNull(instance);
        assertEquals("hello", instance.getValue());
    }

    @Test
    public void testGetConverterStaticValueOfCharSeq() {
        Converter<StaticValueOfCharSeq> conv = ImplicitConverters.getConverter(StaticValueOfCharSeq.class);
        assertNotNull(conv);
        assertTrue(conv instanceof StaticMethodConverter);

        StaticValueOfCharSeq instance = conv.convert("world");
        assertNotNull(instance);
        assertEquals("world", instance.getValue());
    }

    @Test
    public void testGetConverterConstructorString() {
        Converter<StringConstructor> conv = ImplicitConverters.getConverter(StringConstructor.class);
        assertNotNull(conv);
        assertTrue(conv instanceof ConstructorConverter);

        StringConstructor instance = conv.convert("foo");
        assertNotNull(instance);
        assertEquals("foo", instance.getValue());
    }

    @Test
    public void testGetConverterConstructorCharSequence() {
        Converter<CharSeqConstructor> conv = ImplicitConverters.getConverter(CharSeqConstructor.class);
        assertNotNull(conv);
        assertTrue(conv instanceof ConstructorConverter);

        CharSeqConstructor instance = conv.convert("bar");
        assertNotNull(instance);
        assertEquals("bar", instance.getValue());
    }

    @Test
    public void testGetConverterNoneFound() {
        Converter<NoConverter> conv = ImplicitConverters.getConverter(NoConverter.class);
        assertNull("No implicit converter should be found", conv);
    }

    @Test(expected = NullPointerException.class)
    public void testGetConverterNullClass() {
        ImplicitConverters.getConverter(null);
    }

    /* ---------------------------------------------------------------------- */
    /* 2.  StaticMethodConverter – functional & edge cases                     */
    /* ---------------------------------------------------------------------- */

    /** Class whose static method throws an exception – used to trigger failure */
    public static class StaticThrows {
        public static StaticThrows of(String s) {
            throw new IllegalArgumentException("forced failure");
        }
    }

    @Test
    public void testStaticMethodConverterEmptyStringReturnsNull() {
        Converter<StaticOfString> conv = ImplicitConverters.getConverter(StaticOfString.class);
        assertNull(conv.convert(""));
    }

    @Test
    public void testStaticMethodConverterExceptionIsWrapped() {
        Converter<StaticThrows> conv = ImplicitConverters.getConverter(StaticThrows.class);
        assertNotNull(conv);
        try {
            conv.convert("any");
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            // The message should contain the original cause message
            assertTrue(e.getMessage().contains("forced failure"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  ConstructorConverter – functional & edge cases                     */
    /* ---------------------------------------------------------------------- */

    /** Class whose constructor throws an exception */
    public static class ConstructorThrows {
        public ConstructorThrows(String s) {
            throw new IllegalStateException("constructor failure");
        }
    }

    @Test
    public void testConstructorConverterEmptyStringReturnsNull() {
        Converter<StringConstructor> conv = ImplicitConverters.getConverter(StringConstructor.class);
        assertNull(conv.convert(""));
    }

    @Test
    public void testConstructorConverterExceptionIsWrapped() {
        Converter<ConstructorThrows> conv = ImplicitConverters.getConverter(ConstructorThrows.class);
        assertNotNull(conv);
        try {
            conv.convert("x");
            fail("Expected IllegalArgumentException from constructor failure");
        } catch (IllegalArgumentException e) {
            // The underlying cause should be the IllegalStateException we threw
            assertTrue(e.getMessage().contains("constructor failure"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  HyphenateEnumConverter – functional, trimming, edge cases          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHyphenateEnumConverterTrimAndHyphenate() {
        Converter<SampleEnum> conv = ImplicitConverters.getConverter(SampleEnum.class);
        assertNotNull(conv);
        // enum constant SECOND_VALUE -> hyphenated "second-value"
        SampleEnum result = conv.convert("  second-value  ");
        assertEquals(SampleEnum.SECOND_VALUE, result);
    }

    @Test
    public void testHyphenateEnumConverterEmptyStringReturnsNull() {
        Converter<SampleEnum> conv = ImplicitConverters.getConverter(SampleEnum.class);
        assertNull(conv.convert("   "));
    }

    @Test
    public void testHyphenateEnumConverterInvalidValue() {
        Converter<SampleEnum> conv = ImplicitConverters.getConverter(SampleEnum.class);
        try {
            conv.convert("unknown");
            fail("Expected IllegalArgumentException for unknown enum value");
        } catch (IllegalArgumentException e) {
            // Verify that the message mentions the invalid value and the enum type
            assertTrue(e.getMessage().contains("unknown"));
            assertTrue(e.getMessage().contains(SampleEnum.class.getName()));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 5.  Serialized proxies – basic sanity check (serialization is not   */
    /*     exercised here because it would require I/O; we only verify that   */
    /*     the writeReplace method returns a non‑null object).                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStaticMethodConverterWriteReplace() throws Exception {
        Converter<StaticOfString> conv = ImplicitConverters.getConverter(StaticOfString.class);
        assertTrue(conv instanceof StaticMethodConverter);
        // Use reflection to invoke the package‑private writeReplace()
        java.lang.reflect.Method wr = conv.getClass().getDeclaredMethod("writeReplace");
        wr.setAccessible(true);
        Object serialized = wr.invoke(conv);
        assertNotNull(serialized);
    }

    @Test
    public void testConstructorConverterWriteReplace() throws Exception {
        Converter<StringConstructor> conv = ImplicitConverters.getConverter(StringConstructor.class);
        assertTrue(conv instanceof ConstructorConverter);
        java.lang.reflect.Method wr = conv.getClass().getDeclaredMethod("writeReplace");
        wr.setAccessible(true);
        Object serialized = wr.invoke(conv);
        assertNotNull(serialized);
    }
}
