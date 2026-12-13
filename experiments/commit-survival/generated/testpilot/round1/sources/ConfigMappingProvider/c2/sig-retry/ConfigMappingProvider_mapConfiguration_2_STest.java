package io.smallrye.config;

import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.MapConfigSource;          // <-- fixed import
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingProvider_mapConfiguration_2_STest {

    @Test
    public void testMapConfiguration() {
        // Build a minimal SmallRyeConfig containing a property that matches the prefix
        // used by ConfigMappings.ConfigClassWithPrefix (the prefix is "my").
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test-source",
                        Collections.singletonMap("my.prop", "someValue")))
                .build();

        // Create the provider and invoke the method under test
        ConfigMappingProvider provider = new ConfigMappingProvider();
        Map<Class<?>, Map<String, ConfigMappingProvider.ConfigMappingObject>> result =
                provider.mapConfiguration(config);

        // Basic sanity checks
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain the ConfigClassWithPrefix key",
                result.containsKey(ConfigMappings.ConfigClassWithPrefix.class));

        // The inner map should contain at least one entry (the mapping for the prefix)
        Map<String, ConfigMappingProvider.ConfigMappingObject> innerMap =
                result.get(ConfigMappings.ConfigClassWithPrefix.class);
        assertNotNull("Inner map for ConfigClassWithPrefix must not be null", innerMap);
        assertFalse("Inner map for ConfigClassWithPrefix must not be empty", innerMap.isEmpty());

        // Verify that the mapping object holds the expected prefix
        ConfigMappingProvider.ConfigMappingObject mappingObject = innerMap.get("my");
        assertNotNull("Mapping object for prefix 'my' must exist", mappingObject);
        assertEquals("Mapping object must have the correct prefix", "my", mappingObject.getPrefix());
    }
}
