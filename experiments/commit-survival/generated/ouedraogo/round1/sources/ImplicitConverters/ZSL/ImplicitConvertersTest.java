package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import io.smallrye.config.ImplicitConverters.StaticMethodConverter;
import io.smallrye.config.ImplicitConverters.StaticMethodConverter.Serialized;
import io.smallrye.config.ImplicitConverters.ConstructorConverter;
import io.smallrye.config.ImplicitConverters.ConstructorConverter.Serialized as ConstructorSerialized;
import io.smallrye.config.ImplicitConverters.HyphenateEnumConverter;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Objects;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImplicitConvertersTest {

    /* --------------------------------------------------------------
     * Helper types used by the tests
     * -------------------------------------------------------------- */
    public static class WithOfString {
        final String value;
        private WithOfString(String v) { this.value = v; }
        public static WithOfString of(String s) { return new WithOfString(s); }
    }

    public static class WithOfCharSeq {
        final String value;
        private WithOfCharSeq(String v) { this.value = v; }
        public static WithOfCharSeq of(CharSequence cs) { return new WithOfCharSeq(cs.toString()); }
    }

    public static class WithValueOfString {
        final String value;
        private WithValueOfString(String v) { this.value = v; }
        public static WithValueOfString valueOf(String s) { return new WithValueOfString(s); }
    }

    public static class WithParseString {
        final String value;
        private WithParseString(String v) { this.value = v; }
        public static WithParseString parse(String s) { return new WithParseString(s); }
    }

    public static class WithStringCtor {
        final String value;
        public WithStringCtor(String v) { this.value = v; }
    }

    public static class WithCharSeqCtor {
        final String value;
        public WithCharSeqCtor(CharSequence cs) { this.value = cs.toString(); }
    }

    public enum SampleEnum {
        ONE_TWO,
        THREE_FOUR
    }

    /* --------------------------------------------------------------
     * Tests for getConverter() – enum handling
     * -------------------------------------------------------------- */
    @Test
    public void testEnumConverter() {
        ImplicitConverters.HyphenateEnumConverter<SampleEnum> conv =
                (ImplicitConverters.HyphenateEnumConverter<SampleEnum>) ImplicitConverters.getConverter(SampleEnum.class);
        // hyphenated forms (expected by hyphenate – lower‑case with hyphens)
        assertEquals(SampleEnum.ONE_TWO, conv.convert("one-two"));
        assertEquals(SampleEnum.THREE_FOUR, conv.convert("three-four"));
        // empty string must yield null
        assertNull(conv.convert(""));
        // whitespace only also yields null
        assertNull(conv.convert("   "));
    }

    /* --------------------------------------------------------------
     * Tests for static‑method based converters
     * -------------------------------------------------------------- */
    @Test
    public void testStaticMethodOfString() {
        @SuppressWarnings("unchecked")
        Converter<WithOfString> conv = ImplicitConverters.getConverter(WithOfString.class);
        assertNotNull(conv);
        WithOfString instance = conv.convert("testValue");
        assertNotNull(instance);
        assertEquals("testValue", instance.value);
    }

    @Test
    public void testStaticMethodOfCharSequence() {
        @SuppressWarnings("unchecked")
        Converter<WithOfCharSeq> conv = ImplicitConverters.getConverter(WithOfCharSeq.class);
        assertNotNull(conv);
        WithOfCharSeq instance = conv.convert("charSeqValue");
        assertNotNull(instance);
        assertEquals("charSeqValue", instance.value);
    }

    @Test
    public void testStaticMethodValueOfString() {
        @SuppressWarnings("unchecked")
        Converter<WithValueOfString> conv = ImplicitConverters.getConverter(WithValueOfString.class);
        assertNotNull(conv);
        WithValueOfString instance = conv.convert("valueOfTest");
        assertNotNull(instance);
        assertEquals("valueOfTest", instance.value);
    }

    @Test
    public void testStaticMethodParseString() {
        @SuppressWarnings("unchecked")
        Converter<WithParseString> conv = ImplicitConverters.getConverter(WithParseString.class);
        assertNotNull(conv);
        WithParseString instance = conv.convert("parseMe");
        assertNotNull(instance);
        assertEquals("parseMe", instance.value);
    }

    /* --------------------------------------------------------------
     * Tests for constructor based converters
     * -------------------------------------------------------------- */
    @Test
    public void testStringConstructorConverter() {
        @SuppressWarnings("unchecked")
        Converter<WithStringCtor> conv = ImplicitConverters.getConverter(WithStringCtor.class);
        assertNotNull(conv);
        WithStringCtor instance = conv.convert("ctorString");
        assertNotNull(instance);
        assertEquals("ctorString", instance.value);
    }

    @Test
    public void testCharSequenceConstructorConverter() {
        @SuppressWarnings("unchecked")
        Converter<WithCharSeqCtor> conv = ImplicitConverters.getConverter(WithCharSeqCtor.class);
        assertNotNull(conv);
        WithCharSeqCtor instance = conv.convert("ctorCharSeq");
        assertNotNull(instance);
        assertEquals("ctorCharSeq", instance.value);
    }

    /* --------------------------------------------------------------
     * Empty‑string handling for both converter types
     * -------------------------------------------------------------- */
    @Test
    public void testStaticMethodConverterEmptyStringReturnsNull() {
        @SuppressWarnings("unchecked")
        Converter<WithOfString> conv = ImplicitConverters.getConverter(WithOfString.class);
        assertNull(conv.convert(""));
    }

    @Test
    public void testConstructorConverterEmptyStringReturnsNull() {
        @SuppressWarnings("unchecked")
        Converter<WithStringCtor> conv = ImplicitConverters.getConverter(WithStringCtor.class);
        assertNull(conv.convert(""));
    }

    /* --------------------------------------------------------------
     * Serialization / deserialization round‑trip tests
     * -------------------------------------------------------------- */
    @Test
    public void testStaticMethodConverterSerialization() throws Exception {
        @SuppressWarnings("unchecked")
        Converter<WithOfString> original = ImplicitConverters.getConverter(WithOfString.class);
        assertTrue(original instanceof StaticMethodConverter);

        // Obtain the Serialized replacement via writeReplace()
        Method writeReplace = original.getClass().getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object serialized = writeReplace.invoke(original);
        assertTrue(serialized instanceof Serialized);

        // Simulate deserialization by invoking readResolve()
        Method readResolve = serialized.getClass().getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object resolved = readResolve.invoke(serialized);
        assertTrue(resolved instanceof Converter);
        @SuppressWarnings("unchecked")
        Converter<WithOfString> deserialized = (Converter<WithOfString>) resolved;

        // Verify behaviour is identical
        WithOfString fromOriginal = original.convert("serialTest");
        WithOfString fromDeserialized = deserialized.convert("serialTest");
        assertEquals(fromOriginal.value, fromDeserialized.value);
    }

    @Test
    public void testConstructorConverterSerialization() throws Exception {
        @SuppressWarnings("unchecked")
        Converter<WithStringCtor> original = ImplicitConverters.getConverter(WithStringCtor.class);
        assertTrue(original instanceof ConstructorConverter);

        // Obtain Serialized replacement
        Method writeReplace = original.getClass().getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object serialized = writeReplace.invoke(original);
        assertTrue(serialized instanceof ConstructorSerialized);

        // readResolve()
        Method readResolve = serialized.getClass().getDeclaredMethod("readResolve");
        readResolve.setAccessible(true);
        Object resolved = readResolve.invoke(serialized);
        assertTrue(resolved instanceof Converter);
        @SuppressWarnings("unchecked")
        Converter<WithStringCtor> deserialized = (Converter<WithStringCtor>) resolved;

        // Verify behaviour matches
        WithStringCtor fromOriginal = original.convert("ctorSerial");
        WithStringCtor fromDeserialized = deserialized.convert("ctorSerial");
        assertEquals(fromOriginal.value, fromDeserialized.value);
    }
}
