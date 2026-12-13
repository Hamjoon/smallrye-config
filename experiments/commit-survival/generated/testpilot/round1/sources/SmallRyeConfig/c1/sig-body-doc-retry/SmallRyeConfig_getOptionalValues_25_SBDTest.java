package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

public class SmallRyeConfig_getOptionalValues_25_SBDTest {

    @Test
    public void testGetOptionalValues() {
        // Create a simple ConfigSource that holds a map of properties
        ConfigSource mapSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.map.key1", "10");
                props.put("my.map.key2", "20");
            }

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
                return "testMapSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig with the above source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // 1. Existing map property – should return a present Optional with the correct map
        Optional<Map<String, Integer>> optMap = config.getOptionalValues("my.map", String.class, Integer.class);
        assertTrue("Optional should be present for existing map property", optMap.isPresent());

        Map<String, Integer> map = optMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals("Key1 should map to 10", Integer.valueOf(10), map.get("key1"));
        assertEquals("Key2 should map to 20", Integer.valueOf(20), map.get("key2"));

        // 2. Missing property – should return an empty Optional
        Optional<Map<String, Integer>> missing = config.getOptionalValues("non.existent", String.class, Integer.class);
        assertFalse("Optional should be empty for a missing property", missing.isPresent());
    }
}
