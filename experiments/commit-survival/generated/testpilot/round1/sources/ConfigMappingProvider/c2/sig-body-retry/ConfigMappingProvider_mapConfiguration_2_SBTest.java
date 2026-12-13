package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class ConfigMappingProvider_mapConfiguration_2_SBTest {

    @Test
    public void testMapConfiguration() throws Exception {
        // Arrange – create a provider via its builder and spy on it so we could
        // verify internal calls if they were accessible (the private method is not
        // verified here because it is not visible to the test).
        ConfigMappingProvider provider = Mockito.spy(
                ConfigMappingProvider.builder().build());

        // A mock SmallRyeConfig that returns an empty Optional for the validation flag
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(config.getOptionalValue(Mockito.anyString(), Mockito.eq(boolean.class)))
               .thenReturn(Optional.empty());

        // Act – invoke the method under test
        Map<Class<?>, Map<String, ConfigMappingProvider.ConfigMapping>> result =
                provider.mapConfiguration(config);

        // Assert – with no roots registered the provider must return an empty map
        assertNotNull("Result map must not be null", result);
        assertTrue("Result map must be empty when no roots are registered", result.isEmpty());

        // No verification of the private method `matchPropertiesWithEnv` is possible
        // because it is not visible outside the class.
    }
}
