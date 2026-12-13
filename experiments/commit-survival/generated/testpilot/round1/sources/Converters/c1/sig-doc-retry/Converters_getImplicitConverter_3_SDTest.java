package io.smallrye.config;

import io.smallrye.config.Converters;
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
        assertEquals("Converter should parse integer strings", Integer.valueOf(123), intConv.convert("123"));

        // int primitive (should be treated like Integer)
        Converter<Integer> intPrimConv = Converters.getImplicitConverter(int.class);
        assertNotNull("Implicit converter for int primitive should not be null", intPrimConv);
        assertEquals("Converter should parse int primitive strings", Integer.valueOf(-7), intPrimConv.convert("-7"));

        // Boolean
        Converter<Boolean> boolConv = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Implicit converter for Boolean should not be null", boolConv);
        assertEquals("Converter should parse true (case‑insensitive)", Boolean.TRUE, boolConv.convert("TrUe"));
        assertEquals("Converter should parse false (case‑insensitive)", Boolean.FALSE, boolConv.convert("fAlSe"));

        // ----- Types without an implicit converter --------------------------------------
        // A custom class that SmallRye Config does not know about
        class Dummy {}
        @SuppressWarnings("unchecked")
        Converter<Dummy> dummyConv = (Converter<Dummy>) Converters.getImplicitConverter(Dummy.class);
        assertNull("Implicit converter for unknown type should be null", dummyConv);
    }
}
