package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_10_SDTest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource backed by a Map
        final Map<String, String> props = new HashMap<>();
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
        };

        // Build the configuration
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Use the getValues method to retrieve a Map<String,Integer>
        IntFunction<Map<String, Integer>> mapFactory = size -> new HashMap<>(size);
        Map<String, Integer> result = config.getValues(
                "my.map",
                Converters.STRING,
                Converters.INTEGER,
                mapFactory);

        // Verify the map is correctly populated
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly 2 entries", 2, result.size());
        assertEquals(Integer.valueOf(10), result.get("key1"));
        assertEquals(Integer.valueOf(20), result.get("key2"));

        // Verify that a non‑existent property returns null (as per Javadoc)
        Map<String, Integer> missing = config.getValues(
                "non.existent",
                Converters.STRING,
                Converters.INTEGER,
                mapFactory);
        assertNull("Missing property should yield null", missing);
    }
}
