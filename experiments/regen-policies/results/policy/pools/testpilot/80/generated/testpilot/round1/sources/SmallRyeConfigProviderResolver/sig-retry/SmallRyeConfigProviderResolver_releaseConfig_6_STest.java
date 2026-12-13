package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#releaseConfig(Config)}.
 */
public class SmallRyeConfigProviderResolver_releaseConfig_6_STest {

    @Test
    public void testReleaseConfig() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // 1. Verify that a null argument results in the expected IllegalArgumentException
        try {
            // Cast null to Config to disambiguate the overloaded methods
            resolver.releaseConfig((Config) null);
            fail("Expected IllegalArgumentException when releasing a null Config");
        } catch (IllegalArgumentException e) {
            // The exception should contain a non‑null message
            assertNotNull("Exception message should not be null", e.getMessage());
        }

        // 2. Verify that releasing a Config instance that is not registered does not throw
        Config mockConfig = Mockito.mock(Config.class);
        // No registration step is required – we only need to ensure the call completes without error
        resolver.releaseConfig(mockConfig);
        // If we reach this point, the method behaved as expected for a non‑registered Config
    }
}
