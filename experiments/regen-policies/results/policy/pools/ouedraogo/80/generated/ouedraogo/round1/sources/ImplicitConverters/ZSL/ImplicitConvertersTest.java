package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import io.smallrye.config.ImplicitConverters.ConstructorConverter;
import io.smallrye.config.ImplicitConverters.StaticMethodConverter;
import io.smallrye.config.ImplicitConverters.HyphenateEnumConverter;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ImplicitConvertersTest {

    /* ------------------------------------------------------------
     * Helper classes used by the tests
     * ------------------------------------------------------------ */

    // Class with a public static of(String) method
    public static class WithStaticOf {
        private final String value;

        private WithStaticOf(String v) {
            this.value = v;
        }

        public static WithStaticOf of(String s) {
            return new WithStaticOf(s);
        }

        public String get() {
            return value;
        }
    }

    // Class with a public constructor(String)
    public static class WithStringCtor {
        private final String value;

        public WithStringCtor(String s) {
            this.value = s;
        }

        public String get() {
            return value;
        }
    }

    // Class that has no suitable static method nor constructor
    public static class NoConverter {
    }

    // Simple enum for hyphenation tests
    public enum TestEnum {
        FOO_BAR,
        BAZ_QUX
    }

    /* ------------------------------------------------------------
     * Utility for serialization round‑trip
     * ------------------------------------------------------------ */
    private static <T> T serDeser(T obj) throws IOException, ClassNotFoundException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(obj);
        }
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        try (ObjectInputStream in = new ObjectInputStream(bis)) {
            @SuppressWarnings("unchecked")
            T read = (T) in.readObject();
            return read;
        }
    }

    /* ------------------------------------------------------------
     * Tests for getConverter(...)
     * ------------------------------------------------------------ */

    @Test
    public void testGetConverterStaticOfMethod() {
        Converter<WithStaticOf> conv = ImplicitConverters.getConverter(WithStaticOf.class);
        assertNotNull("Converter should be found for class with static of(String)", conv);
        WithStaticOf instance = conv.convert("hello");
        assertNotNull("Conversion result must not be null", instance);
        assertEquals("hello", instance.get());

        // empty string should yield null
        assertNull("Empty string must be converted to null", conv.convert(""));
    }

    @Test
    public void testGetConverterStringConstructor() {
        Converter<WithStringCtor> conv = ImplicitConverters.getConverter(WithStringCtor.class);
        assertNotNull("Converter should be found for class with String constructor", conv);
        WithStringCtor instance = conv.convert("world");
        assertNotNull(instance);
        assertEquals("world", instance.get());

        // empty string must return null
        assertNull(conv.convert(""));
    }

    @Test
    public void testGetConverterReturnsNullWhenNoMatch() {
        Converter<NoConverter> conv = ImplicitConverters.getConverter(NoConverter.class);
        assertNull("No suitable converter should result in null", conv);
    }

    @Test
    public void testGetConverterEnumProducesHyphenateEnumConverter() {
        Converter<TestEnum> conv = ImplicitConverters.getConverter(TestEnum.class);
        assertNotNull("Enum converter must not be null", conv);
        assertTrue("Enum converter should be an instance of HyphenateEnumConverter",
                conv instanceof HyphenateEnumConverter);

        // empty string → null
        assertNull(conv.convert(""));

        // Use reflection to obtain the expected hyphenated key for FOO_BAR
        String hyphenatedKey = hyphenateEnumName("FOO_BAR");
        TestEnum result = conv.convert(hyphenatedKey);
        assertEquals(TestEnum.FOO_BAR, result);
    }

    private String hyphenateEnumName(String enumConstant) {
        try {
            Method hyphenate = HyphenateEnumConverter.class.getDeclaredMethod("hyphenate", String.class);
            hyphenate.setAccessible(true);
            return (String) hyphenate.invoke(null, enumConstant);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ------------------------------------------------------------
     * Tests for StaticMethodConverter serialization
     * ------------------------------------------------------------ */

    @Test
    public void testStaticMethodConverterSerialization() throws Exception {
        Converter<WithStaticOf> original = ImplicitConverters.getConverter(WithStaticOf.class);
        assertTrue(original instanceof StaticMethodConverter);

        // Serialize / deserialize the converter
        Converter<?> deserialized = serDeser(original);
        assertNotNull("Deserialized converter must not be null", deserialized);
        assertTrue(deserialized instanceof StaticMethodConverter);

        // Verify that the deserialized converter still works
        WithStaticOf instance = (WithStaticOf) deserialized.convert("serialized");
        assertNotNull(instance);
        assertEquals("serialized", instance.get());
    }

    /* ------------------------------------------------------------
     * Tests for ConstructorConverter serialization
     * ------------------------------------------------------------ */

    @Test
    public void testConstructorConverterSerialization() throws Exception {
        Converter<WithStringCtor> original = ImplicitConverters.getConverter(WithStringCtor.class);
        assertTrue(original instanceof ConstructorConverter);

        Converter<?> deserialized = serDeser(original);
        assertNotNull("Deserialized constructor converter must not be null", deserialized);
        assertTrue(deserialized instanceof ConstructorConverter);

        WithStringCtor instance = (WithStringCtor) deserialized.convert("ctor-serialized");
        assertNotNull(instance);
        assertEquals("ctor-serialized", instance.get());
    }

    /* ------------------------------------------------------------
     * Tests for HyphenateEnumConverter edge cases
     * ------------------------------------------------------------ */

    @Test
    public void testHyphenateEnumConverterEmptyAndTrim() {
        HyphenateEnumConverter<TestEnum> enumConv = new HyphenateEnumConverter<>(TestEnum.class);
        // Empty (or whitespace‑only) string → null
        assertNull(enumConv.convert(""));
        assertNull(enumConv.convert("   "));

        // Normal conversion using hyphenated key
        String key = hyphenateEnumName("BAZ_QUX");
        assertEquals(TestEnum.BAZ_QUX, enumConv.convert(key));
    }
}
