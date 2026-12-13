package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#registerConfig(Config, ClassLoader)}.
 */
public class SmallRyeConfigProviderResolver_registerConfig_5_STest {

    @Test
    public void testRegisterConfig() {
        // Obtain the resolver (singleton)
        ConfigProviderResolver resolver = SmallRyeConfigProviderResolver.instance();

        // Use a distinct ClassLoader to avoid interference with other tests / the default loader
        ClassLoader testClassLoader = new ClassLoader(SmallRyeConfigProviderResolver_registerConfig_5_STest.class.getClassLoader()) {
        };

        // Ensure a clean state for this ClassLoader
        resolver.releaseConfig(testClassLoader);

        // First registration – should succeed
        Config firstConfig = Mockito.mock(Config.class);
        resolver.registerConfig(firstConfig, testClassLoader);

        // Verify that the resolver now returns the same Config instance
        Config retrieved = resolver.getConfig(testClassLoader);
        assertSame("The Config returned by getConfig must be the one that was registered", firstConfig, retrieved);

        // Second registration with a different Config for the same ClassLoader – must fail
        Config secondConfig = Mockito.mock(Config.class);
        try {
            resolver.registerConfig(secondConfig, testClassLoader);
            fail("Expected an exception when registering a second Config for the same ClassLoader");
        } catch (RuntimeException e) {
            // The exact exception type is implementation‑specific (IllegalStateException, ConfigException, …)
            // Verify that the message indicates a duplicate registration
            assertThat(e.getMessage(), Matchers.containsString("already registered"));
        }

        // Clean up after ourselves
        resolver.releaseConfig(testClassLoader);
    }
}
