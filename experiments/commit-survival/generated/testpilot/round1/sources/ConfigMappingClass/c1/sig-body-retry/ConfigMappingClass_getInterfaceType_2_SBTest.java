package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingClass_getInterfaceType_2_SBTest {

    // A simple dummy interface to use as the mapping type
    interface DummyConfig {}

    @Test
    public void testGetInterfaceType() {
        // Directly instantiate the final ConfigMappingClass with the dummy interface class
        ConfigMappingClass mapping = new ConfigMappingClass(DummyConfig.class);

        // Verify that getInterfaceType returns exactly the class we supplied
        assertEquals(DummyConfig.class, mapping.getInterfaceType());
    }
}
