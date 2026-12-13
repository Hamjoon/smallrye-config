package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_SBUTest {

    @Test
    public void testGetConfig() {
        // Prepare a system property that the default SmallRye config source (system properties) will expose
        final String key = "smallrye.test.prop";
        final String value = "hello-world";
        System.setProperty(key, value);

        try {
            // Create a fresh resolver instance
            SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

            // First call – should return a non‑null Config instance
            Config config1 = resolver.getConfig();
            assertNotNull("Config should not be null on first call", config1);

            // The Config should be able to read the system property we set above
            String retrieved = config1.getValue(key, String.class);
            assertEquals("Config should expose system properties", value, retrieved);

            // Second call – should return the same Config instance (cached per class‑loader)
            Config config2 = resolver.getConfig();
            assertSame("Subsequent calls must return the same Config instance", config1, config2);
        } finally {
            // Clean up the system property to avoid side‑effects on other tests
            System.clearProperty(key);
        }
    }
}
