package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addSystemSources_12_STest {

    @Test
    public void testAddSystemSources() {
        final String key = "smallrye.test.prop";
        final String expected = "testValue";

        // Preserve any existing value for the key
        final String original = System.getProperty(key);
        try {
            // Set a system property that we expect to be picked up
            System.setProperty(key, expected);

            // Build a config that includes system sources
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            builder.addSystemSources();
            SmallRyeConfig config = builder.build();

            // Verify that the property is available via the config
            assertEquals("System property should be resolved from config", expected,
                    config.getValue(key, String.class));
        } finally {
            // Restore the original system property state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
