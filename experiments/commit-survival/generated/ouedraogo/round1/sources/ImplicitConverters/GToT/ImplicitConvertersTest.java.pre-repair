package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import io.smallrye.config.ImplicitConverters.ConstructorConverter;
import io.smallrye.config.ImplicitConverters.StaticMethodConverter;
import io.smallrye.config.ImplicitConverters.HyphenateEnumConverter;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class ImplicitConvertersTest {

    /* ----------------------------------------------------------------------
     * Helper classes used by the tests
     * ---------------------------------------------------------------------- */

    // Class that provides a public static of(String) method returning itself
    public static class WithStaticOfString {
        private final String value;

        private WithStaticOfString(String v) {
            this.value = v;
        }

        public static WithStaticOfString of(String v) {
            return new WithStaticOfString(v);
        }

        public String get() {
            return value;
        }
    }

    // Class that provides a public static valueOf(CharSequence) method returning itself
    public static class WithStaticValueOfCharSeq {
        private final String value;

        private WithStaticValueOfCharSeq(String v) {
            this.value = v;
        }

        public static WithStaticValueOfCharSeq valueOf(CharSequence v) {
            return new WithStaticValueOfCharSeq(v.toString());
        }

        public String get() {
            return value;
        }
    }

    // Class that has a public constructor(String)
    public static class WithStringConstructor {
        private final String value;

        public WithStringConstructor(String v) {
            this.value = v;
        }

        public String get() {
            return value;
        }
    }

    // Class that has a static method but returns a different type – should be ignored
    public static class WrongReturnType {
        public static String of(String s) {
            return s;
        }
    }

    // Enum used to test HyphenateEnumConverter
    public enum TestEnum {
        FOO_BAR,
        BAZ_QUX,
        SIMPLE
    }

    /* ----------------------------------------------------------------------
     * 1. Tests for getConverter(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetConverterPrefersStaticOfString() {
        // The class has a public static of(String) method, so the returned converter
        // must be a StaticMethodConverter that delegates to that method.
        ImplicitConverters.Converter<WithStaticOfString> conv =
                ImplicitConverters.getConverter(WithStaticOfString.class);
        assertNotNull(conv);
        assertTrue(conv instanceof StaticMethodConverter);

        WithStaticOfString result = conv.convert("hello");
        assertNotNull(result);
        assertEquals("hello", result.get());
    }

    @Test
    public void testGetConverterFallsBackToStaticValueOfCharSeq() {
        // No of(String) but a valueOf(CharSequence) exists.
        ImplicitConverters.Converter<WithStaticValueOfCharSeq> conv =
                ImplicitConverters.getConverter(WithStaticValueOfCharSeq.class);
        assertNotNull(conv);
        assertTrue(conv instanceof StaticMethodConverter);

        WithStaticValueOfCharSeq result = conv.convert("world");
        assertNotNull(result);
        assertEquals("world", result.get());
    }

    @Test
    public void testGetConverterUsesStringConstructorWhenNoStaticMethod() {
        // No static factory method – should use the public constructor(String)
        ImplicitConverters.Converter<WithStringConstructor> conv =
                ImplicitConverters.getConverter(WithStringConstructor.class);
        assertNotNull(conv);
        assertTrue(conv instanceof ConstructorConverter);

        WithStringConstructor result = conv.convert("ctor");
        assertNotNull(result);
        assertEquals("ctor", result.get());
    }

    @Test
    public void testGetConverterReturnsNullWhenNoImplicitConverterFound() {
        // Class that has none of the supported static methods nor a String constructor
        class NoConverter { }

        ImplicitConverters.Converter<NoConverter> conv = ImplicitConverters.getConverter(NoConverter.class);
        assertNull(conv);
    }

    @Test
    public void testGetConverterCreatesHyphenateEnumConverterForEnum() {
        ImplicitConverters.Converter<TestEnum> conv = ImplicitConverters.getConverter(TestEnum.class);
        assertNotNull(conv);
        assertTrue(conv instanceof HyphenateEnumConverter);

        // The enum constant FOO_BAR should be reachable via the hyphenated form "foo-bar"
        TestEnum value = conv.convert("foo-bar");
        assertEquals(TestEnum.FOO_BAR, value);

        // Whitespace should be trimmed
        TestEnum trimmed = conv.convert("  baz-qux  ");
        assertEquals(TestEnum.BAZ_QUX, trimmed);

        // Empty string should return null
        assertNull(conv.convert(""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHyphenateEnumConverterThrowsWhenValueNotPresent() {
        ImplicitConverters.Converter<TestEnum> conv = ImplicitConverters.getConverter(TestEnum.class);
        // This value does not map to any enum constant
        conv.convert("non-existing");
    }

    /* ----------------------------------------------------------------------
     * 2. Tests for StaticMethodConverter.convert(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testStaticMethodConverterReturnsNullForEmptyString() {
        ImplicitConverters.Converter<WithStaticOfString> conv =
                ImplicitConverters.getConverter(WithStaticOfString.class);
        assertNull(conv.convert(""));
    }

    @Test(expected = NullPointerException.class)
    public void testStaticMethodConverterThrowsNPEWhenNullPassed() {
        ImplicitConverters.Converter<WithStaticOfString> conv =
                ImplicitConverters.getConverter(WithStaticOfString.class);
        conv.convert(null); // should throw NPE because method tries to call isEmpty()
    }

    /* ----------------------------------------------------------------------
     * 3. Tests for ConstructorConverter.convert(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorConverterReturnsNullForEmptyString() {
        ImplicitConverters.Converter<WithStringConstructor> conv =
                ImplicitConverters.getConverter(WithStringConstructor.class);
        assertNull(conv.convert(""));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorConverterThrowsNPEWhenNullPassed() {
        ImplicitConverters.Converter<WithStringConstructor> conv =
                ImplicitConverters.getConverter(WithStringConstructor.class);
        conv.convert(null);
    }

    /* ----------------------------------------------------------------------
     * 4. Edge cases for getConverterFromStaticMethod (private helper)
     *    We reach it indirectly via getConverter and verify that methods that
     *    do not satisfy the spec are ignored.
     * ---------------------------------------------------------------------- */

    @Test
    public void testStaticMethodWithWrongReturnTypeIsIgnored() {
        // WrongReturnType has a static method named "of" but it returns String,
        // not WrongReturnType. getConverter should therefore return null.
        ImplicitConverters.Converter<WrongReturnType> conv = ImplicitConverters.getConverter(WrongReturnType.class);
        assertNull(conv);
    }

    @Test
    public void testNonStaticMethodIsIgnored() {
        // Class with a non‑static method named "of" should not be considered.
        class NonStaticOf {
            public NonStaticOf of(String s) { return this; }
        }
        ImplicitConverters.Converter<NonStaticOf> conv = ImplicitConverters.getConverter(NonStaticOf.class);
        assertNull(conv);
    }

    /* ----------------------------------------------------------------------
     * 5. Serialization round‑trip sanity checks (writeReplace / readResolve)
     *    The actual readResolve logic re‑invokes getConverter, which is already
     *    exercised above. Here we simply verify that writeReplace does not
     *    throw and returns a non‑null object.
     * ---------------------------------------------------------------------- */

    @Test
    public void testStaticMethodConverterWriteReplace() throws Exception {
        ImplicitConverters.Converter<WithStaticOfString> conv =
                ImplicitConverters.getConverter(WithStaticOfString.class);
        assertTrue(conv instanceof StaticMethodConverter);
        Method writeReplace = conv.getClass().getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object replacement = writeReplace.invoke(conv);
        assertNotNull(replacement);
    }

    @Test
    public void testConstructorConverterWriteReplace() throws Exception {
        ImplicitConverters.Converter<WithStringConstructor> conv =
                ImplicitConverters.getConverter(WithStringConstructor.class);
        assertTrue(conv instanceof ConstructorConverter);
        Method writeReplace = conv.getClass().getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object replacement = writeReplace.invoke(conv);
        assertNotNull(replacement);
    }

    @Test
    public void testHyphenateEnumConverterWriteReplace() throws Exception {
        ImplicitConverters.Converter<TestEnum> conv = ImplicitConverters.getConverter(TestEnum.class);
        assertTrue(conv instanceof HyphenateEnumConverter);
        Method writeReplace = conv.getClass().getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object replacement = writeReplace.invoke(conv);
        assertNotNull(replacement);
    }
}
