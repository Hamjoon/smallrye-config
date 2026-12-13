package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class DefaultValuesConfigSource_getValue_2_SUTest {

    @Test
    public void testGetValue() {
        // Arrange: create a map with some default properties
        Map<String, String> defaults = new HashMap<>();
        defaults.put("app.name", "demo");
        defaults.put("app.port", "8080");

        // Act: instantiate the config source and query values
        DefaultValuesConfigSource configSource = new DefaultValuesConfigSource(defaults);

        // Assert: known keys return the expected values
        assertEquals("demo", configSource.getValue("app.name"));
        assertEquals("8080", configSource.getValue("app.port"));

        // Assert: unknown key returns null
        assertNull(configSource.getValue("non.existent"));
    }
}
