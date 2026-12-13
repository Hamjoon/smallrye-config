package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getPropertyNames()}.
 */
public class SmallRyeConfig_getPropertyNames_33_SDTest {

    /**
     * Simple {@link ConfigSource} implementation that returns a fixed map of properties.
     */
    private static class TestConfigSource implements ConfigSource {
        private final Map<String, String> properties;

        TestConfigSource(Map<String, String> properties) {
            this.properties = properties;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String key) {
            return properties.get(key);
        }

        @Override
        public String getName() {
            return "test-config-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        // Added to satisfy the ConfigSource contract in newer MP Config versions
        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    @Test
    public void testGetPropertyNames() {
        // Prepare a config source with two distinct properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop1", "value1");
        props.put("my.prop2", "value2");

        // Build the SmallRyeConfig using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new TestConfigSource(props))
                .build();

        // Retrieve the property names
        Iterable<String> namesIterable = config.getPropertyNames();

        // Convert to a list for easier assertion handling
        List<String> names = new ArrayList<>();
        namesIterable.forEach(names::add);

        // Verify that both property names are present (order is not guaranteed)
        assertThat(names, Matchers.containsInAnyOrder("my.prop1", "my.prop2"));
    }
}
