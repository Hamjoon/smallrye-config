package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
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
        // Create the ConfigMappingInterface instance using the package‑private constructor.
        // The constructor signature (as of SmallRye Config) is:
        // ConfigMappingInterface(Class<?> interfaceType,
        //                        ConfigMapping.NamingStrategy namingStrategy,
        //                        ConfigMapping configMapping,
        //                        ConfigMappingInterface parent,
        //                        ConfigMappingInterface root)
        ConfigMappingInterface cmi = new ConfigMappingInterface(
                SampleConfig.class,
                ConfigMapping.NamingStrategy.VERBATIM,
                null,   // no ConfigMapping annotation instance needed for this test
                null,   // no parent
                null    // no root (will default to itself)
        );

        // Verify that getInterfaceType returns the exact class we supplied.
        assertSame("The interface type returned should be the SampleConfig class",
                SampleConfig.class, cmi.getInterfaceType());
    }
}
