package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_SUTest {

    @Test
    public void testGetConfig() {
        // Create a fresh resolver instance (the class is a singleton in production,
        // but a new instance works for unit‑testing the behaviour of getConfig()).
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // First call must return a non‑null Config implementation.
        Config config1 = resolver.getConfig();
        assertNotNull("The first call to getConfig() should not return null", config1);

        // Subsequent calls must return the same Config instance (the resolver caches it).
        Config config2 = resolver.getConfig();
        assertSame("Subsequent calls to getConfig() should return the same Config instance", config1, config2);

        // Verify that the returned Config can actually resolve a property.
        // We use a system property because SmallRyeConfig reads from the system properties source by default.
        System.setProperty("smallrye.test.prop", "expectedValue");
        try {
            String value = config1.getValue("smallrye.test.prop", String.class);
            assertEquals("The Config should resolve the system property we set", "expectedValue", value);
        } finally {
            // Clean up the system property to avoid side‑effects on other tests.
            System.clearProperty("smallrye.test.prop");
        }
    }
}
