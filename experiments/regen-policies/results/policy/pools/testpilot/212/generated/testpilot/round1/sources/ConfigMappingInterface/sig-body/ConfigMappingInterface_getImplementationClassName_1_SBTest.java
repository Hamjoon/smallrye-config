package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getImplementationClassName_1_SBTest {

    // A simple class to use as input for the method under test
    static class DummyConfig {}

    @Test
    public void testGetImplementationClassName() {
        // Act
        String implName = ConfigMappingInterface.getImplementationClassName(DummyConfig.class);

        // Expected name is the fully‑qualified class name plus the $$CMImpl suffix
        String expected = DummyConfig.class.getName() + "$$CMImpl";

        // Assert
        assertEquals("Implementation class name should be the original name plus $$CMImpl suffix",
                expected, implName);
    }
}
