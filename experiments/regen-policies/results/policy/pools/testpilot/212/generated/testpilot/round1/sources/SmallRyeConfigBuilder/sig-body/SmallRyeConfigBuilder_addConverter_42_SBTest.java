package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addConverter_42_SBTest {

    @Test
    public void testAddConverter() throws Exception {
        // Prepare the map that will receive the converter
        Map<Type, ConverterWithPriority> converters = new HashMap<>();

        // Use a simple type and a simple converter implementation
        Type type = String.class;
        Converter<String> converter = value -> value.toUpperCase();

        // Call the method under test (package‑private static method, accessible because the test is in the same package)
        SmallRyeConfigBuilder.addConverter(type, converter, converters);

        // Verify that the map now contains an entry for the given type
        assertTrue("Converter map should contain the type after addConverter", converters.containsKey(type));

        // Retrieve the stored ConverterWithPriority instance
        ConverterWithPriority stored = converters.get(type);
        assertNotNull("Stored ConverterWithPriority must not be null", stored);

        // Use reflection to inspect the private fields of ConverterWithPriority
        Field converterField = stored.getClass().getDeclaredField("converter");
        converterField.setAccessible(true);
        Object storedConverter = converterField.get(stored);
        assertSame("The stored converter must be the same instance that was supplied", converter, storedConverter);

        Field priorityField = stored.getClass().getDeclaredField("priority");
        priorityField.setAccessible(true);
        int priority = (int) priorityField.get(stored);
        // The default priority used by SmallRyeConfigBuilder is 100 for converters that do not implement Prioritized
        assertEquals("Default priority for a plain converter should be 100", 100, priority);
    }
}
