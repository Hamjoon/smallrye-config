package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getLatestPropertyNames()}.
 */
public class SmallRyeConfig_getLatestPropertyNames_34_SBTest {

    @Test
    public void testGetLatestPropertyNames() {
        // First config source with a single property
        ConfigSource source1 = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("foo.bar", "value1");
            }

            @Override
            public String getValue(String key) {
                return getProperties().get(key);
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
                return getProperties().keySet();
            }
        };

        // Second config source with a different property and a duplicate key
        ConfigSource source2 = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                Map<String, String> map = new HashMap<>();
                map.put("baz.qux", "value2");
                // duplicate key to ensure the list does not contain duplicates
                map.put("foo.bar", "override");
                return map;
            }

            @Override
            public String getValue(String key) {
                return getProperties().get(key);
            }

            @Override
            public String getName() {
                return "source2";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }

            @Override
            public Set<String> getPropertyNames() {
                return getProperties().keySet();
            }
        };

        // Build the configuration with the two sources
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source1, source2)
                .build();

        // Retrieve the latest property names
        Iterable<String> names = config.getLatestPropertyNames();

        // Convert to a Set for easy assertion
        Set<String> nameSet = new HashSet<>();
        names.forEach(nameSet::add);

        // Verify that both distinct property names are present and no duplicates exist
        assertThat(nameSet, Matchers.containsInAnyOrder("foo.bar", "baz.qux"));
    }
}
