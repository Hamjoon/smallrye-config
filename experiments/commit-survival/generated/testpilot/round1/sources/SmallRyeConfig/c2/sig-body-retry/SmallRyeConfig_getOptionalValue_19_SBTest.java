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
        // Prepare a simple in‑memory config source
        Map<String, String> props = new HashMap<>();
        props.put("app.timeout", "30");
        props.put("app.name", "SmallRye");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over defaults
                return 500;
            }
        };

        // Build the configuration with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Existing key – should return a populated Optional with the converted value
        Optional<Integer> timeout = config.getOptionalValue("app.timeout", Integer.class);
        assertTrue("Optional should be present for existing key", timeout.isPresent());
        assertEquals("Converted value should match the property", Integer.valueOf(30), timeout.get());

        // Existing key with String type – no conversion needed
        Optional<String> name = config.getOptionalValue("app.name", String.class);
        assertTrue(name.isPresent());
        assertEquals("SmallRye", name.get());

        // Missing key – should return an empty Optional
        Optional<Long> missing = config.getOptionalValue("app.missing", Long.class);
        assertFalse("Optional should be empty for missing key", missing.isPresent());
    }
}
