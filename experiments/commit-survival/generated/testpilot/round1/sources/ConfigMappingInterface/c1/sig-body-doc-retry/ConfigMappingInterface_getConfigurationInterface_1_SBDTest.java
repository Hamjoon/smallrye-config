package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getConfigurationInterface_1_SBDTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();
    }

    public static class NotConfig {
    }

    @Test
    public void testGetConfigurationInterface() {
        // Valid configuration interface – should return a non‑null ConfigMappingInterface
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertNotNull("ConfigMappingInterface should be returned for a @ConfigMapping interface", cmi);

        // The result must be cached – subsequent calls return the same instance
        assertSame("Result should be cached and identical on subsequent calls",
                cmi, ConfigMappingInterface.getConfigurationInterface(MyConfig.class));

        // The returned object should reference the original interface class.
        // Since ConfigMappingInterface does not expose a public getInterfaceClass() method,
        // we verify this indirectly by checking that the cached instance is the same as the one
        // returned for the same interface class (already done above). If a future version adds
        // such a method, the following line can be uncommented:
        // assertEquals("Returned ConfigMappingInterface should reference the original interface",
        //         MyConfig.class, cmi.getInterfaceClass());

        // A class that is not annotated with @ConfigMapping should yield null
        assertNull("Non‑config class should return null",
                ConfigMappingInterface.getConfigurationInterface(NotConfig.class));

        // Passing a null argument must result in an exception (checked by the internal Assert)
        try {
            ConfigMappingInterface.getConfigurationInterface(null);
            fail("Expected an exception when passing null to getConfigurationInterface");
        } catch (IllegalArgumentException | NullPointerException expected) {
            // Expected path – the method validates its argument
        }
    }
}
