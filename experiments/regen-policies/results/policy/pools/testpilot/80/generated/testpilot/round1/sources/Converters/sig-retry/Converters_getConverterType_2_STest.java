package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class Converters_getConverterType_2_STest {

    /**
     * Simple {@link Converter} implementation used for the positive test case.
     */
    static class MyBooleanConverter implements Converter<Boolean> {
        @Override
        public Boolean convert(String value) {
            return Boolean.valueOf(value);
        }
    }

    @Test
    public void testGetConverterType() {
        // Positive case: a known converter – MyBooleanConverter should resolve to Boolean.class
        Type booleanType = Converters.getConverterType(MyBooleanConverter.class);
        assertEquals("Converter type for MyBooleanConverter should be Boolean.class",
                Boolean.class, booleanType);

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
