package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_27_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a config source with map‑style properties
        Map<String, String> props = new HashMap<>();
        props.put("my.map[one]", "1");
        props.put("my.map[two]", "2");

        ConfigSource testSource = new ConfigSource() {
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

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Expected map after conversion
        Map<String, Integer> expected = new HashMap<>();
        expected.put("one", 1);
        expected.put("two", 2);

        // Retrieve the optional map using the appropriate converters
        Optional<Map<String, Integer>> optionalMap = config.getOptionalValues(
                "my.map",
                Converters::toString,
                s -> Integer.valueOf(s));

        // Verify that the map is present and correctly converted
        assertTrue("Optional map should be present", optionalMap.isPresent());
        assertEquals("Converted map does not match expected", expected, optionalMap.get());

        // Verify that a non‑existent map name yields an empty Optional
        Optional<Map<String, Integer>> missing = config.getOptionalValues(
                "missing.map",
                Converters::toString,
                s -> Integer.valueOf(s));
        assertFalse("Optional should be empty for missing map", missing.isPresent());
    }
}
