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
        // Obtain the singleton resolver
        SmallRyeConfigProviderResolver resolver = SmallRyeConfigProviderResolver.instance();

        // --------------------------------------------------------------------
        // 1. Verify that a Config is created for a given ClassLoader and cached
        // --------------------------------------------------------------------
        ClassLoader loader1 = new URLClassLoader(new URL[0], null);
        Config config1 = resolver.getConfig(loader1);
        assertNotNull("Config for loader1 should not be null", config1);

        // The same ClassLoader must return the identical Config instance
        Config config1Again = resolver.getConfig(loader1);
        assertSame("Repeated call with the same ClassLoader must return the same Config",
                config1, config1Again);

        // --------------------------------------------------------------------
        // 2. Different ClassLoaders must receive different Config instances
        // --------------------------------------------------------------------
        ClassLoader loader2 = new URLClassLoader(new URL[0], null);
        Config config2 = resolver.getConfig(loader2);
        assertNotNull("Config for loader2 should not be null", config2);
        assertNotSame("Different ClassLoaders must not share the same Config instance",
                config1, config2);

        // --------------------------------------------------------------------
        // 3. Passing null should fall back to the thread‑context ClassLoader
        // --------------------------------------------------------------------
        Thread.currentThread().setContextClassLoader(loader2);
        Config configFromNull = resolver.getConfig(null);
        assertSame("Calling getConfig(null) must resolve to the thread‑context ClassLoader",
                config2, configFromNull);
    }
}
