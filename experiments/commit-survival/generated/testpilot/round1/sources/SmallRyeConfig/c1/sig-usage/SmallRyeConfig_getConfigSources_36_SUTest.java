package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSources_36_SUTest {

    @Test
    public void testGetConfigSources() {
        // Prepare a simple in‑memory config source
        Map<String, String> data = new HashMap<>();
        data.put("my.prop", "myValue");
        ConfigSource mySource = new PropertiesConfigSource(data, 200);

        // Build a SmallRyeConfig that only contains the above source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(mySource)
                // Disable the built‑in default sources to keep the test deterministic
                .addDefaultSources(false)
                .build();

        // Retrieve the config sources from the config instance
        Iterable<ConfigSource> iterable = config.getConfigSources();

        // Convert to a list for easier assertions
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // Verify that our custom source is present
        assertThat(sources, hasItem(mySource));

        // Verify that no other sources are present (only the one we added)
        assertEquals(1, sources.size());
    }
}
