package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingClass_getInterfaceType_2_SBTest {

    // A simple interface used only for this test
    private interface DummyConfig {}

    @Test
    public void testGetInterfaceType() {
        // Create the ConfigMappingClass instance with the dummy interface
        ConfigMappingClass mapping = new ConfigMappingClass(DummyConfig.class);
        // Verify that getInterfaceType returns exactly the class we passed in
        assertEquals("The interface type should be the class provided to the constructor",
                DummyConfig.class, mapping.getInterfaceType());
    }
}
