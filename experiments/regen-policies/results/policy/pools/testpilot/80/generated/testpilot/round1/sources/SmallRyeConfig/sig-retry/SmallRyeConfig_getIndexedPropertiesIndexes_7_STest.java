package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertTrue;

public class SmallRyeConfig_getIndexedPropertiesIndexes_7_STest {

    @Test
    public void testGetIndexedPropertiesIndexes() {
        // Prepare a map that contains indexed properties for the prefix "my.prop"
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0].value", "zero");
        props.put("my.prop[1].value", "one");
        props.put("my.prop[2].value", "two");
        props.put("my.prop[10].value", "ten");
        // Also add a non‑indexed property to ensure it is ignored
        props.put("my.prop.unindexed", "ignore");
        // And a completely unrelated property
        props.put("other.prop[0].value", "other");

        // Minimal ConfigSource implementation backed by the map above
        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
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
                // High ordinal to make sure it is used
                return 500;
            }
        };

        // Build the SmallRyeConfig instance using the custom source.
        // The SmallRyeConfigBuilder does not expose an addConfigSource method in the
        // version used for this test, but it does provide a withSources method that
        // accepts one or more ConfigSource instances.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Exercise the method under test
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");

        // Verify that the returned indexes are exactly the ones we defined, in natural order
        assertThat(indexes, contains(0, 1, 2, 10));

        // Verify that a prefix with no indexed entries yields an empty list
        List<Integer> empty = config.getIndexedPropertiesIndexes("non.existent");
        assertTrue(empty.isEmpty());
    }
}
