package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

/**
 * Tests for {@link ConfigMappingInterface#getNames(ConfigMappingInterface)}.
 * <p>
 * This test verifies that the method correctly handles a {@code null} argument by
 * throwing a {@link NullPointerException}. The contract of the method (as
 * defined in SmallRye Config) requires a non‑null {@code ConfigMappingInterface}
 * instance; passing {@code null} should therefore result in an NPE.
 * </p>
 */
public class ConfigMappingInterface_getNames_18_STest {

    @Test(expected = NullPointerException.class)
    public void testGetNames_NullArgument() {
        // The static utility method should reject a null argument.
        ConfigMappingInterface.getNames(null);
    }
}
