package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_SBUTest {

    @Test
    public void testGetConfig() {
        // Obtain the singleton resolver instance
        ConfigProviderResolver resolver = SmallRyeConfigProviderResolver.instance();
        assertNotNull("Resolver instance must not be null", resolver);

        // First call – should return a non‑null Config implementation
        Config config1 = resolver.getConfig();
        assertNotNull("First call to getConfig() must return a Config", config1);
        assertTrue("Returned object must implement org.eclipse.microprofile.config.Config",
                config1 instanceof Config);

        // Second call – for the same class‑loader the resolver must return the same Config instance
        Config config2 = resolver.getConfig();
        assertSame("Subsequent calls to getConfig() must return the same Config instance",
                config1, config2);
    }
}
