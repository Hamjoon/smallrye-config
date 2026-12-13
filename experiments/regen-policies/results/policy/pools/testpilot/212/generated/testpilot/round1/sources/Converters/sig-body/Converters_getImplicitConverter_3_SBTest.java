package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_getImplicitConverter_3_SBTest {

    // a simple user‑defined type that has no implicit converter
    static class Dummy {}

    @Test
    public void testGetImplicitConverter() {
        // ----- Integer -----
        Converter<Integer> intConv = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Implicit converter for Integer should not be null", intConv);
        assertEquals("Converter should parse integer strings correctly",
                Integer.valueOf(123), intConv.convert("123"));

        // ----- Boolean -----
        Converter<Boolean> boolConv = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Implicit converter for Boolean should not be null", boolConv);
        assertEquals("Converter should parse true string correctly",
                Boolean.TRUE, boolConv.convert("true"));
        assertEquals("Converter should parse false string correctly",
                Boolean.FALSE, boolConv.convert("false"));

        // ----- Unsupported type (Dummy) -----
        Converter<Dummy> dummyConv = Converters.getImplicitConverter(Dummy.class);
        assertNull("Implicit converter for an unsupported type should be null", dummyConv);
    }
}
