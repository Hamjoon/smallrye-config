package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;

/**
 * Tests for {@link ConfigMappingLoader#getConfigMapping(Class)}.
 *
 * The contract of {@code getConfigMapping} states that a {@code null} argument is not
 * allowed and must result in a {@link NullPointerException}. This test verifies that
 * behaviour.
 */
public class ConfigMappingLoader_getConfigMapping_2_SUTest {

    @Test(expected = NullPointerException.class)
    public void testGetConfigMapping_nullArgument_throwsNullPointerException() {
        // The method is static; passing {@code null} should trigger a NPE as per the API contract.
        ConfigMappingLoader.getConfigMapping(null);
    }
}
