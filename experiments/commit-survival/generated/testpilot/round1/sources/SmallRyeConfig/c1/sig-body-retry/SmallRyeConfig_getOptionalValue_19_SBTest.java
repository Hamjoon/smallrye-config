package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfig#getOptionalValue(String, Class)}.
 */
public class SmallRyeConfig_getOptionalValue_19_SBTest {

    @Test
    public void testGetOptionalValue() {
        // Prepare a simple in‑memory ConfigSource
        Map<String, String> data = new HashMap<>();
        data.put("my.prop", "123"); // integer value as string

        ConfigSource mapSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return data;
            }

            @Override
            public String getValue(String name) {
                return data.get(name);
            }

            @Override
            public String getName() {
                return "mapSource";
            }

            @Override
            public int getOrdinal() {
                // default ordinal for user‑provided sources
                return 100;
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // Existing property – should be present and correctly converted
        Optional<Integer> present = config.getOptionalValue("my.prop", Integer.class);
        assertTrue("Optional should be present for existing key", present.isPresent());
        assertEquals("Converted value should match the integer 123", Integer.valueOf(123), present.get());

        // Missing property – should be empty
        Optional<String> missing = config.getOptionalValue("non.existent", String.class);
        assertFalse("Optional should be empty for missing key", missing.isPresent());
    }
}
