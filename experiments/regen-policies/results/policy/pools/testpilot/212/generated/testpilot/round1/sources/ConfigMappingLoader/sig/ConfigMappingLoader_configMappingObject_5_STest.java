package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingLoader#configMappingObject(Class, ConfigMappingContext)}.
 *
 * This test verifies that the method validates its arguments and throws a
 * {@link NullPointerException} when the {@code interfaceType} argument is {@code null}.
 * The behaviour for a {@code null} {@code ConfigMappingContext} is not exercised here,
 * as the contract of the method specifies that the {@code interfaceType} must be non‑null.
 */
public class ConfigMappingLoader_configMappingObject_5_STest {

    @Test
    public void testConfigMappingObject() {
        // Arrange: a mock ConfigMappingContext (its behaviour is irrelevant for this test)
        ConfigMappingContext mockContext = Mockito.mock(ConfigMappingContext.class);

        // Act & Assert: passing a null interface type must result in a NullPointerException
        try {
            ConfigMappingLoader.configMappingObject(null, mockContext);
            fail("Expected NullPointerException to be thrown when interfaceType is null");
        } catch (NullPointerException expected) {
            // success – the method correctly rejected a null interface type
        }
    }
}
