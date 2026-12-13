package io.smallrye.config;

import io.smallrye.config.Converter; // corrected import
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_getImplicitConverter_3_SBTest {

    // A simple user‑defined type that has no implicit converter
    static class MyClass {
    }

    @Test
    public void testGetImplicitConverter() {
        // ----- Integer conversion -------------------------------------------------
        Converter<Integer> intConverter = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Implicit converter for Integer should not be null", intConverter);
        assertEquals("Converter should parse integer strings correctly",
                Integer.valueOf(123), intConverter.convert("123"));

        // ----- Boolean conversion -------------------------------------------------
        Converter<Boolean> boolConverter = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Implicit converter for Boolean should not be null", boolConverter);
        assertEquals("Converter should parse boolean strings correctly (true)",
                Boolean.TRUE, boolConverter.convert("true"));
        assertEquals("Converter should parse boolean strings correctly (false)",
                Boolean.FALSE, boolConverter.convert("false"));

        // ----- No implicit converter for a custom type ----------------------------
        Converter<MyClass> myClassConverter = Converters.getImplicitConverter(MyClass.class);
        assertNull("Implicit converter for a user‑defined type should be null", myClassConverter);
    }
}
