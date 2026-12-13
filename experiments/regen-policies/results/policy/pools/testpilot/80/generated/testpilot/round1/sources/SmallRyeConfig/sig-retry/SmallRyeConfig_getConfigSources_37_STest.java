package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSources_37_STest {

    @Test
    public void testGetConfigSources() {
        // Create two simple ConfigSource implementations with different ordinals.
        ConfigSource source1 = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public String getName() {
                return "source1";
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

        ConfigSource source2 = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public String getName() {
                return "source2";
            }

            @Override
            public int getOrdinal() {
                return 200; // higher ordinal, should appear first
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        // Build a SmallRyeConfig instance with the two sources.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source1, source2)
                .build();

        // Retrieve the config sources via the method under test.
        Iterable<ConfigSource> iterable = config.getConfigSources();

        // Convert to a list for easier assertions.
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // Verify that both sources are present and ordered by descending ordinal.
        assertEquals("Expected exactly two config sources", 2, sources.size());
        assertEquals("source2", sources.get(0).getName());
        assertEquals(200, sources.get(0).getOrdinal());
        assertEquals("source1", sources.get(1).getName());
        assertEquals(100, sources.get(1).getOrdinal());
    }
}
