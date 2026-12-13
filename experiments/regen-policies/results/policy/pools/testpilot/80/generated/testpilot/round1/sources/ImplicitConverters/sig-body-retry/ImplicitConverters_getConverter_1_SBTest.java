package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImplicitConverters_getConverter_1_SBTest {

    // ----- test data types -------------------------------------------------

    enum TestEnum {
        ONE_TWO,
        THREE
    }

    static class WithOfString {
        final String value;

        private WithOfString(String v) {
            this.value = v;
        }

        static WithOfString of(String s) {
            return new WithOfString(s);
        }
    }

    static class WithValueOfCharSeq {
        final String value;

        private WithValueOfCharSeq(String v) {
            this.value = v;
        }

        static WithValueOfCharSeq valueOf(CharSequence cs) {
            return new WithValueOfCharSeq(cs.toString());
        }
    }

    static class WithParseString {
        final int value;

        private WithParseString(int v) {
            this.value = v;
        }

        static WithParseString parse(String s) {
            return new WithParseString(Integer.parseInt(s));
        }
    }

    static class WithStringConstructor {
        final String value;

        public WithStringConstructor(String s) {
            this.value = s;
        }
    }

    static class WithNoConverter {
        // No static factory method, no suitable constructor – should yield null.
    }

    // ----- test ------------------------------------------------------------

    @Test
    public void testGetConverter() {
        // 1. Enum conversion (HyphenateEnumConverter)
        Converter<TestEnum> enumConv = ImplicitConverters.getConverter(TestEnum.class);
        assertNotNull("Enum converter should not be null", enumConv);
        assertEquals(TestEnum.ONE_TWO, enumConv.convert("ONE_TWO"));
        assertEquals(TestEnum.THREE, enumConv.convert("THREE"));

        // 2. Static factory method "of(String)"
        Converter<WithOfString> ofConv = ImplicitConverters.getConverter(WithOfString.class);
        assertNotNull("Converter for WithOfString should not be null", ofConv);
        WithOfString ofResult = ofConv.convert("hello");
        assertEquals("hello", ofResult.value);

        // 3. Static factory method "valueOf(CharSequence)"
        Converter<WithValueOfCharSeq> valueOfConv = ImplicitConverters.getConverter(WithValueOfCharSeq.class);
        assertNotNull("Converter for WithValueOfCharSeq should not be null", valueOfConv);
        WithValueOfCharSeq vResult = valueOfConv.convert("world");
        assertEquals("world", vResult.value);

        // 4. Static factory method "parse(String)"
        Converter<WithParseString> parseConv = ImplicitConverters.getConverter(WithParseString.class);
        assertNotNull("Converter for WithParseString should not be null", parseConv);
        WithParseString pResult = parseConv.convert("42");
        assertEquals(42, pResult.value);

        // 5. Constructor taking a String
        Converter<WithStringConstructor> ctorConv = ImplicitConverters.getConverter(WithStringConstructor.class);
        assertNotNull("Converter for WithStringConstructor should not be null", ctorConv);
        WithStringConstructor cResult = ctorConv.convert("ctor");
        assertEquals("ctor", cResult.value);

        // 6. No implicit converter available – should return null
        Converter<WithNoConverter> noneConv = ImplicitConverters.getConverter(WithNoConverter.class);
        assertNull("Converter for WithNoConverter should be null", noneConv);
    }
}
