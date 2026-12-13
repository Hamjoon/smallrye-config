package io.smallrye.config;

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

        // ----- source without a profiled name (hasProfiledName = false) -----
        // The constructor in this version expects a profile name (String) as the second argument.
        // We pass `null` because we are not using a specific profile.
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(properties, null, false);

        // direct property lookup
        assertEquals("value1", source.getValue("my.prop"));

        // there is no wildcard support in this constructor signature, so a missing key returns null
        assertNull(source.getValue("my.other"));

        // property name starts with '%' and source has no profiled name → must return null
        assertNull(source.getValue("%profile.prop"));

        // ----- source with a profiled name (hasProfiledName = true) -----
        // at this point the map does not contain the profiled key, so we still get null
        DefaultValuesConfigSource sourceWithProfile = new DefaultValuesConfigSource(properties, null, true);
        assertNull(sourceWithProfile.getValue("%profile.prop"));

        // add a profiled property and verify it is now returned
        properties.put("%profile.prop", "profiled");
        DefaultValuesConfigSource sourceWithProfileAndValue = new DefaultValuesConfigSource(properties, null, true);
        assertEquals("profiled", sourceWithProfileAndValue.getValue("%profile.prop"));
    }
}
