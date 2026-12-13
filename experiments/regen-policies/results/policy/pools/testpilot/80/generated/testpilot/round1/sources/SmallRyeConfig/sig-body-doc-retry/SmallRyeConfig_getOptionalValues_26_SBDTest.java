package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Map;
import java.util.Optional;
import java.util.HashMap;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_26_SBDTest {

    /**
     * Verifies that {@code SmallRyeConfig#getOptionalValues(String, Class, Class)} correctly
     * returns an {@link Optional} containing a map when the prefixed properties exist,
     * and {@link Optional#empty()} when they do not.
     */
    @Test
    public void testGetOptionalValues() {
        // ----------------------------------------------------------------------
        // 1. Build a configuration containing a map‑like set of properties:
        //    my.map.key1 = 10
        //    my.map.key2 = 20
        // ----------------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "10");
        props.put("my.map.key2", "20");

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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // ----------------------------------------------------------------------
        // 2. Retrieve the map using getOptionalValues – keys as String, values as Integer
        // ----------------------------------------------------------------------
        Optional<Map<String, Integer>> optionalMap = config.getOptionalValues("my.map", String.class, Integer.class);
        assertTrue("Optional should be present when properties exist", optionalMap.isPresent());

        Map<String, Integer> map = optionalMap.get();
        assertEquals("Map should contain exactly two entries", 2, map.size());
        assertEquals("Key 'key1' should map to 10", Integer.valueOf(10), map.get("key1"));
        assertEquals("Key 'key2' should map to 20", Integer.valueOf(20), map.get("key2"));

        // ----------------------------------------------------------------------
        // 3. Request a non‑existent prefix – should yield Optional.empty()
        // ----------------------------------------------------------------------
        Optional<Map<String, Integer>> missing = config.getOptionalValues("non.existent", String.class, Integer.class);
        assertFalse("Optional should be empty when no matching properties are found", missing.isPresent());
    }
}
