package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitConverters_getConverter_1_SBTest {

    // ----- Test data types -------------------------------------------------

    enum MyEnum {
        ONE,
        TWO
    }

    // static of(String)
    static class WithOfString {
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

    // static valueOf(CharSequence)
    static class WithValueOfCharSeq {
        private final String value;

        private WithValueOfCharSeq(String v) {
            this.value = v;
        }

        public static WithValueOfCharSeq valueOf(CharSequence cs) {
            return new WithValueOfCharSeq(cs.toString());
        }

        public String get() {
            return value;
        }
    }

    // constructor(String)
    static class WithStringCtor {
        private final String value;

        public WithStringCtor(String v) {
            this.value = v;
        }

        public String get() {
            return value;
        }
    }

    // No implicit conversion possible
    static class NoConverter {
    }

    // ----- The test ---------------------------------------------------------

    @Test
    public void testGetConverter() {
        // 1. Enum conversion (HyphenateEnumConverter is used internally)
        Converter<MyEnum> enumConv = ImplicitConverters.getConverter(MyEnum.class);
        assertNotNull("Enum converter should not be null", enumConv);
        assertEquals(MyEnum.ONE, enumConv.convert("ONE"));
        assertEquals(MyEnum.TWO, enumConv.convert("TWO"));

        // 2. Static method "of(String)"
        Converter<WithOfString> ofConv = ImplicitConverters.getConverter(WithOfString.class);
        assertNotNull("Static of(String) converter should not be null", ofConv);
        WithOfString ofInstance = ofConv.convert("hello");
        assertEquals("hello", ofInstance.get());

        // 3. Static method "valueOf(CharSequence)"
        Converter<WithValueOfCharSeq> valConv = ImplicitConverters.getConverter(WithValueOfCharSeq.class);
        assertNotNull("Static valueOf(CharSequence) converter should not be null", valConv);
        WithValueOfCharSeq valInstance = valConv.convert("world");
        assertEquals("world", valInstance.get());

        // 4. Constructor(String)
        Converter<WithStringCtor> ctorConv = ImplicitConverters.getConverter(WithStringCtor.class);
        assertNotNull("Constructor(String) converter should not be null", ctorConv);
        WithStringCtor ctorInstance = ctorConv.convert("ctor");
        assertEquals("ctor", ctorInstance.get());

        // 5. No implicit converter available
        Converter<NoConverter> none = ImplicitConverters.getConverter(NoConverter.class);
        assertNull("Converter should be null when no implicit conversion is possible", none);
    }
}
