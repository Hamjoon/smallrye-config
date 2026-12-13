package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link DefaultValuesConfigSource#getPropertyNames()}.
 */
public class DefaultValuesConfigSource_getPropertyNames_1_SUTest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a map with a few default entries
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop.one", "value1");
        defaults.put("my.prop.two", "value2");
        defaults.put("my.prop.three", "value3");

        // Act: instantiate the config source with the map and retrieve the property names
        DefaultValuesConfigSource configSource = new DefaultValuesConfigSource(defaults);
        Set<String> propertyNames = configSource.getPropertyNames();

        // Assert: the returned set must contain exactly the keys we supplied
        assertEquals("The number of property names returned is incorrect", defaults.size(), propertyNames.size());
        assertTrue("Returned property names do not contain all expected keys", propertyNames.containsAll(defaults.keySet()));
    }
}
