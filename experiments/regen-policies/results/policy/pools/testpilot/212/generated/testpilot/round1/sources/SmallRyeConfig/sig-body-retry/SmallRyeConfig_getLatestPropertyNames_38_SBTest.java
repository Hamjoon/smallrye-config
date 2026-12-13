package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.Assert.assertEquals;

public class SmallRyeConfig_getLatestPropertyNames_38_SBTest {

    @Test
    public void testGetLatestPropertyNames() {
        // Prepare a deterministic ConfigSource with known property names
        Map<String, String> props = new HashMap<>();
        props.put("app.foo", "123");
        props.put("app.bar", "456");

        ConfigSource testSource = new ConfigSource() {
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
                // High ordinal to ensure it is considered
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return an immutable view of the property names
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the latest property names
        Iterable<String> latestNames = config.getLatestPropertyNames();

        // Collect the names into a Set for easy assertions
        Set<String> nameSet = new HashSet<>();
        for (String name : latestNames) {
            nameSet.add(name);
        }

        // Verify that the iterable contains exactly the keys we defined
        assertEquals("Unexpected number of property names", props.size(), nameSet.size());
        assertThat("Property names do not match expected values",
                nameSet, containsInAnyOrder("app.foo", "app.bar"));
    }
}
