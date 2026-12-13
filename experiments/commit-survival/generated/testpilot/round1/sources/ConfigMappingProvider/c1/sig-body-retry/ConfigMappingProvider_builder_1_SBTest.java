package io.smallrye.config;

import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingProvider#builder()}.
 */
public class ConfigMappingProvider_builder_1_SBTest {

    @Test
    public void testBuilder() {
        // Obtain two builder instances and verify they are distinct
        ConfigMappingProvider.Builder builder1 = ConfigMappingProvider.builder();
        ConfigMappingProvider.Builder builder2 = ConfigMappingProvider.builder();

        assertNotNull("First builder must not be null", builder1);
        assertNotNull("Second builder must not be null", builder2);
        assertNotSame("Each call to builder() should return a new instance", builder1, builder2);

        // Prepare mocks for the optional builder configuration steps
        ConfigMappingLoader mockLoader = Mockito.mock(ConfigMappingLoader.class);
        ConfigMappings mockMappings = Mockito.mock(ConfigMappings.class);
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);

        // Build a ConfigMappingProvider using the builder.
        // The actual builder API uses the method names without the "with" prefix.
        ConfigMappingProvider provider = builder1
                .configMappingLoader(mockLoader)
                .configMappings(mockMappings)
                .config(mockConfig)
                .build();

        // Verify that a non‑null provider is produced
        assertNotNull("ConfigMappingProvider built from the builder must not be null", provider);
        // The concrete type is not part of the public contract, but it must implement the interface
        assertTrue("Result must be an instance of ConfigMappingProvider", provider instanceof ConfigMappingProvider);
    }
}
