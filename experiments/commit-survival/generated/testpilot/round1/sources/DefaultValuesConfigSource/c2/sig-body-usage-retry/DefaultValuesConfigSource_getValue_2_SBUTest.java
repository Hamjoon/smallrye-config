package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

public class DefaultValuesConfigSource_getValue_2_SBUTest {

    @Test
    public void testGetValue() {
        // ----- arrange -------------------------------------------------------
        // Direct properties map
        Map<String, String> properties = new HashMap<>();
        properties.put("existing.prop", "propValue");

        // Wildcard map – the key is the PropertyName class (not an inner class)
        Map<PropertyName, String> wildcards = new HashMap<>();
        wildcards.put(new PropertyName("wild.*"), "wildValue");

        // Create the config source under test
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(properties, wildcards);

        // ----- act & assert ---------------------------------------------------
        // 1. Exact match from the properties map
        assertEquals("propValue", source.getValue("existing.prop"));

        // 2. No exact match, but a wildcard match should be returned
        assertEquals("wildValue", source.getValue("wild.something"));

        // 3. Neither exact nor wildcard match – should return null
        assertNull(source.getValue("unknown.prop"));
    }
}
