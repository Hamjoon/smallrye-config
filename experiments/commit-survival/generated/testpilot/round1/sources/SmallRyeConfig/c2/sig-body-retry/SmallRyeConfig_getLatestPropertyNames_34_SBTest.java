package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfig#getLatestPropertyNames()}.
 */
public class SmallRyeConfig_getLatestPropertyNames_34_SBTest {

    @Test
    public void testGetLatestPropertyNames() {
        // Prepare a simple ConfigSource with two properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop1", "value1");
        props.put("my.prop2", "value2");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // New method required by the current ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the latest property names
        Iterable<String> namesIterable = config.getLatestPropertyNames();

        // Convert to a collection for easier assertions
        List<String> names = new ArrayList<>();
        namesIterable.forEach(names::add);

        // Verify that both property names are present, order does not matter
        assertThat(names, Matchers.containsInAnyOrder("my.prop1", "my.prop2"));
        // Also verify that the iterable is not empty and has the expected size
        assertEquals(2, names.size());
    }
}
