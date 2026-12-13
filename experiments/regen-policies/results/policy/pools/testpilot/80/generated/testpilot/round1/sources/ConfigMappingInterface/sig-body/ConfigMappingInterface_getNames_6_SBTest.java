package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getNames_6_SBTest {

    @Test
    public void testGetNames() {
        // Create a minimal anonymous implementation of ConfigMappingInterface.
        // No @ConfigMapping annotation is present, so the expected result is an empty map.
        ConfigMappingInterface mapping = new ConfigMappingInterface() {
            // No additional methods – this is a plain implementation.
        };

        // Invoke the default method which delegates to the static helper.
        Map<String, Map<String, Set<String>>> names = mapping.getNames();

        // The result must never be null.
        assertNotNull("The returned map must not be null", names);
        // For a mapping without any @ConfigMapping metadata the map should be empty.
        assertTrue("The returned map should be empty for a plain implementation", names.isEmpty());
    }
}
