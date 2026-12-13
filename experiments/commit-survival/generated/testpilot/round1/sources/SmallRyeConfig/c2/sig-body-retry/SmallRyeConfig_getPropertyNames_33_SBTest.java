package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getPropertyNames_33_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple ConfigSource with known properties
        final Map<String, String> props = new HashMap<>();
        props.put("my.prop.one", "value1");
        props.put("my.prop.two", "value2");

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
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // Default ordinal for user‑provided sources
                return 100;
            }

            // SmallRye's ConfigSource requires this method
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the property names
        Iterable<String> namesIterable = config.getPropertyNames();
        assertNotNull("Iterable of property names must not be null", namesIterable);

        // Convert to a Set for easy assertions
        Set<String> names = new HashSet<>();
        for (String name : namesIterable) {
            names.add(name);
        }

        // Verify that both expected property names are present
        assertEquals("Exactly two property names should be returned", 2, names.size());
        assertTrue("Property name 'my.prop.one' should be present", names.contains("my.prop.one"));
        assertTrue("Property name 'my.prop.two' should be present", names.contains("my.prop.two"));
    }
}
