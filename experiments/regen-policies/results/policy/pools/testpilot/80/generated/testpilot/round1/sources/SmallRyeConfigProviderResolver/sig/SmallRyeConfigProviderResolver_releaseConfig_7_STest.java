package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_releaseConfig_7_STest {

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
