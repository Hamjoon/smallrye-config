package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link DefaultValuesConfigSource#getValue(String)}.
 */
public class DefaultValuesConfigSource_getValue_2_SUTest {

    @Test
    public void testGetValue() {
        // Prepare a map with some default values
        Map<String, String> defaults = new HashMap<>();
        defaults.put("app.name", "demo-app");
        defaults.put("app.port", "8080");
        defaults.put("feature.enabled", "true");

        // Create the DefaultValuesConfigSource using the map
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // Existing keys should return the associated value
        assertEquals("demo-app", source.getValue("app.name"));
        assertEquals("8080", source.getValue("app.port"));
        assertEquals("true", source.getValue("feature.enabled"));

        // A key that is not present should return null
        assertNull(source.getValue("non.existent.key"));

        // Passing null as the property name should throw a NullPointerException
        assertThrows(NullPointerException.class, () -> source.getValue(null));
    }
}
