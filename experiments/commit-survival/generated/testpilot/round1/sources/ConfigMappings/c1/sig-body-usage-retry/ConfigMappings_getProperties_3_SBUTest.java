package io.smallrye.config;

import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SBUTest {

    // Simple config mapping used for the test
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String hello();
    }

    @Test
    public void testGetProperties() {
        // Mock the ConfigClassWithPrefix that is passed to ConfigMappings#getProperties
        ConfigClassWithPrefix configClass = Mockito.mock(ConfigClassWithPrefix.class);
        // getKlass() returns a raw Class<?>, so we need to cast the return value
        Mockito.when(configClass.getKlass()).thenReturn((Class<?>) MyConfig.class);
        Mockito.when(configClass.getPrefix()).thenReturn("my");

        // Call the method under test
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);

        // Basic sanity checks
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain entry for MyConfig.class", result.containsKey(MyConfig.class));

        // The second‑level map groups properties by the resolved path (root group)
        Map<String, Map<String, Property>> byPath = result.get(MyConfig.class);
        assertNotNull("Second‑level map must not be null", byPath);
        // The root key is either the prefix itself ("my") or the empty string if the
        // implementation treats the root specially. Accept either.
        String rootKey = byPath.containsKey("my") ? "my" : "";
        assertTrue("Root key must be present", byPath.containsKey(rootKey));

        // The third‑level map contains the leaf properties
        Map<String, Property> leafProperties = byPath.get(rootKey);
        assertNotNull("Leaf properties map must not be null", leafProperties);
        assertTrue("Leaf properties must contain 'hello'", leafProperties.containsKey("hello"));
    }
}
