package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_25_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple map‑based ConfigSource
        Map<String, String> props = new HashMap<>();
        props.put("my.map.one", "1");
        props.put("my.map.two", "2");
        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig instance with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Existing map – should be present and correctly converted
        Optional<Map<String, Integer>> optMap = config.getOptionalValues("my.map", String.class, Integer.class);
        assertTrue("Optional map should be present", optMap.isPresent());

        Map<String, Integer> map = optMap.get();
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // 2. Non‑existent prefix – should return Optional.empty()
        Optional<Map<String, Integer>> missing = config.getOptionalValues("non.existent", String.class, Integer.class);
        assertFalse("Optional should be empty for a missing prefix", missing.isPresent());
    }
}
