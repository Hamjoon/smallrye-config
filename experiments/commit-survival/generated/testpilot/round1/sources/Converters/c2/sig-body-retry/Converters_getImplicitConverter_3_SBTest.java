package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_getImplicitConverter_3_SBTest {

    // A simple type that has no implicit converter in SmallRye Config
    private static class NoImplicitConverter {
        private final String value;
        NoImplicitConverter(String value) { this.value = value; }
    }

    @Test
    public void testGetImplicitConverter() {
        // ----- Positive case: Integer has an implicit converter -----
        Converter<Integer> intConverter = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Implicit converter for Integer should not be null", intConverter);
        Integer intResult = intConverter.convert("42");
        assertEquals("Converter should correctly parse integer strings", Integer.valueOf(42), intResult);

        // ----- Positive case: Boolean has an implicit converter -----
        Converter<Boolean> boolConverter = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Implicit converter for Boolean should not be null", boolConverter);
        Boolean boolResult = boolConverter.convert("true");
        assertEquals("Converter should correctly parse boolean strings", Boolean.TRUE, boolResult);

        // ----- Negative case: a user‑defined type without an implicit converter -----
        Converter<NoImplicitConverter> customConverter = Converters.getImplicitConverter(NoImplicitConverter.class);
        assertNull("Implicit converter for a type without a registered converter should be null", customConverter);
    }
}
