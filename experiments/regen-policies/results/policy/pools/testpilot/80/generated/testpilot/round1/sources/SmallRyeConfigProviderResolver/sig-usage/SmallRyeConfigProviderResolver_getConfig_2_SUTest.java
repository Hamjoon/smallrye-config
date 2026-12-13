package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_2_SUTest {

    @Test
    public void testGetConfig() {
        // Create a fresh resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use a distinct ClassLoader to avoid interference with the default one
        ClassLoader customClassLoader = new ClassLoader(
                SmallRyeConfigProviderResolver_getConfig_2_SUTest.class.getClassLoader()) {
        };

        // First call – should create a Config instance
        Config firstConfig = resolver.getConfig(customClassLoader);
        assertNotNull("Config returned for a non‑null ClassLoader must not be null", firstConfig);

        // Second call with the same ClassLoader – should return the cached instance
        Config secondConfig = resolver.getConfig(customClassLoader);
        assertSame("Config should be cached per ClassLoader and the same instance returned",
                firstConfig, secondConfig);
    }
}
