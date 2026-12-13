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

public class SmallRyeConfig_getValues_7_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a simple in‑memory ConfigSource with map‑style properties
        Map<String, String> props = new HashMap<>();
        props.put("my.map.first", "100");
        props.put("my.map.second", "200");
        // a property that does NOT belong to the map – it must be ignored
        props.put("other.prop", "ignored");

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
                // high ordinal to make sure it wins over defaults
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()          // include system / env sources (won’t interfere)
                .addDiscoveredSources()       // include any discovered sources
                .addConfigSources(source)     // our test source
                .build();

        // Exercise the method under test
        Map<String, Integer> result = config.getValues("my.map", String.class, Integer.class);

        // Verify the map contains exactly the two entries we defined, correctly converted
        assertEquals("Map size should be 2", 2, result.size());
        assertTrue("Map should contain key 'first'", result.containsKey("first"));
        assertTrue("Map should contain key 'second'", result.containsKey("second"));
        assertEquals("Value for 'first' should be 100", Integer.valueOf(100), result.get("first"));
        assertEquals("Value for 'second' should be 200", Integer.valueOf(200), result.get("second"));

        // Verify that a non‑existent prefix yields an empty map rather than null or exception
        Map<String, Integer> empty = config.getValues("non.existent", String.class, Integer.class);
        assertNotNull("Result for unknown prefix must not be null", empty);
        assertTrue("Result for unknown prefix must be empty", empty.isEmpty());
    }
}
