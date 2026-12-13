package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_getSourceProviders_44_SBTest {

    @Test
    public void testGetSourceProviders() {
        // Create a fresh builder – it should start with an empty provider list
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<ConfigSourceProvider> initialProviders = builder.getSourceProviders();
        assertNotNull("Initial provider list must not be null", initialProviders);
        assertTrue("Initial provider list should be empty", initialProviders.isEmpty());

        // Add a mock ConfigSourceProvider
        ConfigSourceProvider mockProvider = Mockito.mock(ConfigSourceProvider.class);
        builder.addConfigSourceProvider(mockProvider);

        // Retrieve the list again and verify it contains the added provider
        List<ConfigSourceProvider> afterAddProviders = builder.getSourceProviders();
        assertNotNull("Provider list after addition must not be null", afterAddProviders);
        assertThat("Provider list should contain exactly one element after addition",
                afterAddProviders, hasSize(1));
        assertThat("Provider list should contain the mock provider",
                afterAddProviders, hasItem(mockProvider));
    }
}
