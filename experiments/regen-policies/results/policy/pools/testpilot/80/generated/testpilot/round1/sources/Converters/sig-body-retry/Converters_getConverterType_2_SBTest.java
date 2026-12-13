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

    // Simple Converter implementations used for testing
    static class StringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    static class IntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    // Subclass that does not directly implement Converter but inherits from a Converter implementation
    static class SubStringConverter extends StringConverter {
    }

    @Test
    public void testGetConverterType() {
        // Direct implementation – should return the generic type argument
        Type stringType = Converters.getConverterType(StringConverter.class);
        assertNotNull("Converter type for StringConverter should not be null", stringType);
        assertEquals("Converter type for StringConverter should be java.lang.String", String.class, stringType);

        // Direct implementation with a different generic type
        Type integerType = Converters.getConverterType(IntegerConverter.class);
        assertNotNull("Converter type for IntegerConverter should not be null", integerType);
        assertEquals("Converter type for IntegerConverter should be java.lang.Integer", Integer.class, integerType);

        // Inherited implementation – the method should walk the superclass chain
        Type inheritedStringType = Converters.getConverterType(SubStringConverter.class);
        assertNotNull("Converter type for SubStringConverter should not be null", inheritedStringType);
        assertEquals("Converter type for SubStringConverter should be java.lang.String", String.class, inheritedStringType);

        // The base case – Object.class should return null
        assertNull("Converter type for Object.class should be null", Converters.getConverterType(Object.class));
    }
}
