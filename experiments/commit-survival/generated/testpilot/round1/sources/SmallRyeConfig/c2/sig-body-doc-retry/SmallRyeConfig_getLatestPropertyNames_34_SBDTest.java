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

public class SmallRyeConfig_getLatestPropertyNames_34_SBDTest {

    @Test
    public void testGetLatestPropertyNames() {
        // Prepare a simple map‑backed ConfigSource
        final Map<String, String> props = new HashMap<>();
        props.put("app.name", "demo");
        props.put("app.version", "1.0.0");

        ConfigSource testSource = new ConfigSource() {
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // High enough to be considered
                return 300;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return the set of property names this source provides
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the latest property names
        Iterable<String> latestNames = config.getLatestPropertyNames();

        // Convert to a Set for easy assertions
        Set<String> nameSet = new HashSet<>();
        for (String name : latestNames) {
            nameSet.add(name);
        }

        // Verify that all expected keys are present and no extra keys are reported
        assertEquals("Unexpected number of property names", props.size(), nameSet.size());
        assertTrue("Missing property 'app.name'", nameSet.contains("app.name"));
        assertTrue("Missing property 'app.version'", nameSet.contains("app.version"));
    }
}
