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

public class SmallRyeConfig_getValues_8_SBDTest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource that contains a map property "my.map"
        Map<String, String> props = new HashMap<>();
        props.put("my.map.1", "one");
        props.put("my.map.2", "two");
        // also add an unrelated property to ensure only direct sub‑properties are returned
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
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig instance with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Retrieve the map using Integer keys and String values
        Map<Integer, String> result = config.getValues("my.map", Integer.class, String.class);

        // Verify the map content
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly 2 entries", 2, result.size());
        assertEquals("Key 1 should map to \"one\"", "one", result.get(1));
        assertEquals("Key 2 should map to \"two\"", "two", result.get(2));

        // Ensure that unrelated properties are not present
        assertFalse("Map must not contain key 0", result.containsKey(0));
        assertFalse("Map must not contain value \"ignore\"", result.containsValue("ignore"));
    }
}
