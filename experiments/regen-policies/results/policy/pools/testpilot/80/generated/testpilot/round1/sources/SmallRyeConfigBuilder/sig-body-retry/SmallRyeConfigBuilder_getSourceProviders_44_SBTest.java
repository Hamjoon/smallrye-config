package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SmallRyeConfigBuilder_getSourceProviders_44_SBTest {

    @Test
    public void testGetSourceProviders() {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Initially the list of source providers must be empty
        assertTrue("Source providers list should be empty initially", builder.getSourceProviders().isEmpty());

        // Create two mock providers
        ConfigSourceProvider provider1 = Mockito.mock(ConfigSourceProvider.class);
        ConfigSourceProvider provider2 = Mockito.mock(ConfigSourceProvider.class);

        // Register the providers with the builder using the correct API method
        builder.addConfigSourceProvider(provider1);
        builder.addConfigSourceProvider(provider2);

        // Retrieve the list and verify its contents
        List<ConfigSourceProvider> providers = builder.getSourceProviders();

        assertEquals("There should be exactly two providers registered", 2, providers.size());
        // Order matters – the builder should keep the providers in the order they were added
        assertThat(providers, Matchers.contains(provider1, provider2));
    }
}
