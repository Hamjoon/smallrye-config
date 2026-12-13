package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_SBTest {

    @Test
    public void testGetConfig() {
        // Save the original context class loader so we can restore it after the test
        ClassLoader originalClassLoader = Thread.currentThread().getContextClassLoader();

        // Use an isolated class loader that does not contain the META‑INF/services files
        // which would otherwise trigger a ServiceConfigurationError because the
        // ServiceLoaderConfigSourceInterceptor class is not on the test classpath.
        ClassLoader isolatedClassLoader = new URLClassLoader(new URL[0], null);
        try {
            Thread.currentThread().setContextClassLoader(isolatedClassLoader);

            // Arrange: create a fresh resolver instance
            SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

            // Act: obtain the Config via the no‑arg method and via the ClassLoader overload
            Config configViaNoArg = resolver.getConfig();
            Config configViaClassLoader = resolver.getConfig(isolatedClassLoader);

            // Assert: both calls must return the same (non‑null) Config instance
            assertNotNull("Config returned by getConfig() must not be null", configViaNoArg);
            assertSame(
                    "getConfig() should delegate to getConfig(ClassLoader) and return the same instance",
                    configViaNoArg,
                    configViaClassLoader);
        } finally {
            // Restore the original context class loader to avoid side‑effects on other tests
            Thread.currentThread().setContextClassLoader(originalClassLoader);
        }
    }
}
