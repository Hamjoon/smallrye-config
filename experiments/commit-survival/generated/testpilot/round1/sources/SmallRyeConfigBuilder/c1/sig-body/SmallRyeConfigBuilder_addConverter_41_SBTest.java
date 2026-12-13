package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addConverter_41_SBTest {

    // Simple Converter implementation for testing
    static class MyStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value; // identity conversion
        }
    }

    @Test
    public void testAddConverter() throws Exception {
        // Prepare the inputs
        Type targetType = String.class;
        Converter<String> converter = new MyStringConverter();
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();

        // Invoke the method under test
        SmallRyeConfigBuilder.addConverter(targetType, converter, converters);

        // Verify that the map now contains an entry for the target type
        assertEquals("Map should contain exactly one entry", 1, converters.size());
        assertTrue("Map should contain the target type as a key", converters.containsKey(targetType));

        // Retrieve the stored ConverterWithPriority instance
        SmallRyeConfigBuilder.ConverterWithPriority cw = converters.get(targetType);
        assertNotNull("ConverterWithPriority value must not be null", cw);

        // Use reflection to inspect the private fields of ConverterWithPriority
        Field converterField = cw.getClass().getDeclaredField("converter");
        converterField.setAccessible(true);
        Object storedConverter = converterField.get(cw);
        assertSame("Stored converter must be the same instance that was added", converter, storedConverter);

        Field priorityField = cw.getClass().getDeclaredField("priority");
        priorityField.setAccessible(true);
        Object priorityObj = priorityField.get(cw);
        assertNotNull("Priority must not be null", priorityObj);
        assertTrue("Priority should be an Integer", priorityObj instanceof Integer);
        int priority = (Integer) priorityObj;

        // The default priority used by SmallRyeConfigBuilder is 100 when no @Priority annotation is present.
        // Verify that the priority is the expected default.
        assertEquals("Default priority should be 100", 100, priority);
    }
}
