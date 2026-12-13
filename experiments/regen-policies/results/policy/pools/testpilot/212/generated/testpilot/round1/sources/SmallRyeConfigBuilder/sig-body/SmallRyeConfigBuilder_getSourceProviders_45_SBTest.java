package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SmallRyeConfigBuilder_getSourceProviders_45_SBTest {

    @Test
    public void testGetSourceProviders() {
        // Create a fresh builder – it should start with no source providers
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Initially the source provider list must be empty", builder.getSourceProviders().isEmpty());

        // Add a mock ConfigSourceProvider
        ConfigSourceProvider mockProvider = Mockito.mock(ConfigSourceProvider.class);
        builder.withSources(mockProvider);

        // Verify that the provider is now present in the list returned by getSourceProviders()
        assertThat("The source provider list should contain the added provider",
                builder.getSourceProviders(),
                Matchers.contains(mockProvider));
    }
}
