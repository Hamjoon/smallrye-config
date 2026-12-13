package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSources_40_SUTest {

    @Test
    public void testGetConfigSources() {
        // Prepare a simple in‑memory config source
        Map<String, String> data = new HashMap<>();
        data.put("my.prop", "myValue");

        ConfigSource mySource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return data;
            }

            @Override
            public String getValue(String key) {
                return data.get(key);
            }

            @Override
            public String getName() {
                return "mySource";
            }

            @Override
            public int getOrdinal() {
                return 500;
            }
        };

        // Build a SmallRyeConfig that only contains the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mySource)   // add the custom source
                .build();

        // Retrieve the config sources from the built config
        Iterable<ConfigSource> iterable = config.getConfigSources();
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // Basic sanity checks
        assertFalse("Config sources should not be empty", sources.isEmpty());

        // The custom source must be present in the returned collection
        assertTrue("Custom source should be present", sources.contains(mySource));

        // Verify that the source we get back has the expected name and ordinal
        ConfigSource found = sources.stream()
                .filter(cs -> cs.getName().equals(mySource.getName()))
                .findFirst()
                .orElse(null);
        assertNotNull("Source with the expected name should be found", found);
        assertEquals("Ordinal should match the one we set", 500, found.getOrdinal());
    }
}
