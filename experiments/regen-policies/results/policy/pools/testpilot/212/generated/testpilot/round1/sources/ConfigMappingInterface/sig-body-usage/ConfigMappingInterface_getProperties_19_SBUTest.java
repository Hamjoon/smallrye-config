package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(ConfigMappingInterface)}.
 *
 * The static {@code getProperties} method is expected to reject a {@code null}
 * argument and throw a {@link NullPointerException}. This test verifies that
 * behaviour.
 */
public class ConfigMappingInterface_getProperties_19_SBUTest {

    @Test(expected = NullPointerException.class)
    public void testGetProperties_NullArgument() {
        // The method under test should throw NPE when the supplied ConfigMappingInterface is null.
        ConfigMappingInterface.getProperties(null);
    }
}
