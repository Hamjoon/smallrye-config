package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#addConverter(Type, int, Converter, Map)}.
 */
public class SmallRyeConfigBuilder_addConverter_42_SBTest {

    @Test
    public void testAddConverter() {
        // Prepare a map that will hold the converters
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();

        // Use String.class as the type key (Class implements Type)
        Type type = String.class;

        // Three distinct mock converters
        @SuppressWarnings("unchecked")
        Converter<String> convLow = (Converter<String>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> convMid = (Converter<String>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> convHigh = (Converter<String>) Mockito.mock(Converter.class);

        // 1. Add a converter with priority 100 – map should contain it
        SmallRyeConfigBuilder.addConverter(type, 100, convMid, converters);
        assertEquals("Map should contain exactly one entry after first addition", 1, converters.size());
        assertSame("Stored converter should be the one just added (mid)", convMid,
                converters.get(type).converter);

        // 2. Add a converter with lower priority (50) – should NOT replace the existing one
        SmallRyeConfigBuilder.addConverter(type, 50, convLow, converters);
        assertEquals("Map size must stay unchanged when adding lower‑priority converter", 1, converters.size());
        assertSame("Converter with higher priority must remain unchanged", convMid,
                converters.get(type).converter);

        // 3. Add a converter with higher priority (200) – should replace the existing one
        SmallRyeConfigBuilder.addConverter(type, 200, convHigh, converters);
        assertEquals("Map size must stay unchanged when replacing with higher‑priority converter", 1,
                converters.size());
        assertSame("Converter with highest priority must replace the previous one", convHigh,
                converters.get(type).converter);
    }
}
