package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.inject.WithDefault;
import org.junit.Test;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappings_getDefaults_6_SBTest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        @WithDefault("42")
        int number();

        @WithDefault("hello")
        String greeting();
    }

    @Test
    public void testGetDefaults() {
        // Build the ConfigClassWithPrefix instance for the mapping interface
        ConfigMappings.ConfigClassWithPrefix configClass = new ConfigMappings.ConfigClassWithPrefix(
                MyConfig.class, "my");

        // Invoke the method under test
        Map<String, String> defaults = ConfigMappings.getDefaults(configClass);

        // Verify that defaults contain the expected entries
        assertThat(defaults, aMapWithSize(2));
        assertThat(defaults, hasEntry("my.number", "42"));
        assertThat(defaults, hasEntry("my.greeting", "hello"));
    }
}
