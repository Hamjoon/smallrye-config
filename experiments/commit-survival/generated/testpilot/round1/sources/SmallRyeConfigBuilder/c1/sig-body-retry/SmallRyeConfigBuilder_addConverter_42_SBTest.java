package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;   // <-- corrected import
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addConverter_42_SBTest {

    @Test
    public void testAddConverter() {
        // Prepare a map that will hold the converters
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();

        // Use String.class as the type key (Class implements Type)
        Type stringType = String.class;

        // First converter – low priority
        Converter<String> lowPriorityConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return "low:" + value;
            }
        };

        // Add with priority 100
        SmallRyeConfigBuilder.addConverter(stringType, 100, lowPriorityConverter, converters);

        // Verify that the entry was added with the correct priority and converter
        assertTrue("Converter map should contain the type after first addition", converters.containsKey(stringType));
        SmallRyeConfigBuilder.ConverterWithPriority entry = converters.get(stringType);
        assertEquals("Priority should be 100 after first addition", 100, entry.priority);
        assertSame("Stored converter should be the low‑priority one", lowPriorityConverter, entry.converter);

        // Second converter – lower priority (should be ignored)
        Converter<String> lowerPriorityConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return "lower:" + value;
            }
        };
        SmallRyeConfigBuilder.addConverter(stringType, 50, lowerPriorityConverter, converters);

        // Verify that the original entry is unchanged
        entry = converters.get(stringType);
        assertEquals("Priority should remain 100 after attempting to add lower priority", 100, entry.priority);
        assertSame("Converter should remain the low‑priority one after lower priority attempt", lowPriorityConverter, entry.converter);

        // Third converter – higher priority (should replace the existing one)
        Converter<String> highPriorityConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return "high:" + value;
            }
        };
        SmallRyeConfigBuilder.addConverter(stringType, 200, highPriorityConverter, converters);

        // Verify that the entry was replaced with the higher‑priority converter
        entry = converters.get(stringType);
        assertEquals("Priority should be updated to 200 after higher priority addition", 200, entry.priority);
        assertSame("Stored converter should be the high‑priority one after replacement", highPriorityConverter, entry.converter);
    }
}
