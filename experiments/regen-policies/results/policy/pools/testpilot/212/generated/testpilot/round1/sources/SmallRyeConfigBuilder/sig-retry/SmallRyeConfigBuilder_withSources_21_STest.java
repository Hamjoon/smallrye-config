package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_withSources_21_STest {

    @Test
    public void testWithSources() {
        // First config source – lower priority
        ConfigSource source1 = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "first");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "source1";
            }

            @Override
            public int getOrdinal() {
                // default ordinal for user‑supplied sources
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Second config source – higher priority (same key, different value)
        ConfigSource source2 = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "second");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "source2";
            }

            @Override
            public int getOrdinal() {
                // higher ordinal to ensure it wins over source1
                return 200;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the configuration using the builder's withSources method
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source1, source2)
                .build();

        // The value should come from the higher‑ordinal source (source2)
        assertEquals("second", config.getValue("my.prop", String.class));

        // Convert the Iterable of ConfigSource to a List for Hamcrest matchers that expect a Collection
        List<ConfigSource> sources = new ArrayList<>();
        config.getConfigSources().forEach(sources::add);

        // Verify that both sources are present in the resulting config
        assertThat(sources, hasSize(greaterThanOrEqualTo(2)));
        assertThat(sources, hasItems(
                hasProperty("name", equalTo("source1")),
                hasProperty("name", equalTo("source2"))
        ));

        // Ensure the ordering respects ordinal (higher ordinal first)
        // The first element in the iterable should be source2
        ConfigSource first = sources.iterator().next();
        assertEquals("source2", first.getName());
    }
}
