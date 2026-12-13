package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_STest {

    @Test
    public void testGetConfig() {
        // Obtain the resolver instance (the static method returns a ConfigProviderResolver)
        ConfigProviderResolver resolver = SmallRyeConfigProviderResolver.instance();

        // First call – should return a non‑null Config implementation
        Config config1 = resolver.getConfig();
        assertNotNull("First call to getConfig() should not return null", config1);

        // Second call – the resolver is expected to cache the Config, so the same instance should be returned
        Config config2 = resolver.getConfig();
        assertSame("Subsequent calls to getConfig() should return the same Config instance", config1, config2);
    }
}
