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

public class SmallRyeConfig_getValues_9_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource that contains a map‑style configuration
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "10");
        props.put("my.map.key2", "20");
        // an unrelated property to ensure it is ignored
        props.put("my.map.other", "ignored");
        props.put("unrelated", "value");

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

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Use the built‑in converters: keys as String, values as Integer
        Map<String, Integer> result = config.getValues("my.map", String.class, Integer.class);

        // Verify that only the expected entries are present and correctly converted
        assertEquals("Map size should be 2 (key1 and key2)", 2, result.size());
        assertTrue("Map should contain key1", result.containsKey("key1"));
        assertTrue("Map should contain key2", result.containsKey("key2"));
        assertEquals(Integer.valueOf(10), result.get("key1"));
        assertEquals(Integer.valueOf(20), result.get("key2"));
        // Ensure that unrelated entries are not present
        assertFalse("Map should not contain 'other' entry", result.containsKey("other"));
        assertFalse("Map should not contain unrelated property", result.containsKey("unrelated"));
    }
}
