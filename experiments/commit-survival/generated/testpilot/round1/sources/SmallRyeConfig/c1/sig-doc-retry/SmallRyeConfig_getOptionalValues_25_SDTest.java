package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.Map;
import java.util.Optional;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfig#getOptionalValues(String, Class, Class)}.
 */
public class SmallRyeConfig_getOptionalValues_25_SDTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple map‑based config source
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "10");
        props.put("my.map.key2", "20");
        props.put("other.prop", "foo");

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
                return 100;
            }
        };

        // Build the configuration using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // 1️⃣ Existing map – should be present and correctly converted
        Optional<Map<String, Integer>> optMap = config.getOptionalValues("my.map", String.class, Integer.class);
        assertTrue("Optional map should be present", optMap.isPresent());

        Map<String, Integer> map = optMap.get();
        assertEquals("Map should contain two entries", 2, map.size());
        assertEquals(Integer.valueOf(10), map.get("key1"));
        assertEquals(Integer.valueOf(20), map.get("key2"));

        // 2️⃣ Non‑existent prefix – should yield an empty Optional
        Optional<Map<String, Integer>> empty = config.getOptionalValues("missing.prefix", String.class, Integer.class);
        assertFalse("Optional should be empty for unknown prefix", empty.isPresent());
    }
}
