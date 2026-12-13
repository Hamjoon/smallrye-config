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
public class SmallRyeConfig_getConfigSources_37_SUTest {

    @Test
    public void testGetConfigSources() {
        // Create a simple custom ConfigSource
        ConfigSource customSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("test.key", "value");
            }

            @Override
            public String getValue(String propertyName) {
                return "test.key".equals(propertyName) ? "value" : null;
            }

            @Override
            public String getName() {
                return "customSource";
            }

            @Override
            public int getOrdinal() {
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return the set of property names this source provides
                return Collections.singleton("test.key");
            }
        };

        // Build a SmallRyeConfig that includes the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(customSource)
                .build();

        // Retrieve the config sources
        Iterable<ConfigSource> iterable = config.getConfigSources();

        // Convert to a List for easier assertions
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // The custom source must be present in the returned collection
        assertThat("Custom ConfigSource should be present", sources, Matchers.hasItem(customSource));

        // At least one source (the custom one) must be present
        assertTrue("There should be at least one ConfigSource", sources.size() >= 1);
    }
}
