package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.junit.Assert.assertTrue;

public class SmallRyeConfig_getPropertyNames_34_SDUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare an in‑memory config source with a few properties
        Map<String, String> data = new HashMap<>();
        data.put("my.prop", "1234");
        data.put("another.prop", "value");

        ConfigSource testSource = new ConfigSource() {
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
                // Use a non‑default ordinal to ensure the source is taken into account
                return 275;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return the set of property names present in this source
                return data.keySet();
            }
        };

        // Build the SmallRyeConfig instance with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)   // use the current builder API
                .build();

        // Collect the property names returned by getPropertyNames()
        Set<String> names = new HashSet<>();
        for (String name : config.getPropertyNames()) {
            names.add(name);
        }

        // Verify that the expected property names are present
        assertThat(names, hasItems("my.prop", "another.prop"));

        // The iterable should not be empty and must contain at least the two entries we added
        assertTrue("Expected at least two property names", names.size() >= 2);
    }
}
