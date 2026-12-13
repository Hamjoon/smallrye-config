package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingClass_getInterfaceType_2_SBTest {

    // A simple config‑mapping interface that satisfies the requirements of ConfigMappingClass
    @ConfigMapping(prefix = "dummy")
    private static interface DummyConfig {
        // No methods are needed for this test – we only care about the interface type itself
    }

    @Test
    public void testGetInterfaceType() {
        // Create the ConfigMappingClass instance with the dummy interface
        ConfigMappingClass mapping = new ConfigMappingClass(DummyConfig.class);
        // Verify that getInterfaceType returns exactly the class we passed in
        assertEquals("The interface type should be the class provided to the constructor",
                DummyConfig.class, mapping.getInterfaceType());
    }
}
