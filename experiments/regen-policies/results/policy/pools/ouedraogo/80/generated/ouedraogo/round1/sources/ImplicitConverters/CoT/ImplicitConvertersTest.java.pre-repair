package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import io.smallrye.config.ImplicitConverters.ConstructorConverter;
import io.smallrye.config.ImplicitConverters.HyphenateEnumConverter;
import io.smallrye.config.ImplicitConverters.StaticMethodConverter;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ImplicitConverters}.
 *
 * The public (or package‑private) API that is exercised:
 *
 * 1. {@code static <T> Converter<T> getConverter(Class<? extends T> clazz)}
 * 2. {@code static class StaticMethodConverter<T> implements Converter<T>, Serializable}
 *    – method {@code T convert(String value)}
 * 3. {@code static class ConstructorConverter<T> implements Converter<T>, Serializable}
 *    – method {@code T convert(String value)}
 * 4. {@code static class HyphenateEnumConverter<E extends Enum<E>> implements Converter<E>, Serializable}
 *    – method {@code E convert(String value)}
 *
 * The tests cover the normal conversion path, handling of empty/blank strings,
 * whitespace trimming, unknown values, and the exception‑wrapping behaviour of
 * the converters.  They also verify that the {@code writeReplace} mechanism
 * produces a serialisable “proxy” object that resolves back to the original
 * converter after a full Java serialization round‑trip.
 */
public class ImplicitConvertersTest {

    /* -------------------------------------------------------------
     * Helper types used by the tests
     * ------------------------------------------------------------- */

    /** Class that provides a static {@code of(String)} factory method. */
    public static class StaticOfString {
        private final String value;

        private StaticOfString(String value) {
            this.value = value;
        }

        public static StaticOfString of(String s) {
            return new StaticOfString(s);
        }

        public String get() {
            return value;
        }
    }

    /** Class that provides a static {@code valueOf(CharSequence)} factory method. */
    public static class ValueOfCharSeq {
        private final String value;

        private ValueOfCharSeq(String value) {
            this.value = value;
        }

        public static ValueOfCharSeq valueOf(CharSequence cs) {
            return new ValueOfCharSeq(cs.toString());
        }

        public String get() {
            return value;
        }
    }

    /** Class that only has a public constructor taking a {@code String}. */
    public static class StringCtor {
        private final String value;

        public StringCtor(String value) {
            this.value = value;
        }

        public String get() {
            return value;
        }
    }

    /** Class whose static factory method throws a checked exception – used to test failure handling. */
    public static class BadStaticFactory {
        public static BadStaticFactory of(String s) throws Exception {
            throw new Exception("factory failure");
        }
    }

    /** Class whose constructor throws a checked exception – used to test failure handling. */
    public static class BadConstructor {
        public BadConstructor(String s) throws Exception {
            throw new Exception("constructor failure");
        }
    }

    /** Simple enum used to test {@link HyphenateEnumConverter}. */
    public enum SampleEnum {
        FIRST_VALUE,
        SECOND_VALUE
    }

    /* -------------------------------------------------------------
     * 1. Tests for getConverter(...)
     * ------------------------------------------------------------- */

    @Test
    public void testGetConverterForEnumReturnsHyphenateEnumConverter() {
        Converter<SampleEnum> conv = ImplicitConverters.getConverter(SampleEnum.class);
        assertTrue("Converter should be an instance of HyphenateEnumConverter",
                conv instanceof HyphenateEnumConverter);
    }

    @Test
    public void testGetConverterFindsStaticOfString() {
        Converter<StaticOfString> conv = ImplicitConverters.getConverter(StaticOfString.class);
        assertTrue("Should locate static method 'of(String)'",
                conv instanceof StaticMethodConverter);
        StaticOfString result = conv.convert("hello");
        assertEquals("hello", result.get());
    }

    @Test
    public void testGetConverterFindsStaticValueOfCharSeq() {
        Converter<ValueOfCharSeq> conv = ImplicitConverters.getConverter(ValueOfCharSeq.class);
        assertTrue("Should locate static method 'valueOf(CharSequence)'",
                conv instanceof StaticMethodConverter);
        ValueOfCharSeq result = conv.convert("world");
        assertEquals("world", result.get());
    }

    @Test
    public void testGetConverterFindsStringConstructor() {
        Converter<StringCtor> conv = ImplicitConverters.getConverter(StringCtor.class);
        assertTrue("Should locate constructor StringCtor(String)",
                conv instanceof ConstructorConverter);
        StringCtor result = conv.convert("ctor‑test");
        assertEquals("ctor‑test", result.get());
    }

    @Test
    public void testGetConverterReturnsNullWhenNoImplicitConverterExists() {
        class NoConverter { }
        Converter<NoConverter> conv = ImplicitConverters.getConverter(NoConverter.class);
        assertNull("No implicit converter is defined for a plain class without factory methods or constructor", conv);
    }

    /* -------------------------------------------------------------
     * 2. Tests for HyphenateEnumConverter
     * ------------------------------------------------------------- */

    @Test
    public void testHyphenateEnumConverterMapsHyphenatedNames() {
        HyphenateEnumConverter<SampleEnum> conv = new HyphenateEnumConverter<>(SampleEnum.class);
        // enum constant FIRST_VALUE -> hyphenated "first-value"
        SampleEnum v1 = conv.convert("first-value");
        assertEquals(SampleEnum.FIRST_VALUE, v1);

        // whitespace is trimmed
        SampleEnum v2 = conv.convert("  second-value  ");
        assertEquals(SampleEnum.SECOND_VALUE, v2);
    }

    @Test
    public void testHyphenateEnumConverterEmptyOrBlankStringReturnsNull() {
        HyphenateEnumConverter<SampleEnum> conv = new HyphenateEnumConverter<>(SampleEnum.class);
        assertNull(conv.convert(""));
        assertNull(conv.convert("   "));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHyphenateEnumConverterThrowsForUnknownValue() {
        HyphenateEnumConverter<SampleEnum> conv = new HyphenateEnumConverter<>(SampleEnum.class);
        conv.convert("non‑existent");
    }

    /* -------------------------------------------------------------
     * 3. Tests for StaticMethodConverter – normal and failure paths
     * ------------------------------------------------------------- */

    @Test
    public void testStaticMethodConverterNormalConversion() throws Exception {
        Method m = StaticOfString.class.getMethod("of", String.class);
        StaticMethodConverter<StaticOfString> conv = new StaticMethodConverter<>(StaticOfString.class, m);
        StaticOfString result = conv.convert("test‑static");
        assertEquals("test‑static", result.get());
    }

    @Test
    public void testStaticMethodConverterEmptyStringReturnsNull() {
        Method m = StaticOfString.class.getMethod("of", String.class);
        StaticMethodConverter<StaticOfString> conv = new StaticMethodConverter<>(StaticOfString.class, m);
        assertNull(conv.convert(""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testStaticMethodConverterWrapsInvocationException() throws Exception {
        // The factory method throws a checked exception; the converter must wrap it.
        Method bad = BadStaticFactory.class.getMethod("of", String.class);
        StaticMethodConverter<BadStaticFactory> conv = new StaticMethodConverter<>(BadStaticFactory.class, bad);
        conv.convert("anything");
    }

    /* -------------------------------------------------------------
     * 4. Tests for ConstructorConverter – normal and failure paths
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorConverterNormalConversion() throws Exception {
        Constructor<StringCtor> ctor = StringCtor.class.getDeclaredConstructor(String.class);
        ConstructorConverter<StringCtor> conv = new ConstructorConverter<>(ctor);
        StringCtor result = conv.convert("ctor‑value");
        assertEquals("ctor‑value", result.get());
    }

    @Test
    public void testConstructorConverterEmptyStringReturnsNull() throws Exception {
        Constructor<StringCtor> ctor = StringCtor.class.getDeclaredConstructor(String.class);
        ConstructorConverter<StringCtor> conv = new ConstructorConverter<>(ctor);
        assertNull(conv.convert(""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorConverterWrapsInvocationException() throws Exception {
        Constructor<BadConstructor> badCtor = BadConstructor.class.getDeclaredConstructor(String.class);
        ConstructorConverter<BadConstructor> conv = new ConstructorConverter<>(badCtor);
        conv.convert("trigger");
    }

    /* -------------------------------------------------------------
     * 5. Serialization round‑trip tests for the converters
     * ------------------------------------------------------------- */

    @Test
    public void testStaticMethodConverterSerializationRoundTrip() throws Exception {
        Converter<StaticOfString> original = ImplicitConverters.getConverter(StaticOfString.class);
        assertTrue(original instanceof StaticMethodConverter);

        // serialize
        byte[] data;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(original);
            out.flush();
            data = bos.toByteArray();
        }

        // deserialize
        Converter<?> deserialized;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(data))) {
            deserialized = (Converter<?>) in.readObject();
        }

        assertTrue(deserialized instanceof StaticMethodConverter);
        StaticOfString result = ((Converter<StaticOfString>) deserialized).convert("serial‑test");
        assertEquals("serial‑test", result.get());
    }

    @Test
    public void testConstructorConverterSerializationRoundTrip() throws Exception {
        Converter<StringCtor> original = ImplicitConverters.getConverter(StringCtor.class);
        assertTrue(original instanceof ConstructorConverter);

        // serialize
        byte[] data;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(original);
            out.flush();
            data = bos.toByteArray();
        }

        // deserialize
        Converter<?> deserialized;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(data))) {
            deserialized = (Converter<?>) in.readObject();
        }

        assertTrue(deserialized instanceof ConstructorConverter);
        StringCtor result = ((Converter<StringCtor>) deserialized).convert("serial‑ctor");
        assertEquals("serial‑ctor", result.get());
    }

    /* -------------------------------------------------------------
     * 6. Edge‑case tests for getConverter selection order
     * ------------------------------------------------------------- */

    /** Class that defines both a static {@code of(String)} and a constructor – the static method should win. */
    public static class OfAndCtor {
        private final String value;

        public OfAndCtor(String v) {
            this.value = "ctor:" + v;
        }

        public static OfAndCtor of(String v) {
            return new OfAndCtor("static:" + v);
        }

        public String get() {
            return value;
        }
    }

    @Test
    public void testGetConverterPrefersStaticFactoryOverConstructor() {
        Converter<OfAndCtor> conv = ImplicitConverters.getConverter(OfAndCtor.class);
        assertTrue(conv instanceof StaticMethodConverter);
        OfAndCtor instance = conv.convert("x");
        // the static factory prefixes with "static:", the constructor would prefix with "ctor:"
        assertEquals("static:x", instance.get());
    }

    /** Class that defines both {@code valueOf(String)} and {@code parse(CharSequence)} – the first found should be used. */
    public static class ValueOfAndParse {
        private final String value;

        private ValueOfAndParse(String v) { this.value = "ctor:" + v; }

        public static ValueOfAndParse valueOf(String s) {
            return new ValueOfAndParse("valueOf:" + s);
        }

        public static ValueOfAndParse parse(CharSequence cs) {
            return new ValueOfAndParse("parse:" + cs);
        }
    }

    @Test
    public void testGetConverterSelectionOrder() {
        // According to the source, 'of' is tried first, then 'valueOf', then 'parse'.
        // This class has no 'of', but has 'valueOf(String)' and 'parse(CharSequence)'.
        Converter<ValueOfAndParse> conv = ImplicitConverters.getConverter(ValueOfAndParse.class);
        assertTrue(conv instanceof StaticMethodConverter);
        ValueOfAndParse instance = conv.convert("z");
        assertEquals("valueOf:z", instance.value);
    }

}
