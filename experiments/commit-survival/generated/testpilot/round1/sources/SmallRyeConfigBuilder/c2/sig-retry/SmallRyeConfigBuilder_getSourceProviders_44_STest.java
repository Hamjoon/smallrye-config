package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigBuilder#getSourceProviders()}.
 */
public class SmallRyeConfigBuilder_getSourceProviders_44_STest {

    @Test
    public void testGetSourceProviders() {
        // Create a mock ConfigSourceProvider
        ConfigSourceProvider mockProvider = Mockito.mock(ConfigSourceProvider.class);

        // Build a SmallRyeConfigBuilder and register the mock provider
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(mockProvider); // registers the provider

        // Retrieve the list of registered providers
        List<ConfigSourceProvider> providers = builder.getSourceProviders();

        // The list should contain exactly the mock provider we added
        assertEquals("There should be exactly one provider registered", 1, providers.size());
        assertThat("The registered provider should be the mock we added", providers,
                Matchers.hasItem(mockProvider));
    }
}
