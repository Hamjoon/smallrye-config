package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getPropertyNames_37_SDUTest {

    @Test
    public void testGetPropertyNames() {
        // Create a simple ConfigSource with two properties
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.prop", "1234");
                props.put("another.prop", "value");
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over default sources
                return 500;
            }

            // Newer versions of the ConfigSource API require this method
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build a SmallRyeConfig that only contains our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                // 'withSources' is the current API for adding a single ConfigSource
                .withSources(testSource)
                .build();

        // Retrieve the property names
        Iterable<String> iterableNames = config.getPropertyNames();
        assertNotNull("getPropertyNames() must not return null", iterableNames);

        // Convert to a Set for easier assertions
        Set<String> nameSet = new HashSet<>();
        iterableNames.forEach(nameSet::add);

        // Verify that both expected property names are present
        assertThat(nameSet, hasItems("my.prop", "another.prop"));

        // Additionally, ensure that the set contains at least the two we added
        assertTrue("Expected at least two property names", nameSet.size() >= 2);
    }
}
