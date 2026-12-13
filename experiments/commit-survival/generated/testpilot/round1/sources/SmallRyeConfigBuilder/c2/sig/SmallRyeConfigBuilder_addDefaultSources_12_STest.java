package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_12_STest {

    @Test
    public void testAddDefaultSources() {
        final String key = "test.prop.12345";
        final String expected = "value123";

        // Set a unique system property before building the config
        String previous = System.getProperty(key);
        System.setProperty(key, expected);
        try {
            // Build the config with default sources
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            builder.addDefaultSources();
            SmallRyeConfig config = builder.build();

            // Verify that the system property is visible through the config
            String actual = config.getValue(key, String.class);
            assertEquals("System property should be resolved via default sources", expected, actual);

            // Verify that a ConfigSource with a name containing 'System' is present
            boolean foundSystemSource = false;
            for (ConfigSource source : config.getConfigSources()) {
                if (source.getName().toLowerCase().contains("system")) {
                    foundSystemSource = true;
                    break;
                }
            }
            assertTrue("A ConfigSource representing system properties should be present", foundSystemSource);
        } finally {
            // Clean up the system property to avoid side‑effects for other tests
            if (previous != null) {
                System.setProperty(key, previous);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
