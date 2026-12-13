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
        // Preserve any existing value so we can restore it later
        previousValue = System.getProperty(DISABLE_INTERCEPTORS);
        // Disable loading of ConfigSourceInterceptor implementations that are not present on the test classpath
        System.setProperty(DISABLE_INTERCEPTORS, "true");
    }

    @After
    public void tearDown() {
        // Restore the original system property value (or clear it if it was not set)
        if (previousValue != null) {
            System.setProperty(DISABLE_INTERCEPTORS, previousValue);
        } else {
            System.clearProperty(DISABLE_INTERCEPTORS);
        }
    }

    @Test
    public void testReleaseConfig() {
        // Obtain the resolver (it is a regular class, not a singleton in this test)
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use the current thread's context class loader as the test class loader
        ClassLoader testClassLoader = Thread.currentThread().getContextClassLoader();

        // First call should create and cache a Config instance
        Config firstConfig = resolver.getConfig(testClassLoader);
        assertNotNull("First config should not be null", firstConfig);

        // Subsequent call without releasing should return the same cached instance
        Config cachedConfig = resolver.getConfig(testClassLoader);
        assertSame("Config should be cached and identical before release", firstConfig, cachedConfig);

        // Release the cached Config for the given class loader
        resolver.releaseConfig(testClassLoader);

        // After release, a new Config instance should be created
        Config secondConfig = resolver.getConfig(testClassLoader);
        assertNotNull("Second config should not be null after release", secondConfig);
        assertNotSame("Config should be recreated after release", firstConfig, secondConfig);
    }
}
