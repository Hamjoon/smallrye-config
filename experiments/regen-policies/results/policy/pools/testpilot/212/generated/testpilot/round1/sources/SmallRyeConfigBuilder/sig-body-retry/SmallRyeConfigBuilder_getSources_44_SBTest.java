package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.Assert.assertNotNull;

public class SmallRyeConfigBuilder_getSources_44_SBTest {

    @Test
    public void testGetSources() {
        // Create a simple ConfigSource implementation
        ConfigSource testSource = new ConfigSource() {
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
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // New method required by the current ConfigSource interface
            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        // Build a SmallRyeConfigBuilder and add the test source
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(testSource);

        // Retrieve the list of sources
        List<ConfigSource> sources = builder.getSources();

        // Basic sanity checks
        assertNotNull("The sources list should not be null", sources);
        // Verify that the custom source we added is present in the list
        assertThat("The custom ConfigSource should be part of the builder's sources",
                sources, hasItem(testSource));
    }
}
