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
        // Arrange: create a map with a few default entries
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop", "value1");
        defaults.put("another.prop", "value2");

        // Act: instantiate the config source with the defaults
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // Assert: existing keys return the expected values
        assertEquals("value1", source.getValue("my.prop"));
        assertEquals("value2", source.getValue("another.prop"));

        // Assert: a missing key returns null
        assertNull(source.getValue("missing.prop"));
    }
}
