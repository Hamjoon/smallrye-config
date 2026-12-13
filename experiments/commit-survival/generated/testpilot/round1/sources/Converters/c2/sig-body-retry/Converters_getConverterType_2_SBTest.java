package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

import java.lang.reflect.Type;

/**
 * Tests for {@link Converters#getConverterType(Class)}.
 */
public class Converters_getConverterType_2_SBTest {

    // Simple Converter implementation for String
    static class MyStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Sub‑class that does not redeclare the interface
    static class SubStringConverter extends MyStringConverter {
    }

    @Test
    public void testGetConverterType() {
        // 1. Object.class should yield null
        assertNull("Object.class must return null", Converters.getConverterType(Object.class));

        // 2. Direct implementation – should return the concrete generic type (String.class)
        Type direct = Converters.getConverterType(MyStringConverter.class);
        assertEquals("Converter type for MyStringConverter should be String.class", String.class, direct);

        // 3. Inherited implementation – should walk the hierarchy and return the same type
        Type inherited = Converters.getConverterType(SubStringConverter.class);
        assertEquals("Converter type for SubStringConverter should be String.class", String.class, inherited);
    }
}
