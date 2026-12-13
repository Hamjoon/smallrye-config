package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_26_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource containing a map‑style property
        Map<String, String> props = new HashMap<>();
        props.put("my.map.one", "1");
        props.put("my.map.two", "2");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // Required by the current ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig instance using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)   // correct method name
                .build();

        // 1. Existing map – should return an Optional containing the map
        Optional<Map<String, Integer>> optionalMap = config.getOptionalValues("my.map", String.class, Integer.class);
        assertTrue("Optional should be present for existing map", optionalMap.isPresent());

        Map<String, Integer> map = optionalMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // 2. Non‑existent map – should return an empty Optional
        Optional<Map<String, Integer>> missing = config.getOptionalValues("missing.map", String.class, Integer.class);
        assertFalse("Optional should be empty for missing map", missing.isPresent());
    }
}
