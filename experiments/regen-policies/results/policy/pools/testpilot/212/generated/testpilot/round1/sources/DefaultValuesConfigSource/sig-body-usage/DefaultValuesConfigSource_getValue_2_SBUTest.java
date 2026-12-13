package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultValuesConfigSource_getValue_2_SBUTest {

    @Test
    public void testGetValue() {
        // ----- set‑up ----- 
        Map<String, String> properties = new HashMap<>();
        properties.put("my.prop", "value1");

        Map<PropertyName, String> wildcards = new HashMap<>();
        // a simple wildcard that matches any property starting with "my."
        wildcards.put(new PropertyName("my.*"), "wildcardValue");

        // ----- source without a profiled name (hasProfiledName = false) -----
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(properties, wildcards, false);

        // direct property lookup
        assertEquals("value1", source.getValue("my.prop"));

        // wildcard lookup (property not present in the plain map)
        assertEquals("wildcardValue", source.getValue("my.other"));

        // property name starts with '%' and source has no profiled name → must return null
        assertNull(source.getValue("%profile.prop"));

        // ----- source with a profiled name (hasProfiledName = true) -----
        // at this point the map does not contain the profiled key, so we still get null
        DefaultValuesConfigSource sourceWithProfile = new DefaultValuesConfigSource(properties, wildcards, true);
        assertNull(sourceWithProfile.getValue("%profile.prop"));

        // add a profiled property and verify it is now returned
        properties.put("%profile.prop", "profiled");
        DefaultValuesConfigSource sourceWithProfileAndValue = new DefaultValuesConfigSource(properties, wildcards, true);
        assertEquals("profiled", sourceWithProfileAndValue.getValue("%profile.prop"));
    }
}
