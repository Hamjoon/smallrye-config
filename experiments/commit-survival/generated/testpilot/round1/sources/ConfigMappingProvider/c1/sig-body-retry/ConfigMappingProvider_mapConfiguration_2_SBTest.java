package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class ConfigMappingProvider_mapConfiguration_2_SBTest {

    @Test
    public void testMapConfiguration() {
        // Build the provider – the default builder creates a provider with no root mappings.
        ConfigMappingProvider provider = ConfigMappingProvider.builder().build();

        // Mock a SmallRyeConfig – we only need to stub getOptionalValue for the validation flag.
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(config.getOptionalValue(Mockito.anyString(), Mockito.eq(boolean.class)))
               .thenReturn(Optional.empty());

        // Invoke the method under test.
        Map<Class<?>, Map<String, ConfigMappingProvider.ConfigMapping>> result = provider.mapConfiguration(config);

        // Verify that an empty configuration mapping is returned when no roots are registered.
        assertNotNull("Result map must not be null", result);
        assertTrue("Result map must be empty when no roots are present", result.isEmpty());
    }
}
