package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_SUTest {

    @Test
    public void testGetConfig() {
        // Arrange – set a known property that the config should be able to read
        final String key = "my.test.prop";
        final String expected = "hello";
        System.setProperty(key, expected);

        // Disable the default ServiceLoader based ConfigSourceInterceptor which is not
        // present on the test class‑path.  Setting the property to an empty value tells
        // SmallRye Config not to load any interceptors, avoiding the
        // ServiceConfigurationError seen before.
        final String interceptorProp = "smallrye.config.interceptors";
        final String previousInterceptorProp = System.getProperty(interceptorProp);
        System.setProperty(interceptorProp, "");

        try {
            // Act – obtain a resolver and request a Config instance
            SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
            Config config = resolver.getConfig();

            // Assert – the Config is not null and can resolve the property we set
            assertNotNull("Config should not be null", config);
            String actual = config.getValue(key, String.class);
            assertEquals("Config should return the system property value", expected, actual);

            // Assert – subsequent calls return the same Config instance (cached)
            Config secondConfig = resolver.getConfig();
            assertSame("Subsequent getConfig() calls should return the same instance", config, secondConfig);
        } finally {
            // Clean up the system property to avoid side‑effects on other tests
            System.clearProperty(key);
            if (previousInterceptorProp != null) {
                System.setProperty(interceptorProp, previousInterceptorProp);
            } else {
                System.clearProperty(interceptorProp);
            }
        }
    }
}
