package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItems;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link SmallRyeConfig#getPropertyNames()}.
 */
public class SmallRyeConfig_getPropertyNames_34_SBDTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a custom ConfigSource with two properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop1", "value1");
        props.put("my.prop2", "value2");

        ConfigSource mySource = new ConfigSource() {
            @Override
            public String getName() {
                return "mySource";
            }

            @Override
            public int getOrdinal() {
                // Ordinal higher than default sources to ensure visibility
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }
        };

        // Build the configuration using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mySource)
                .build();

        // Retrieve the property names
        Iterable<String> namesIterable = config.getPropertyNames();

        // Convert to a List for easier assertion handling
        List<String> names = new ArrayList<>();
        namesIterable.forEach(names::add);

        // Verify that the custom property names are present
        assertThat(names, hasItems("my.prop1", "my.prop2"));
    }
}
