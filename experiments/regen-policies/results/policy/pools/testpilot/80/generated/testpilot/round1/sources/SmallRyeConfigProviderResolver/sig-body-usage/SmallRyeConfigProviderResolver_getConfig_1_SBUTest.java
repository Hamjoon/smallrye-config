package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_SBUTest {

    @Test
    public void testGetConfig() {
        // Create a new resolver instance (the class is not abstract)
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // First call – should return a non‑null Config instance
        Config firstConfig = resolver.getConfig();
        assertNotNull("Config returned by getConfig() must not be null", firstConfig);

        // Second call – the resolver should return the same Config instance (cached per classloader)
        Config secondConfig = resolver.getConfig();
        assertSame("Subsequent calls to getConfig() must return the same Config instance",
                firstConfig, secondConfig);

        // Basic sanity check: the returned object must implement the Config interface
        assertTrue("Returned object must be an instance of Config", firstConfig instanceof Config);
    }
}
