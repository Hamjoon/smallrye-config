package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // fixed import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class SmallRyeConfig_getMapKeys_13_STest {

    @Test
    public void testGetMapKeys() {
        // Prepare an in‑memory config source with a few map entries and an unrelated property
        Map<String, String> props = new HashMap<>();
        props.put("my.map.one", "1");
        props.put("my.map.two", "2");
        props.put("my.map.three", "3");
        props.put("other.prop", "ignore");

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
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig instance using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Verify that getMapKeys returns the expected map for the existing prefix
        Map<String, String> map = config.getMapKeys("my.map");
        assertEquals("Map should contain three entries", 3, map.size());
        assertEquals("1", map.get("one"));
        assertEquals("2", map.get("two"));
        assertEquals("3", map.get("three"));

        // Verify that a non‑existent prefix yields an empty map
        Map<String, String> empty = config.getMapKeys("non.existing");
        assertTrue("Map for a non‑existent prefix should be empty", empty.isEmpty());
    }
}
