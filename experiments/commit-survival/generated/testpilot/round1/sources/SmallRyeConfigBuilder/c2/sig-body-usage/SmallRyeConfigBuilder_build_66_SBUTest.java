package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_build_66_SBUTest {

    @Test
    public void testBuild() {
        // Arrange: set a system property that will be picked up by the default sources
        final String key = "smallrye.test.prop";
        final String value = "42";
        String previous = System.setProperty(key, value);
        try {
            // Act: build a config that includes the default sources (system properties)
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()   // adds system properties, env vars, etc.
                    .build();

            // Assert: the returned object is a SmallRyeConfig
            assertNotNull("Config should not be null", config);
            assertThat(config, instanceOf(SmallRyeConfig.class));

            // Assert: the property we set is visible and correctly converted to int
            int intValue = config.getValue(key, int.class);
            assertEquals("The integer value read from the config must match the system property",
                    Integer.parseInt(value), intValue);
        } finally {
            // Clean‑up: restore the original system property (or clear it if it was absent)
            if (previous == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, previous);
            }
        }
    }
}
