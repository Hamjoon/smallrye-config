package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingBuilderFactory; // <-- fixed import
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_4_SUTest {

    // A simple config‑mapping interface used only for this test
    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();

        int count();
    }

    @Test
    public void testGetProperties() {
        // Build a ConfigMapping for the test interface using the correct builder factory
        ConfigMapping configMapping = ConfigMappingBuilderFactory.builder()
                .addInterface(MyConfig.class)
                .build();

        // The generated implementation also implements ConfigMappingInterface
        ConfigMappingInterface cmi = (ConfigMappingInterface) configMapping;

        // Invoke the method under test
        ConfigMappingInterface.Property[] properties = cmi.getProperties();

        // Basic sanity checks
        assertNotNull("Properties array must not be null", properties);
        assertEquals("There should be exactly two properties", 2, properties.length);

        // Verify that the property names match the expected naming strategy (default kebab‑case)
        Set<String> names = new HashSet<>();
        for (ConfigMappingInterface.Property p : properties) {
            assertNotNull("Property name must not be null", p.getName());
            names.add(p.getName());
        }

        assertTrue("Property 'my.name' should be present", names.contains("my.name"));
        assertTrue("Property 'my.count' should be present", names.contains("my.count"));
    }
}
