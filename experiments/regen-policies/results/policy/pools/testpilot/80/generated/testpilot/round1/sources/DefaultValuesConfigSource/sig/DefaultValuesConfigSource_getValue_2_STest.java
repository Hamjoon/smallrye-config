package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link DefaultValuesConfigSource#getValue(String)}.
 */
public class DefaultValuesConfigSource_getValue_2_STest {

    @Test
    public void testGetValue() {
        // Prepare a map with a couple of default values
        Map<String, String> defaults = new HashMap<>();
        defaults.put("app.name", "SmallRye");
        defaults.put("app.port", "8080");

        // Create the config source using the map of defaults
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // Existing keys must return the associated value
        assertEquals("SmallRye", source.getValue("app.name"));
        assertEquals("8080", source.getValue("app.port"));

        // A key that is not present must return null
        assertNull(source.getValue("app.missing"));
    }
}
