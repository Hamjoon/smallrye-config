package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class DefaultValuesConfigSource_getValue_2_SUTest {

    @Test
    public void testGetValue() {
        // Arrange: create a map with some default values
        Map<String, String> defaults = new HashMap<>();
        defaults.put("key1", "value1");
        defaults.put("key2", "value2");

        // Act: instantiate the DefaultValuesConfigSource with the map
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // Assert: known keys return the expected values
        assertEquals("value1", source.getValue("key1"));
        assertEquals("value2", source.getValue("key2"));

        // Assert: an unknown key returns null
        assertNull(source.getValue("unknown"));
    }
}
