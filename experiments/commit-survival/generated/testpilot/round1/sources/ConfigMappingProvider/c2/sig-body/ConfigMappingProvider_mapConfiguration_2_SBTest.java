package io.smallrye.config;

import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class ConfigMappingProvider_mapConfiguration_2_SBTest {

    @Test
    public void testMapConfiguration() throws Exception {
        // Arrange – a spy of the provider so we can verify internal calls if needed
        ConfigMappingProvider provider = Mockito.spy(new ConfigMappingProvider());

        // A mock SmallRyeConfig that returns an empty Optional for the validation flag
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(config.getOptionalValue(Mockito.anyString(), Mockito.eq(boolean.class)))
               .thenReturn(Optional.empty());

        // Act – invoke the method under test
        Map<Class<?>, Map<String, ConfigMappingProvider.ConfigMappingObject>> result = provider.mapConfiguration(config);

        // Assert – with no roots registered the provider must return an empty map
        assertNotNull("Result map must not be null", result);
        assertTrue("Result map must be empty when no roots are registered", result.isEmpty());

        // (Optional) Verify that the provider attempted to match properties with the environment
        // The method matchPropertiesWithEnv is package‑private, so we verify the interaction via the spy.
        Mockito.verify(provider, Mockito.times(1)).matchPropertiesWithEnv(config);
    }
}
