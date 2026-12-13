package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#getSourceProviders()}.
 */
public class SmallRyeConfigBuilder_getSourceProviders_44_SBTest {

    @Test
    public void testGetSourceProviders() {
        // Create two mock ConfigSourceProvider instances
        ConfigSourceProvider provider1 = Mockito.mock(ConfigSourceProvider.class);
        ConfigSourceProvider provider2 = Mockito.mock(ConfigSourceProvider.class);

        // Build a SmallRyeConfigBuilder and register the providers
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addConfigSourceProvider(provider1)
                .addConfigSourceProvider(provider2);

        // Retrieve the list of registered providers
        java.util.List<ConfigSourceProvider> providers = builder.getSourceProviders();

        // Verify that the list contains exactly the two providers in the order they were added
        assertThat(providers, Matchers.contains(provider1, provider2));

        // Also verify that the list is mutable (adding a new element does not affect the builder's internal list)
        ConfigSourceProvider provider3 = Mockito.mock(ConfigSourceProvider.class);
        providers.add(provider3);
        // The builder's internal list should still have only the original two providers
        assertEquals(2, builder.getSourceProviders().size());
        assertThat(builder.getSourceProviders(), Matchers.contains(provider1, provider2));
    }
}
