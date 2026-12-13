package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class Converters_getConverterType_2_SDTest {

    // ----------------------------------------------------------------------
    // Test data – converter implementations used by the test
    // ----------------------------------------------------------------------
    /**
     * A correctly parameterised converter – should return {@code String.class}.
     */
    public static class StringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * A class that does not implement {@link Converter}; the method must return {@code null}.
     */
    public static class NotAConverter {
    }

    /**
     * A raw (non‑parameterised) converter implementation – the method must return {@code null}
     * (the current SmallRye Config implementation does not throw an exception for raw
     * converters, it simply cannot determine the target type and therefore returns {@code null}).
     */
    @SuppressWarnings("rawtypes")
    public static class RawConverter implements Converter {
        @Override
        public Object convert(String value) {
            return value;
        }
    }

    // ----------------------------------------------------------------------
    // The single test method required by the task
    // ----------------------------------------------------------------------
    @Test
    public void testGetConverterType() {
        // 1️⃣  Valid, correctly‑parameterised converter → should return the target type.
        Type type = Converters.getConverterType(StringConverter.class);
        assertEquals("The converter type should be String.class", String.class, type);

        // 2️⃣  Class that does not implement Converter → should return null.
        assertNull("Non‑converter classes must yield null",
                Converters.getConverterType(NotAConverter.class));

        // 3️⃣  Raw converter (no generic type) → should return null (no IllegalStateException is thrown).
        assertNull("Raw converters must yield null because the target type cannot be determined",
                Converters.getConverterType(RawConverter.class));
    }
}
