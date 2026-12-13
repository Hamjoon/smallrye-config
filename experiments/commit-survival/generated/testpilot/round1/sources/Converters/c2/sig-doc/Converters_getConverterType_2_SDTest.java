package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class Converters_getConverterType_2_SDTest {

    @Test
    public void testGetConverterType() {
        // 1. Valid converter – should return the target type (String.class)
        Type valid = Converters.getConverterType(StringConverter.class);
        assertEquals(String.class, valid);

        // 2. Class that does not implement Converter – should return null
        Type notAConverter = Converters.getConverterType(NotAConverter.class);
        assertNull(notAConverter);

        // 3. Raw (non‑parameterized) converter – should throw IllegalStateException
        try {
            Converters.getConverterType(RawConverter.class);
            fail("Expected IllegalStateException for a raw (non‑parameterized) converter");
        } catch (IllegalStateException expected) {
            // expected exception
        }
    }

    // ---- Helper types used in the test ------------------------------------

    // A proper, parameterized converter
    public static class StringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // A class that does not implement Converter at all
    public static class NotAConverter {
    }

    // A raw converter (no generic type information) – should be considered invalid
    @SuppressWarnings("rawtypes")
    public static class RawConverter implements Converter {
        @Override
        public Object convert(String value) {
            return value;
        }
    }
}
