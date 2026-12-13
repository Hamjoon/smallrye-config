package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getMapKeys_13_STest {

    @Test
    public void testGetMapKeys() {
        // Prepare a set of configuration properties that represent a map
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "value1");
        props.put("my.map.key2", "value2");
        // A nested key – it should not be returned as a direct map entry
        props.put("my.map.key3.sub", "value3");

        // Build a SmallRyeConfig instance backed by the above properties
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test", props, 100))
                .build();

        // Invoke the method under test
        Map<String, String> result = config.getMapKeys("my.map");

        // Verify that only the direct map entries are present
        assertEquals("The map should contain exactly two entries", 2, result.size());
        assertEquals("value1", result.get("key1"));
        assertEquals("value2", result.get("key2"));
        // The nested key must not be present as a direct entry
        assertNull("Nested keys should not be returned as direct entries", result.get("key3.sub"));
    }
}
