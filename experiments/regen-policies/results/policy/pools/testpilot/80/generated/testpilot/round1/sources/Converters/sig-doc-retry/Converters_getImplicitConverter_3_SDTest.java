package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_getImplicitConverter_3_SDTest {

    // a simple type that has no implicit converter
    private static class MyClass {
    }

    @Test
    public void testGetImplicitConverter() {
        // ----- known implicit converters -------------------------------------------------
        // Integer
        Converter<Integer> intConv = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Integer converter should be present", intConv);
        assertEquals("Converter should parse integer strings", Integer.valueOf(42), intConv.convert("42"));

        // Boolean
        Converter<Boolean> boolConv = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Boolean converter should be present", boolConv);
        assertEquals("Converter should parse true string", Boolean.TRUE, boolConv.convert("true"));
        assertEquals("Converter should parse false string", Boolean.FALSE, boolConv.convert("false"));

        // String (the identity converter)
        Converter<String> strConv = Converters.getImplicitConverter(String.class);
        assertNotNull("String converter should be present", strConv);
        assertEquals("Converter should return the same string", "hello", strConv.convert("hello"));

        // ----- unknown / unsupported type ------------------------------------------------
        Converter<MyClass> myConv = Converters.getImplicitConverter(MyClass.class);
        assertNull("No implicit converter should be found for MyClass", myConv);
    }
}
