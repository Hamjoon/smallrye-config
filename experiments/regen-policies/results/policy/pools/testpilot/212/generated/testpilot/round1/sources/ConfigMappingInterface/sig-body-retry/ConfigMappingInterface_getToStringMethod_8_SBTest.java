package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Test that {@link ConfigMappingInterface#getToStringMethod()} returns the value
 * defined by the {@link ConfigMapping#toStringMethod()} attribute on the
 * configuration mapping interface.
 */
public class ConfigMappingInterface_getToStringMethod_8_SBTest {

    /**
     * A minimal configuration‑mapping interface used only for the test.
     * The {@code toStringMethod} attribute is explicitly set to {@code DEFAULT}
     * so that we can verify the getter on {@link ConfigMappingInterface}.
     */
    @ConfigMapping(toStringMethod = ConfigMappingInterface.ToStringMethod.DEFAULT)
    interface DummyConfig {
        // No methods – the interface is only a carrier for the annotation.
    }

    @Test
    public void testGetToStringMethod() {
        // Expected value as defined by the annotation on DummyConfig
        ConfigMappingInterface.ToStringMethod expected = ConfigMappingInterface.ToStringMethod.DEFAULT;

        // Build a ConfigMappingInterface instance using the constructor that the
        // library exposes (Class<?>, ConfigMappingInterface[], Property[]).
        ConfigMappingInterface cmi = new ConfigMappingInterface(
                DummyConfig.class,                     // the config interface class
                new ConfigMappingInterface[0],         // no super‑interfaces
                new ConfigMappingInterface.Property[0] // no properties
        );

        // Verify that the getter returns the value supplied via the annotation
        assertEquals(
                "The toStringMethod returned by getToStringMethod() should match the one set in the @ConfigMapping annotation",
                expected,
                cmi.getToStringMethod()
        );
    }
}
