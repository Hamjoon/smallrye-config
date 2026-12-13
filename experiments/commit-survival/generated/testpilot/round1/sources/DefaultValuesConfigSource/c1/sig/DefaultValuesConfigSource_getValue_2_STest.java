package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link DefaultValuesConfigSource#getValue(String)}.
 */
public class DefaultValuesConfigSource_getValue_2_STest {

    @Test
    public void testGetValue() {
        // Prepare a map with a few default values
        Map<String, String> defaults = new HashMap<>();
        defaults.put("app.name", "SmallRye");
        defaults.put("app.port", "8080");
        defaults.put("feature.enabled", "true");

        // Create the config source under test
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // Existing keys must return the associated value
        assertEquals("SmallRye", source.getValue("app.name"));
        assertEquals("8080", source.getValue("app.port"));
        assertEquals("true", source.getValue("feature.enabled"));

        // A non‑existent key must return null
        assertNull(source.getValue("non.existent"));
    }
}
