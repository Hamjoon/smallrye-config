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
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // 1. Passing null should use the thread‑context ClassLoader
        Config configFromNull = resolver.getConfig(null);
        assertNotNull("Config returned for null ClassLoader must not be null", configFromNull);

        // 2. Passing the same ClassLoader explicitly must return the same Config instance
        Config configFromContext = resolver.getConfig(Thread.currentThread().getContextClassLoader());
        assertSame("Config instances for the same ClassLoader must be identical", configFromNull, configFromContext);

        // 3. A different ClassLoader must yield a different Config instance
        ClassLoader isolatedCl = new URLClassLoader(new URL[0], null);
        Config configFromIsolated = resolver.getConfig(isolatedCl);
        assertNotNull("Config returned for a new ClassLoader must not be null", configFromIsolated);
        assertNotSame("Config instances for different ClassLoaders must not be identical", configFromNull, configFromIsolated);

        // 4. Subsequent calls with the same new ClassLoader must return the same Config instance
        Config configFromIsolatedAgain = resolver.getConfig(isolatedCl);
        assertSame("Repeated calls with the same ClassLoader must return the same Config instance",
                configFromIsolated, configFromIsolatedAgain);
    }
}
