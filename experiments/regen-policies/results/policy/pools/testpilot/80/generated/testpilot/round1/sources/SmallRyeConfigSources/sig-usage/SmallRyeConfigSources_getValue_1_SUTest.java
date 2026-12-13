package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigSources_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Prepare an in‑memory config source with a known property
        Map<String, String> data = new HashMap<>();
        data.put("my.prop", "myValue");
        PropertiesConfigSource source = new PropertiesConfigSource(data, 300);

        // Build a SmallRyeConfig that only contains the above source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Create the SmallRyeConfigSources wrapper (it also implements ConfigSourceInterceptorContext)
        SmallRyeConfigSources sources = new SmallRyeConfigSources(config);

        // Resolve an existing property
        ConfigValue value = sources.getValue(sources, "my.prop");
        assertNotNull("ConfigValue should not be null for an existing key", value);
        assertEquals("myValue", value.getValue());
        assertEquals("my.prop", value.getName());
        assertEquals(source.getName(), value.getSourceName());

        // Resolve a missing property – the contract is to return null
        ConfigValue missing = sources.getValue(sources, "missing.prop");
        assertNull("ConfigValue should be null for a missing key", missing);
    }
}
