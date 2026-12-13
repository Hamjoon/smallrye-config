package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class Converters_getConverterType_2_SBTest {

    // Simple converter that directly implements Converter<String>
    public static class StringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Base class that implements Converter<Integer>
    public static class BaseIntConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    // Subclass that does not declare the interface itself but inherits it from BaseIntConverter
    public static class SubIntConverter extends BaseIntConverter {
    }

    // A class that does not implement Converter at all
    public static class NoConverter {
    }

    @Test
    public void testGetConverterType() {
        // Direct implementation – should return String.class
        Type typeString = Converters.getConverterType(StringConverter.class);
        assertEquals(String.class, typeString);

        // Inherited implementation – should return Integer.class
        Type typeInteger = Converters.getConverterType(SubIntConverter.class);
        assertEquals(Integer.class, typeInteger);

        // Class without Converter – should return null
        assertNull(Converters.getConverterType(NoConverter.class));

        // Object.class – should return null immediately
        assertNull(Converters.getConverterType(Object.class));
    }
}
