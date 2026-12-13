package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getMapIndexedKeys_15_STest {

    @Test
    public void testGetMapIndexedKeys() {
        // Prepare a simple ConfigSource containing indexed map entries
        final Map<String, String> props = new HashMap<>();
        props.put("my.map[0].key", "first");
        props.put("my.map[0].value", "1");
        props.put("my.map[1].key", "second");
        props.put("my.map[1].value", "2");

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
                return 100;
            }

            // Added to satisfy the ConfigSource contract in newer MP Config versions
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig instance using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Invoke the method under test
        Map<String, String> indexedKeys = config.getMapIndexedKeys("my.map");

        // Verify the result
        assertNotNull("Resulting map must not be null", indexedKeys);
        assertEquals("There should be two indexed entries", 2, indexedKeys.size());
        assertEquals("first", indexedKeys.get("0"));
        assertEquals("second", indexedKeys.get("1"));
    }
}
