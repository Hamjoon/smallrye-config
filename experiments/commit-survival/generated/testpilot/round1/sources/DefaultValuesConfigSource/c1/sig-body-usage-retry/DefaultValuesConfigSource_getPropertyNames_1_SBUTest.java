package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class DefaultValuesConfigSource_getPropertyNames_1_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a map with known property names
        Map<String, String> testProperties = new HashMap<>();
        testProperties.put("first.prop", "value1");
        testProperties.put("second.prop", "value2");
        testProperties.put("third.prop", "value3");

        // Create the config source instance using the constructor that accepts the map
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(testProperties);

        // Invoke the method under test
        Set<String> propertyNames = source.getPropertyNames();

        // Verify that the returned set contains exactly the keys we injected
        assertEquals("Unexpected number of property names", testProperties.size(), propertyNames.size());
        assertTrue("Returned set does not contain expected property names",
                propertyNames.containsAll(Arrays.asList("first.prop", "second.prop", "third.prop")));
    }
}
