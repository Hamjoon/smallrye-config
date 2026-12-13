package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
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
        // Load the ConfigClass representation of the mapping interface
        ConfigMappings.ConfigClass configClass = ConfigMappingLoader.getConfigClass(TestConfig.class);

        // Retrieve the properties map via the method under test
        Map<String, ConfigMappings.Property> properties = ConfigMappings.getProperties(configClass);

        // Basic sanity checks
        assertNotNull("The properties map must not be null", properties);
        assertThat("The map should contain exactly the expected property name",
                properties.keySet(), Matchers.containsInAnyOrder("myprop"));

        // Verify that the Property instance is not null and is of the expected type
        ConfigMappings.Property prop = properties.get("myprop");
        assertNotNull("The Property object for 'myprop' must not be null", prop);
        assertTrue("The Property should be an instance of ConfigMappings.Property",
                prop instanceof ConfigMappings.Property);
    }
}
