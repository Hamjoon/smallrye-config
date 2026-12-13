package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addConverter_41_STest {

    @Priority(10)
    public static class LowPriorityConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return "low:" + value;
        }
    }

    @Priority(20)
    public static class HighPriorityConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return "high:" + value;
        }
    }

    @Test
    public void testAddConverter() {
        // Prepare a map that will receive the converters
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();

        // The type we are registering a converter for
        Type stringType = String.class;

        // 1) Add a low‑priority converter and verify it is stored
        LowPriorityConverter low = new LowPriorityConverter();
        SmallRyeConfigBuilder.addConverter(stringType, low, converters);
        assertTrue("Map should contain the String type after first addition", converters.containsKey(stringType));
        SmallRyeConfigBuilder.ConverterWithPriority storedLow = converters.get(stringType);
        assertEquals("Stored converter should be the low‑priority one",
                low, storedLow.getConverter());
        assertEquals("Priority should be taken from @Priority annotation",
                10, storedLow.getPriority());

        // 2) Add a higher‑priority converter for the same type – it should replace the previous one
        HighPriorityConverter high = new HighPriorityConverter();
        SmallRyeConfigBuilder.addConverter(stringType, high, converters);
        assertTrue("Map should still contain the String type after second addition", converters.containsKey(stringType));
        SmallRyeConfigBuilder.ConverterWithPriority storedHigh = converters.get(stringType);
        assertEquals("Stored converter should now be the high‑priority one",
                high, storedHigh.getConverter());
        assertEquals("Priority should be taken from @Priority annotation",
                20, storedHigh.getPriority());

        // 3) Adding another low‑priority converter should NOT replace the high‑priority one
        LowPriorityConverter anotherLow = new LowPriorityConverter();
        SmallRyeConfigBuilder.addConverter(stringType, anotherLow, converters);
        SmallRyeConfigBuilder.ConverterWithPriority stillHigh = converters.get(stringType);
        assertEquals("High‑priority converter must remain after attempting to add a lower‑priority one",
                high, stillHigh.getConverter());
        assertEquals("Priority must still be the high one",
                20, stillHigh.getPriority());
    }
}
