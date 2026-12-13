package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class Converters_getConverterType_2_SBDTest {

    // Simple converter that correctly parameterises Converter<String>
    static class StringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Sub‑class of a correctly parameterised converter – the method must walk the hierarchy
    static class SubStringConverter extends StringConverter {
    }

    // Raw implementation of Converter (no generic information). The method should fall back to null.
    @SuppressWarnings("rawtypes")
    static class RawConverter implements Converter {
        @Override
        public Object convert(Object value) {
            return value;
        }
    }

    @Test
    public void testGetConverterType() {
        // 1. Object.class is a special case – the method must return null
        assertNull("Object.class should yield null", Converters.getConverterType(Object.class));

        // 2. Directly parameterised converter – should return the concrete type argument (String.class)
        Type direct = Converters.getConverterType(StringConverter.class);
        assertEquals("Direct converter should return String.class", String.class, direct);

        // 3. Converter defined in a superclass – the recursive walk must locate the generic interface
        Type inherited = Converters.getConverterType(SubStringConverter.class);
        assertEquals("Inherited converter should also return String.class", String.class, inherited);

        // 4. Raw implementation (no generic type information) – the method cannot determine a type and must return null
        assertNull("Raw converter should yield null", Converters.getConverterType(RawConverter.class));
    }
}
