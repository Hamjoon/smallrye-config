package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_releaseConfig_7_STest {

    private static final String DISABLE_INTERCEPTORS = "smallrye.config.disable-interceptors";
    private String previousValue;

    @Before
    public void setUp() {
        // Preserve any existing value and disable the interceptor loading that triggers the ServiceConfigurationError
        previousValue = System.getProperty(DISABLE_INTERCEPTORS);
        System.setProperty(DISABLE_INTERCEPTORS, "true");
    }

    @After
    public void tearDown() {
        // Restore the original property value
        if (previousValue != null) {
            System.setProperty(DISABLE_INTERCEPTORS, previousValue);
        } else {
            System.clearProperty(DISABLE_INTERCEPTORS);
        }
    }

    @Test
    public void testReleaseConfig() {
        // Create a fresh resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use a distinct ClassLoader so the test does not interfere with other class‑loader scoped configs
        ClassLoader testClassLoader = new ClassLoader(this.getClass().getClassLoader()) {
        };

        // Obtain a Config instance for the test ClassLoader
        Config firstConfig = resolver.getConfig(testClassLoader);
        assertNotNull("First config should not be null", firstConfig);

        // Release the Config associated with the test ClassLoader
        resolver.releaseConfig(testClassLoader);

        // Obtain a new Config instance for the same ClassLoader
        Config secondConfig = resolver.getConfig(testClassLoader);
        assertNotNull("Second config should not be null", secondConfig);

        // The resolver should have created a new Config after release, so the instances must differ
        assertNotSame("Config should be recreated after release", firstConfig, secondConfig);
    }
}
