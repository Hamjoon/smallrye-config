package io.smallrye.config;

import io.smallrye.config.ConfigMappingProvider;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingProvider_builder_1_SBTest {

    @Test
    public void testBuilder() {
        // Obtain a builder instance via the static factory method
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();
        assertNotNull("builder() must not return null", builder);
        // The returned object should be an instance of the expected inner Builder class
        assertTrue("builder() must return a ConfigMappingProvider.Builder",
                builder instanceof ConfigMappingProvider.Builder);

        // Build the provider and verify the result
        ConfigMappingProvider provider = builder.build();
        assertNotNull("Builder.build() must not return null", provider);
        assertTrue("Result of Builder.build() must be a ConfigMappingProvider",
                provider instanceof ConfigMappingProvider);
    }
}
