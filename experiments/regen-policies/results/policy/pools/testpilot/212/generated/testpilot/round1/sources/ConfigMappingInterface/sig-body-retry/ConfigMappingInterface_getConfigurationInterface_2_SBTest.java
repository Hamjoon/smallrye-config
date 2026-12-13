package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getConfigurationInterface_2_SBTest {

    // A simple configuration mapping interface used for the test
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();
    }

    @Test
    public void testGetConfigurationInterface() {
        // -----------------------------------------------------------------
        // Positive case: a valid configuration interface should return a
        // non‑null ConfigMappingInterface whose configuration interface is the
        // original class.
        // -----------------------------------------------------------------
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertNotNull("ConfigMappingInterface should not be null for a valid interface", cmi);
        assertEquals("Returned ConfigMappingInterface should refer to the original interface",
                MyConfig.class, cmi.getConfigurationInterface());

        // -----------------------------------------------------------------
        // Negative case: passing a null argument must result in an
        // IllegalArgumentException (the implementation uses
        // Assert.checkNotNullParam which throws this exception type).
        // -----------------------------------------------------------------
        try {
            ConfigMappingInterface.getConfigurationInterface(null);
            fail("Expected IllegalArgumentException when interfaceType is null");
        } catch (IllegalArgumentException expected) {
            // Expected path – optionally verify the message contains the parameter name
            assertTrue("Exception message should mention 'interfaceType'",
                    expected.getMessage().contains("interfaceType"));
        }
    }
}
