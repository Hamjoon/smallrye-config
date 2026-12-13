package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_getConverterType_2_SBDTest {

    // A valid generic converter for String
    public static class StringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Sub‑class that inherits the generic converter implementation
    public static class SubStringConverter extends StringConverter {
    }

    // A class that implements the Converter interface as a raw type
    @SuppressWarnings("rawtypes")
    public static class RawConverter implements Converter {
        @Override
        public Object convert(Object value) {
            return value;
        }
    }

    // A class that does not implement Converter at all
    public static class NotAConverter {
    }

    @Test
    public void testGetConverterType() {
        // Valid generic converter – should return the actual type argument (String)
        assertEquals(String.class, Converters.getConverterType(StringConverter.class));

        // Sub‑class should inherit the generic information from its superclass
        assertEquals(String.class, Converters.getConverterType(SubStringConverter.class));

        // Raw implementation does not provide generic information – should return null
        assertNull(Converters.getConverterType(RawConverter.class));

        // Completely unrelated class – should return null
        assertNull(Converters.getConverterType(NotAConverter.class));

        // The method short‑circuits for Object.class – should return null
        assertNull(Converters.getConverterType(Object.class));
    }
}
