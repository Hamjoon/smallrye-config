package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config._private.ConfigMessages;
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
        // Prepare a simple config source with map‑style properties
        Map<String, String> props = new HashMap<>();
        props.put("my.map.one", "1");
        props.put("my.map.two", "2");
        props.put("my.map.three", "3");
        // a property that does not belong to the map – should be ignored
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
                // low ordinal to make sure it is picked up
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig instance using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Use the built‑in converters: keys stay as String, values become Integer
        Map<String, Integer> result = config.getValues(
                "my.map",
                Converters::toString,
                Converters::toInt);

        // Verify that the map contains exactly the expected entries
        assertEquals(3, result.size());
        assertTrue(result.containsKey("one"));
        assertTrue(result.containsKey("two"));
        assertTrue(result.containsKey("three"));
        assertEquals(Integer.valueOf(1), result.get("one"));
        assertEquals(Integer.valueOf(2), result.get("two"));
        assertEquals(Integer.valueOf(3), result.get("three"));

        // Ensure that unrelated properties are not present
        assertFalse(result.containsKey("my.other"));
    }
}
