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

public class SmallRyeConfig_getPropertyNames_34_SBDUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple map‑backed ConfigSource
        final Map<String, String> data = new HashMap<>();
        data.put("my.prop", "1234");
        data.put("another.prop", "value");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(data);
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
                // any ordinal > 0
                return 100;
            }

            // Added to satisfy the ConfigSource contract in newer MP Config versions
            @Override
            public Set<String> getPropertyNames() {
                return data.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Retrieve the property names
        Iterable<String> iterable = config.getPropertyNames();

        // Convert to a Set for easy assertions
        Set<String> names = new HashSet<>();
        for (String name : iterable) {
            names.add(name);
        }

        // Verify that all expected property names are present
        assertEquals("Unexpected number of property names", 2, names.size());
        assertTrue("Missing property name: my.prop", names.contains("my.prop"));
        assertTrue("Missing property name: another.prop", names.contains("another.prop"));
    }
}
