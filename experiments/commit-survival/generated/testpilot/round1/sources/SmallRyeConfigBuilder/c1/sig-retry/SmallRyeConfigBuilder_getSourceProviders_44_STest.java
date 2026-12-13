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
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify that the initial list is not null (it may be empty or contain default providers)
        List<ConfigSourceProvider> initialProviders = builder.getSourceProviders();
        assertNotNull("Initial source providers list should not be null", initialProviders);

        // Remember the initial size so we can verify that adding a provider actually changes it
        int initialSize = initialProviders.size();

        // Create a mock ConfigSourceProvider and add it to the builder
        ConfigSourceProvider mockProvider = Mockito.mock(ConfigSourceProvider.class);
        builder.addConfigSourceProvider(mockProvider);

        // Retrieve the list again after adding the mock provider
        List<ConfigSourceProvider> providersAfterAdd = builder.getSourceProviders();

        // The list should now contain the mock provider
        assertThat("The providers list should contain the added mock provider",
                providersAfterAdd, Matchers.hasItem(mockProvider));

        // The size should have increased by exactly one
        assertEquals("Providers list size should increase by one after adding a provider",
                initialSize + 1, providersAfterAdd.size());

        // Adding the same provider again should result in another entry (builder does not deduplicate)
        builder.addConfigSourceProvider(mockProvider);
        List<ConfigSourceProvider> providersAfterSecondAdd = builder.getSourceProviders();
        assertEquals("Providers list size should increase by another one after adding the same provider again",
                initialSize + 2, providersAfterSecondAdd.size());

        // Ensure the list returned is the same instance (builder returns a mutable list)
        assertSame("Subsequent calls to getSourceProviders should return the same list instance",
                providersAfterAdd, builder.getSourceProviders());
    }
}
