package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_10_STest {

    @Test
    public void testGetValues() {
        // Prepare a set of properties that represent a map of collections:
        // my.map.key1[0]=v1
        // my.map.key1[1]=v2
        // my.map.key2[0]=v3
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1[0]", "v1");
        props.put("my.map.key1[1]", "v2");
        props.put("my.map.key2[0]", "v3");

        // Create a ConfigSource that returns the above map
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
                // Ensure it has higher priority than default sources
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Use getValues to retrieve a Map<String, List<String>>
        IntFunction<List<String>> collectionFactory = ArrayList::new;
        Map<String, List<String>> result = config.getValues("my.map", String.class, String.class, collectionFactory);

        // Verify the map contains the expected keys
        assertEquals("Map should contain exactly 2 keys", 2, result.size());
        assertTrue("Map should contain key 'key1'", result.containsKey("key1"));
        assertTrue("Map should contain key 'key2'", result.containsKey("key2"));

        // Verify the collections for each key
        List<String> key1Values = result.get("key1");
        assertNotNull("Values for 'key1' should not be null", key1Values);
        assertEquals("Key 'key1' should have 2 values", 2, key1Values.size());
        assertEquals("First value for 'key1' should be 'v1'", "v1", key1Values.get(0));
        assertEquals("Second value for 'key1' should be 'v2'", "v2", key1Values.get(1));

        List<String> key2Values = result.get("key2");
        assertNotNull("Values for 'key2' should not be null", key2Values);
        assertEquals("Key 'key2' should have 1 value", 1, key2Values.size());
        assertEquals("Value for 'key2' should be 'v3'", "v3", key2Values.get(0));
    }
}
