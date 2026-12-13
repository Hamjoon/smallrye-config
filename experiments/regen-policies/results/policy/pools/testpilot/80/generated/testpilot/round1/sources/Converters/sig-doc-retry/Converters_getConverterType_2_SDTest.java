package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class Converters_getConverterType_2_SDTest {

    // A proper generic converter – should return String.class
    public static class ValidConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // A class that does NOT implement Converter – should return null
    public static class NotAConverter {
    }

    // A raw (non‑parameterized) converter – should cause IllegalStateException
    @SuppressWarnings("rawtypes")
    public static class RawConverter implements Converter {
        @Override
        public Object convert(String value) {
            return null;
        }
    }

    @Test
    public void testGetConverterType() {
        // 1. Valid generic converter
        Type validType = Converters.getConverterType(ValidConverter.class);
        assertEquals(String.class, validType);

        // 2. Class that is not a converter
        assertNull(Converters.getConverterType(NotAConverter.class));

        // 3. Raw converter – expect IllegalStateException
        try {
            Converters.getConverterType(RawConverter.class);
            fail("Expected IllegalStateException for raw converter");
        } catch (IllegalStateException expected) {
            // expected path – nothing to do
        }
    }
}
