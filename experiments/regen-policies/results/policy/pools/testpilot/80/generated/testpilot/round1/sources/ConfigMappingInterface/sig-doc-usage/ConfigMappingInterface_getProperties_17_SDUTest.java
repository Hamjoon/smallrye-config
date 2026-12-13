package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(ConfigMappingInterface)}.
 */
public class ConfigMappingInterface_getProperties_17_SDUTest {

    /**
     * Verifies that {@code getProperties(null)} throws a {@link NullPointerException}.
     * The method is expected to reject a {@code null} argument because it cannot
     * construct a property map without a {@link ConfigMappingInterface} instance.
     */
    @Test(expected = NullPointerException.class)
    public void testGetProperties() {
        // The static utility method should guard against a null argument.
        ConfigMappingInterface.getProperties(null);
    }
}
