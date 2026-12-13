package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class DefaultValuesConfigSource_getPropertyNames_1_SBUTest {

    @Test
    public void testGetPropertyNames() throws Exception {
        // Create the config source instance
        DefaultValuesConfigSource source = new DefaultValuesConfigSource();

        // Prepare a map with known property names
        Map<String, String> testProperties = new HashMap<>();
        testProperties.put("first.prop", "value1");
        testProperties.put("second.prop", "value2");
        testProperties.put("third.prop", "value3");

        // Inject the map into the private 'properties' field of the source
        Field propertiesField = DefaultValuesConfigSource.class.getDeclaredField("properties");
        propertiesField.setAccessible(true);
        propertiesField.set(source, testProperties);

        // Invoke the method under test
        Set<String> propertyNames = source.getPropertyNames();

        // Verify that the returned set contains exactly the keys we injected
        assertEquals("Unexpected number of property names", testProperties.size(), propertyNames.size());
        assertTrue("Returned set does not contain expected property names",
                propertyNames.containsAll(Arrays.asList("first.prop", "second.prop", "third.prop")));
    }
}
