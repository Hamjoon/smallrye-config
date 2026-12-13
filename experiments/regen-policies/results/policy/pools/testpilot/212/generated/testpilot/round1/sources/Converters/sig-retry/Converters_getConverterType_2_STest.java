package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.lang.reflect.Type;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_getConverterType_2_STest {

    // A simple Converter implementation for String values
    public static class StringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    @Test
    public void testGetConverterType() {
        // The converter class should report its generic target type (String)
        Type stringType = Converters.getConverterType(StringConverter.class);
        assertNotNull("Converter type should not be null for a valid Converter implementation", stringType);
        assertEquals("Converter type should be java.lang.String", String.class, stringType);

        // A class that does not implement Converter should yield null
        Type objectType = Converters.getConverterType(Object.class);
        assertNull("Converter type should be null for non‑Converter classes", objectType);
    }
}
