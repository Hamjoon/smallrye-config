package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_getImplicitConverter_3_SDTest {

    @Test
    public void testGetImplicitConverter() {
        // ----- Known implicit converters -------------------------------------------------
        // Integer
        Converter<Integer> intConv = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Implicit converter for Integer should not be null", intConv);
        assertEquals("Integer converter should parse \"42\" correctly", Integer.valueOf(42), intConv.convert("42"));

        // Boolean
        Converter<Boolean> boolConv = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Implicit converter for Boolean should not be null", boolConv);
        assertEquals("Boolean converter should parse \"true\" correctly", Boolean.TRUE, boolConv.convert("true"));
        assertEquals("Boolean converter should parse \"false\" correctly", Boolean.FALSE, boolConv.convert("false"));

        // Long
        Converter<Long> longConv = Converters.getImplicitConverter(Long.class);
        assertNotNull("Implicit converter for Long should not be null", longConv);
        assertEquals("Long converter should parse \"123456789\" correctly", Long.valueOf(123456789L), longConv.convert("123456789"));

        // ----- Unknown / non‑implicit type ------------------------------------------------
        // A custom type that has no implicit converter should return null
        class Dummy {}
        @SuppressWarnings("unchecked")
        Converter<Dummy> dummyConv = (Converter<Dummy>) Converters.getImplicitConverter(Dummy.class);
        assertNull("Implicit converter for an unknown type should be null", dummyConv);
    }
}
