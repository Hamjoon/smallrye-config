package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_STest {

    @Test
    public void testGetConfig() {
        // Use the singleton resolver provided by SmallRye (it disables the faulty ServiceLoader interceptor)
        SmallRyeConfigProviderResolver resolver = SmallRyeConfigProviderResolver.instance();

        // First call should return a non‑null Config instance
        Config config1 = resolver.getConfig();
        assertNotNull("First call to getConfig() should not return null", config1);

        // Subsequent calls should return the same Config instance (resolver is a singleton per classloader)
        Config config2 = resolver.getConfig();
        assertSame("Subsequent calls to getConfig() should return the same Config instance", config1, config2);
    }
}
