package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.MapConfigSource;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigSources_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Prepare an in‑memory config source with a known property
        Map<String, String> data = new HashMap<>();
        data.put("test.key", "testValue");
        MapConfigSource source = new MapConfigSource(data, 250);

        // Build a SmallRyeConfig that contains the source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source)
                .build();

        // Mock a ConfigSourceInterceptorContext that simply delegates to the config
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(ctx.proceed(Mockito.anyString()))
                .thenAnswer(invocation -> {
                    String name = invocation.getArgument(0);
                    return config.getValue(name);
                });

        // Create the class under test
        SmallRyeConfigSources sources = new SmallRyeConfigSources(config);

        // 1. Existing property – should return a non‑null ConfigValue with the correct value
        ConfigValue found = sources.getValue(ctx, "test.key");
        assertNotNull("ConfigValue should not be null for an existing key", found);
        assertEquals("testValue", found.getValue());

        // 2. Missing property – should return null
        ConfigValue missing = sources.getValue(ctx, "missing.key");
        assertNull("ConfigValue should be null for a missing key", missing);
    }
}
