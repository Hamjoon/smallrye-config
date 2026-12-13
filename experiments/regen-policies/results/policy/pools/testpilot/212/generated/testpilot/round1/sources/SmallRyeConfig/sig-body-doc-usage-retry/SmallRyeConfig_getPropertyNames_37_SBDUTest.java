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

public class SmallRyeConfig_getPropertyNames_37_SBDUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple ConfigSource with two properties
        final Map<String, String> props = new HashMap<>();
        props.put("my.prop", "1234");
        props.put("other.prop", "value");

        ConfigSource source = new ConfigSource() {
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
                // default ordinal
                return 100;
            }

            // Added to satisfy the current ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Retrieve the property names
        Iterable<String> iterable = config.getPropertyNames();
        assertNotNull("Property names iterable must not be null", iterable);

        // Collect the names into a Set for easy assertions
        Set<String> names = new HashSet<>();
        for (String name : iterable) {
            names.add(name);
        }

        // Verify that both expected property names are present
        assertEquals("Exactly two property names should be reported", 2, names.size());
        assertTrue("Property name 'my.prop' should be present", names.contains("my.prop"));
        assertTrue("Property name 'other.prop' should be present", names.contains("other.prop"));
    }
}
