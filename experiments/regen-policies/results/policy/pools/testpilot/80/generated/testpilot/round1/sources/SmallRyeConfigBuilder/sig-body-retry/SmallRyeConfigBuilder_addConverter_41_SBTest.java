package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import org.eclipse.microprofile.config.spi.Converter;
import jakarta.annotation.Priority;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addConverter_41_SBTest {

    @Priority(300)
    public static class AnnotatedStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    public static class DefaultIntConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    @Test
    public void testAddConverter() {
        // Prepare a map that will receive the converters
        Map<Type, ConverterWithPriority> converters = new HashMap<>();

        // 1️⃣ Test a converter with an explicit @Priority annotation
        Type stringType = String.class;
        Converter<?> annotatedConverter = new AnnotatedStringConverter();

        // invoke the method under test
        SmallRyeConfigBuilder.addConverter(stringType, annotatedConverter, converters);

        // Verify that the map now contains an entry for String.class
        assertTrue("Map should contain a converter for String.class", converters.containsKey(stringType));

        ConverterWithPriority entry1 = converters.get(stringType);
        // The stored converter must be the same instance we passed
        assertSame("Stored converter should be the same instance", annotatedConverter, entry1.getConverter());
        // The priority must match the @Priority value (300)
        assertEquals("Priority should be taken from @Priority annotation", 300, entry1.getPriority());

        // 2️⃣ Test a converter without any @Priority annotation (should fall back to default)
        Type intType = Integer.class;
        Converter<?> defaultConverter = new DefaultIntConverter();

        SmallRyeConfigBuilder.addConverter(intType, defaultConverter, converters);

        assertTrue("Map should contain a converter for Integer.class", converters.containsKey(intType));

        ConverterWithPriority entry2 = converters.get(intType);
        assertSame("Stored converter should be the same instance", defaultConverter, entry2.getConverter());
        // SmallRyeConfigBuilder uses a default priority of 100 when none is specified
        assertEquals("Default priority should be 100 when no @Priority is present", 100, entry2.getPriority());
    }
}
