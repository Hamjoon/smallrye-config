package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;

public class SmallRyeConfigBuilder_getDefaultValues_49_STest {

    @Test
    public void testGetDefaultValues() {
        // Create a builder and add default values using both APIs
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValues(Map.of("key1", "value1"))
                .withDefaultValue("key2", "value2");   // <-- corrected method name

        // Retrieve the default values map
        Map<String, String> defaults = builder.getDefaultValues();

        // Basic sanity checks
        assertNotNull("Default values map should not be null", defaults);
        assertEquals("Map should contain exactly two entries", 2, defaults.size());

        // Verify that the expected entries are present
        assertThat(defaults, Matchers.hasEntry("key1", "value1"));
        assertThat(defaults, Matchers.hasEntry("key2", "value2"));

        // The returned map must be immutable – attempts to modify it should fail
        try {
            defaults.put("key3", "value3");
            fail("Expected UnsupportedOperationException when modifying the default values map");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }
    }
}
