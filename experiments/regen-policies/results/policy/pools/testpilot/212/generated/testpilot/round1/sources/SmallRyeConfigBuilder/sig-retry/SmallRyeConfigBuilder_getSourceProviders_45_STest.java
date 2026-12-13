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
public class SmallRyeConfigBuilder_getSourceProviders_45_STest {

    @Test
    public void testGetSourceProviders() {
        // Create a new builder – by default it should have no source providers
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<ConfigSourceProvider> initialProviders = builder.getSourceProviders();
        assertNotNull("The list of source providers must never be null", initialProviders);
        assertTrue("A freshly created builder should start with an empty provider list", initialProviders.isEmpty());

        // Add a mock provider and verify that it appears in the list returned by getSourceProviders()
        ConfigSourceProvider mockProvider = Mockito.mock(ConfigSourceProvider.class);
        builder.withSourcesProvider(mockProvider); // registers the provider with the builder

        List<ConfigSourceProvider> afterAddProviders = builder.getSourceProviders();
        assertNotNull(afterAddProviders);
        assertThat("The provider list should contain the mock provider after registration",
                afterAddProviders, Matchers.hasItem(mockProvider));
        assertThat("The provider list size should be exactly 1 after adding a single provider",
                afterAddProviders, Matchers.hasSize(1));
    }
}
