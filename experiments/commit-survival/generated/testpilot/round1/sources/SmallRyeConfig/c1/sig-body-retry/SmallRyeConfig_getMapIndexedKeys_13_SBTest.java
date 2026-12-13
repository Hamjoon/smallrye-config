package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

import static org.junit.Assert.*;

public class SmallRyeConfig_getMapIndexedKeys_13_SBTest {

    @Test
    public void testGetMapIndexedKeys() {
        // Prepare a simple ConfigSource with a few indexed and non‑indexed properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0].name", "foo");
        props.put("my.prop[1].value", "bar");
        props.put("my.prop[0].inner[0].detail", "xyz");
        props.put("other.prop", "ignore");

        ConfigSource testSource = new ConfigSource() {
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
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Invoke the method under test
        Map<String, String> indexedKeys = config.getMapIndexedKeys("my.prop");

        // Verify the result
        assertEquals("Expected exactly three indexed entries", 3, indexedKeys.size());

        // The map should contain the unquoted key -> unindexed property name
        assertEquals("my.prop.name", indexedKeys.get("name"));
        assertEquals("my.prop.value", indexedKeys.get("value"));
        assertEquals("my.prop.inner.detail", indexedKeys.get("inner.detail"));

        // Ensure that unrelated properties are not present
        assertFalse("Map must not contain entries for other.prop", indexedKeys.containsKey("other"));
    }
}
