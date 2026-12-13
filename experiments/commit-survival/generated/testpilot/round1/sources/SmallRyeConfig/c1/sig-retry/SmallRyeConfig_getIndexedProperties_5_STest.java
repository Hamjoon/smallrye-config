package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getIndexedProperties_5_STest {

    @Test
    public void testGetIndexedProperties() {
        // -----------------------------------------------------------------
        // Prepare a configuration source that contains indexed properties
        // -----------------------------------------------------------------
        Map<String, String> values = new HashMap<>();
        values.put("my.prop[0]", "zero");
        values.put("my.prop[1]", "one");
        values.put("my.prop[foo]", "bar");
        values.put("other.prop[0]", "ignore");

        // Create a simple ConfigSource implementation backed by the map
        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return values;
            }

            @Override
            public String getValue(String key) {
                return values.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // Use a high ordinal to ensure this source is consulted first
                return 500;
            }
        };

        // Build the SmallRyeConfig instance with only the above source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // Exercise the method under test
        // -----------------------------------------------------------------
        List<String> indexes = config.getIndexedProperties("my.prop");

        // -----------------------------------------------------------------
        // Verify the result
        // -----------------------------------------------------------------
        // The method should return the three indexes we defined, order is not
        // guaranteed, so we use a matcher that checks for presence irrespective of
        // order.
        assertThat(indexes, containsInAnyOrder("0", "1", "foo"));

        // Also verify that a non‑existent prefix yields an empty list
        List<String> empty = config.getIndexedProperties("non.existing");
        assertTrue(empty.isEmpty());
    }
}
