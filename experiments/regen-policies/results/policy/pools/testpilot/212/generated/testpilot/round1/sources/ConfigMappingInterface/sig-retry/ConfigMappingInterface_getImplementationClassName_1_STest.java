package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getImplementationClassName_1_STest {

    // A simple config‑mapping interface used only for the test.
    @ConfigMapping
    interface DummyConfig {
        // No methods are required for this test.
    }

    @Test
    public void testGetImplementationClassName() {
        // The implementation class name is expected to be the fully‑qualified interface name
        // followed by the suffix "$$CMImpl" (the naming convention used by SmallRye Config).
        String expected = DummyConfig.class.getName() + "$$CMImpl";
        String actual = ConfigMappingInterface.getImplementationClassName(DummyConfig.class);
        assertEquals("Implementation class name should be interface name + \"$$CMImpl\"",
                expected, actual);
    }
}
