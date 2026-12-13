package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingObject;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getMappings_31_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String value();
    }

    @Test
    public void testGetMappings() {
        // Create a simple ConfigSource that provides a single property for the mapping
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.value", "test");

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
                return 100;
            }

            // Required by the ConfigSource interface in newer MP Config versions
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Force the mapping to be created (some SmallRyeConfig versions populate the
        // internal mappings lazily)
        config.getMapping(MyConfig.class);

        // Retrieve the mappings
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();

        // Verify that the mapping for MyConfig is present
        assertNotNull("Mappings should not be null", mappings);
        assertTrue("Mappings should contain MyConfig class", mappings.containsKey(MyConfig.class));

        // Verify the inner map for the prefix "my"
        Map<String, ConfigMappingObject> inner = mappings.get(MyConfig.class);
        assertNotNull("Inner mapping map should not be null", inner);
        assertTrue("Inner mapping should contain the prefix 'my'", inner.containsKey("my"));
    }
}
