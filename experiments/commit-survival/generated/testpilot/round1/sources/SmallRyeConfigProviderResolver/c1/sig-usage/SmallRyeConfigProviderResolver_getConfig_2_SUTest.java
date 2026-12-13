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

        // Use the current thread's context class loader
        ClassLoader currentCl = Thread.currentThread().getContextClassLoader();

        // First call – should return a non‑null Config
        Config config1 = resolver.getConfig(currentCl);
        assertNotNull("Config returned for the current class loader must not be null", config1);

        // Second call with the same class loader – should return the same Config instance
        Config config2 = resolver.getConfig(currentCl);
        assertSame("Subsequent calls with the same class loader must return the same Config instance",
                config1, config2);

        // Use a different class loader to ensure a distinct Config is created
        ClassLoader otherCl = new ClassLoader(null) { };
        Config configOther = resolver.getConfig(otherCl);
        assertNotNull("Config returned for a different class loader must not be null", configOther);
        assertNotSame("Configs for different class loaders must be distinct instances",
                config1, configOther);
    }
}
