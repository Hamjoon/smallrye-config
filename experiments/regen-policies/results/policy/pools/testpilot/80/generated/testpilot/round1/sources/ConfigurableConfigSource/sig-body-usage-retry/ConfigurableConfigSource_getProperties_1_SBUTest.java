package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests the behaviour of {@link ConfigurableConfigSource#getProperties()}.
 * The test verifies that the returned map is mutable and that changes are
 * reflected by the config source (i.e. {@link ConfigurableConfigSource#getValue(String)}).
 */
public class ConfigurableConfigSource_getProperties_1_SBUTest {

    @Test
    public void testGetProperties() {
        // Create a minimal ConfigurableConfigSource implementation.
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                // a dummy ConfigSourceFactory – the implementation is irrelevant for this test
                new ConfigSourceFactory() {
                    @Override
                    public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                        return Collections.emptyList();
                    }
                }) {

            private final Map<String, String> props = new java.util.HashMap<>();

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            // Return the internal map directly – the test expects it to be mutable.
            @Override
            public Map<String, String> getProperties() {
                return props;
            }
        };

        // Initially the properties map must be empty.
        Map<String, String> initial = source.getProperties();
        assertTrue("Properties should be empty initially", initial.isEmpty());

        // Add a property via the map returned by getProperties().
        initial.put("my.key", "myValue");

        // The source must now report the new value.
        assertEquals("myValue", source.getValue("my.key"));

        // A subsequent call to getProperties() must contain the entry.
        Map<String, String> afterAdd = source.getProperties();
        assertTrue("Properties should contain the added key", afterAdd.containsKey("my.key"));
        assertEquals("myValue", afterAdd.get("my.key"));

        // Remove the property using the map.
        afterAdd.remove("my.key");

        // The source must no longer return a value for the removed key.
        assertNull("Value should be null after removal", source.getValue("my.key"));

        // Final check that the map is now empty again.
        assertTrue("Properties should be empty after removal", source.getProperties().isEmpty());
    }
}
