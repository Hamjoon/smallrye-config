package io.smallrye.config;

import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingProvider_builder_1_STest {

    @Test
    public void testBuilder() {
        // Obtain a fresh builder
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();
        assertNotNull("Builder should not be null", builder);

        // Register a known mapping class
        builder.addMapping(ConfigMappings.ConfigClassWithPrefix.class);

        // Build the provider
        ConfigMappingProvider provider = builder.build();
        assertNotNull("Provider should not be null after build()", provider);

        // The provider must expose the mapping we added
        assertTrue("Provider must contain the added mapping class",
                provider.getMappings().contains(ConfigMappings.ConfigClassWithPrefix.class));
    }
}
