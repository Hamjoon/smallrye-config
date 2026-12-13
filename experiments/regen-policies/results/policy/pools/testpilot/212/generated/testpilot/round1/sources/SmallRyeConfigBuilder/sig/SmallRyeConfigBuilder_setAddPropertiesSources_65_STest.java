package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddPropertiesSources_65_STest {

    @Test
    public void testSetAddPropertiesSources() {
        final String key = "smallrye.test.prop";
        final String value = "myValue";

        // Preserve any existing value and set the test system property
        String previous = System.getProperty(key);
        System.setProperty(key, value);
        try {
            // Builder with the default behaviour (addPropertiesSources = true)
            SmallRyeConfig configDefault = new SmallRyeConfigBuilder().build();
            assertEquals("Property should be resolved when addPropertiesSources is true",
                    value, configDefault.getOptionalValue(key, String.class).orElse(null));

            // Builder with addPropertiesSources explicitly disabled
            SmallRyeConfig configNoProps = new SmallRyeConfigBuilder()
                    .setAddPropertiesSources(false)
                    .build();
            assertFalse("Property should NOT be resolved when addPropertiesSources is false",
                    configNoProps.getOptionalValue(key, String.class).isPresent());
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
