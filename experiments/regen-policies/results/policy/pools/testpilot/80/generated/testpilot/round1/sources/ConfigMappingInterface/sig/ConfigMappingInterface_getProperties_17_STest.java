package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(ConfigMappingInterface)}.
 */
public class ConfigMappingInterface_getProperties_17_STest {

    /**
     * Verifies that {@code getProperties} throws a {@link NullPointerException}
     * when the supplied {@code ConfigMappingInterface} argument is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testGetProperties_nullConfigMapping() {
        ConfigMappingInterface.getProperties(null);
    }
}
