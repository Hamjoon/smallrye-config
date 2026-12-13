package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getNames_6_SDTest {

    // A very small config mapping used only for the test
    @ConfigMapping(prefix = "test")
    interface TestConfig {
        String value();
    }

    @Test
    public void testGetNames() {
        // Build a ConfigMapping that contains the TestConfig interface
        ConfigMapping configMapping = ConfigMapping.builder()
                .addMapping(TestConfig.class)
                .build();

        // Retrieve the ConfigMappingInterface representation for TestConfig
        ConfigMappingInterface cmi = configMapping.getMappingInterface(TestConfig.class);
        assertNotNull("ConfigMappingInterface should not be null", cmi);

        // Invoke the method under test
        Map<String, Map<String, Set<String>>> names = cmi.getNames();

        // Basic sanity checks – the map must be non‑null and contain at least one entry
        assertNotNull("Resulting map must not be null", names);
        assertFalse("Resulting map must contain at least one entry", names.isEmpty());

        // The outer map key is the prefix defined on the @ConfigMapping annotation
        assertTrue("Outer map must contain the defined prefix", names.containsKey("test"));

        // The inner map should contain the property name derived from the method name
        Map<String, Set<String>> inner = names.get("test");
        assertNotNull("Inner map for prefix 'test' must not be null", inner);
        assertFalse("Inner map for prefix 'test' must not be empty", inner.isEmpty());
        assertTrue("Inner map must contain the property name 'value'", inner.containsKey("value"));

        // Finally, the set of fully qualified property names must contain the expected name
        Set<String> fullNames = inner.get("value");
        assertNotNull("Set of full property names must not be null", fullNames);
        assertTrue("Full property names must contain 'test.value'", fullNames.contains("test.value"));
    }
}
