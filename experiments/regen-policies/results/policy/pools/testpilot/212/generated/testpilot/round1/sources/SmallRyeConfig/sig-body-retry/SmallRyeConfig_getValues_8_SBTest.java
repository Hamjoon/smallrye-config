package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_8_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a simple in‑memory ConfigSource with map‑style properties
        Map<String, String> props = new HashMap<>();
        props.put("my.map.1", "10");
        props.put("my.map.2", "20");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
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

            // Required for newer versions of the ConfigSource interface
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig instance using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Retrieve the map as Integer keys and Integer values
        Map<Integer, Integer> result = config.getValues("my.map", Integer.class, Integer.class);

        // Verify the map content
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly 2 entries", 2, result.size());
        assertTrue("Map should contain key 1", result.containsKey(1));
        assertTrue("Map should contain key 2", result.containsKey(2));
        assertEquals("Value for key 1 should be 10", Integer.valueOf(10), result.get(1));
        assertEquals("Value for key 2 should be 20", Integer.valueOf(20), result.get(2));

        // Verify that a non‑existent prefix yields an empty map
        Map<Integer, Integer> empty = config.getValues("non.existent", Integer.class, Integer.class);
        assertNotNull("Empty map must not be null", empty);
        assertTrue("Empty map should be empty", empty.isEmpty());
    }
}
