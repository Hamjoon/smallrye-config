package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import org.eclipse.microprofile.config.spi.Converter;   // <-- fixed import
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addConverter_42_STest {

    @Test
    public void testAddConverter() throws Exception {
        // Prepare the map that will receive the converters
        Map<Type, ConverterWithPriority> converters = new HashMap<>();

        // Use String.class as the type key (it implements java.lang.reflect.Type)
        Type type = String.class;

        // First converter with priority 100
        Converter<String> conv1 = v -> "c1:" + v;
        SmallRyeConfigBuilder.addConverter(type, 100, conv1, converters);

        // Verify that the entry was added with the correct priority and converter
        assertTrue("Converter map should contain the type after first addition", converters.containsKey(type));
        ConverterWithPriority cp = converters.get(type);
        assertEquals("Priority should be 100 after first addition", 100, getPriority(cp));
        assertSame("Converter instance should be conv1 after first addition", conv1, getConverter(cp));

        // Second converter with lower priority (50) – should be ignored
        Converter<String> conv2 = v -> "c2:" + v;
        SmallRyeConfigBuilder.addConverter(type, 50, conv2, converters);

        // Map must remain unchanged
        assertEquals("Map size must stay 1 after adding lower‑priority converter", 1, converters.size());
        cp = converters.get(type);
        assertEquals("Priority must stay 100 after lower‑priority addition", 100, getPriority(cp));
        assertSame("Converter must stay conv1 after lower‑priority addition", conv1, getConverter(cp));

        // Third converter with higher priority (200) – should replace the existing one
        Converter<String> conv3 = v -> "c3:" + v;
        SmallRyeConfigBuilder.addConverter(type, 200, conv3, converters);

        // Verify replacement
        assertEquals("Map size must stay 1 after higher‑priority replacement", 1, converters.size());
        cp = converters.get(type);
        assertEquals("Priority must be updated to 200 after higher‑priority addition", 200, getPriority(cp));
        assertSame("Converter must be replaced with conv3 after higher‑priority addition", conv3, getConverter(cp));
    }

    // -----------------------------------------------------------------------
    // Helper methods that use reflection to read the private fields of
    // SmallRyeConfigBuilder.ConverterWithPriority.
    // -----------------------------------------------------------------------
    private static int getPriority(ConverterWithPriority cp) throws Exception {
        java.lang.reflect.Field f = cp.getClass().getDeclaredField("priority");
        f.setAccessible(true);
        return (int) f.get(cp);
    }

    private static Converter<?> getConverter(ConverterWithPriority cp) throws Exception {
        java.lang.reflect.Field f = cp.getClass().getDeclaredField("converter");
        f.setAccessible(true);
        return (Converter<?>) f.get(cp);
    }
}
