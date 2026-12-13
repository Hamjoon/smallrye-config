package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_26_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a map‑based config source with a map property
        Map<String, String> props = new HashMap<>();
        props.put("my.map[one]", "1");
        props.put("my.map[two]", "2");

        // Create a simple ConfigSource that delegates to the map above
        ConfigSource mapSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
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
                // Use a high ordinal to ensure it overrides any defaults
                return 500;
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // Retrieve the map using the method under test
        Converter<String> keyConverter = Converters.newStringConverter();
        Converter<Integer> valueConverter = Converters.newIntegerConverter();

        Optional<Map<String, Integer>> optionalMap = config.getOptionalValues(
                "my.map", keyConverter, valueConverter);

        // Verify that the map is present and correctly converted
        assertTrue("Optional map should be present", optionalMap.isPresent());
        Map<String, Integer> map = optionalMap.get();
        assertEquals("Map should contain two entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Verify that a non‑existent property yields an empty Optional
        Optional<Map<String, Integer>> missing = config.getOptionalValues(
                "missing.map", keyConverter, valueConverter);
        assertFalse("Optional should be empty for missing property", missing.isPresent());
    }
}
