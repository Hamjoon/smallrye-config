package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_8_STest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource with map‑style properties
        final Map<String, String> props = new HashMap<>();
        props.put("my.map.one", "1");
        props.put("my.map.two", "2");
        props.put("my.map.three", "3");

        ConfigSource source = new ConfigSource() {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over defaults
                return 500;
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Retrieve the map using getValues
        Map<String, Integer> result = config.getValues("my.map", String.class, Integer.class);

        // Verify that all entries are present and correctly converted
        assertEquals("Map size should be 3", 3, result.size());
        assertEquals(Integer.valueOf(1), result.get("one"));
        assertEquals(Integer.valueOf(2), result.get("two"));
        assertEquals(Integer.valueOf(3), result.get("three"));

        // Verify that a non‑existent prefix yields an empty map
        Map<String, Integer> empty = config.getValues("non.existent", String.class, Integer.class);
        assertTrue("Result for unknown prefix should be empty", empty.isEmpty());
    }
}
