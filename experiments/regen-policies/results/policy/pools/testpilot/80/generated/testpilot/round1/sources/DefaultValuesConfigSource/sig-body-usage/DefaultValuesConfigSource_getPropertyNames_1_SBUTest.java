package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.Arrays;

public class DefaultValuesConfigSource_getPropertyNames_1_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a map with a few default properties
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop.one", "value1");
        defaults.put("my.prop.two", "value2");
        defaults.put("my.prop.three", "value3");

        // Act: instantiate the config source and retrieve the property names
        DefaultValuesConfigSource configSource = new DefaultValuesConfigSource(defaults);
        Set<String> propertyNames = configSource.getPropertyNames();

        // Assert: the returned set matches the keys supplied to the constructor
        assertNotNull("Property names set should not be null", propertyNames);
        assertEquals("Unexpected number of property names", defaults.size(), propertyNames.size());
        assertTrue("Missing expected property name",
                propertyNames.containsAll(Arrays.asList("my.prop.one", "my.prop.two", "my.prop.three")));
    }
}
