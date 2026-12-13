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

import static org.junit.Assert.*;

public class SmallRyeConfig_getPropertyNames_33_SUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple in‑memory ConfigSource with two properties
        final Map<String, String> props = new HashMap<>();
        props.put("my.prop", "1234");
        props.put("another.prop", "value");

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
                // Use a non‑default ordinal to ensure the source is taken into account
                return 275;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return an immutable view of the keys as required by the interface
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build a SmallRyeConfig that only contains our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)
                .build();

        // Exercise the method under test
        Iterable<String> propertyNames = config.getPropertyNames();

        // Verify the result is not null
        assertNotNull("getPropertyNames() must not return null", propertyNames);

        // Convert the Iterable to a Set for easier assertions
        Set<String> nameSet = new HashSet<>();
        for (String name : propertyNames) {
            nameSet.add(name);
        }

        // The set should contain exactly the keys we defined
        assertEquals("Unexpected number of property names", props.size(), nameSet.size());
        assertTrue("Missing property name: my.prop", nameSet.contains("my.prop"));
        assertTrue("Missing property name: another.prop", nameSet.contains("another.prop"));
    }
}
