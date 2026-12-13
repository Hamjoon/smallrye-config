package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredSources_2_STest {

    @Test
    public void testAddDiscoveredSources() {
        // Create a new builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Add the default sources (system properties, environment variables, etc.)
        // and then the discovered sources. The fluent API should return the same
        // builder instance after each call.
        builder.addDefaultSources(); // ensure system properties are present
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();
        assertSame("addDiscoveredSources should return the same builder instance", builder, returned);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Verify that a well‑known system property (provided by the default
        // SystemPropertiesConfigSource) is available through the built config.
        // This proves that the sources were indeed added.
        String expectedJavaVersion = System.getProperty("java.version");
        String actualJavaVersion = config.getValue("java.version", String.class);
        assertEquals("System properties source should provide java.version",
                expectedJavaVersion, actualJavaVersion);
    }
}
