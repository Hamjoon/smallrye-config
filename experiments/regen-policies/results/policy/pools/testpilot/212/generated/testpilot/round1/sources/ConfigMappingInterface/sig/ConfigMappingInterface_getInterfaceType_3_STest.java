package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getInterfaceType_3_STest {

    @Test
    public void testGetInterfaceType() {
        // A simple config‑mapping interface used only for this test
        @ConfigMapping(prefix = "test")
        interface TestConfig {
            String value();
        }

        // Build the ConfigMappingInterface representation for the test interface
        ConfigMappingInterface mapping = ConfigMappingInterface.of(TestConfig.class);

        // Verify that getInterfaceType() returns the original interface class
        assertEquals(TestConfig.class, mapping.getInterfaceType());
    }
}
