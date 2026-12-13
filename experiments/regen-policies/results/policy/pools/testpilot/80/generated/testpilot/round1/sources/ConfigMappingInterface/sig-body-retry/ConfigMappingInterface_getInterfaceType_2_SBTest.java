package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getInterfaceType_2_SBTest {

    // A simple config‑mapping interface used for the test
    @ConfigMapping(prefix = "sample")
    interface SampleConfig {
        String name();
    }

    @Test
    public void testGetInterfaceType() {
        // The constructor of ConfigMappingInterface (package‑private) expects:
        //   ConfigMappingInterface(Class<?> interfaceType,
        //                          ConfigMappingInterface[] parentInterfaces,
        //                          ConfigMappingInterface.Property[] properties)
        // For this test we only need a valid instance, so we pass empty arrays for the
        // parent interfaces and the properties.
        ConfigMappingInterface cmi = new ConfigMappingInterface(
                SampleConfig.class,
                new ConfigMappingInterface[0],               // no parent interfaces
                new ConfigMappingInterface.Property[0]       // no properties
        );

        // Verify that getInterfaceType returns the exact class we supplied.
        assertSame(
                "The interface type returned should be the SampleConfig class",
                SampleConfig.class,
                cmi.getInterfaceType()
        );
    }
}
