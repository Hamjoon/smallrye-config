package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_isPropertyPresent_39_SDTest {

    @Test
    public void testIsPropertyPresent() {
        final String presentKey = "test.prop.present";
        final String presentValue = "someValue";

        // Set a system property so that the default config source can see it
        System.setProperty(presentKey, presentValue);
        try {
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // includes system properties
                    .addDiscoveredSources()
                    .addDiscoveredConverters()
                    .build();

            // The property we added should be reported as present
            assertTrue("Property should be present", config.isPropertyPresent(presentKey));

            // A random property that we never defined must be reported as absent
            assertFalse("Property should be absent", config.isPropertyPresent("non.existent.property"));
        } finally {
            // Clean up the system property to avoid side‑effects on other tests
            System.clearProperty(presentKey);
        }
    }
}
