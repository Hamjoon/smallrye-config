package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_2_STest {

    @Test
    public void testGetConfig() {
        // Create a distinct ClassLoader that will be used as the key in the resolver's cache.
        ClassLoader customClassLoader = new URLClassLoader(new URL[0], null);

        // Instantiate the resolver (the class is not a singleton in the source we are testing).
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // First call – should create a new Config instance.
        Config config1 = resolver.getConfig(customClassLoader);
        assertNotNull("Config should not be null on first retrieval", config1);

        // Second call with the same ClassLoader – should return the same Config instance.
        Config config2 = resolver.getConfig(customClassLoader);
        assertSame("Resolver must return the cached Config for the same ClassLoader", config1, config2);

        // Verify that a null ClassLoader falls back to the thread‑context ClassLoader.
        Thread currentThread = Thread.currentThread();
        ClassLoader originalTccl = currentThread.getContextClassLoader();
        try {
            currentThread.setContextClassLoader(customClassLoader);
            Config configFromNull = resolver.getConfig(null);
            assertSame("Resolver must use the thread‑context ClassLoader when null is supplied",
                    config1, configFromNull);
        } finally {
            // Restore original context ClassLoader to avoid side‑effects for other tests.
            currentThread.setContextClassLoader(originalTccl);
        }
    }
}
