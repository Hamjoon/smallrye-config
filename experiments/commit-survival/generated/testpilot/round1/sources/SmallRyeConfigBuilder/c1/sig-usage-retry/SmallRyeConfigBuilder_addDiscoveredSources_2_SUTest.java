package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredSources_2_SUTest {

    @Test
    public void testAddDiscoveredSources() {
        // Preserve the original context class loader and restore it after the test
        ClassLoader originalCl = Thread.currentThread().getContextClassLoader();
        try {
            // Use the current class loader as the context class loader – this is where the
            // ServiceLoader will look for discovered ConfigSourceProvider implementations.
            Thread.currentThread().setContextClassLoader(originalCl);

            // Create a new builder and invoke the method under test
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            SmallRyeConfigBuilder returned = builder.addDiscoveredSources();

            // The method is fluent, so it must return the same builder instance
            assertSame("addDiscoveredSources() should return the same builder instance", builder, returned);

            // Build the configuration and verify that a config object is produced
            SmallRyeConfig config = builder.build();
            assertNotNull("Config should not be null after building", config);

            // The configuration must contain at least one config source (e.g., system properties,
            // environment variables, or any discovered source). An empty source list would indicate
            // that the discovery mechanism failed to add any sources.
            assertTrue("Config should contain at least one ConfigSource",
                    config.getConfigSources().iterator().hasNext());
        } finally {
            // Restore the original context class loader to avoid side‑effects for other tests
            Thread.currentThread().setContextClassLoader(originalCl);
        }
    }
}
