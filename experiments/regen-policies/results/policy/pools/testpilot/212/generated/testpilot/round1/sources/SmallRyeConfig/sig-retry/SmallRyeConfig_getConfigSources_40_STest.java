package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;

public class SmallRyeConfig_getConfigSources_40_STest {

    @Test
    public void testGetConfigSources() {
        // A simple ConfigSource that provides a single property
        ConfigSource custom = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                Map<String, String> map = new HashMap<>();
                map.put("my.prop", "value");
                return map;
            }

            @Override
            public String getValue(String key) {
                return getProperties().get(key);
            }

            @Override
            public String getName() {
                return "custom";
            }

            @Override
            public int getOrdinal() {
                // Choose an ordinal that makes the source easy to spot among defaults
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return the set of property names supplied by this source
                return getProperties().keySet();
            }
        };

        // Build a SmallRyeConfig that includes the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(custom)   // use the current builder API to add a source
                .build();

        // Retrieve the iterable of ConfigSource instances
        Iterable<ConfigSource> iterable = config.getConfigSources();
        assertNotNull("Config sources iterable must not be null", iterable);

        // Materialise the iterable into a list for convenient assertions
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // Verify that the custom source is present in the returned collection
        assertThat("Custom ConfigSource should be present", sources, hasItem(custom));

        // Additional sanity check: at least one source must have the expected name
        boolean found = sources.stream().anyMatch(cs -> "custom".equals(cs.getName()));
        assertTrue("A ConfigSource named 'custom' should be present", found);
    }
}
