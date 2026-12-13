package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_26_SBTest {

    @Test
    public void testGetOptionalValues() {
        // -----------------------------------------------------------------
        // 1. Build a SmallRyeConfig with a simple map‑style configuration source
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.map.one", "1");
        props.put("my.map.two", "2");
        // a minimal ConfigSource implementation
        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // 2. Retrieve the map using getOptionalValues(String, Class<K>, Class<V>)
        // -----------------------------------------------------------------
        Optional<Map<String, Integer>> optionalMap = config.getOptionalValues("my.map", String.class, Integer.class);

        // The optional must be present
        assertTrue("Optional map should be present", optionalMap.isPresent());

        Map<String, Integer> map = optionalMap.get();

        // Verify the map content
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals("Key 'one' should map to 1", Integer.valueOf(1), map.get("one"));
        assertEquals("Key 'two' should map to 2", Integer.valueOf(2), map.get("two"));

        // -----------------------------------------------------------------
        // 3. Verify that a non‑existent prefix yields an empty Optional
        // -----------------------------------------------------------------
        Optional<Map<String, Integer>> missing = config.getOptionalValues("non.existent", String.class, Integer.class);
        assertFalse("Optional should be empty for a missing prefix", missing.isPresent());
    }
}
