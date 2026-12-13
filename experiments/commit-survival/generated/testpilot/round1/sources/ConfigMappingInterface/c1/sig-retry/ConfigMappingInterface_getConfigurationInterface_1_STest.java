package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getConfigurationInterface_1_STest {

    // A valid configuration mapping interface
    @ConfigMapping(prefix = "my")
    public static interface MyConfig {
        // No methods needed for this test
    }

    // An interface that is NOT a configuration mapping
    public static interface NotConfig {
        // No methods needed
    }

    @Test
    public void testGetConfigurationInterface() {
        // Valid case: the interface is annotated with @ConfigMapping
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertNotNull("ConfigMappingInterface should not be null for a valid mapping interface", cmi);
        assertEquals("Returned ConfigMappingInterface should reference the original interface type",
                MyConfig.class, cmi.getInterfaceType());

        // Invalid case: the interface is not annotated with @ConfigMapping
        ConfigMappingInterface cmiInvalid = ConfigMappingInterface.getConfigurationInterface(NotConfig.class);
        assertNull("ConfigMappingInterface should be null for a non‑@ConfigMapping interface", cmiInvalid);
    }
}
