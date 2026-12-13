package io.smallrye.config;

import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class ConfigMappingProvider_mapConfiguration_2_SBTest {

    @Test
    public void testMapConfiguration() {
        // Create the provider – the default constructor leaves the internal root set empty.
        ConfigMappingProvider provider = new ConfigMappingProvider();

        // Mock a SmallRyeConfig – we only need to stub getOptionalValue for the validation flag.
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(config.getOptionalValue(Mockito.anyString(), Mockito.eq(boolean.class)))
               .thenReturn(Optional.empty());

        // Invoke the method under test.
        Map<Class<?>, Map<String, ConfigMappingProvider.ConfigMappingObject>> result = provider.mapConfiguration(config);

        // Verify that an empty configuration mapping is returned when no roots are registered.
        assertNotNull("Result map must not be null", result);
        assertTrue("Result map must be empty when no roots are present", result.isEmpty());
    }
}
