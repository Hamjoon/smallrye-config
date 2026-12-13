package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_build_66_SUTest {

    @Test
    public void testBuild() {
        // Arrange: set a system property that will be picked up by the default sources
        final String key = "smallrye.test.prop";
        final String value = "42";
        System.setProperty(key, value);

        try {
            // Act: build a config with the default sources (which include system properties)
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()
                    .build();

            // Assert: the builder returns a non‑null SmallRyeConfig instance
            assertNotNull("Config should not be null", config);
            assertTrue("Config should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);

            // Assert: the property we set is correctly resolved
            int resolved = config.getValue(key, int.class);
            assertEquals("Resolved value should match the system property", 42, resolved);
        } finally {
            // Clean up the system property to avoid side effects on other tests
            System.clearProperty(key);
        }
    }
}
