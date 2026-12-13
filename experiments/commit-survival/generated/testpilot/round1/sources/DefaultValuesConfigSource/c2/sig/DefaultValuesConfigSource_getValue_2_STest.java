package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link DefaultValuesConfigSource#getValue(String)}.
 */
public class DefaultValuesConfigSource_getValue_2_STest {

    @Test
    public void testGetValue() {
        // Arrange: create a map with a few default values
        Map<String, String> defaults = new HashMap<>();
        defaults.put("app.name", "SmallRye");
        defaults.put("app.port", "8080");
        defaults.put("feature.enabled", "true");

        // The class under test – a ConfigSource that returns the defaults above
        DefaultValuesConfigSource configSource = new DefaultValuesConfigSource(defaults);

        // Act & Assert: known keys return the expected values
        assertEquals("SmallRye", configSource.getValue("app.name"));
        assertEquals("8080", configSource.getValue("app.port"));
        assertEquals("true", configSource.getValue("feature.enabled"));

        // Act & Assert: an unknown key returns null (as per ConfigSource contract)
        assertNull(configSource.getValue("non.existent.key"));
    }
}
