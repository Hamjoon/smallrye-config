package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config.spi.ConverterWithPriority;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addConverter_41_STest {

    // Simple ConverterWithPriority implementation used for the tests
    private static class SimpleConverter implements ConverterWithPriority<String> {
        private final int priority;

        SimpleConverter(int priority) {
            this.priority = priority;
        }

        @Override
        public String convert(String value) {
            return value;
        }

        @Override
        public int getPriority() {
            return priority;
        }

        @Override
        public String toString() {
            return "SimpleConverter(priority=" + priority + ")";
        }
    }

    @Test
    public void testAddConverter() {
        Type stringType = String.class;

        // -----------------------------------------------------------------
        // 1. Verify that a plain Converter (without explicit priority) is
        //    wrapped and stored in the map.
        // -----------------------------------------------------------------
        Map<Type, ConverterWithPriority> plainMap = new HashMap<>();
        Converter<String> plainConverter = s -> s; // lambda implements Converter
        SmallRyeConfigBuilder.addConverter(stringType, plainConverter, plainMap);

        assertEquals("Map should contain exactly one entry after adding a plain Converter",
                1, plainMap.size());
        assertTrue("Stored value must be a ConverterWithPriority",
                plainMap.get(stringType) instanceof ConverterWithPriority);
        // The stored instance will not be the same as the lambda (it is wrapped)
        assertNotSame("Plain converter should be wrapped, not stored directly",
                plainConverter, plainMap.get(stringType));

        // -----------------------------------------------------------------
        // 2. Verify priority handling: higher priority replaces lower,
        //    lower priority does NOT replace higher.
        // -----------------------------------------------------------------
        Map<Type, ConverterWithPriority> priorityMap = new HashMap<>();

        SimpleConverter lowPriority = new SimpleConverter(10);
        SimpleConverter highPriority = new SimpleConverter(20);
        SimpleConverter lowerPriority = new SimpleConverter(5);

        // Add low‑priority converter first
        SmallRyeConfigBuilder.addConverter(stringType, lowPriority, priorityMap);
        assertSame("Low‑priority converter should be stored first",
                lowPriority, priorityMap.get(stringType));

        // Add higher‑priority converter – should replace the low one
        SmallRyeConfigBuilder.addConverter(stringType, highPriority, priorityMap);
        assertSame("Higher‑priority converter must replace the existing one",
                highPriority, priorityMap.get(stringType));

        // Add a lower‑priority converter – should NOT replace the high one
        SmallRyeConfigBuilder.addConverter(stringType, lowerPriority, priorityMap);
        assertSame("Lower‑priority converter must NOT replace the higher‑priority one",
                highPriority, priorityMap.get(stringType));
    }
}
