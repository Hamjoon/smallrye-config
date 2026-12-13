package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getLatestPropertyNames()}.
 */
public class SmallRyeConfig_getLatestPropertyNames_34_SDTest {

    @Test
    public void testGetLatestPropertyNames() {
        // Prepare a simple map‑based ConfigSource
        Map<String, String> props = new HashMap<>();
        props.put("app.name", "demo");
        props.put("app.version", "1.0.0");
        props.put("feature.enabled", "true");

        ConfigSource mapSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-map-source";
            }

            @Override
            public int getOrdinal() {
                // High ordinal to ensure it is considered
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return the set of property names present in this source
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // Retrieve the latest property names
        Iterable<String> latestNames = config.getLatestPropertyNames();

        // Convert to a Set for easy assertions
        Set<String> nameSet = new HashSet<>();
        latestNames.forEach(nameSet::add);

        // Verify that all expected keys are present
        assertThat(nameSet, Matchers.hasItems("app.name", "app.version", "feature.enabled"));
        // Verify that no extra keys are present
        assertEquals("Unexpected number of property names", props.size(), nameSet.size());
    }
}
