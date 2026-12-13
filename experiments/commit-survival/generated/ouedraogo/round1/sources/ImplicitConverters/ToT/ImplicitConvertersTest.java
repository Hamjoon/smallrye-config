package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import io.smallrye.config.ImplicitConverters.ConstructorConverter;
import io.smallrye.config.ImplicitConverters.StaticMethodConverter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.Executable;
import java.lang.reflect.Method;
import java.util.Objects;

import static org.junit.Assert.*;

public class ImplicitConvertersTest {

    /*--------------------------------------------------------------------
     * Helper classes used by the tests
     *--------------------------------------------------------------------*/

    // 1. Enum used to test HyphenateEnumConverter
    private enum TestEnum {
        ONE_TWO,
        THREE_FOUR
    }

    // 2. Class with a public static `of(String)` method
    public static class WithStaticOfString {
        private final String value;

        private WithStaticOfString(String v) {
            this.value = v;
        }

        public static WithStaticOfString of(String s) {
            return new WithStaticOfString("of:" + s);
        }

        public String getValue() {
            return value;
        }
    }

    // 3. Class with a public static `valueOf(CharSequence)` method
    public static class WithValueOfCharSeq {
        private final String value;

        private WithValueOfCharSeq(String v) {
            this.value = v;
        }

        public static WithValueOfCharSeq valueOf(CharSequence cs) {
            return new WithValueOfCharSeq("valueOf:" + cs);
        }

        public String getValue() {
            return value;
        }
    }

    // 4. Class with a public constructor(String)
    public static class WithStringConstructor {
        private final String value;

        public WithStringConstructor(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }
    }

    // 5. Class that has both a static `of(String)` method and a constructor.
    //    The static method prefixes the value with "static:", the constructor with "ctor:".
    public static class WithBoth {
        private final String value;

        public WithBoth(String v) {
            this.value = "ctor:" + v;
        }

        public static WithBoth of(String s) {
            return new WithBoth("static:" + s);
        }

        public String getValue() {
            return value;
        }
    }

    // 6. Class with a non‑static method named `of` (should be ignored)
    public static class WithNonStaticOf {
        public WithNonStaticOf of(String s) {
            return this;
        }
    }

    // 7. Class whose static method throws an exception (to test error handling)
    public static class WithStaticMethodThrows {
        public static WithStaticMethodThrows of(String s) {
            throw new IllegalArgumentException("boom");
        }
    }

    // 8. Class with a private static method (to test accessibility handling)
    public static class WithPrivateStatic {
        private static WithPrivateStatic of(String s) {
            return new WithPrivateStatic();
        }
    }

    // 9. Class used to test isAccessible directly
    public static class PublicMethodContainer {
        public void publicMethod() {}
        private void privateMethod() {}
    }

    /*--------------------------------------------------------------------
     * Tests for getConverter (overall selection logic)
     *--------------------------------------------------------------------*/

    @Test
    public void testGetConverterForEnum() {
        ImplicitConverters.Converter<TestEnum> conv = ImplicitConverters.getConverter(TestEnum.class);
        assertNotNull(conv);
        // hyphenated name "one-two" should map to ONE_TWO
        TestEnum result = conv.convert("one-two");
        assertEquals(TestEnum.ONE_TWO, result);
        // leading/trailing spaces are trimmed
        assertEquals(TestEnum.THREE_FOUR, conv.convert("  three-four  "));
        // empty string returns null
        assertNull(conv.convert(""));
        // unknown value throws the expected exception
        try {
            conv.convert("unknown");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("cannotConvertEnum"));
        }
    }

    @Test
    public void testGetConverterUsesStaticOfString() {
        ImplicitConverters.Converter<WithStaticOfString> conv =
                ImplicitConverters.getConverter(WithStaticOfString.class);
        assertNotNull(conv);
        WithStaticOfString instance = conv.convert("test");
        assertEquals("of:test", instance.getValue());
        // empty string → null
        assertNull(conv.convert(""));
    }

    @Test
    public void testGetConverterUsesStaticValueOfCharSequence() {
        ImplicitConverters.Converter<WithValueOfCharSeq> conv =
                ImplicitConverters.getConverter(WithValueOfCharSeq.class);
        assertNotNull(conv);
        WithValueOfCharSeq instance = conv.convert("abc");
        assertEquals("valueOf:abc", instance.getValue());
    }

    @Test
    public void testGetConverterUsesConstructorWhenNoStaticMethod() {
        ImplicitConverters.Converter<WithStringConstructor> conv =
                ImplicitConverters.getConverter(WithStringConstructor.class);
        assertNotNull(conv);
        WithStringConstructor instance = conv.convert("ctor-test");
        assertEquals("ctor-test", instance.getValue());
    }

    @Test
    public void testGetConverterPrefersStaticMethodOverConstructor() {
        ImplicitConverters.Converter<WithBoth> conv = ImplicitConverters.getConverter(WithBoth.class);
        assertNotNull(conv);
        WithBoth instance = conv.convert("hello");
        // The static method adds the prefix "static:" before delegating to the ctor,
        // which then adds "ctor:" – the final value should be "ctor:static:hello"
        assertEquals("ctor:static:hello", instance.getValue());
    }

    @Test
    public void testGetConverterIgnoresNonStaticMethod() {
        ImplicitConverters.Converter<WithNonStaticOf> conv = ImplicitConverters.getConverter(WithNonStaticOf.class);
        assertNull(conv);
    }

    @Test
    public void testGetConverterReturnsNullWhenNoMatch() {
        class NoConversion { }
        assertNull(ImplicitConverters.getConverter(NoConversion.class));
    }

    /*--------------------------------------------------------------------
     * Tests for isAccessible (private helper)
     *--------------------------------------------------------------------*/

    @Test
    public void testIsAccessibleDetectsPublicMethod() throws Exception {
        Method m = PublicMethodContainer.class.getDeclaredMethod("publicMethod");
        boolean accessible = invokeIsAccessible(m);
        assertTrue("Public method should be accessible", accessible);
    }

    @Test
    public void testIsAccessibleDetectsPrivateMethodWhenMadeAccessible() throws Exception {
        Method m = PublicMethodContainer.class.getDeclaredMethod("privateMethod");
        // make it accessible manually
        m.setAccessible(true);
        boolean accessible = invokeIsAccessible(m);
        assertTrue("Private method made accessible should be reported as accessible", accessible);
    }

    private boolean invokeIsAccessible(Executable e) throws Exception {
        Method isAccessible = ImplicitConverters.class.getDeclaredMethod("isAccessible", Executable.class);
        isAccessible.setAccessible(true);
        return (boolean) isAccessible.invoke(null, e);
    }

    /*--------------------------------------------------------------------
     * Tests for StaticMethodConverter
     *--------------------------------------------------------------------*/

    @Test
    public void testStaticMethodConverterConvertEmptyStringReturnsNull() {
        ImplicitConverters.Converter<WithStaticOfString> conv = ImplicitConverters.getConverter(WithStaticOfString.class);
        assertNotNull(conv);
        assertNull(conv.convert(""));
    }

    @Test
    public void testStaticMethodConverterPropagatesExceptionAsIllegalArgumentException() {
        ImplicitConverters.Converter<WithStaticMethodThrows> conv =
                ImplicitConverters.getConverter(WithStaticMethodThrows.class);
        assertNotNull(conv);
        try {
            conv.convert("anything");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // The message comes from ConfigMessages.msg.staticMethodConverterFailure
            assertTrue(e.getMessage().contains("staticMethodConverterFailure"));
        }
    }

    @Test
    public void testStaticMethodConverterSerializationRoundTrip() throws Exception {
        ImplicitConverters.Converter<WithStaticOfString> original =
                ImplicitConverters.getConverter(WithStaticOfString.class);
        assertNotNull(original);

        // Serialize
        byte[] data = serialize(original);

        // Deserialize
        Object deserialized = deserialize(data);
        assertTrue(deserialized instanceof ImplicitConverters.Converter);
        @SuppressWarnings("unchecked")
        ImplicitConverters.Converter<WithStaticOfString> conv = (ImplicitConverters.Converter<WithStaticOfString>) deserialized;

        // Verify behaviour after deserialization
        WithStaticOfString instance = conv.convert("roundtrip");
        assertEquals("of:roundtrip", instance.getValue());
    }

    /*--------------------------------------------------------------------
     * Tests for ConstructorConverter
     *--------------------------------------------------------------------*/

    @Test
    public void testConstructorConverterConvertEmptyStringReturnsNull() {
        ImplicitConverters.Converter<WithStringConstructor> conv =
                ImplicitConverters.getConverter(WithStringConstructor.class);
        assertNotNull(conv);
        assertNull(conv.convert(""));
    }

    @Test
    public void testConstructorConverterSerializationRoundTrip() throws Exception {
        ImplicitConverters.Converter<WithStringConstructor> original =
                ImplicitConverters.getConverter(WithStringConstructor.class);
        assertNotNull(original);

        byte[] data = serialize(original);
        Object deserialized = deserialize(data);
        assertTrue(deserialized instanceof ImplicitConverters.Converter);
        @SuppressWarnings("unchecked")
        ImplicitConverters.Converter<WithStringConstructor> conv =
                (ImplicitConverters.Converter<WithStringConstructor>) deserialized;

        WithStringConstructor instance = conv.convert("ctor-roundtrip");
        assertEquals("ctor-roundtrip", instance.getValue());
    }

    /*--------------------------------------------------------------------
     * Tests for HyphenateEnumConverter (direct usage)
     *--------------------------------------------------------------------*/

    @Test
    public void testHyphenateEnumConverterTrimsAndHyphenates() {
        ImplicitConverters.HyphenateEnumConverter<TestEnum> conv =
                new ImplicitConverters.HyphenateEnumConverter<>(TestEnum.class);
        assertEquals(TestEnum.ONE_TWO, conv.convert(" ONE_TWO "));
        assertEquals(TestEnum.THREE_FOUR, conv.convert("three four"));
    }

    @Test
    public void testHyphenateEnumConverterEmptyStringReturnsNull() {
        ImplicitConverters.HyphenateEnumConverter<TestEnum> conv =
                new ImplicitConverters.HyphenateEnumConverter<>(TestEnum.class);
        assertNull(conv.convert("   "));
    }

    @Test
    public void testHyphenateEnumConverterInvalidValueThrows() {
        ImplicitConverters.HyphenateEnumConverter<TestEnum> conv =
                new ImplicitConverters.HyphenateEnumConverter<>(TestEnum.class);
        try {
            conv.convert("invalid");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("cannotConvertEnum"));
        }
    }

    /*--------------------------------------------------------------------
     * Utility methods for (de)serialization used by several tests
     *--------------------------------------------------------------------*/

    private static byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(baos)) {
            out.writeObject(obj);
        }
        return baos.toByteArray();
    }

    private static Object deserialize(byte[] data) throws IOException, ClassNotFoundException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        try (ObjectInputStream in = new ObjectInputStream(bais)) {
            return in.readObject();
        }
    }
}
