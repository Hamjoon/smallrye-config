package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultValuesConfigSource_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // ----- arrange -------------------------------------------------------
        // a property that is present directly in the properties map
        Map<String, String> properties = new HashMap<>();
        properties.put("direct.prop", "directValue");

        // a wildcard entry – the key is a PropertyName that contains a '*'
        Map<PropertyName, String> wildcards = new HashMap<>();
        wildcards.put(new PropertyName("wild.*"), "wildcardValue");

        // create the config source under test
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(properties, wildcards);

        // ----- act & assert ---------------------------------------------------
        // 1. exact match – should return the value from the properties map
        assertEquals("directValue", source.getValue("direct.prop"));

        // 2. no exact match but a matching wildcard – should return the wildcard value
        assertEquals("wildcardValue", source.getValue("wild.something"));

        // 3. no exact match and no matching wildcard – should return null
        assertNull(source.getValue("unknown.prop"));
    }
}
