package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getRawValue_21_SDTest {

    @Test
    public void testGetRawValue() {
        final String key = "my.test.prop";
        final String value = "rawValue";

        // Install a temporary system property that the default config source will pick up.
        String previous = System.getProperty(key);
        System.setProperty(key, value);
        try {
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // includes SystemPropertiesConfigSource
                    .addDiscoveredSources()
                    .addDiscoveredConverters()
                    .build();

            // The raw value should be exactly what we set.
            assertEquals("The raw value should match the system property", value, config.getRawValue(key));

            // A non‑existent property must return null.
            assertNull("Missing property should yield null", config.getRawValue("does.not.exist"));
        } finally {
            // Restore the original system property (or clear it) to avoid side effects.
            if (previous != null) {
                System.setProperty(key, previous);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
