package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addConverter_41_SBTest {

    // Simple Converter implementation for testing
    static class DummyConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    @Test
    public void testAddConverter() throws Exception {
        // Prepare test data
        Type type = String.class;
        Converter<String> converter = new DummyConverter();
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();

        // Call the method under test
        SmallRyeConfigBuilder.addConverter(type, converter, converters);

        // Verify that the map now contains the entry
        assertTrue("Converter map should contain the type after addConverter", converters.containsKey(type));

        SmallRyeConfigBuilder.ConverterWithPriority cw = converters.get(type);
        assertNotNull("Stored ConverterWithPriority should not be null", cw);

        // Use reflection to inspect the private fields of ConverterWithPriority
        Field converterField = cw.getClass().getDeclaredField("converter");
        converterField.setAccessible(true);
        Object storedConverter = converterField.get(cw);
        assertSame("Stored converter should be the same instance that was added", converter, storedConverter);

        // Verify that a priority field exists and holds a non‑negative integer
        Field priorityField = cw.getClass().getDeclaredField("priority");
        priorityField.setAccessible(true);
        Object priorityObj = priorityField.get(cw);
        assertTrue("Priority should be an Integer", priorityObj instanceof Integer);
        int priority = (Integer) priorityObj;
        assertTrue("Priority should be non‑negative", priority >= 0);
    }
}
