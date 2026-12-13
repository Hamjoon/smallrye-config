package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.inject.WithDefault;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappings_getDefaults_6_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        @WithDefault("42")
        int number();

        @WithDefault("hello")
        String text();
    }

    @Test
    public void testGetDefaults() {
        // Obtain the ConfigClassWithPrefix for the mapping interface
        ConfigClassWithPrefix classWithPrefix = ConfigMappings.getConfigClassWithPrefix(MyConfig.class);
        assertNotNull("ConfigClassWithPrefix should not be null", classWithPrefix);

        // Retrieve the defaults map
        Map<String, String> defaults = ConfigMappings.getDefaults(classWithPrefix);
        assertNotNull("Defaults map should not be null", defaults);

        // Verify that the map contains the expected default entries with the correct prefix
        assertThat(defaults, hasEntry("my.number", "42"));
        assertThat(defaults, hasEntry("my.text", "hello"));

        // The map should contain exactly the two entries we defined
        assertEquals("Map should contain exactly 2 entries", 2, defaults.size());
    }
}
