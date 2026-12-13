package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfig#getMapIndexedKeys(String)}.
 */
public class SmallRyeConfig_getMapIndexedKeys_14_SBTest {

    @Test
    public void testGetMapIndexedKeys() {
        // Prepare a set of configuration properties, some of which are indexed.
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0].name", "Alice");
        props.put("my.prop[1].name", "Bob");
        props.put("my.prop[0].value", "123");
        props.put("other.prop", "xyz");

        // Create a ConfigSource that simply returns the map above.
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
                // Ordinal high enough to be picked up.
                return 100;
            }
        };

        // Build the SmallRyeConfig instance with the test source.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Invoke the method under test.
        Map<String, String> indexedKeys = config.getMapIndexedKeys("my.prop");

        // Verify that only the keys that start with the given prefix are present.
        assertEquals("Expected exactly three indexed entries for prefix 'my.prop'", 3, indexedKeys.size());

        // The expected map entries: key -> unindexed property name.
        assertTrue("Missing entry for [0].name", indexedKeys.containsKey("[0].name"));
        assertEquals("[0].name", indexedKeys.get("[0].name"));
        assertTrue("Missing entry for [1].name", indexedKeys.containsKey("[1].name"));
        assertEquals("[1].name", indexedKeys.get("[1].name"));
        assertTrue("Missing entry for [0].value", indexedKeys.containsKey("[0].value"));
        assertEquals("[0].value", indexedKeys.get("[0].value"));

        // Ensure that unrelated properties are not included.
        assertFalse("Unexpected entry for other.prop", indexedKeys.containsKey("other.prop"));
    }
}
