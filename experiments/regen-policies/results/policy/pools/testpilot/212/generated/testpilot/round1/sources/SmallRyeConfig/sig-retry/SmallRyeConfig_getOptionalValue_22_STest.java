package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource; // corrected import
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValue_22_STest {

    @Test
    public void testGetOptionalValue() {
        // Prepare a simple ConfigSource with a known property
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "123"); // integer value as string
        ConfigSource source = new ConfigSource() {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }
        };

        // Build the SmallRyeConfig using only the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Existing property – should be present and correctly converted to Integer
        Optional<Integer> present = config.getOptionalValue("my.prop", Integer.class);
        assertTrue("Optional should be present for existing key", present.isPresent());
        assertEquals("Converted value should match the integer 123", Integer.valueOf(123), present.get());

        // Missing property – should be empty
        Optional<String> missing = config.getOptionalValue("non.existent", String.class);
        assertFalse("Optional should be empty for missing key", missing.isPresent());
    }
}
