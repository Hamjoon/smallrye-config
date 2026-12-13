package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_11_SBTest {

    @Test
    public void testAddDefaultSources() {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Call addDefaultSources() and verify the fluent API returns the same builder
        SmallRyeConfigBuilder returned = builder.addDefaultSources();
        assertSame("addDefaultSources() should return the same builder instance", builder, returned);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Verify that a known system property (which is provided by the default system properties source)
        // is available in the resulting configuration. This proves that the default sources have been added.
        String javaVersionFromConfig = config.getValue("java.version", String.class);
        assertNotNull("java.version should be present when default sources are added", javaVersionFromConfig);
        assertEquals("java.version from config should match the system property",
                System.getProperty("java.version"), javaVersionFromConfig);
    }
}
