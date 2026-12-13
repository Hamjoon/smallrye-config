package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter; // corrected import
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addConverter_42_SBTest {

    @Test
    public void testAddConverter() throws Exception {
        // Prepare a map that will hold the converters
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();

        // Use String.class as the type key (Class implements Type)
        Type stringType = String.class;

        // First converter with priority 100
        @SuppressWarnings("unchecked")
        Converter<String> converterA = (Converter<String>) (value -> value);
        SmallRyeConfigBuilder.addConverter(stringType, 100, converterA, converters);

        // Verify that the entry was added with the correct priority and converter
        assertTrue("Converter map should contain the type after first addition", converters.containsKey(stringType));
        SmallRyeConfigBuilder.ConverterWithPriority entryA = converters.get(stringType);
        assertEquals("Priority should be 100 after first addition", 100, entryA.priority);
        assertSame("Stored converter should be converterA", converterA, entryA.converter);

        // Second converter with lower priority (50) – should NOT replace the existing one
        @SuppressWarnings("unchecked")
        Converter<String> converterB = (Converter<String>) (value -> "B:" + value);
        SmallRyeConfigBuilder.addConverter(stringType, 50, converterB, converters);

        // Verify that the original entry is unchanged
        SmallRyeConfigBuilder.ConverterWithPriority entryAfterLow = converters.get(stringType);
        assertEquals("Priority should remain 100 after low‑priority addition", 100, entryAfterLow.priority);
        assertSame("Converter should remain converterA after low‑priority addition", converterA, entryAfterLow.converter);

        // Third converter with higher priority (200) – should replace the existing one
        @SuppressWarnings("unchecked")
        Converter<String> converterC = (Converter<String>) (value -> "C:" + value);
        SmallRyeConfigBuilder.addConverter(stringType, 200, converterC, converters);

        // Verify that the entry was replaced
        SmallRyeConfigBuilder.ConverterWithPriority entryC = converters.get(stringType);
        assertEquals("Priority should be updated to 200 after high‑priority addition", 200, entryC.priority);
        assertSame("Converter should be replaced with converterC", converterC, entryC.converter);
    }
}
