package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getNames_18_SBTest {

    // A simple config‑mapping interface with no properties.
    @ConfigMapping(prefix = "empty")
    interface EmptyConfig {
    }

    @Test
    public void testGetNames() {
        // Build the ConfigMappingInterface metadata for the empty interface.
        // The correct factory method in the current SmallRye Config API is `of`.
        ConfigMappingInterface cfg = ConfigMappingInterface.of(EmptyConfig.class);

        // Invoke the method under test.
        Map<String, Map<String, Set<String>>> names = ConfigMappingInterface.getNames(cfg);

        // Because the interface declares no properties, the resulting map must be empty.
        assertTrue("The names map should be empty for a config mapping with no properties", names.isEmpty());
    }
}
