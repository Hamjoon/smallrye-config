package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getRawValue_21_SBTest {

    @Test
    public void testGetRawValue() {
        final String key = "smallrye.test.raw";
        final String expected = "rawValue123";

        // Preserve any existing value and set the test system property
        final String previous = System.getProperty(key);
        System.setProperty(key, expected);

        try {
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // includes system properties
                    .addDiscoveredSources()
                    .addDiscoveredConverters()
                    .build();

            // The key we set should be returned unchanged
            assertEquals(expected, config.getRawValue(key));

            // A key that does not exist must yield null
            assertNull(config.getRawValue("smallrye.test.missing"));
        } finally {
            // Restore the original system property state
            if (previous != null) {
                System.setProperty(key, previous);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
