package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SmallRyeConfigBuilder_getSources_43_SBTest {

    @Test
    public void testGetSources() {
        // Create a new builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Initially the sources list should be empty
        assertTrue("Sources should be empty before adding any", builder.getSources().isEmpty());

        // Define two simple ConfigSource instances
        ConfigSource cs1 = new ConfigSource() {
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
                return "cs1";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        ConfigSource cs2 = new ConfigSource() {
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
                return "cs2";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        // Add the ConfigSource instances to the builder
        builder.addConfigSource(cs1);
        builder.addConfigSource(cs2);

        // Retrieve the list of sources from the builder
        List<ConfigSource> sources = builder.getSources();

        // Verify that both sources are present and in the order they were added
        assertEquals("There should be exactly two config sources", 2, sources.size());
        assertThat("Sources should contain cs1 followed by cs2", sources, Matchers.contains(cs1, cs2));
    }
}
