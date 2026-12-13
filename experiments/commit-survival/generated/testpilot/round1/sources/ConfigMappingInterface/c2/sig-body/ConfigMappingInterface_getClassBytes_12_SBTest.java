package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class ConfigMappingInterface_getClassBytes_12_SBTest {

    @Test
    public void testGetClassBytes() {
        // Expected byte array that the static generator should return
        final byte[] expectedBytes = new byte[] { 10, 20, 30 };

        // Mock the static ConfigMappingGenerator.generate method
        try (MockedStatic<ConfigMappingGenerator> generatorMock = Mockito.mockStatic(ConfigMappingGenerator.class)) {
            generatorMock.when(() -> ConfigMappingGenerator.generate(Mockito.any(ConfigMappingInterface.class)))
                         .thenReturn(expectedBytes);

            // Create a mock of the interface that calls real default methods
            ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

            // Invoke the method under test
            byte[] actualBytes = mapping.getClassBytes();

            // Verify the result
            assertNotNull("Returned byte array must not be null", actualBytes);
            assertArrayEquals("Returned byte array must match the generated one", expectedBytes, actualBytes);

            // Ensure the static generator was called with the same instance
            generatorMock.verify(() -> ConfigMappingGenerator.generate(mapping));
        }
    }
}
