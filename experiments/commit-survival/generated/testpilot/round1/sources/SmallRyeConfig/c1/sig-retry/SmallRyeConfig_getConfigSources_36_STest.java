package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getConfigSources_36_STest {

    @Test
    public void testGetConfigSources() {
        // Create two simple ConfigSource implementations with different ordinals.
        ConfigSource sourceHigh = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Map.of("key1", "value1");
            }

            @Override
            public String getValue(String propertyName) {
                return getProperties().get(propertyName);
            }

            @Override
            public String getName() {
                return "highOrdinalSource";
            }

            @Override
            public int getOrdinal() {
                // Higher ordinal should appear earlier in the resulting list.
                return 300;
            }

            @Override
            public Set<String> getPropertyNames() {
                return getProperties().keySet();
            }
        };

        ConfigSource sourceLow = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Map.of("key2", "value2");
            }

            @Override
            public String getValue(String propertyName) {
                return getProperties().get(propertyName);
            }

            @Override
            public String getName() {
                return "lowOrdinalSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return getProperties().keySet();
            }
        };

        // Build a SmallRyeConfig instance with the two sources.
        SmallRyeConfig config = SmallRyeConfigBuilder.builder()
                .addConfigSource(sourceLow)   // added first, lower ordinal
                .addConfigSource(sourceHigh) // added second, higher ordinal
                .build();

        // Retrieve the iterable of config sources.
        Iterable<ConfigSource> iterable = config.getConfigSources();

        // Convert to a list for easier assertions.
        List<ConfigSource> sources = new ArrayList<>();
        for (ConfigSource cs : iterable) {
            sources.add(cs);
        }

        // Verify that both sources are present.
        assertThat(sources, hasSize(greaterThanOrEqualTo(2)));
        assertThat(sources, hasItems(sourceHigh, sourceLow));

        // Verify ordering: higher ordinal source should appear before lower ordinal source.
        Iterator<ConfigSource> it = sources.iterator();
        ConfigSource first = it.next();
        ConfigSource second = it.next();

        assertThat(first.getOrdinal(), greaterThan(second.getOrdinal()));
        assertThat(first, is(sourceHigh));
        assertThat(second, is(sourceLow));
    }
}
