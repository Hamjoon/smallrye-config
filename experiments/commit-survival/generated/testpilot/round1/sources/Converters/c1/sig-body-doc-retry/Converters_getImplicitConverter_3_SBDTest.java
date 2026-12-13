package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter; // corrected import
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

public class Converters_getImplicitConverter_3_SBDTest {

    @Test
    public void testGetImplicitConverter() {
        // Implicit converter should be present for common types such as Integer
        Converter<Integer> intConverter = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Implicit converter for Integer should not be null", intConverter);
        assertEquals("Converter should correctly parse integer strings", Integer.valueOf(42), intConverter.convert("42"));

        // Implicit converter should also work for primitive types (int.class maps to Integer)
        Converter<Integer> intPrimConverter = Converters.getImplicitConverter(int.class);
        assertNotNull("Implicit converter for int primitive should not be null", intPrimConverter);
        assertEquals("Primitive int converter should behave like Integer converter", Integer.valueOf(7), intPrimConverter.convert("7"));

        // For a type with no implicit converter (e.g., java.util.Date) the method should return null
        Converter<Date> dateConverter = Converters.getImplicitConverter(Date.class);
        assertNull("Implicit converter for java.util.Date should be null", dateConverter);
    }
}
