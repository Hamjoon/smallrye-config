package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class DefaultValuesConfigSource_getValue_2_STest {

    @Test
    public void testGetValue() {
        // Prepare a map of default values
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop", "myValue");
        defaults.put("another.prop", "anotherValue");

        // Create the config source with the defaults map
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // Existing keys should return the associated value
        assertEquals("myValue", source.getValue("my.prop"));
        assertEquals("anotherValue", source.getValue("another.prop"));

        // A non‑existent key should return null
        assertNull(source.getValue("missing.prop"));
    }
}
