package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_getImplicitConverter_3_STest {

    @Test
    public void testGetImplicitConverter() {
        // ----- Known type: Integer -----
        Converter<Integer> intConverter = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Converter for Integer should not be null", intConverter);
        assertEquals(Integer.valueOf(42), intConverter.convert("42"));

        // ----- Known type: Boolean -----
        Converter<Boolean> boolConverter = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Converter for Boolean should not be null", boolConverter);
        assertTrue(boolConverter.convert("true"));
        assertFalse(boolConverter.convert("false"));

        // ----- Unknown type: java.util.List -----
        Converter<java.util.List> listConverter = Converters.getImplicitConverter(java.util.List.class);
        assertNull("Converter for List should be null", listConverter);
    }
}
