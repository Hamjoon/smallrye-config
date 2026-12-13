package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfig#getConfigSources()}.
 */
public class SmallRyeConfig_getConfigSources_36_STest {

    @Test
    public void testGetConfigSources() {
        // Create a simple custom ConfigSource
        ConfigSource customSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("custom.key", "customValue");
            }

            @Override
            public String getValue(String propertyName) {
                return "custom.key".equals(propertyName) ? "customValue" : null;
            }

            @Override
            public String getName() {
                return "custom-source";
            }

            @Override
            public int getOrdinal() {
                return 500;
            }

            // New method introduced in recent MicroProfile Config versions
            @Override
            public Set<String> getPropertyNames() {
                return getProperties().keySet();
            }
        };

        // Build a SmallRyeConfig that includes the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                // addConfigSource(...) is not available in the current version,
                // but addConfigSources(Iterable<ConfigSource>) is.
                .addConfigSources(Collections.singleton(customSource))
                .build();

        // Retrieve the config sources
        Iterable<ConfigSource> iterable = config.getConfigSources();

        // Convert to a List for easier assertions
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // The custom source must be present in the returned iterable
        assertThat(sources, Matchers.hasItem(customSource));

        // The iterable should not be empty (there is at least the custom source)
        assertFalse("Config sources should not be empty", sources.isEmpty());
    }
}
