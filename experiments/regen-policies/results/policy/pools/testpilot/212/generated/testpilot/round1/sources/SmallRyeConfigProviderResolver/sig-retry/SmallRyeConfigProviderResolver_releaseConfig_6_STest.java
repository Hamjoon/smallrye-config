package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_releaseConfig_6_STest {

    @Test
    public void testReleaseConfig_nullConfig_throwsIllegalArgumentException() {
        // The static instance() method returns a ConfigProviderResolver, so we need to cast it
        SmallRyeConfigProviderResolver resolver = (SmallRyeConfigProviderResolver) SmallRyeConfigProviderResolver.instance();

        try {
            // Cast the null to Config to disambiguate the overloaded releaseConfig methods
            resolver.releaseConfig((Config) null);
            fail("Expected IllegalArgumentException to be thrown when config is null");
        } catch (IllegalArgumentException e) {
            // The exact message is implementation‑specific; we only verify that a message is present
            assertNotNull("Exception message should not be null", e.getMessage());
        }
    }
}
