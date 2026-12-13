package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitConverters_getConverter_1_STest {

    // A simple dummy type that has no implicit converter
    private static class Dummy {}

    @Test
    public void testGetConverter() {
        // ----- Positive cases: known implicit converters -----
        // Integer
        Converter<Integer> intConv = ImplicitConverters.getConverter(Integer.class);
        assertNotNull("Converter for Integer should not be null", intConv);
        assertEquals("Converter should correctly parse integer strings",
                Integer.valueOf(123), intConv.convert("123"));

        // Boolean
        Converter<Boolean> boolConv = ImplicitConverters.getConverter(Boolean.class);
        assertNotNull("Converter for Boolean should not be null", boolConv);
        assertEquals("Converter should correctly parse boolean strings (true)",
                Boolean.TRUE, boolConv.convert("true"));
        assertEquals("Converter should correctly parse boolean strings (false)",
                Boolean.FALSE, boolConv.convert("false"));

        // Long
        Converter<Long> longConv = ImplicitConverters.getConverter(Long.class);
        assertNotNull("Converter for Long should not be null", longConv);
        assertEquals("Converter should correctly parse long strings",
                Long.valueOf(9876543210L), longConv.convert("9876543210"));

        // ----- Negative case: unknown type -----
        Converter<Dummy> dummyConv = ImplicitConverters.getConverter(Dummy.class);
        assertNull("Converter for an unknown type should be null", dummyConv);
    }
}
