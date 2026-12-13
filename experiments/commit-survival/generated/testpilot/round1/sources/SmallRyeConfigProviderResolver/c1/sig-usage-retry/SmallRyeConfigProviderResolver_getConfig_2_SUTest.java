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

/**
 * Dummy implementation of {@link ConfigSourceInterceptor} required by the
 * {@code META-INF/services/io.smallrye.config.ConfigSourceInterceptor} entry that
 * the SmallRye Config library expects to find. The real implementation is not needed
 * for this test – we only need a class with the correct name so that the
 * {@link java.util.ServiceLoader} can load it without throwing a
 * {@code ServiceConfigurationError}.
 */
class ServiceLoaderConfigSourceInterceptor implements ConfigSourceInterceptor {

    @Override
    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
        // Simply delegate to the next interceptor / config source in the chain.
        return context.proceed(name);
    }

    // The default {@code init} method from the interface is sufficient; no
    // additional initialization is required for the test.
}
