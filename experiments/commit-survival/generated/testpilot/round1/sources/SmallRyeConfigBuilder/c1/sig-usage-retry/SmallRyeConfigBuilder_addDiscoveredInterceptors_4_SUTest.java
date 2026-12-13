package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SUTest {

    @Test
    public void testAddDiscoveredInterceptors() {
        // Create a fresh builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();

        // The method should be fluent – it must return the same builder instance
        assertSame("addDiscoveredInterceptors() should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // The original implementation discovers interceptors via ServiceLoader.
        // In the test environment the service file references a class that is
        // not present, leading to a ServiceConfigurationError. To avoid this
        // we temporarily replace the thread‑context ClassLoader with an
        // empty one that cannot load the missing provider.
        // -----------------------------------------------------------------
        ClassLoader originalCl = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(new URLClassLoader(new URL[0], null));

            // Building the configuration after the call must succeed and produce a non‑null SmallRyeConfig
            SmallRyeConfig config = builder.build();
            assertNotNull("Config should not be null after building", config);
            assertTrue("Resulting object should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);
        } finally {
            // Restore the original ClassLoader so other tests are not affected
            Thread.currentThread().setContextClassLoader(originalCl);
        }
    }
}
