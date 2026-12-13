package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappings_getKeys_5_SBTest {

    @Test
    public void testGetKeys() {
        // -----------------------------------------------------------------
        // Prepare a mocked ConfigClassWithPrefix
        // -----------------------------------------------------------------
        ConfigMappings.ConfigClassWithPrefix configClass = Mockito.mock(ConfigMappings.ConfigClassWithPrefix.class);
        Mockito.when(configClass.getKlass()).thenReturn(String.class); // any class works
        Mockito.when(configClass.getPrefix()).thenReturn("my.prefix");

        // -----------------------------------------------------------------
        // Build the nested map structure that ConfigMappings#getKeys expects:
        //   Map<Class<?>, Map<String, Map<String, Property>>>
        // -----------------------------------------------------------------
        // inner map: key -> Property
        Map<String, Property> inner = new HashMap<>();
        inner.put("first.key", Mockito.mock(Property.class));
        inner.put("second.key", Mockito.mock(Property.class));

        // prefix map: prefix -> inner map
        Map<String, Map<String, Property>> prefixMap = new HashMap<>();
        prefixMap.put("my.prefix", inner);

        // outer map: klass -> prefix map
        Map<Class<?>, Map<String, Map<String, Property>>> outer = new HashMap<>();
        outer.put(String.class, prefixMap);

        // -----------------------------------------------------------------
        // Mock the static ConfigMappings.getProperties method to return our map
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigMappings> mocked = Mockito.mockStatic(ConfigMappings.class)) {
            mocked.when(ConfigMappings::getProperties).thenReturn(outer);

            // -----------------------------------------------------------------
            // Invoke the method under test
            // -----------------------------------------------------------------
            Set<String> keys = ConfigMappings.getKeys(configClass);

            // -----------------------------------------------------------------
            // Verify the result
            // -----------------------------------------------------------------
            assertNotNull("Returned key set must not be null", keys);
            assertEquals("Exactly two keys are expected", 2, keys.size());
            assertTrue("Key set must contain 'first.key'", keys.contains("first.key"));
            assertTrue("Key set must contain 'second.key'", keys.contains("second.key"));
        }
    }
}
