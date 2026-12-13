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

public class SmallRyeConfigBuilder_addConverter_43_STest {

    @Test
    public void testAddConverter() throws Exception {
        // Prepare a map that will receive the converters
        Map<Type, ConverterWithPriority> converters = new HashMap<>();

        // First converter with priority 100
        Converter<String> conv1 = value -> value; // identity converter
        SmallRyeConfigBuilder.addConverter(String.class, 100, conv1, converters);

        // Verify that the map contains the converter and that it is the one we added
        assertEquals(1, converters.size());
        ConverterWithPriority cwp1 = converters.get(String.class);
        assertNotNull(cwp1);
        assertSame(conv1, getConverterFromCWP(cwp1));
        assertEquals(100, getPriorityFromCWP(cwp1));

        // Second converter with lower priority (50) – should be ignored
        Converter<String> conv2 = value -> "ignored";
        SmallRyeConfigBuilder.addConverter(String.class, 50, conv2, converters);

        // Map must still contain the original higher‑priority converter
        assertEquals(1, converters.size());
        ConverterWithPriority cwpAfterLow = converters.get(String.class);
        assertSame(conv1, getConverterFromCWP(cwpAfterLow));
        assertEquals(100, getPriorityFromCWP(cwpAfterLow));

        // Third converter with higher priority (200) – should replace the existing one
        Converter<String> conv3 = value -> "replaced";
        SmallRyeConfigBuilder.addConverter(String.class, 200, conv3, converters);

        // Verify that the map now holds the new converter with the higher priority
        assertEquals(1, converters.size());
        ConverterWithPriority cwp3 = converters.get(String.class);
        assertNotNull(cwp3);
        assertSame(conv3, getConverterFromCWP(cwp3));
        assertEquals(200, getPriorityFromCWP(cwp3));
    }

    // Helper to extract the private 'converter' field from ConverterWithPriority
    private Converter<?> getConverterFromCWP(ConverterWithPriority cwp) throws Exception {
        Field converterField = ConverterWithPriority.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        return (Converter<?>) converterField.get(cwp);
    }

    // Helper to extract the private 'priority' field from ConverterWithPriority
    private int getPriorityFromCWP(ConverterWithPriority cwp) throws Exception {
        Field priorityField = ConverterWithPriority.class.getDeclaredField("priority");
        priorityField.setAccessible(true);
        return (int) priorityField.get(cwp);
    }
}
