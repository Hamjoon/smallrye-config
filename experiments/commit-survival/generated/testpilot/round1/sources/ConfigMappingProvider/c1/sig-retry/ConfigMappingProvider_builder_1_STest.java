package io.smallrye.config;

import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.ConfigMappings;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingProvider#builder()}.
 */
public class ConfigMappingProvider_builder_1_STest {

    @Test
    public void testBuilder() {
        // Build a provider that knows about a specific mapping class
        ConfigMappingProvider provider = ConfigMappingProvider.builder()
                .addMapping(ConfigMappings.ConfigClassWithPrefix.class)
                .build();

        // The provider must be non‑null
        assertNotNull("Provider should not be null", provider);

        // Use a mock Config – the provider should not throw when asked for a mapping
        Config mockConfig = Mockito.mock(Config.class);
        Object mapping = provider.getConfigMapping(ConfigMappings.ConfigClassWithPrefix.class, mockConfig);

        // Because the mock Config does not contain any values, the mapping result is expected to be null
        assertNull("Mapping should be null when config has no values", mapping);
    }
}
