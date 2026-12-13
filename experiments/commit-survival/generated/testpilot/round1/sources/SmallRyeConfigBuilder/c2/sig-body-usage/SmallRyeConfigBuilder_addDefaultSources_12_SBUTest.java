package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_12_SBUTest {

    @Test
    public void testAddDefaultSources() {
        // Arrange: define a unique system property that we can later verify is read from the default sources
        final String key = "smallrye.config.test.prop";
        final String expectedValue = "testValue123";

        // Preserve any existing value so we can restore it after the test
        final String originalValue = System.getProperty(key);
        System.setProperty(key, expectedValue);

        try {
            // Act: build a SmallRyeConfig with default sources enabled
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()
                    .build();

            // Assert: the config should resolve the system property we set above
            String actualValue = config.getValue(key, String.class);
            assertEquals("The value should be read from the default system properties source",
                    expectedValue, actualValue);
        } finally {
            // Clean up: restore the original system property (or remove it if it was not set)
            if (originalValue != null) {
                System.setProperty(key, originalValue);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
