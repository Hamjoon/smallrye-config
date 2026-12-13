package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addPropertiesSources_13_STest {

    @Test
    public void testAddPropertiesSources() {
        final String key = "my.test.prop";
        final String value = "value123";

        // Preserve any existing value for the key and ensure cleanup afterwards
        final String original = System.getProperty(key);
        try {
            System.setProperty(key, value);

            // Add the system properties source so that the property is visible to the config
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addSystemProperties()   // <-- fixed: include system properties
                    .build();

            // The property should be available via the built config
            assertEquals("Property from system properties should be visible",
                    value, config.getValue(key, String.class));
        } finally {
            // Restore original system property state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
