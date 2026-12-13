package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_10_STest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource containing map‑style properties
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "value1");
        props.put("my.map.key2", "value2");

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

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)   // singular form is the current API
                .build();

        // Use the getValues method to retrieve the map
        IntFunction<Map<String, String>> mapFactory = HashMap::new; // HashMap(int) matches IntFunction
        Map<String, String> result = config.getValues(
                "my.map",
                s -> s,          // key converter (String → String)
                s -> s,          // value converter (String → String)
                mapFactory);

        // Verify the map content
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly 2 entries", 2, result.size());
        assertEquals("value1", result.get("key1"));
        assertEquals("value2", result.get("key2"));

        // Verify that the returned map is mutable (HashMap was requested)
        result.put("key3", "value3");
        assertEquals("value3", result.get("key3"));
        assertEquals("Map should now contain 3 entries", 3, result.size());
    }
}
