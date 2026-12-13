package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link ConfigMappingInterface#getToStringMethod()} implementation.
 *
 * The test defines a simple {@code @ConfigMapping} annotated interface with an explicit
 * {@code toStringMethod} value and then obtains a {@link ConfigMappingInterface}
 * representation via the public {@code ConfigMappingInterface.from(Class)} factory method.
 * The returned {@code ToStringMethod} must match the value declared on the annotation.
 */
public class ConfigMappingInterface_getToStringMethod_8_SBTest {

    // -----------------------------------------------------------------------
    // Test data
    // -----------------------------------------------------------------------
    @ConfigMapping(toStringMethod = ConfigMappingInterface.ToStringMethod.NONE)
    interface DummyConfig {
        // No members – the test only cares about the annotation value.
    }

    // -----------------------------------------------------------------------
    // Tests
    // -----------------------------------------------------------------------
    @Test
    public void testGetToStringMethod() {
        // Obtain the ConfigMappingInterface representation for the dummy interface.
        ConfigMappingInterface mapping = ConfigMappingInterface.from(DummyConfig.class);

        // Verify that the getter returns the enum constant that we declared in the annotation.
        assertEquals("The toStringMethod should be NONE as declared on the @ConfigMapping annotation",
                ConfigMappingInterface.ToStringMethod.NONE,
                mapping.getToStringMethod());
    }
}
