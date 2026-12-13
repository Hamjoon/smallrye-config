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

    /* ----------------------------------------------------------------------
     * Helper types used by the tests
     * ---------------------------------------------------------------------- */

    // class with a static of(String) method
    public static class OfString {
        private final String value;

        private OfString(String v) {
            this.value = v;
        }

        public static OfString of(String s) {
            return new OfString(s);
        }

        public String get() {
            return value;
        }
    }

    // class with a static valueOf(String) method
    public static class ValueOfString {
        private final String value;

        private ValueOfString(String v) {
            this.value = v;
        }

        public static ValueOfString valueOf(String s) {
            return new ValueOfString(s);
        }

        public String get() {
            return value;
        }
    }

    // class with a static parse(String) method
    public static class ParseString {
        private final String value;

        private ParseString(String v) {
            this.value = v;
        }

        public static ParseString parse(String s) {
            return new ParseString(s);
        }

        public String get() {
            return value;
        }
    }

    // class with a public constructor(String)
    public static class ConstructorString {
        private final String value;

        public ConstructorString(String v) {
            this.value = v;
        }

        public String get() {
            return value;
        }
    }

    // class that has none of the implicit conversion patterns
    public static class NoConverter {
    }

    // class whose static factory throws an exception
    public static class BadStatic {
        public static BadStatic of(String s) {
            throw new RuntimeException("bad static");
        }
    }

    // class whose constructor throws an exception
    public static class BadConstructor {
        public BadConstructor(String s) {
            throw new RuntimeException("bad ctor");
        }
    }

    // simple enum for HyphenateEnumConverter tests
    public enum TestEnum {
        ONE,
        TWO_VALUE
    }

    /* ----------------------------------------------------------------------
     * 1. List of public (package‑private) methods in ImplicitConverters
     *
     *    - static <T> Converter<T> getConverter(Class<? extends T> clazz)
     *    - static class StaticMethodConverter<T> implements Converter<T>, Serializable
     *        - T convert(String value)
     *    - static class ConstructorConverter<T> implements Converter<T>, Serializable
     *        - T convert(String value)
     *    - static class HyphenateEnumConverter<E extends Enum<E>> implements Converter<E>, Serializable
     *        - E convert(String value) throws IllegalArgumentException, NullPointerException
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     * 2. Basic functionality tests for each converter type
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetConverterForEnum() {
        Converter<TestEnum> converter = ImplicitConverters.getConverter(TestEnum.class);
        assertNotNull("Enum converter should not be null", converter);
        assertTrue(converter instanceof HyphenateEnumConverter);

        // normal conversion (hyphenated form)
        TestEnum result = converter.convert("two-value");
        assertEquals(TestEnum.TWO_VALUE, result);

        // conversion with surrounding whitespace
        assertEquals(TestEnum.ONE, converter.convert("  ONE  "));

        // empty string returns null
        assertNull(converter.convert(""));
    }

    @Test
    public void testGetConverterUsesStaticOfString() {
        Converter<OfString> converter = ImplicitConverters.getConverter(OfString.class);
        assertNotNull(converter);
        assertTrue(converter instanceof StaticMethodConverter);

        OfString instance = converter.convert("hello");
        assertNotNull(instance);
        assertEquals("hello", instance.get());

        // empty string => null
        assertNull(converter.convert(""));
    }

    @Test
    public void testGetConverterUsesStaticValueOfString() {
        Converter<ValueOfString> converter = ImplicitConverters.getConverter(ValueOfString.class);
        assertNotNull(converter);
        assertTrue(converter instanceof StaticMethodConverter);

        ValueOfString instance = converter.convert("world");
        assertNotNull(instance);
        assertEquals("world", instance.get());

        // empty string => null
        assertNull(converter.convert(""));
    }

    @Test
    public void testGetConverterUsesStaticParseString() {
        Converter<ParseString> converter = ImplicitConverters.getConverter(ParseString.class);
        assertNotNull(converter);
        assertTrue(converter instanceof StaticMethodConverter);

        ParseString instance = converter.convert("parse-me");
        assertNotNull(instance);
        assertEquals("parse-me", instance.get());

        // empty string => null
        assertNull(converter.convert(""));
    }

    @Test
    public void testGetConverterUsesConstructorString() {
        Converter<ConstructorString> converter = ImplicitConverters.getConverter(ConstructorString.class);
        assertNotNull(converter);
        assertTrue(converter instanceof ConstructorConverter);

        ConstructorString instance = converter.convert("ctor");
        assertNotNull(instance);
        assertEquals("ctor", instance.get());

        // empty string => null
        assertNull(converter.convert(""));
    }

    @Test
    public void testGetConverterReturnsNullWhenNoImplicitConverterFound() {
        Converter<NoConverter> converter = ImplicitConverters.getConverter(NoConverter.class);
        assertNull("No implicit converter should be found for NoConverter class", converter);
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testStaticMethodConverterPropagatesExceptionAsIllegalArgumentException() {
        Converter<BadStatic> converter = ImplicitConverters.getConverter(BadStatic.class);
        assertNotNull(converter);
        assertTrue(converter instanceof StaticMethodConverter);

        try {
            converter.convert("anything");
            fail("Expected IllegalArgumentException because the static factory throws");
        } catch (IllegalArgumentException e) {
            // expected – the message comes from ConfigMessages.msg.staticMethodConverterFailure
            assertNotNull(e.getCause());
        }
    }

    @Test
    public void testConstructorConverterPropagatesExceptionAsIllegalArgumentException() {
        Converter<BadConstructor> converter = ImplicitConverters.getConverter(BadConstructor.class);
        assertNotNull(converter);
        assertTrue(converter instanceof ConstructorConverter);

        try {
            converter.convert("whatever");
            fail("Expected IllegalArgumentException because the constructor throws");
        } catch (IllegalArgumentException e) {
            // expected – the message comes from ConfigMessages.msg.constructorConverterFailure
            assertNotNull(e.getCause());
        }
    }

    @Test
    public void testHyphenateEnumConverterTrimAndCaseHandling() {
        HyphenateEnumConverter<TestEnum> converter = new HyphenateEnumConverter<>(TestEnum.class);

        // Upper‑case with spaces should be trimmed and lower‑cased internally
        assertEquals(TestEnum.ONE, converter.convert("  ONE  "));

        // Hyphenated form coming from enum constant name with underscore
        assertEquals(TestEnum.TWO_VALUE, converter.convert("two-value"));
    }

    @Test
    public void testHyphenateEnumConverterEmptyStringReturnsNull() {
        HyphenateEnumConverter<TestEnum> converter = new HyphenateEnumConverter<>(TestEnum.class);
        assertNull(converter.convert(""));
        assertNull(converter.convert("   "));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHyphenateEnumConverterInvalidValueThrowsException() {
        HyphenateEnumConverter<TestEnum> converter = new HyphenateEnumConverter<>(TestEnum.class);
        // This value does not map to any enum constant
        converter.convert("invalid-value");
    }

    @Test(expected = NullPointerException.class)
    public void testHyphenateEnumConverterNullInputThrowsNPE() {
        HyphenateEnumConverter<TestEnum> converter = new HyphenateEnumConverter<>(TestEnum.class);
        converter.convert(null);
    }

    /* ----------------------------------------------------------------------
     * 4. Serialization sanity checks (writeReplace / readResolve)
     * ---------------------------------------------------------------------- */

    @Test
    public void testStaticMethodConverterSerializationRoundTrip() throws Exception {
        Converter<OfString> original = ImplicitConverters.getConverter(OfString.class);
        assertTrue(original instanceof StaticMethodConverter);

        // invoke writeReplace via reflection (package‑private)
        java.lang.reflect.Method wr = original.getClass().getDeclaredMethod("writeReplace");
        wr.setAccessible(true);
        Object serializedForm = wr.invoke(original);
        assertNotNull(serializedForm);

        // readResolve should give back a functional converter
        java.lang.reflect.Method rr = serializedForm.getClass().getDeclaredMethod("readResolve");
        rr.setAccessible(true);
        Object deserialized = rr.invoke(serializedForm);
        assertTrue(deserialized instanceof Converter);
        @SuppressWarnings("unchecked")
        Converter<OfString> roundTrip = (Converter<OfString>) deserialized;

        OfString o = roundTrip.convert("roundtrip");
        assertEquals("roundtrip", o.get());
    }

    @Test
    public void testConstructorConverterSerializationRoundTrip() throws Exception {
        Converter<ConstructorString> original = ImplicitConverters.getConverter(ConstructorString.class);
        assertTrue(original instanceof ConstructorConverter);

        java.lang.reflect.Method wr = original.getClass().getDeclaredMethod("writeReplace");
        wr.setAccessible(true);
        Object serializedForm = wr.invoke(original);
        assertNotNull(serializedForm);

        java.lang.reflect.Method rr = serializedForm.getClass().getDeclaredMethod("readResolve");
        rr.setAccessible(true);
        Object deserialized = rr.invoke(serializedForm);
        assertTrue(deserialized instanceof Converter);
        @SuppressWarnings("unchecked")
        Converter<ConstructorString> roundTrip = (Converter<ConstructorString>) deserialized;

        ConstructorString cs = roundTrip.convert("serialized");
        assertEquals("serialized", cs.get());
    }

    @Test
    public void testHyphenateEnumConverterSerializationRoundTrip() throws Exception {
        HyphenateEnumConverter<TestEnum> original = new HyphenateEnumConverter<>(TestEnum.class);

        java.lang.reflect.Method wr = original.getClass().getDeclaredMethod("writeReplace");
        wr.setAccessible(true);
        Object serializedForm = wr.invoke(original);
        assertNotNull(serializedForm);

        java.lang.reflect.Method rr = serializedForm.getClass().getDeclaredMethod("readResolve");
        rr.setAccessible(true);
        Object deserialized = rr.invoke(serializedForm);
        assertTrue(deserialized instanceof Converter);
        @SuppressWarnings("unchecked")
        Converter<TestEnum> roundTrip = (Converter<TestEnum>) deserialized;

        assertEquals(TestEnum.ONE, roundTrip.convert("one"));
    }
}
