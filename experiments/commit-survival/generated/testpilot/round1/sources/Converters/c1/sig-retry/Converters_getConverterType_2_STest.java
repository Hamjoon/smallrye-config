package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

/**
 * Tests for {@link Converters#getConverterType(Class)}.
 */
public class Converters_getConverterType_2_STest {

    /**
     * Simple {@link Converter} implementation for {@link Boolean}.
     */
    static class MyBooleanConverter implements Converter<Boolean> {
        @Override
        public Boolean convert(String value) {
            return Boolean.valueOf(value);
        }
    }

    /**
     * Simple {@link Converter} implementation for {@link Integer}.
     */
    static class MyIntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    @Test
    public void testGetConverterType() {
        // Positive case: a known converter class (MyBooleanConverter) should return Boolean.class
        Type booleanType = Converters.getConverterType(MyBooleanConverter.class);
        assertNotNull("Converter type for MyBooleanConverter must not be null", booleanType);
        assertEquals("Converter type for MyBooleanConverter should be Boolean.class",
                Boolean.class, booleanType);

        // Positive case: another known converter (MyIntegerConverter) should return Integer.class
        Type integerType = Converters.getConverterType(MyIntegerConverter.class);
        assertNotNull("Converter type for MyIntegerConverter must not be null", integerType);
        assertEquals("Converter type for MyIntegerConverter should be Integer.class",
                Integer.class, integerType);

        // Negative case: a class that does not implement Converter should return null
        Type nonConverterType = Converters.getConverterType(String.class);
        assertNull("Converter type for a non‑converter class should be null", nonConverterType);
    }
}
