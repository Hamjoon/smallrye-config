package io.smallrye.config;

import io.smallrye.config.Converters;
import org.junit.Test;
import java.lang.reflect.Type;
import static org.junit.Assert.*;

public class Converters_getConverterType_2_STest {

    @Test
    public void testGetConverterType() {
        // Positive case: a known converter – BooleanConverter should resolve to Boolean.class
        Type booleanType = Converters.getConverterType(Converters.BooleanConverter.class);
        assertEquals("Converter type for BooleanConverter should be Boolean.class", Boolean.class, booleanType);

        // Negative case: a class that does NOT implement Converter should cause an IllegalArgumentException
        try {
            Converters.getConverterType(String.class);
            fail("Expected IllegalArgumentException when passing a non‑converter class");
        } catch (IllegalArgumentException expected) {
            // expected – verify the message contains the class name for easier debugging
            assertTrue(expected.getMessage().contains(String.class.getName()));
        }
    }
}
