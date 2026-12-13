package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingLoader.ConfigClass;
import io.smallrye.config.ConfigProperties;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigValidationException;

import java.util.Collections;
import java.util.Set;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_registerConfigProperties_2_SDTest {

    @ConfigProperties(prefix = "my")
    public interface MyConfig {
        @Property
        String name();
    }

    @Test
    public void testRegisterConfigProperties() throws Exception {
        // Prepare a system property that the mapping will read
        String original = System.getProperty("my.name");
        System.setProperty("my.name", "test-value");

        try {
            // Build a SmallRyeConfig instance without any mappings
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // include system properties
                    .addDiscoveredSources()
                    .build();

            // Load the ConfigClass representation for the mapping interface
            ConfigMappingLoader loader = new ConfigMappingLoader();
            ConfigClass configClass = loader.loadConfigClass(MyConfig.class);

            // Register the mapping with the config instance
            Set<ConfigClass> toRegister = Collections.singleton(configClass);
            ConfigMappings.registerConfigProperties(config, toRegister);

            // Retrieve the mapping and verify it works
            MyConfig mapping = config.getConfigMapping(MyConfig.class);
            assertNotNull("Mapping should have been registered", mapping);
            assertEquals("test-value", mapping.name());
        } finally {
            // Restore original system property value
            if (original != null) {
                System.setProperty("my.name", original);
            } else {
                System.clearProperty("my.name");
            }
        }
    }
}
