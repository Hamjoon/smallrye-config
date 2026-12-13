package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link ConfigMappingInterface#getProperties()}.
 */
public class ConfigMappingInterface_getProperties_4_STest {

    // A simple config‑mapping interface used for the test.
    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();

        int count();
    }

    @Test
    public void testGetProperties() {
        // Obtain the internal representation of the mapping interface.
        // The current SmallRye Config API provides a static {@code get} method
        // to obtain a {@link ConfigMappingInterface} instance for a mapping type.
        ConfigMappingInterface mapping = ConfigMappingInterface.get(MyConfig.class);

        // Retrieve the properties defined by the interface.
        Property[] properties = mapping.getProperties();

        // Basic sanity checks.
        assertNotNull("Properties array must not be null", properties);
        assertEquals("There should be exactly two properties", 2, properties.length);

        // Verify that the expected property names are present.
        Set<String> names = new HashSet<>();
        for (Property p : properties) {
            // The property name is the fully‑qualified key (prefix + method name).
            // In the current API the method is called {@code getKey()}.
            names.add(p.getKey());
        }

        assertTrue("Property 'my.name' should be present", names.contains("my.name"));
        assertTrue("Property 'my.count' should be present", names.contains("my.count"));
    }
}
