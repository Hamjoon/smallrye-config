package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Type;

/**
 * Tests for {@link Converters#getConverterType(Class)}.
 */
public class Converters_getConverterType_2_STest {

    @Test
    public void testGetConverterType() {
        // Positive case: a known converter class (BooleanConverter) should return Boolean.class
        Type booleanType = Converters.getConverterType(Converters.BooleanConverter.class);
        assertNotNull("Converter type for BooleanConverter must not be null", booleanType);
        assertEquals("Converter type for BooleanConverter should be Boolean.class",
                Boolean.class, booleanType);

        // Positive case: another known converter (IntegerConverter) should return Integer.class
        Type integerType = Converters.getConverterType(Converters.IntegerConverter.class);
        assertNotNull("Converter type for IntegerConverter must not be null", integerType);
        assertEquals("Converter type for IntegerConverter should be Integer.class",
                Integer.class, integerType);

        // Negative case: a class that does not implement Converter should return null
        Type nonConverterType = Converters.getConverterType(String.class);
        assertNull("Converter type for a non‑converter class should be null", nonConverterType);
    }
}
