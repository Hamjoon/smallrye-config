package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

public class Converters_getImplicitConverter_3_SDTest {

    @Test
    public void testGetImplicitConverter() {
        // ----- Known implicit converters -------------------------------------------------
        // Integer
        Converter<Integer> intConv = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Implicit converter for Integer should not be null", intConv);
        assertEquals("Integer converter should parse numeric strings", Integer.valueOf(123), intConv.convert("123"));

        // Boolean
        Converter<Boolean> boolConv = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Implicit converter for Boolean should not be null", boolConv);
        assertEquals("Boolean converter should parse \"true\" (case‑insensitive)", Boolean.TRUE, boolConv.convert("true"));
        assertEquals("Boolean converter should parse \"FALSE\" (case‑insensitive)", Boolean.FALSE, boolConv.convert("FALSE"));

        // Long
        Converter<Long> longConv = Converters.getImplicitConverter(Long.class);
        assertNotNull("Implicit converter for Long should not be null", longConv);
        assertEquals("Long converter should parse numeric strings", Long.valueOf(9876543210L), longConv.convert("9876543210"));

        // ----- Types without an implicit converter ---------------------------------------
        Converter<Date> dateConv = Converters.getImplicitConverter(Date.class);
        assertNull("Implicit converter for java.util.Date should be null (unsupported type)", dateConv);

        // A custom class that is not covered by the built‑in implicit converters
        class Custom {}
        Converter<Custom> customConv = Converters.getImplicitConverter(Custom.class);
        assertNull("Implicit converter for an unknown custom type should be null", customConv);
    }
}
