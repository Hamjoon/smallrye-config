package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.*;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_SUTest {

    private static final String DISABLE_INTERCEPTORS = "smallrye.config.disable-interceptors";

    @BeforeClass
    public static void setUpClass() {
        // Disable loading of ConfigSourceInterceptor implementations via ServiceLoader.
        // This prevents the ServiceConfigurationError caused by a missing interceptor class.
        System.setProperty(DISABLE_INTERCEPTORS, "true");
    }

    @AfterClass
    public static void tearDownClass() {
        System.clearProperty(DISABLE_INTERCEPTORS);
    }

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
