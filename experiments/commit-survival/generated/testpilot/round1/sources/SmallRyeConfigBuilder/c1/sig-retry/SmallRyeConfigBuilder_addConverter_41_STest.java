package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.spi.Converter;
import jakarta.annotation.Priority;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addConverter_41_STest {

    // Simple converter without @Priority (default priority should be 0)
    static class DefaultStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Converter with low priority
    @Priority(100)
    static class LowPriorityStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return "low:" + value;
        }
    }

    // Converter with high priority
    @Priority(300)
    static class HighPriorityStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return "high:" + value;
        }
    }

    @Test
    public void testAddConverter() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify that a plain converter (no @Priority) is stored with default
        //    priority (expected 0) and that the stored instance is the same.
        // --------------------------------------------------------------------
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
        DefaultStringConverter defaultConv = new DefaultStringConverter();

        SmallRyeConfigBuilder.addConverter(String.class, defaultConv, converters);

        assertEquals("Map should contain exactly one entry", 1, converters.size());
        SmallRyeConfigBuilder.ConverterWithPriority cwp = converters.get(String.class);
        assertNotNull("ConverterWithPriority must not be null", cwp);

        // Use reflection to inspect the private fields of ConverterWithPriority
        Field convField = cwp.getClass().getDeclaredField("converter");
        convField.setAccessible(true);
        Object storedConv = convField.get(cwp);
        assertSame("Stored converter must be the same instance passed in", defaultConv, storedConv);

        Field prioField = cwp.getClass().getDeclaredField("priority");
        prioField.setAccessible(true);
        int storedPriority = (int) prioField.get(cwp);
        assertEquals("Default priority should be 0 when no @Priority is present", 0, storedPriority);

        // --------------------------------------------------------------------
        // 2. Verify that a higher‑priority converter replaces a lower‑priority one.
        // --------------------------------------------------------------------
        converters.clear();
        LowPriorityStringConverter lowConv = new LowPriorityStringConverter();
        HighPriorityStringConverter highConv = new HighPriorityStringConverter();

        // Add low‑priority first
        SmallRyeConfigBuilder.addConverter(String.class, lowConv, converters);
        // Then add high‑priority
        SmallRyeConfigBuilder.addConverter(String.class, highConv, converters);

        assertEquals("Map should still contain exactly one entry after replacement", 1, converters.size());
        cwp = converters.get(String.class);
        assertNotNull("ConverterWithPriority must not be null after replacement", cwp);

        convField = cwp.getClass().getDeclaredField("converter");
        convField.setAccessible(true);
        storedConv = convField.get(cwp);
        assertSame("High‑priority converter must replace the low‑priority one", highConv, storedConv);

        prioField = cwp.getClass().getDeclaredField("priority");
        prioField.setAccessible(true);
        storedPriority = (int) prioField.get(cwp);
        assertEquals("Stored priority must match the @Priority value of the high‑priority converter",
                300, storedPriority);

        // --------------------------------------------------------------------
        // 3. Verify that a lower‑priority converter does NOT replace an existing higher‑priority one.
        // --------------------------------------------------------------------
        converters.clear();
        // Add high‑priority first
        SmallRyeConfigBuilder.addConverter(String.class, highConv, converters);
        // Then attempt to add low‑priority
        SmallRyeConfigBuilder.addConverter(String.class, lowConv, converters);

        assertEquals("Map should still contain exactly one entry after ignored low‑priority add", 1, converters.size());
        cwp = converters.get(String.class);
        assertNotNull("ConverterWithPriority must not be null after ignored add", cwp);

        convField = cwp.getClass().getDeclaredField("converter");
        convField.setAccessible(true);
        storedConv = convField.get(cwp);
        assertSame("Existing high‑priority converter must remain unchanged", highConv, storedConv);

        prioField = cwp.getClass().getDeclaredField("priority");
        prioField.setAccessible(true);
        storedPriority = (int) prioField.get(cwp);
        assertEquals("Priority must remain that of the high‑priority converter", 300, storedPriority);
    }
}
