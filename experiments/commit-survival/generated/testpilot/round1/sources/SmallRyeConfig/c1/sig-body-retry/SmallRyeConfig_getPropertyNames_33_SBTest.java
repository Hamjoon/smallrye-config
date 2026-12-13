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

public class SmallRyeConfig_getPropertyNames_33_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Create a simple ConfigSource with a known set of properties
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props;

            {
                Map<String, String> m = new HashMap<>();
                m.put("my.prop.one", "value1");
                m.put("my.prop.two", "value2");
                props = Collections.unmodifiableMap(m);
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
                // Ensure it is considered (default ordinal is 100)
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build a SmallRyeConfig instance that only contains our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)   // use the correct builder method
                .build();

        // Retrieve the property names from the config
        Iterable<String> iterableNames = config.getPropertyNames();

        // Convert to a Set for easy assertions
        Set<String> nameSet = new HashSet<>();
        iterableNames.forEach(nameSet::add);

        // Verify that both expected property names are present
        assertTrue("Property name 'my.prop.one' should be present", nameSet.contains("my.prop.one"));
        assertTrue("Property name 'my.prop.two' should be present", nameSet.contains("my.prop.two"));

        // Also verify that no unexpected property names are present (size should be exactly 2)
        assertEquals("Exactly two property names should be returned", 2, nameSet.size());
    }
}
