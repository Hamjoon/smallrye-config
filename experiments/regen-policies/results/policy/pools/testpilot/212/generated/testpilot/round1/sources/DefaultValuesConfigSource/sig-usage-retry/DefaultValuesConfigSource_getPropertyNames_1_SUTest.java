package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultValuesConfigSource#getPropertyNames()}.
 */
public class DefaultValuesConfigSource_getPropertyNames_1_SUTest {

    @Test
    public void testGetPropertyNames() throws Exception {
        // The class does not have a public no‑arg constructor.
        // Use the public constructor that accepts a Map (an empty one for now).
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        // Prepare a deterministic map of default properties
        Map<String, String> testMap = new HashMap<>();
        testMap.put("my.prop", "1234");
        testMap.put("another.prop", "value");
        testMap.put("yet.another", "42");

        // The implementation stores the defaults in a private field named "configuration".
        // Use reflection to inject our test map.
        Field configField = DefaultValuesConfigSource.class.getDeclaredField("configuration");
        configField.setAccessible(true);
        configField.set(source, testMap);

        // Invoke the method under test
        Set<String> propertyNames = source.getPropertyNames();

        // Verify that the returned set matches the keys we injected
        assertNotNull("The returned set must not be null", propertyNames);
        assertEquals("The size of the returned set must match the map size",
                     testMap.size(), propertyNames.size());
        assertTrue("All keys from the map must be present in the returned set",
                   propertyNames.containsAll(testMap.keySet()));
        assertTrue("The returned set must be exactly the map's key set",
                   testMap.keySet().equals(propertyNames));
    }
}
