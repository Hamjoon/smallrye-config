package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_getImplicitConverter_3_STest {

    @Test
    public void testGetImplicitConverter() {
        // ----- Implicit converter for Integer -----
        Converter<Integer> intConverter = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Converter for Integer should not be null", intConverter);
        assertEquals("Converter should parse integer strings correctly",
                Integer.valueOf(123), intConverter.convert("123"));

        // ----- Implicit converter for Boolean -----
        Converter<Boolean> boolConverter = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Converter for Boolean should not be null", boolConverter);
        assertEquals("Converter should parse boolean strings correctly",
                Boolean.TRUE, boolConverter.convert("true"));
        assertEquals("Converter should parse boolean strings case‑insensitively",
                Boolean.FALSE, boolConverter.convert("FALSE"));

        // ----- Implicit converter for a type that has no implicit converter -----
        Converter<StringBuilder> sbConverter = Converters.getImplicitConverter(StringBuilder.class);
        assertNull("Converter for unsupported type should be null", sbConverter);
    }
}
