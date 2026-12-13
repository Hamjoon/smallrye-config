package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_12_SBTest {

    @Test
    public void testAddDefaultSources() {
        final String key = "test.add.default.sources";
        final String expectedValue = "myValue";

        // Preserve any existing value for the key
        final String originalValue = System.getProperty(key);
        try {
            // Set a system property that should be picked up by the default sources
            System.setProperty(key, expectedValue);

            // Build the configuration with default sources enabled
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            builder.addDefaultSources(); // the method under test
            SmallRyeConfig config = builder.build();

            // Verify that the property is available via the built config
            String actualValue = config.getValue(key, String.class);
            assertEquals("The value from the default system property source should be present",
                         expectedValue, actualValue);
        } finally {
            // Restore the original system property state
            if (originalValue != null) {
                System.setProperty(key, originalValue);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
