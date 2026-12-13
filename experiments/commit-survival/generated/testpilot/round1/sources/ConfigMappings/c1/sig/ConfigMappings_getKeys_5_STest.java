package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;

/**
 * Tests for {@link ConfigMappings#getKeys(ConfigMappings.ConfigClassWithPrefix)}.
 */
public class ConfigMappings_getKeys_5_STest {

    // Simple configuration mapping used for the test
    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();

        int count();
    }

    @Test
    public void testGetKeys() {
        // Build a minimal SmallRyeConfig (no actual sources are required for this test)
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // Load the mapping interface
        ConfigMappingLoader loader = ConfigMappingLoader.builder(config)
                .addMapping(MyConfig.class)
                .build();

        ConfigMapping mapping = loader.getMapping(MyConfig.class);

        // Create the ConfigClassWithPrefix wrapper expected by ConfigMappings#getKeys
        ConfigMappings.ConfigClassWithPrefix classWithPrefix =
                new ConfigMappings.ConfigClassWithPrefix(mapping.getConfigClass(), mapping.getPrefix());

        // Invoke the method under test
        Set<String> keys = ConfigMappings.getKeys(classWithPrefix);

        // Verify that the expected fully‑qualified keys are present
        assertThat(keys, Matchers.containsInAnyOrder("my.name", "my.count"));
    }
}
