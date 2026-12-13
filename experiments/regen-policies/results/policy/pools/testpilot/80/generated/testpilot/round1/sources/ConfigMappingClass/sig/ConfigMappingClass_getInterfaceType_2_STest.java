package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingClass_getInterfaceType_2_STest {

    // A simple dummy configuration interface for testing purposes
    interface DummyConfig {
        String value();
    }

    @Test
    public void testGetInterfaceType() {
        // Create a ConfigMappingClass instance for the dummy interface
        ConfigMappingClass mappingClass = new ConfigMappingClass(DummyConfig.class);

        // Retrieve the interface type via the method under test
        Class<?> interfaceType = mappingClass.getInterfaceType();

        // Verify that the returned type matches the one we supplied
        assertSame("The interface type returned should be the same as the one supplied to the constructor",
                DummyConfig.class, interfaceType);
    }
}
