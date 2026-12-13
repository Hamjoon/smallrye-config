package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import io.smallrye.config.ImplicitConverters.StaticMethodConverter;
import io.smallrye.config.ImplicitConverters.ConstructorConverter;
import io.smallrye.config.ImplicitConverters.HyphenateEnumConverter;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.Objects;

import static org.junit.Assert.*;

public class ImplicitConvertersTest {

    // -----------------------------------------------------------------------
    // Helper classes used for the tests
    // -----------------------------------------------------------------------

    /** Class with a static `of(String)` method – the preferred conversion method. */
    public static class WithOfString {
        private final String value;

        private WithOfString(String v) {
            this.value = v;
        }

        public static WithOfString of(String s) {
            return new WithOfString(s);
        }

        public String get() {
            return value;
        }
    }

    /** Class with a static `of(CharSequence)` method – lower priority. */
    public static class WithOfCharSeq {
        private final String value;

        private WithOfCharSeq(String v) {
            this.value = v;
        }

        public static WithOfCharSeq of(CharSequence cs) {
            return new WithOfCharSeq(cs.toString());
        }

        public String get() {
            return value;
        }
    }

    /** Class with a static `valueOf(String)` method – lower priority than `of`. */
    public static class WithValueOfString {
        private final String value;

        private WithValueOfString(String v) {
            this.value = v;
        }

        public static WithValueOfString valueOf(String s) {
            return new WithValueOfString(s);
        }

        public String get() {
            return value;
        }
    }

    /** Class with a public constructor taking a String – used when no static methods exist. */
    public static class WithStringConstructor {
        private final String value;

        public WithStringConstructor(String v) {
            this.value = v;
        }

        public String get() {
            return value;
        }
    }

    /** Class that has a static method with the correct name but returns a different type – should be ignored. */
    public static class BadReturnType {
        public static String of(String s) {
            return s;
        }
    }

    /** Enum used to test the HyphenateEnumConverter. */
    public enum SampleEnum {
        FOO_BAR,
        BAZ_QUX,
        SIMPLE
    }

    // -----------------------------------------------------------------------
    // Tests for getConverter() selection logic
    // -----------------------------------------------------------------------

    @Test
    public void testGetConverterPrefersStaticOfString() {
        Converter<WithOfString> conv = ImplicitConverters.getConverter(WithOfString.class);
        assertNotNull(conv);
        assertTrue(conv instanceof StaticMethodConverter);
        // verify that conversion works
        WithOfString result = conv.convert("hello");
        assertEquals("hello", result.get());
    }

    @Test
    public void testGetConverterFallsBackToStaticOfCharSeq() {
        // WithOfString is absent, WithOfCharSeq only provides of(CharSequence)
        Converter<WithOfCharSeq> conv = ImplicitConverters.getConverter(WithOfCharSeq.class);
        assertNotNull(conv);
        assertTrue(conv instanceof StaticMethodConverter);
        WithOfCharSeq result = conv.convert("world");
        assertEquals("world", result.get());
    }

    @Test
    public void testGetConverterFallsBackToValueOfString() {
        Converter<WithValueOfString> conv = ImplicitConverters.getConverter(WithValueOfString.class);
        assertNotNull(conv);
        assertTrue(conv instanceof StaticMethodConverter);
        WithValueOfString result = conv.convert("valueOf");
        assertEquals("valueOf", result.get());
    }

    @Test
    public void testGetConverterUsesConstructorWhenNoStaticMethod() {
        Converter<WithStringConstructor> conv = ImplicitConverters.getConverter(WithStringConstructor.class);
        assertNotNull(conv);
        assertTrue(conv instanceof ConstructorConverter);
        WithStringConstructor result = conv.convert("ctor");
        assertEquals("ctor", result.get());
    }

    @Test
    public void testGetConverterIgnoresBadReturnType() {
        // BadReturnType has a static method named "of" but returns String, not BadReturnType.
        Converter<BadReturnType> conv = ImplicitConverters.getConverter(BadReturnType.class);
        // No suitable static method, no constructor with String, so converter should be null.
        assertNull(conv);
    }

    // -----------------------------------------------------------------------
    // Tests for StaticMethodConverter behaviour
    // -----------------------------------------------------------------------

    @Test
    public void testStaticMethodConverterConvertNonEmpty() {
        Converter<WithOfString> conv = ImplicitConverters.getConverter(WithOfString.class);
        WithOfString result = conv.convert("abc");
        assertNotNull(result);
        assertEquals("abc", result.get());
    }

    @Test
    public void testStaticMethodConverterConvertEmptyStringReturnsNull() {
        Converter<WithOfString> conv = ImplicitConverters.getConverter(WithOfString.class);
        assertNull(conv.convert(""));
    }

    @Test
    public void testStaticMethodConverterWriteReplaceReturnsSerialized() throws Exception {
        Converter<WithOfString> conv = ImplicitConverters.getConverter(WithOfString.class);
        assertTrue(conv instanceof StaticMethodConverter);
        Method writeReplace = conv.getClass().getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object serialized = writeReplace.invoke(conv);
        assertNotNull(serialized);
        assertEquals(ImplicitConverters.StaticMethodConverter.Serialized.class, serialized.getClass());
    }

    // -----------------------------------------------------------------------
    // Tests for ConstructorConverter behaviour
    // -----------------------------------------------------------------------

    @Test
    public void testConstructorConverterConvertNonEmpty() {
        Converter<WithStringConstructor> conv = ImplicitConverters.getConverter(WithStringConstructor.class);
        WithStringConstructor result = conv.convert("xyz");
        assertNotNull(result);
        assertEquals("xyz", result.get());
    }

    @Test
    public void testConstructorConverterConvertEmptyStringReturnsNull() {
        Converter<WithStringConstructor> conv = ImplicitConverters.getConverter(WithStringConstructor.class);
        assertNull(conv.convert(""));
    }

    @Test
    public void testConstructorConverterWriteReplaceReturnsSerialized() throws Exception {
        Converter<WithStringConstructor> conv = ImplicitConverters.getConverter(WithStringConstructor.class);
        assertTrue(conv instanceof ConstructorConverter);
        Method writeReplace = conv.getClass().getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object serialized = writeReplace.invoke(conv);
        assertNotNull(serialized);
        assertEquals(ImplicitConverters.ConstructorConverter.Serialized.class, serialized.getClass());
    }

    // -----------------------------------------------------------------------
    // Tests for HyphenateEnumConverter
    // -----------------------------------------------------------------------

    @Test
    public void testHyphenateEnumConverterMatchesHyphenatedName() {
        HyphenateEnumConverter<SampleEnum> conv = new HyphenateEnumConverter<>(SampleEnum.class);
        // enum constant FOO_BAR should be reachable via "foo-bar"
        SampleEnum value = conv.convert("foo-bar");
        assertEquals(SampleEnum.FOO_BAR, value);
    }

    @Test
    public void testHyphenateEnumConverterIgnoresCaseAndWhitespace() {
        HyphenateEnumConverter<SampleEnum> conv = new HyphenateEnumConverter<>(SampleEnum.class);
        // Input with surrounding spaces and different case
        SampleEnum value = conv.convert("  BAZ-QUX  ");
        assertEquals(SampleEnum.BAZ_QUX, value);
    }

    @Test
    public void testHyphenateEnumConverterEmptyOrBlankStringReturnsNull() {
        HyphenateEnumConverter<SampleEnum> conv = new HyphenateEnumConverter<>(SampleEnum.class);
        assertNull(conv.convert(""));
        assertNull(conv.convert("   "));
    }

    @Test
    public void testHyphenateEnumConverterInvalidValueThrowsIllegalArgumentException() {
        HyphenateEnumConverter<SampleEnum> conv = new HyphenateEnumConverter<>(SampleEnum.class);
        try {
            conv.convert("non-existent");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path – message is provided by ConfigMessages, we only verify the type
        }
    }

    // -----------------------------------------------------------------------
    // Tests for enum handling via getConverter()
    // -----------------------------------------------------------------------

    @Test
    public void testGetConverterForEnumReturnsHyphenateEnumConverter() {
        Converter<SampleEnum> conv = ImplicitConverters.getConverter(SampleEnum.class);
        assertNotNull(conv);
        assertTrue(conv instanceof HyphenateEnumConverter);
        SampleEnum v = conv.convert("simple");
        assertEquals(SampleEnum.SIMPLE, v);
    }

    @Test
    public void testGetConverterForEnumEmptyStringReturnsNull() {
        Converter<SampleEnum> conv = ImplicitConverters.getConverter(SampleEnum.class);
        assertNull(conv.convert(""));
    }

    // -----------------------------------------------------------------------
    // Additional sanity checks
    // -----------------------------------------------------------------------

    @Test
    public void testConverterInstancesAreSerializable() {
        // Verify that the converter implementations implement Serializable
        Converter<WithOfString> staticConv = ImplicitConverters.getConverter(WithOfString.class);
        Converter<WithStringConstructor> ctorConv = ImplicitConverters.getConverter(WithStringConstructor.class);
        Converter<SampleEnum> enumConv = ImplicitConverters.getConverter(SampleEnum.class);

        assertTrue(staticConv instanceof Serializable);
        assertTrue(ctorConv instanceof Serializable);
        assertTrue(enumConv instanceof Serializable);
    }
}
