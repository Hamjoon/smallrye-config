package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_getSources_43_STest {

    @Test
    public void testGetSources() {
        // Create a builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Define a simple custom ConfigSource that satisfies the current ConfigSource contract
        ConfigSource customSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public String getName() {
                return "custom-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // New method required by the ConfigSource interface in recent versions
            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        // Register the custom source with the builder using the current API
        builder.withSources(customSource);

        // Retrieve the list of sources from the builder
        List<ConfigSource> sources = builder.getSources();

        // Verify that the list contains exactly the custom source we added
        assertThat(sources, hasSize(1));
        assertThat(sources, contains(customSource));
    }
}
