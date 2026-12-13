package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;
import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, Class, Class)}.
 */
public class SmallRyeConfig_getValues_7_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a config source that defines a map under the prefix "my.map"
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                // Keys are numeric strings so they can be converted to Integer
                props.put("my.map.1", "10");
                props.put("my.map.2", "20");
                // Also add a non‑numeric entry to verify it is ignored (conversion will fail)
                props.put("my.map.foo", "bar");
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig instance with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the map using Integer keys and Integer values
        Map<Integer, Integer> result = config.getValues("my.map", Integer.class, Integer.class);

        // Verify that only the two numeric entries are present and correctly converted
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertThat(result, Matchers.hasEntry(1, 10));
        assertThat(result, Matchers.hasEntry(2, 20));

        // Verify that a request for a non‑existent map returns an empty map
        Map<String, String> empty = config.getValues("non.existent", String.class, String.class);
        assertTrue("Non‑existent map should be empty", empty.isEmpty());
    }
}
