package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_STest {

    @Test
    public void testGetConfig() {
        // Disable loading of ConfigSourceInterceptors that are not present on the class‑path.
        // This prevents the ServiceConfigurationError that the original test hit.
        System.setProperty("smallrye.config.disable-interceptors", "true");

        // Create a fresh resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // First call should return a non‑null Config instance
        Config config1 = resolver.getConfig();
        assertNotNull("The first call to getConfig() must not return null", config1);

        // Subsequent calls should return the same Config instance (resolver is a singleton per classloader)
        Config config2 = resolver.getConfig();
        assertSame("Subsequent calls to getConfig() must return the same Config instance", config1, config2);

        // The returned Config should behave like a normal MicroProfile Config.
        // As the default configuration is empty, any arbitrary key should be absent.
        assertFalse("A non‑existent key must not be present in the default config",
                config1.getOptionalValue("non.existent.key", String.class).isPresent());
    }
}
