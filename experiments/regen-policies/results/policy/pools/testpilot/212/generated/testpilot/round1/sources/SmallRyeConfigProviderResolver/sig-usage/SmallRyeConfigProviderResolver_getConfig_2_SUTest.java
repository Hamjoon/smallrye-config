package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_2_SUTest {

    @Test
    public void testGetConfig() {
        // Create the resolver under test
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // --------------------------------------------------------------------
        // 1. Verify that a non‑null ClassLoader yields a non‑null Config instance
        // --------------------------------------------------------------------
        ClassLoader customCL = new URLClassLoader(new URL[0], null);
        Config config1 = resolver.getConfig(customCL);
        assertNotNull("Config should not be null for a custom ClassLoader", config1);

        // --------------------------------------------------------------------
        // 2. Verify caching – the same ClassLoader should return the same Config
        // --------------------------------------------------------------------
        Config config2 = resolver.getConfig(customCL);
        assertSame("Subsequent calls with the same ClassLoader must return the cached Config",
                config1, config2);

        // --------------------------------------------------------------------
        // 3. Verify that a null argument falls back to the thread‑context ClassLoader
        // --------------------------------------------------------------------
        ClassLoader originalTCCL = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(customCL);
            Config configFromNull = resolver.getConfig(null);
            assertSame("When the argument is null, the resolver must use the thread‑context ClassLoader",
                    config1, configFromNull);
        } finally {
            Thread.currentThread().setContextClassLoader(originalTCCL);
        }
    }
}
