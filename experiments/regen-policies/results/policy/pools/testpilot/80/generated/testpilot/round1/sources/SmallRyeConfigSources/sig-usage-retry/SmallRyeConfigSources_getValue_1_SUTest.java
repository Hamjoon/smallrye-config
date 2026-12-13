package io.smallrye.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.smallrye.config.ConfigSourceWithPriority;
import io.smallrye.config.PropertiesConfigSource;
import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigSources_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Prepare an in‑memory config source with a known property
        Map<String, String> data = new HashMap<>();
        data.put("my.prop", "myValue");
        // The constructor that matches a Map takes a name as the second argument
        PropertiesConfigSource source = new PropertiesConfigSource(data, "test-source");

        // Wrap the source in a ConfigSourceWithPriority (the priority is the same as before)
        List<ConfigSourceWithPriority> sourcesList = Collections.singletonList(
                new ConfigSourceWithPriority(source, 300));

        // Build the SmallRyeConfigSources wrapper (no default sources)
        SmallRyeConfigSources sources = new SmallRyeConfigSources(sourcesList, false);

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
