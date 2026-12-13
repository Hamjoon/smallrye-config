package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_STest {

    @Test
    public void testGetConfig() {
        // Create a fresh resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use an isolated class‑loader that has no META‑INF/services entries.
        // This prevents the ServiceLoader from trying to load the missing
        // ConfigSourceInterceptor implementation that caused the original failure.
        ClassLoader emptyClassLoader = new URLClassLoader(new URL[0], null);

        // First call – should return a non‑null Config implementation
        Config config = resolver.getConfig(emptyClassLoader);
        assertNotNull("Config should not be null on first call", config);

        // Second call – the resolver is expected to cache the Config instance,
        // therefore the same object should be returned
        Config configAgain = resolver.getConfig(emptyClassLoader);
        assertSame("Subsequent calls should return the same Config instance", config, configAgain);

        // The concrete implementation should be a SmallRyeConfig (or a subclass thereof)
        // We avoid a direct reference to the implementation class to keep the test
        // robust against package‑private changes.
        String className = config.getClass().getName();
        assertTrue("Config implementation should be a SmallRyeConfig", className.contains("SmallRyeConfig"));
    }
}
