package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_getImplicitConverter_3_SBDTest {

    @Test
    public void testGetImplicitConverter() {
        // ----- Known implicit converters -------------------------------------------------
        // Integer
        Converter<Integer> intConverter = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Implicit converter for Integer should not be null", intConverter);
        assertEquals("Converter should parse integer strings correctly", Integer.valueOf(42), intConverter.convert("42"));

        // String (identity conversion)
        Converter<String> stringConverter = Converters.getImplicitConverter(String.class);
        assertNotNull("Implicit converter for String should not be null", stringConverter);
        assertEquals("Converter should return the same string", "hello", stringConverter.convert("hello"));

        // Boolean
        Converter<Boolean> boolConverter = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Implicit converter for Boolean should not be null", boolConverter);
        assertTrue("Converter should parse \"true\" as true", boolConverter.convert("true"));
        assertFalse("Converter should parse \"false\" as false", boolConverter.convert("false"));

        // ----- Unknown type -------------------------------------------------------------
        // A custom class that has no implicit converter
        class NoConverter { }
        @SuppressWarnings("unchecked")
        Converter<NoConverter> unknownConverter = (Converter<NoConverter>) Converters.getImplicitConverter(NoConverter.class);
        assertNull("Implicit converter for an unknown type should be null", unknownConverter);
    }
}
