package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(ConfigMappingInterface)}.
 *
 * The method is expected to reject a {@code null} argument and throw a
 * {@link NullPointerException}. This behaviour is verified by the single test
 * method below.
 */
public class ConfigMappingInterface_getProperties_19_SDUTest {

    @Test(expected = NullPointerException.class)
    public void testGetProperties() {
        // The static utility method must not accept a null argument.
        ConfigMappingInterface.getProperties(null);
    }
}
