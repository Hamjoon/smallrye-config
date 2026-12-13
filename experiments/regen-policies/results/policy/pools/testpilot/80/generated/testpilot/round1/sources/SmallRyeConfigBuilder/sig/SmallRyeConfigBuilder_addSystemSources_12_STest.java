package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addSystemSources_12_STest {

    @Test
    public void testAddSystemSources() {
        final String key = "smallrye.test.prop";
        final String testValue = "testValue";

        // Preserve any existing value for the key so we can restore it after the test
        final String original = System.getProperty(key);
        try {
            // Set a system property that should be picked up by the builder
            System.setProperty(key, testValue);

            // Build a config with system sources added
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            // Verify the fluent API returns the same builder instance
            assertSame("addSystemSources should return the builder itself", builder, builder.addSystemSources());

            SmallRyeConfig config = builder.build();

            // Verify that the system property is available through the config
            assertEquals("The config should contain the system property value", testValue, config.getValue(key, String.class));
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
