package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SBUTest {

    @Test
    public void testGetProperties() {
        // Mock the ConfigClassWithPrefix instance
        ConfigMappings.ConfigClassWithPrefix configClass = Mockito.mock(ConfigMappings.ConfigClassWithPrefix.class);
        // getKlass() must return a Class that implements ConfigMappingInterface
        Mockito.when(configClass.getKlass()).thenReturn(ConfigMappingInterface.class);
        Mockito.when(configClass.getPrefix()).thenReturn("my.prefix");

        // Mock a Property instance
        Property property = Mockito.mock(Property.class);

        // Build the nested map structure expected by ConfigMappings#getProperties
        Map<String, Property> leafMap = new HashMap<>();
        leafMap.put("prop", property);                     // property name without prefix

        Map<String, Map<String, Property>> prefixMap = new HashMap<>();
        prefixMap.put("", leafMap);                        // empty string represents the root path

        Map<Class<?>, Map<String, Map<String, Property>>> outerMap = new HashMap<>();
        outerMap.put(ConfigMappingInterface.class, prefixMap); // key matches configClass.getKlass()

        // Mock the static calls inside ConfigMappings#getProperties
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
             MockedStatic<ConfigMappingInterface> interfaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {

            // ConfigMappingLoader.getConfigMapping(Class<?>) is called but its result is not used further,
            // so we can return any non‑null object.
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(ConfigMappingInterface.class))
                      .thenReturn(new Object());

            // ConfigMappingInterface.getProperties(...) must return the map we built above.
            interfaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any()))
                         .thenReturn(outerMap);

            // Invoke the method under test
            Map<String, Property> result = ConfigMappings.getProperties(configClass);

            // Verify that the result contains the prefixed key and the correct Property instance
            assertEquals("Result map should contain exactly one entry", 1, result.size());
            assertTrue("Result map should contain the prefixed key", result.containsKey("my.prefix.prop"));
            assertSame("The Property instance should be the one we supplied", property, result.get("my.prefix.prop"));
        }
    }
}
