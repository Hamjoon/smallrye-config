package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;

import java.util.Collections;
import java.util.Set;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_registerConfigProperties_2_SDTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();
    }

    @Test
    public void testRegisterConfigProperties() {
        // Prepare a system property that the mapping will read
        String original = System.getProperty("my.name");
        System.setProperty("my.name", "test-value");

        try {
            // Build a SmallRyeConfig instance without any mappings
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // include system properties
                    .addDiscoveredSources()
                    .build();

            // Register the mapping with the config instance
            Set<Class<?>> toRegister = Collections.singleton(MyConfig.class);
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
