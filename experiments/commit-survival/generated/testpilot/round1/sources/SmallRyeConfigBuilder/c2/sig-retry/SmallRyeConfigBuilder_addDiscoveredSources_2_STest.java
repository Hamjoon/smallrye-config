package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredSources_2_STest {

    @Test
    public void testAddDiscoveredSources() {
        // Create a new builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Add the default sources first – this brings in the system properties source
        builder.addDefaultSources();

        // Verify the fluent API – the method should return the same builder instance
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();
        assertSame("addDiscoveredSources() must return the same builder instance", builder, returned);

        // Build the configuration
        SmallRyeConfig config = builder.build();
        assertNotNull("Config should not be null after building", config);

        // The discovered sources (combined with the default ones) should include the system properties source
        boolean hasSystemProperties = false;
        for (ConfigSource source : config.getConfigSources()) {
            if (source.getName().toLowerCase().contains("system")) {
                hasSystemProperties = true;
                break;
            }
        }
        assertTrue("Discovered sources should contain a system properties source", hasSystemProperties);
    }
}
