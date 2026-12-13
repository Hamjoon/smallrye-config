package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import io.smallrye.config.Converter;               // <-- fixed import
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#addConverter(Type, int, Converter, Map)}.
 */
public class SmallRyeConfigBuilder_addConverter_42_STest {

    @Test
    public void testAddConverter() throws Exception {
        // Prepare a map that will receive the converters
        Map<Type, ConverterWithPriority> converters = new HashMap<>();

        // First converter with priority 100
        @SuppressWarnings("unchecked")
        Converter<String> conv100 = Mockito.mock(Converter.class);
        Type stringType = String.class;
        SmallRyeConfigBuilder.addConverter(stringType, 100, conv100, converters);

        // Verify that the map now contains the entry with priority 100
        assertTrue("Map should contain the String type after first addition", converters.containsKey(stringType));
        ConverterWithPriority entry = converters.get(stringType);
        assertEquals("Stored priority should be 100", 100, getPriority(entry));
        assertSame("Stored converter should be conv100", conv100, getConverter(entry));

        // Second converter with lower priority (50) – should NOT replace the existing one
        @SuppressWarnings("unchecked")
        Converter<String> conv50 = Mockito.mock(Converter.class);
        SmallRyeConfigBuilder.addConverter(stringType, 50, conv50, converters);

        // Map entry must remain unchanged
        entry = converters.get(stringType);
        assertEquals("Priority must remain 100 after adding lower‑priority converter", 100, getPriority(entry));
        assertSame("Converter must remain conv100 after adding lower‑priority converter", conv100, getConverter(entry));

        // Third converter with higher priority (200) – should replace the existing one
        @SuppressWarnings("unchecked")
        Converter<String> conv200 = Mockito.mock(Converter.class);
        SmallRyeConfigBuilder.addConverter(stringType, 200, conv200, converters);

        // Map entry must now reflect the new converter and priority
        entry = converters.get(stringType);
        assertEquals("Priority must be updated to 200 after adding higher‑priority converter", 200, getPriority(entry));
        assertSame("Converter must be updated to conv200 after adding higher‑priority converter", conv200, getConverter(entry));
    }

    // -----------------------------------------------------------------------
    // Helper methods to access the private fields of ConverterWithPriority
    // -----------------------------------------------------------------------
    private static int getPriority(ConverterWithPriority cwp) throws Exception {
        java.lang.reflect.Field f = ConverterWithPriority.class.getDeclaredField("priority");
        f.setAccessible(true);
        return f.getInt(cwp);
    }

    private static Converter<?> getConverter(ConverterWithPriority cwp) throws Exception {
        java.lang.reflect.Field f = ConverterWithPriority.class.getDeclaredField("converter");
        f.setAccessible(true);
        return (Converter<?>) f.get(cwp);
    }
}
