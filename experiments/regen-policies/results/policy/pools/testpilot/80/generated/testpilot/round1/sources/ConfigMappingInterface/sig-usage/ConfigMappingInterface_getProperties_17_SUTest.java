package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Test for {@link ConfigMappingInterface#getProperties(ConfigMappingInterface)}.
 */
public class ConfigMappingInterface_getProperties_17_SUTest {

    // A minimal config‑mapping interface used only for the test.
    @ConfigMapping(prefix = "test")
    interface TestConfig extends ConfigMappingInterface {
        String hello();

        int number();
    }

    @Test
    public void testGetProperties() {
        // Create a mock of the config‑mapping interface – the mock also implements ConfigMappingInterface.
        TestConfig config = Mockito.mock(TestConfig.class);

        // Invoke the static method under test.
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> result =
                ConfigMappingInterface.getProperties(config);

        // Basic sanity checks – the method must not return null and must contain an entry for the interface.
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain the TestConfig class as a key", result.containsKey(TestConfig.class));

        // The inner map should contain entries for each property method defined in the interface.
        Map<String, Map<String, ConfigMappingInterface.Property>> propertiesByName = result.get(TestConfig.class);
        assertNotNull("Inner map for TestConfig must not be null", propertiesByName);
        assertTrue("Property 'hello' must be present", propertiesByName.containsKey("hello"));
        assertTrue("Property 'number' must be present", propertiesByName.containsKey("number"));
    }
}
