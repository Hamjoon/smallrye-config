package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class DefaultValuesConfigSource_getPropertyNames_1_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a map with a few default properties
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop", "1234");
        defaults.put("another.prop", "value");
        defaults.put("yet.another", "42");

        // Create the config source under test
        DefaultValuesConfigSource configSource = new DefaultValuesConfigSource(defaults);

        // Invoke the method under test
        Set<String> propertyNames = configSource.getPropertyNames();

        // Verify that the returned set contains exactly the keys we supplied
        assertEquals("The number of property names should match the map size", defaults.size(), propertyNames.size());
        assertTrue("Returned set should contain all keys from the defaults map", propertyNames.containsAll(defaults.keySet()));
        assertTrue("Returned set should not contain any unexpected keys", defaults.keySet().containsAll(propertyNames));
    }
}
