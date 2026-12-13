package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

import java.util.Collections;
import java.util.Set;

/**
 * Tests for {@link ConfigMappings#registerConfigMappings(SmallRyeConfig, Set)}.
 */
public class ConfigMappings_registerConfigMappings_1_SDTest {

    @Test
    public void testRegisterConfigMappings() {
        // Arrange
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        ConfigMappingClass configClass = Mockito.mock(ConfigMappingClass.class);
        Set<ConfigMappingClass> configClasses = Collections.singleton(configClass);
        ConfigMapping mapping = Mockito.mock(ConfigMapping.class);

        // Mock the static loader method
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class)) {
            loaderMock.when(() -> ConfigMappingLoader.loadMapping(config, configClass))
                      .thenReturn(mapping);

            // Act
            ConfigMappings.registerConfigMappings(config, configClasses);

            // Assert – verify that the loader was called exactly once for the supplied class
            loaderMock.verify(() -> ConfigMappingLoader.loadMapping(config, configClass), Mockito.times(1));

            // Verify that the resulting mapping was registered with the SmallRyeConfig instance
            Mockito.verify(config, Mockito.times(1)).registerConfigMapping(mapping);
        }
    }
}
