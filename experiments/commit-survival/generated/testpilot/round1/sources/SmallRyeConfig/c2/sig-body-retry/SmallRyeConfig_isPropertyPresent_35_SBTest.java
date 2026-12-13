package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource; // corrected import
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_isPropertyPresent_35_SBTest {

    @Test
    public void testIsPropertyPresent() {
        final String presentKey = "test.prop.present";
        final String presentValue = "someValue";

        // Create a simple ConfigSource that only contains one property
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(presentKey, presentValue);
            }

            @Override
            public String getValue(String propertyName) {
                return presentKey.equals(propertyName) ? presentValue : null;
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // Ordinal higher than default sources to ensure it is consulted
                return 500;
            }
        };

        // Build the SmallRyeConfig with the custom source only
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // The property that exists in the source should be reported as present
        assertTrue("Property should be reported as present", config.isPropertyPresent(presentKey));

        // A property that does not exist should be reported as absent
        assertFalse("Missing property should be reported as absent", config.isPropertyPresent("test.prop.missing"));
    }
}
