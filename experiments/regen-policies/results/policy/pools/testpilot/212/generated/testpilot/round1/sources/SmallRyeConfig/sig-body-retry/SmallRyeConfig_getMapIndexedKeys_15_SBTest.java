package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource; // corrected import
import java.util.Map;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getMapIndexedKeys_15_SBTest {

    @Test
    public void testGetMapIndexedKeys() {
        // Prepare a simple property set
        Map<String, String> props = new HashMap<>();
        props.put("simple.key", "value");
        props.put("other.prop", "ignored");

        // Create a ConfigSource that returns the above map
        ConfigSource source = new ConfigSource() {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }
        };

        // Build the SmallRyeConfig instance with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Query with a non‑empty prefix ("simple")
        Map<String, String> resultWithPrefix = config.getMapIndexedKeys("simple");
        assertEquals("Expected exactly one entry for prefix 'simple'", 1, resultWithPrefix.size());
        assertTrue("Result should contain key 'key'", resultWithPrefix.containsKey("key"));
        assertEquals("The map should associate 'key' with the full property name",
                "simple.key", resultWithPrefix.get("key"));

        // 2. Query with an empty prefix (root level)
        Map<String, String> resultRoot = config.getMapIndexedKeys("");
        assertEquals("Expected exactly two entries for empty prefix", 2, resultRoot.size());
        // The unindexed name for "simple.key" is the same (no indexes), so the key is the full name
        assertTrue("Result should contain key 'simple.key'", resultRoot.containsKey("simple.key"));
        assertEquals("The map should associate 'simple.key' with itself",
                "simple.key", resultRoot.get("simple.key"));
        // The other property should also be present
        assertTrue("Result should contain key 'other.prop'", resultRoot.containsKey("other.prop"));
        assertEquals("The map should associate 'other.prop' with itself",
                "other.prop", resultRoot.get("other.prop"));
    }
}
