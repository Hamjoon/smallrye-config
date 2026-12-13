package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_11_STest {

    @Test
    public void testAddDefaultSources() {
        // Arrange: set a system property that should be picked up by the default sources
        final String key = "my.test.prop";
        final String expected = "value123";
        String previous = System.getProperty(key);
        System.setProperty(key, expected);

        try {
            // Act: build a config with the default sources added
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            builder.addDefaultSources();
            SmallRyeConfig config = builder.build();

            // Assert: the value from the system property is available via the config
            String actual = config.getValue(key, String.class);
            assertEquals("The config should contain the system property added before building", expected, actual);
        } finally {
            // Clean up: restore the original system property (or clear it)
            if (previous != null) {
                System.setProperty(key, previous);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
