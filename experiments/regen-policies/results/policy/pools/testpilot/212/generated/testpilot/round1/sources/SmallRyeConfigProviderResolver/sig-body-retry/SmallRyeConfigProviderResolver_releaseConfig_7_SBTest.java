package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_releaseConfig_7_SBTest {

    @Test
    public void testReleaseConfig() {
        // Obtain the resolver singleton. The static `instance()` method returns a
        // `ConfigProviderResolver`, so we store it using that type.
        ConfigProviderResolver resolver = SmallRyeConfigProviderResolver.instance();

        // Use a distinct ClassLoader to avoid clashes with other tests / the system loader
        ClassLoader testClassLoader = new ClassLoader(null) {
        };

        // Acquire a Config instance for this ClassLoader
        Config firstConfig = resolver.getConfig(testClassLoader);
        assertNotNull("First config should not be null", firstConfig);

        // Release the Config associated with the test ClassLoader
        resolver.releaseConfig(testClassLoader);

        // Acquire a new Config instance for the same ClassLoader
        Config secondConfig = resolver.getConfig(testClassLoader);
        assertNotNull("Second config should not be null", secondConfig);

        // The resolver should have created a new Config after the release, so the instances must differ
        assertNotSame("Config should be recreated after releaseConfig", firstConfig, secondConfig);
    }
}
