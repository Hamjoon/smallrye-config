package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingLoader#loadImplementation(Class)}.
 * This test covers the successful path where an implementation class exists
 * and is assignable to the supplied configuration interface.
 */
public class ConfigMappingLoader_loadImplementation_7_SBTest {

    // Dummy configuration interface
    public interface MyConfigMapping {
        String greeting();
    }

    // Dummy implementation that implements the interface
    public static class MyConfigMappingImpl implements MyConfigMapping {
        @Override
        public String greeting() {
            return "hello";
        }
    }

    @Test
    public void testLoadImplementation() {
        // Mock the static methods of ConfigMappingInterface
        try (MockedStatic<ConfigMappingInterface> mocked = Mockito.mockStatic(ConfigMappingInterface.class)) {
            // When asked for the implementation class name, return the fully‑qualified name of our dummy impl
            mocked.when(() -> ConfigMappingInterface.getImplementationClassName(MyConfigMapping.class))
                  .thenReturn(MyConfigMappingImpl.class.getName());

            // The metadata lookup should not be used in this happy‑path, but we return null to avoid side effects
            mocked.when(() -> ConfigMappingInterface.getConfigurationInterface(MyConfigMapping.class))
                  .thenReturn(null);

            // Invoke the method under test
            Class<?> result = ConfigMappingLoader.loadImplementation(MyConfigMapping.class);

            // Verify that the returned class is exactly our implementation class
            assertEquals("The loader should return the implementation class when it exists and is assignable",
                         MyConfigMappingImpl.class, result);
        }
    }
}
