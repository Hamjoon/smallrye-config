package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getOptionalValues_25_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a ConfigSource that defines a map under the prefix "my.map"
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "10");
        props.put("my.map.key2", "20");

        ConfigSource source = new ConfigSource() {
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // Required for newer versions of the ConfigSource interface
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Retrieve the optional map
        Optional<Map<String, Integer>> optional = config.getOptionalValues("my.map", String.class, Integer.class);

        // Verify that the map is present and contains the expected entries
        assertTrue("Optional map should be present", optional.isPresent());

        Map<String, Integer> map = optional.get();
        assertThat(map, aMapWithSize(2));
        assertThat(map, hasEntry("key1", 10));
        assertThat(map, hasEntry("key2", 20));
    }
}
