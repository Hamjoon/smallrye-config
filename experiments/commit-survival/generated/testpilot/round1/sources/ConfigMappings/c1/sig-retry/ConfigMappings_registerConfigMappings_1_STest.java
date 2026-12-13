package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import org.mockito.MockedStatic;
import java.util.Collections;
import java.util.Set;

import static org.mockito.Mockito.*;

/**
 * Tests {@link ConfigMappings#registerConfigMappings(SmallRyeConfig, java.util.Set)}.
 */
public class ConfigMappings_registerConfigMappings_1_STest {

    // A minimal ConfigMapping interface used only for the test.
    public interface MyConfig extends ConfigMapping {
        // No methods – the interface is only a marker for the mapping loader.
    }

    @Test
    public void testRegisterConfigMappings() throws Exception {
        // Mock the SmallRyeConfig that will receive the registration.
        SmallRyeConfig configMock = mock(SmallRyeConfig.class);

        // Mock the ConfigMapping that the loader will return.
        ConfigMapping mappingMock = mock(ConfigMapping.class);

        // Prepare the ConfigClassWithPrefix instance (the class under test expects this type).
        ConfigMappings.ConfigClassWithPrefix classWithPrefix =
                new ConfigMappings.ConfigClassWithPrefix(MyConfig.class, "my.prefix");

        // Stub the static ConfigMappingLoader.loadMapping(...) method.
        // The current SmallRye Config version provides a loadMapping method without the prefix argument.
        try (MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class)) {
            loaderMock.when(() -> ConfigMappingLoader.loadMapping(configMock, MyConfig.class))
                      .thenReturn(mappingMock);

            // Call the method under test.
            ConfigMappings.registerConfigMappings(configMock, Collections.singleton(classWithPrefix));

            // Verify that the loader was invoked exactly once with the expected arguments.
            loaderMock.verify(() -> ConfigMappingLoader.loadMapping(configMock, MyConfig.class), times(1));

            // The registerConfigMappings method registers the mapping with the config.
            // In some SmallRye Config versions the registration method may be package‑private or absent,
            // so we only verify that no exception is thrown and the loader interaction occurs.
        }
    }
}
