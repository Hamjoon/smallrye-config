package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- correct import
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.*;

public class SmallRyeConfig_getPropertyNames_33_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Create a custom ConfigSource that supplies two properties
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();
            {
                props.put("my.prop", "1234");
                props.put("another.prop", "value");
            }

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
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                // Ensure it is consulted before any default sources
                return 500;
            }
        };

        // Build a SmallRyeConfig instance that only uses our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withDefaultSources(false)   // disable built‑in sources
                .withSources(testSource)      // add our custom source
                .build();

        // Retrieve the property names from the config
        Iterable<String> iterableNames = config.getPropertyNames();

        // Convert the Iterable to a Set for easy comparison
        Set<String> actualNames = new HashSet<>();
        iterableNames.forEach(actualNames::add);

        // Expected property names
        Set<String> expectedNames = new HashSet<>(Arrays.asList("my.prop", "another.prop"));

        // Verify that the config reports exactly the two property names we supplied
        assertEquals("Property names returned by SmallRyeConfig#getPropertyNames() do not match expected set",
                expectedNames, actualNames);
    }
}
