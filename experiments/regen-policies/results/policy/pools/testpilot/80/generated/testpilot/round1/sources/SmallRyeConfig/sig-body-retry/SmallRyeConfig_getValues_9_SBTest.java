package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_9_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource with a few map‑style entries
        Map<String, String> props = new HashMap<>();
        props.put("my.map.first", "1");
        props.put("my.map.second", "2");
        props.put("my.map.third", "3");
        // a property that does NOT belong to the map – should be ignored
        props.put("my.other", "ignore");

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
                // high enough to win over default sources
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with our custom source only
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Use the built‑in converters: keys as String, values as Integer
        Map<String, Integer> result = config.getValues("my.map",
                Function.identity(),          // same as Converters::toString
                Integer::valueOf);            // replaces missing Converters::toInt

        // Verify that the map contains exactly the three expected entries
        assertEquals("Map size should be 3", 3, result.size());
        assertEquals(Integer.valueOf(1), result.get("first"));
        assertEquals(Integer.valueOf(2), result.get("second"));
        assertEquals(Integer.valueOf(3), result.get("third"));
        // Ensure that unrelated properties are not present
        assertFalse("Result must not contain key 'other'", result.containsKey("other"));
        // Verify that a non‑existent prefix yields an empty map
        Map<String, Integer> empty = config.getValues("non.existent",
                Function.identity(),
                Integer::valueOf);
        assertTrue("Result for unknown prefix should be empty", empty.isEmpty());
    }
}
