package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Type;

/**
 * Tests for {@link Converters#getConverterType(Class)}.
 */
public class Converters_getConverterType_2_SBDTest {

    // A valid converter – should return the target type (String.class)
    static class StringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // A class that does not implement Converter – should return null
    static class NotAConverter {
    }

    // A raw implementation of Converter – not properly parameterized, should return null
    @SuppressWarnings("rawtypes")
    static class RawConverter implements Converter {
        @Override
        public Object convert(String value) {
            return value;
        }
    }

    @Test
    public void testGetConverterType() {
        // 1. Valid, properly‑parameterized converter
        Type stringType = Converters.getConverterType(StringConverter.class);
        assertNotNull("Converter type should not be null for a valid converter", stringType);
        assertEquals("Converter type should be java.lang.String", String.class, stringType);

        // 2. Class that does not implement Converter
        assertNull("Converter type should be null for a non‑converter class",
                Converters.getConverterType(NotAConverter.class));

        // 3. Raw (non‑parameterized) implementation of Converter
        assertNull("Converter type should be null for a raw Converter implementation",
                Converters.getConverterType(RawConverter.class));
    }
}
