package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMappingLoader.ConfigClass;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappings#getProperties(ConfigClass)}.
 */
public class ConfigMappings_getProperties_3_SBDUTest {

    // Simple mapping interface used for the test
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        int count();
    }

    @Test
    public void testGetProperties() {
        // Mock a ConfigClass that points to the mapping interface above
        ConfigClass configClass = Mockito.mock(ConfigClass.class);
        Mockito.when(configClass.getType()).thenReturn(MyConfig.class);
        Mockito.when(configClass.getPrefix()).thenReturn("my");

        // Invoke the method under test
        Map<String, Property> properties = ConfigMappings.getProperties(configClass);

        // Verify that the map contains the expected prefixed property keys
        assertNotNull("Returned map must not be null", properties);
        assertThat("Map should contain exactly two entries", properties.keySet(), hasSize(2));
        assertThat(properties.keySet(), containsInAnyOrder("my.name", "my.count"));

        // Verify that each entry holds a non‑null Property instance
        for (String key : properties.keySet()) {
            Property prop = properties.get(key);
            assertNotNull("Property for key '" + key + "' must not be null", prop);
        }
    }
}
