package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_SUTest {

    /**
     * The original test failed because the {@code ServiceLoaderConfigSourceInterceptor}
     * implementation could not be found on the class‑path.  SmallRye loads interceptors
     * via {@code java.util.ServiceLoader} unless the {@code smallrye.config.interceptors}
     * property is set to an empty value.  By setting this property before the first
     * call to {@code resolver.getConfig()} we prevent the faulty service loading and
     * the test can exercise the normal caching behaviour of the resolver.
     */
    @Test
    public void testGetConfig() {
        // Resolve the provider via the MicroProfile SPI to ensure we are using the SmallRye implementation
        ConfigProviderResolver resolver = ConfigProviderResolver.instance();
        assertTrue("Resolver should be an instance of SmallRyeConfigProviderResolver",
                resolver instanceof SmallRyeConfigProviderResolver);

        // Prevent loading of the missing ServiceLoaderConfigSourceInterceptor
        System.setProperty("smallrye.config.interceptors", "");

        // First call – should return a non‑null Config instance
        Config config1 = resolver.getConfig();
        assertNotNull("First call to getConfig() must not return null", config1);

        // Second call – SmallRye caches the Config, so the same instance should be returned
        Config config2 = resolver.getConfig();
        assertSame("Subsequent calls to getConfig() must return the same Config instance", config1, config2);

        // Verify that the Config can resolve a known default property (profile defaults to "default")
        String profile = config1.getValue("smallrye.config.profile", String.class);
        assertNotNull("Config should contain the default profile property", profile);
        assertEquals("Default profile should be 'default'", "default", profile);
    }
}
