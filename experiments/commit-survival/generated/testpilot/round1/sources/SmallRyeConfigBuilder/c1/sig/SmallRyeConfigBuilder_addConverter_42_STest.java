package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addConverter_42_STest {

    @Test
    public void testAddConverter() throws Exception {
        // Prepare a map that will receive the converters
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();

        // Dummy converters
        Converter<String> convLow = value -> "low:" + value;
        Converter<String> convMid = value -> "mid:" + value;
        Converter<String> convHigh = value -> "high:" + value;

        // 1️⃣ Add a converter with priority 100
        SmallRyeConfigBuilder.addConverter(String.class, 100, convLow, converters);
        assertEquals(1, converters.size());
        SmallRyeConfigBuilder.ConverterWithPriority entry = converters.get(String.class);
        assertNotNull(entry);
        assertEquals(100, getPriority(entry));
        assertSame(convLow, getConverter(entry));

        // 2️⃣ Add a converter with lower priority (50) – should be ignored
        SmallRyeConfigBuilder.addConverter(String.class, 50, convMid, converters);
        // map must stay unchanged
        assertEquals(1, converters.size());
        entry = converters.get(String.class);
        assertEquals(100, getPriority(entry));
        assertSame(convLow, getConverter(entry));

        // 3️⃣ Add a converter with higher priority (200) – should replace the existing one
        SmallRyeConfigBuilder.addConverter(String.class, 200, convHigh, converters);
        assertEquals(1, converters.size());
        entry = converters.get(String.class);
        assertEquals(200, getPriority(entry));
        assertSame(convHigh, getConverter(entry));
    }

    // Helper to read the private 'priority' field of ConverterWithPriority
    private static int getPriority(SmallRyeConfigBuilder.ConverterWithPriority cwp) throws Exception {
        Field f = SmallRyeConfigBuilder.ConverterWithPriority.class.getDeclaredField("priority");
        f.setAccessible(true);
        return f.getInt(cwp);
    }

    // Helper to read the private 'converter' field of ConverterWithPriority
    @SuppressWarnings("unchecked")
    private static <T> Converter<T> getConverter(SmallRyeConfigBuilder.ConverterWithPriority cwp) throws Exception {
        Field f = SmallRyeConfigBuilder.ConverterWithPriority.class.getDeclaredField("converter");
        f.setAccessible(true);
        return (Converter<T>) f.get(cwp);
    }
}
