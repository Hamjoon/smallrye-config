package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImplicitConverters_getConverter_1_SBTest {

    // ---------- test fixtures ----------
    enum MyEnum {
        FOO, BAR
    }

    // class with a static of(String) method
    public static class WithOf {
        private final String value;
        private WithOf(String v) { this.value = v; }
        public static WithOf of(String v) { return new WithOf(v); }
        public String getValue() { return value; }
    }

    // class with a static valueOf(CharSequence) method
    public static class WithValueOf {
        private final String value;
        private WithValueOf(String v) { this.value = v; }
        public static WithValueOf valueOf(CharSequence v) { return new WithValueOf(v.toString()); }
        public String getValue() { return value; }
    }

    // class with a static parse(String) method
    public static class WithParse {
        private final String value;
        private WithParse(String v) { this.value = v; }
        public static WithParse parse(String v) { return new WithParse(v); }
        public String getValue() { return value; }
    }

    // class with a String‑arg constructor
    public static class WithStringCtor {
        private final String value;
        public WithStringCtor(String v) { this.value = v; }
        public String getValue() { return value; }
    }

    // class with no conversion facilities
    public static class NoConversion {
    }

    // ---------- test ----------
    @Test
    public void testGetConverter() {
        // 1. Enum conversion – should return a HyphenateEnumConverter
        Converter<MyEnum> enumConv = ImplicitConverters.getConverter(MyEnum.class);
        assertNotNull("Enum converter must not be null", enumConv);
        assertThat(enumConv.getClass().getSimpleName(),
                equalTo("HyphenateEnumConverter"));

        // 2. Static of(String) – highest priority static method
        Converter<WithOf> ofConv = ImplicitConverters.getConverter(WithOf.class);
        assertNotNull(ofConv);
        WithOf ofResult = ofConv.convert("hello");
        assertEquals("hello", ofResult.getValue());

        // 3. Static valueOf(CharSequence) – should be found when no "of" method exists
        Converter<WithValueOf> valueOfConv = ImplicitConverters.getConverter(WithValueOf.class);
        assertNotNull(valueOfConv);
        WithValueOf voResult = valueOfConv.convert("world");
        assertEquals("world", voResult.getValue());

        // 4. Static parse(String) – should be used when neither "of" nor "valueOf" exist
        Converter<WithParse> parseConv = ImplicitConverters.getConverter(WithParse.class);
        assertNotNull(parseConv);
        WithParse parseResult = parseConv.convert("parseMe");
        assertEquals("parseMe", parseResult.getValue());

        // 5. Constructor(String) – fallback to constructor when no static method matches
        Converter<WithStringCtor> ctorConv = ImplicitConverters.getConverter(WithStringCtor.class);
        assertNotNull(ctorConv);
        WithStringCtor ctorResult = ctorConv.convert("ctorValue");
        assertEquals("ctorValue", ctorResult.getValue());

        // 6. No conversion path – should return null
        Converter<NoConversion> noneConv = ImplicitConverters.getConverter(NoConversion.class);
        assertNull("Converter should be null when no conversion method is available", noneConv);
    }
}
