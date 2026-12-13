package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_28_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource backed by a Map
        Map<String, String> props = new HashMap<>();
        props.put("test.map.foo", "123");
        props.put("test.map.bar", "456");
        ConfigSource source = new ConfigSource() {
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
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source)
                .build();

        // Converters for key (String) and value (Integer)
        SmallRyeConfig.Converter<String> keyConverter = Converters.newConverter(String.class);
        SmallRyeConfig.Converter<Integer> valueConverter = Converters.newConverter(Integer.class);

        // Use a LinkedHashMap factory to preserve insertion order (just to test the factory)
        IntFunction<Map<String, Integer>> mapFactory = LinkedHashMap::new;

        // Retrieve the optional map
        Optional<Map<String, Integer>> optionalMap = config.getOptionalValues(
                "test.map", keyConverter, valueConverter, mapFactory);

        // Verify that the map is present and contains the expected entries
        assertTrue("Optional map should be present", optionalMap.isPresent());
        Map<String, Integer> map = optionalMap.get();
        assertEquals("Map should contain 2 entries", 2, map.size());
        assertEquals(Integer.valueOf(123), map.get("foo"));
        assertEquals(Integer.valueOf(456), map.get("bar"));

        // Verify that the map implementation is the one supplied by the factory
        assertTrue("Map should be a LinkedHashMap", map instanceof LinkedHashMap);

        // Also verify the behaviour when the prefix does not exist
        Optional<Map<String, Integer>> emptyOptional = config.getOptionalValues(
                "non.existent", keyConverter, valueConverter, HashMap::new);
        assertFalse("Optional should be empty for a non‑existent prefix", emptyOptional.isPresent());
    }
}
