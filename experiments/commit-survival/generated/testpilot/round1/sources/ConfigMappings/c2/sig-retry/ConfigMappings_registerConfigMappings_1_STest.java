package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.WithDefault;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_registerConfigMappings_1_STest {

    @ConfigMapping(prefix = "my")
    public interface DummyConfig {
        @WithDefault("test") // provide a default so the property is not required
        String name();
    }

    @Test
    public void testRegisterConfigMappings() {
        // Build a real SmallRyeConfig instance (no external sources needed for this test)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()          // include the default property sources
                .addDiscoveredSources()      // include any discovered sources
                .build();

        // Prepare the set of ConfigClassWithPrefix that the method expects
        Set<ConfigMappings.ConfigClassWithPrefix> configClasses = new HashSet<>();
        configClasses.add(new ConfigMappings.ConfigClassWithPrefix(DummyConfig.class, "my"));

        // Invoke the method under test – it should complete without throwing
        ConfigMappings.registerConfigMappings(config, configClasses);

        // Verify that the mapping is now available from the config instance
        DummyConfig dummy = config.getConfigMapping(DummyConfig.class);
        assertNotNull("The DummyConfig mapping should be registered and retrievable", dummy);
        // Additionally verify that the default value is returned
        assertEquals("test", dummy.name());
    }
}
