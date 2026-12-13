package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addSystemSources_12_SBTest {

    @Test
    public void testAddSystemSources() {
        final String key = "smallrye.test.prop";
        final String expected = "testValue";

        // Preserve any existing value for the key so we can restore it after the test
        final String original = System.getProperty(key);
        try {
            // Set a system property that the config should pick up
            System.setProperty(key, expected);

            // Build a config with system sources explicitly added
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addSystemSources()
                    .build();

            // Verify that the property is visible through the config
            assertEquals("System property should be resolved via the config", expected,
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
