package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getMappings_30_SBTest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();
    }

    @Test
    public void testGetMappings() {
        // Build a SmallRyeConfig that includes a config mapping
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addMapping(MyConfig.class)
                .build();

        // Retrieve the mappings
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();

        // The outer map must contain the mapping class
        assertTrue("Mappings should contain MyConfig class", mappings.containsKey(MyConfig.class));

        // The inner map for MyConfig must be present and contain the prefix used in the mapping
        Map<String, ConfigMappingObject> inner = mappings.get(MyConfig.class);
        assertNotNull("Inner mapping map for MyConfig should not be null", inner);
        assertTrue("Inner mapping should contain the prefix 'my'", inner.containsKey("my"));

        // The ConfigMappingObject associated with the prefix should be non‑null
        ConfigMappingObject mappingObject = inner.get("my");
        assertNotNull("ConfigMappingObject for prefix 'my' should not be null", mappingObject);
    }
}
