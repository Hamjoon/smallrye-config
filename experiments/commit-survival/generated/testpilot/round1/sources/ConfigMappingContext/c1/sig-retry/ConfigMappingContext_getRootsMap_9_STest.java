package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingContext_getRootsMap_9_STest {

    @Test
    public void testGetRootsMap() throws Exception {
        // Create a mock that calls real methods for ConfigMappingContext
        ConfigMappingContext context = Mockito.mock(ConfigMappingContext.class, Mockito.CALLS_REAL_METHODS);

        // Build a dummy roots map with the correct generic types
        Map<String, ConfigMappingObject> innerMap = new HashMap<>();
        // Use a mock ConfigMappingObject as a placeholder
        innerMap.put("dummyKey", Mockito.mock(ConfigMappingObject.class));

        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = new HashMap<>();
        rootsMap.put(String.class, innerMap);

        // Inject the dummy map into the private field 'rootsMap' via reflection
        Field rootsField = ConfigMappingContext.class.getDeclaredField("rootsMap");
        rootsField.setAccessible(true);
        rootsField.set(context, rootsMap);

        // Call the method under test
        Map<Class<?>, Map<String, ConfigMappingObject>> result = context.getRootsMap();

        // Verify that the returned map is the same instance we injected
        assertSame("The returned roots map should be the same instance that was injected", rootsMap, result);

        // Verify the content of the map
        assertTrue("The roots map should contain the String.class key", result.containsKey(String.class));
        assertEquals("The inner map associated with String.class should match the injected one",
                innerMap, result.get(String.class));
    }
}
