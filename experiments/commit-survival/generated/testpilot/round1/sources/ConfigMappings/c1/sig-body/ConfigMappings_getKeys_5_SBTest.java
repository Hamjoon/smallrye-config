package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappings#getKeys(ConfigMappings.ConfigClassWithPrefix)}.
 */
public class ConfigMappings_getKeys_5_SBTest {

    // Simple config mapping interface used for the test
    @ConfigMapping(prefix = "my.prefix")
    interface MyConfig {
        String name();

        @WithDefault("42")
        int count();
    }

    @Test
    public void testGetKeys() {
        // Build the ConfigClassWithPrefix instance for the mapping interface
        ConfigMappings.ConfigClassWithPrefix configClass = new ConfigMappings.ConfigClassWithPrefix(
                MyConfig.class, "my.prefix");

        // Invoke the method under test
        Set<String> keys = ConfigMappings.getKeys(configClass);

        // Verify that the expected property keys are present
        assertNotNull("Returned key set must not be null", keys);
        assertThat("Key set should contain the expected property names",
                keys,
                Matchers.containsInAnyOrder("my.prefix.name", "my.prefix.count"));
    }
}
