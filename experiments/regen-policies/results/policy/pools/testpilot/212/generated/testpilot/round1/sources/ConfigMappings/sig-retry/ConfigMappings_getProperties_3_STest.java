package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link ConfigMappings#getProperties(ConfigMappings.ConfigClass)}.
 */
public class ConfigMappings_getProperties_3_STest {

    // Simple config mapping used for the test
    @io.smallrye.config.ConfigMapping(prefix = "test")
    public interface TestConfig {
        @io.smallrye.config.WithDefault("default")
        String myprop();
    }

    @Test
    public void testGetProperties() {
        // Load the ConfigClass representation of the mapping interface.
        // The public API to obtain a ConfigClass is {@code ConfigMappings.getConfigClass}.
        ConfigMappings.ConfigClass configClass = ConfigMappings.getConfigClass(TestConfig.class);

        // Retrieve the properties map via the method under test.
        Map<String, ?> properties = ConfigMappings.getProperties(configClass);

        // Basic sanity checks.
        assertNotNull("The properties map must not be null", properties);
        assertThat("The map should contain exactly the expected property name",
                properties.keySet(), Matchers.containsInAnyOrder("myprop"));

        // Verify that the property entry is present and not null.
        Object prop = properties.get("myprop");
        assertNotNull("The Property object for 'myprop' must not be null", prop);
    }
}
