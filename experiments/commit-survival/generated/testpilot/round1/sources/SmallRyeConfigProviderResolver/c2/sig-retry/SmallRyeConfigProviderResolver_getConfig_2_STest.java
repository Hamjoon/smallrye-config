package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_2_STest {

    private static final String DISABLE_INTERCEPTORS = "smallrye.config.disable-config-source-interceptors";

    private String previousValue;

    @Before
    public void setUp() {
        // Preserve any existing value so we can restore it after the test
        previousValue = System.getProperty(DISABLE_INTERCEPTORS);
        // Disable loading of ConfigSourceInterceptor implementations – the test environment does not
        // contain the default interceptor implementation and would otherwise throw a
        // ServiceConfigurationError.
        System.setProperty(DISABLE_INTERCEPTORS, "true");
    }

    @After
    public void tearDown() {
        // Restore the original system‑property value (or clear it if it was not set)
        if (previousValue == null) {
            System.clearProperty(DISABLE_INTERCEPTORS);
        } else {
            System.setProperty(DISABLE_INTERCEPTORS, previousValue);
        }
    }

    @Test
    public void testGetConfig() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // 1. Passing null should use the thread‑context ClassLoader
        Config configFromNull = resolver.getConfig(null);
        assertNotNull("Config returned for null ClassLoader must not be null", configFromNull);

        // 2. Passing the same ClassLoader explicitly must return the same Config instance
        Config configFromContext = resolver.getConfig(Thread.currentThread().getContextClassLoader());
        assertSame("Config instances for the same ClassLoader must be identical", configFromNull, configFromContext);

        // 3. A different ClassLoader must yield a different Config instance
        ClassLoader isolatedCl = new URLClassLoader(new URL[0], null);
        Config configFromIsolated = resolver.getConfig(isolatedCl);
        assertNotNull("Config returned for a new ClassLoader must not be null", configFromIsolated);
        assertNotSame("Config instances for different ClassLoaders must not be identical", configFromNull, configFromIsolated);

        // 4. Subsequent calls with the same new ClassLoader must return the same Config instance
        Config configFromIsolatedAgain = resolver.getConfig(isolatedCl);
        assertSame(
                "Repeated calls with the same ClassLoader must return the same Config instance",
                configFromIsolated,
                configFromIsolatedAgain);
    }
}
