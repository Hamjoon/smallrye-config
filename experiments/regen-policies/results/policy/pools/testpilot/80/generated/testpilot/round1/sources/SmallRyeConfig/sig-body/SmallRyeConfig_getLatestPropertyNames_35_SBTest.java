package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getLatestPropertyNames()}.
 */
public class SmallRyeConfig_getLatestPropertyNames_35_SBTest {

    @Test
    public void testGetLatestPropertyNames() {
        // Prepare a simple in‑memory ConfigSource with two properties
        Map<String, String> data = new HashMap<>();
        data.put("my.prop1", "value1");
        data.put("my.prop2", "value2");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return data;
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return data.keySet();
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Retrieve the latest property names
        Iterable<String> latestNames = config.getLatestPropertyNames();

        // Collect them into a Set for easy assertion
        Set<String> nameSet = new HashSet<>();
        latestNames.forEach(nameSet::add);

        // Verify that both property names are present
        assertThat(nameSet, containsInAnyOrder("my.prop1", "my.prop2"));
    }
}
