package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import io.smallrye.config.ImplicitConverters.ConstructorConverter;
import io.smallrye.config.ImplicitConverters.StaticMethodConverter;
import io.smallrye.config.ImplicitConverters.HyphenateEnumConverter;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ImplicitConvertersTest {

    /* --------------------------------------------------------------
     * Helper classes used by the tests
     * -------------------------------------------------------------- */

    // Class with a public static `of(String)` method – used to test static‑method conversion
    public static final class WithStaticOf {
        private final String value;

        private WithStaticOf(String v) { this.value = v; }

        public static WithStaticOf of(String v) { return new WithStaticOf(v); }

        public String get() { return value; }
    }

    // Class with a public static `valueOf(CharSequence)` method – alternative static method
    public static final class WithStaticValueOfCS {
        private final String value;

        private WithStaticValueOfCS(String v) { this.value = v; }

        public static WithStaticValueOfCS valueOf(CharSequence cs) { return new WithStaticValueOfCS(cs.toString()); }

        public String get() { return value; }
    }

    // Class with a public constructor that takes a String – used to test constructor conversion
    public static final class WithStringCtor {
        private final String value;

        public WithStringCtor(String v) { this.value = v; }

        public String get() { return value; }
    }

    // Enum used for the hyphenate‑enum converter test
    public enum Color {
        RED_BLUE, GREEN_YELLOW
    }

    /* --------------------------------------------------------------
     * Tests for `getConverter`
     * -------------------------------------------------------------- */

    @Test
    public void testGetConverterReturnsHyphenateEnumConverter() {
        ImplicitConverters.Converter<Color> conv = ImplicitConverters.getConverter(Color.class);
        assertTrue(conv instanceof HyphenateEnumConverter);
    }

    @Test
    public void testGetConverterFindsStaticOfMethod() {
        ImplicitConverters.Converter<WithStaticOf> conv = ImplicitConverters.getConverter(WithStaticOf.class);
        assertTrue(conv instanceof StaticMethodConverter);
        assertEquals("testValue", conv.convert("testValue"));
    }

    @Test
    public void testGetConverterFindsStaticValueOfCharSequenceMethodWhenOfIsMissing() {
        // `WithStaticValueOfCS` does not have an `of` method, only `valueOf(CharSequence)`
        ImplicitConverters.Converter<WithStaticValueOfCS> conv = ImplicitConverters.getConverter(WithStaticValueOfCS.class);
        assertTrue(conv instanceof StaticMethodConverter);
        assertEquals("abc", conv.convert("abc"));
    }

    @Test
    public void testGetConverterFindsStringConstructorWhenNoStaticMethodExists() {
        ImplicitConverters.Converter<WithStringCtor> conv = ImplicitConverters.getConverter(WithStringCtor.class);
        assertTrue(conv instanceof ConstructorConverter);
        assertEquals("ctorArg", conv.convert("ctorArg"));
    }

    /* --------------------------------------------------------------
     * Tests for `HyphenateEnumConverter`
     * -------------------------------------------------------------- */

    @Test
    public void testHyphenateEnumConverterConvertsHyphenatedValues() {
        HyphenateEnumConverter<Color> conv = new HyphenateEnumConverter<>(Color.class);
        // "red-blue" is the hyphenated form of RED_BLUE
        assertEquals(Color.RED_BLUE, conv.convert("red-blue"));
        // also works with surrounding whitespace
        assertEquals(Color.GREEN_YELLOW, conv.convert("  green-yellow  "));
    }

    @Test
    public void testHyphenateEnumConverterReturnsNullForEmptyOrBlankInput() {
        HyphenateEnumConverter<Color> conv = new HyphenateEnumConverter<>(Color.class);
        assertNull(conv.convert(""));
        assertNull(conv.convert("   "));
    }

    /* --------------------------------------------------------------
     * Tests for `StaticMethodConverter`
     * -------------------------------------------------------------- */

    @Test
    public void testStaticMethodConverterConvertEmptyStringReturnsNull() throws Exception {
        StaticMethodConverter<WithStaticOf> conv = (StaticMethodConverter<WithStaticOf>)
                ImplicitConverters.getConverter(WithStaticOf.class);
        assertNull(conv.convert(""));
    }

    @Test
    public void testStaticMethodConverterWriteReplaceAndReadResolve() throws Exception {
        StaticMethodConverter<WithStaticOf> original = (StaticMethodConverter<WithStaticOf>)
                ImplicitConverters.getConverter(WithStaticOf.class);

        // Serialize the Serialized proxy
        Object serializedProxy = original.writeReplace();
        byte[] data;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(serializedProxy);
            out.flush();
            data = bos.toByteArray();
        }

        // Deserialize – the proxy's readResolve() should give us a fresh converter
        Object deserialized;
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
             ObjectInputStream in = new ObjectInputStream(bis)) {
            deserialized = in.readObject();
        }

        assertTrue(deserialized instanceof StaticMethodConverter);
        @SuppressWarnings("unchecked")
        StaticMethodConverter<WithStaticOf> roundTrip = (StaticMethodConverter<WithStaticOf>) deserialized;
        assertEquals("roundTrip", roundTrip.convert("roundTrip"));
    }

    /* --------------------------------------------------------------
     * Tests for `ConstructorConverter`
     * -------------------------------------------------------------- */

    @Test
    public void testConstructorConverterConvertEmptyStringReturnsNull() throws Exception {
        ConstructorConverter<WithStringCtor> conv = (ConstructorConverter<WithStringCtor>)
                ImplicitConverters.getConverter(WithStringCtor.class);
        assertNull(conv.convert(""));
    }

    @Test
    public void testConstructorConverterWriteReplaceAndReadResolve() throws Exception {
        ConstructorConverter<WithStringCtor> original = (ConstructorConverter<WithStringCtor>)
                ImplicitConverters.getConverter(WithStringCtor.class);

        Object serializedProxy = original.writeReplace();
        byte[] data;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(serializedProxy);
            out.flush();
            data = bos.toByteArray();
        }

        Object deserialized;
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
             ObjectInputStream in = new ObjectInputStream(bis)) {
            deserialized = in.readObject();
        }

        assertTrue(deserialized instanceof ConstructorConverter);
        @SuppressWarnings("unchecked")
        ConstructorConverter<WithStringCtor> roundTrip = (ConstructorConverter<WithStringCtor>) deserialized;
        assertEquals("serialized", roundTrip.convert("serialized"));
    }

    /* --------------------------------------------------------------
     * Tests for the private helper `isAccessible`
     * -------------------------------------------------------------- */

    @Test
    public void testIsAccessibleDetectsPublicMethod() throws Exception {
        Method publicMethod = WithStaticOf.class.getMethod("of", String.class);
        // access the private static method via reflection
        java.lang.reflect.Method isAccessible = ImplicitConverters.class
                .getDeclaredMethod("isAccessible", java.lang.reflect.Executable.class);
        isAccessible.setAccessible(true);
        Boolean result = (Boolean) isAccessible.invoke(null, publicMethod);
        assertTrue(result);
    }

    @Test
    public void testIsAccessibleDetectsNonPublicMethod() throws Exception {
        // private constructor is not public
        java.lang.reflect.Constructor<WithStaticOf> privateCtor =
                WithStaticOf.class.getDeclaredConstructor(String.class);
        java.lang.reflect.Method isAccessible = ImplicitConverters.class
                .getDeclaredMethod("isAccessible", java.lang.reflect.Executable.class);
        isAccessible.setAccessible(true);
        Boolean result = (Boolean) isAccessible.invoke(null, privateCtor);
        // The method should return false because the constructor is not public
        assertFalse(result);
    }

    /* --------------------------------------------------------------
     * Tests for the private static factory methods (via reflection)
     * -------------------------------------------------------------- */

    @Test
    public void testGetConverterFromStaticMethodFindsExistingMethod() throws Exception {
        java.lang.reflect.Method factory = ImplicitConverters.class
                .getDeclaredMethod("getConverterFromStaticMethod", Class.class, String.class, Class.class);
        factory.setAccessible(true);
        @SuppressWarnings("unchecked")
        ImplicitConverters.Converter<WithStaticOf> conv = (ImplicitConverters.Converter<WithStaticOf>)
                factory.invoke(null, WithStaticOf.class, "of", String.class);
        assertNotNull(conv);
        assertEquals("xyz", conv.convert("xyz"));
    }

    @Test
    public void testGetConverterFromStaticMethodReturnsNullWhenMethodMissing() throws Exception {
        java.lang.reflect.Method factory = ImplicitConverters.class
                .getDeclaredMethod("getConverterFromStaticMethod", Class.class, String.class, Class.class);
        factory.setAccessible(true);
        Object result = factory.invoke(null, WithStringCtor.class, "of", String.class);
        assertNull(result);
    }

    @Test
    public void testGetConverterFromConstructorFindsStringConstructor() throws Exception {
        java.lang.reflect.Method factory = ImplicitConverters.class
                .getDeclaredMethod("getConverterFromConstructor", Class.class, Class.class);
        factory.setAccessible(true);
        @SuppressWarnings("unchecked")
        ImplicitConverters.Converter<WithStringCtor> conv = (ImplicitConverters.Converter<WithStringCtor>)
                factory.invoke(null, WithStringCtor.class, String.class);
        assertNotNull(conv);
        assertEquals("ctor", conv.convert("ctor"));
    }

    @Test
    public void testGetConverterFromConstructorReturnsNullWhenNoMatchingConstructor() throws Exception {
        java.lang.reflect.Method factory = ImplicitConverters.class
                .getDeclaredMethod("getConverterFromConstructor", Class.class, Class.class);
        factory.setAccessible(true);
        Object result = factory.invoke(null, WithStaticOf.class, CharSequence.class);
        assertNull(result);
    }
}
