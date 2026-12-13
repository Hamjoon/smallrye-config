package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_isPropertyPresent_35_SBTest {

    @Test
    public void testIsPropertyPresent() {
        // Prepare a simple ConfigSource with a present property, a null‑valued property and no entry for a missing one
        Map<String, String> data = new HashMap<>();
        data.put("present.prop", "someValue");
        data.put("null.prop", null); // explicit null value

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                // Return an unmodifiable view to avoid accidental mutation by the config engine
                return Collections.unmodifiableMap(data);
            }

            @Override
            public String getValue(String propertyName) {
                // Return the value from the map (may be null)
                return data.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // Ordinal high enough to be considered before default sources
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Required by ConfigSource in newer versions
                return Collections.unmodifiableSet(data.keySet());
            }
        };

        // Build the SmallRyeConfig instance using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Property that exists and has a non‑null value → should be reported as present
        assertTrue("present.prop should be reported as present", config.isPropertyPresent("present.prop"));

        // Property that exists but its value is null → should be reported as not present
        assertFalse("null.prop should be reported as not present", config.isPropertyPresent("null.prop"));

        // Property that does not exist at all → should be reported as not present
        assertFalse("missing.prop should be reported as not present", config.isPropertyPresent("missing.prop"));
    }
}
