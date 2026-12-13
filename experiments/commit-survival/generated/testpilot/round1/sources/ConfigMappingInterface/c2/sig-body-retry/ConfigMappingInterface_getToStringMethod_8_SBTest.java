package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link ConfigMappingInterface#getToStringMethod()} implementation.
 *
 * The test defines a simple {@code @ConfigMapping} annotated interface without an explicit
 * {@code toStringMethod} value (the attribute is not present in the version of the
 * {@code @ConfigMapping} annotation used for the test). The {@link ConfigMappingInterface}
 * representation is obtained via the public {@code ConfigMappingInterface.from(Class)} factory
 * method. The returned {@code ToStringMethod} must match the default value defined by the
 * {@code @ConfigMapping} annotation, which is {@link ConfigMappingInterface.ToStringMethod#DEFAULT}.
 */
public class ConfigMappingInterface_getToStringMethod_8_SBTest {

    // -----------------------------------------------------------------------
    // Test data
    // -----------------------------------------------------------------------
    @ConfigMapping
    interface DummyConfig {
        // No members – the test only cares about the default toStringMethod value.
    }

    // -----------------------------------------------------------------------
    // Tests
    // -----------------------------------------------------------------------
    @Test
    public void testGetToStringMethod() {
        // Obtain the ConfigMappingInterface representation for the dummy interface.
        ConfigMappingInterface mapping = ConfigMappingInterface.from(DummyConfig.class);

        // Verify that the getter returns the default enum constant.
        assertEquals("The toStringMethod should be DEFAULT as defined by the @ConfigMapping annotation",
                ConfigMappingInterface.ToStringMethod.DEFAULT,
                mapping.getToStringMethod());
    }
}
