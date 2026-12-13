package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_getConverterType_2_SBTest {

    // Simple Converter implementation for String
    static class StringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Simple Converter implementation for Integer
    static class IntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    // Subclass that does not directly implement Converter but inherits it
    static class SubStringConverter extends StringConverter {
    }

    // Subclass that inherits IntegerConverter
    static class SubIntegerConverter extends IntegerConverter {
    }

    @Test
    public void testGetConverterType() {
        // Object.class should return null
        assertNull("Object.class must return null", Converters.getConverterType(Object.class));

        // Direct implementation – should return the generic type argument
        assertEquals("StringConverter should resolve to String.class",
                String.class, Converters.getConverterType(StringConverter.class));

        // Direct implementation for Integer
        assertEquals("IntegerConverter should resolve to Integer.class",
                Integer.class, Converters.getConverterType(IntegerConverter.class));

        // Subclass inheriting the Converter – should still resolve to the original generic type
        assertEquals("SubStringConverter should resolve to String.class via inheritance",
                String.class, Converters.getConverterType(SubStringConverter.class));

        // Another subclass inheritance test
        assertEquals("SubIntegerConverter should resolve to Integer.class via inheritance",
                Integer.class, Converters.getConverterType(SubIntegerConverter.class));
    }
}
