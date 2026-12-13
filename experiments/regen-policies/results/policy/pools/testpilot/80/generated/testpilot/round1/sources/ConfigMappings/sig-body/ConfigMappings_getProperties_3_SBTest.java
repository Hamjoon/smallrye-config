package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SBTest {

    // a dummy class used only as a key for the mapping lookup
    private static class DummyConfig {}

    @Test
    public void testGetProperties() {
        // -----------------------------------------------------------------
        // Arrange – create a mock ConfigClassWithPrefix
        // -----------------------------------------------------------------
        ConfigClassWithPrefix configClass = Mockito.mock(ConfigClassWithPrefix.class);
        Mockito.when(configClass.getKlass()).thenReturn(DummyConfig.class);
        Mockito.when(configClass.getPrefix()).thenReturn("my.prefix");

        // -----------------------------------------------------------------
        // Arrange – create a dummy Property instance
        // -----------------------------------------------------------------
        Property dummyProperty = Mockito.mock(Property.class);

        // -----------------------------------------------------------------
        // Arrange – build the nested map structure expected by
        // ConfigMappingInterface.getProperties(...)
        // -----------------------------------------------------------------
        // inner map: property name -> Property
        Map<String, Property> inner = new HashMap<>();
        inner.put("prop", dummyProperty);

        // middle map: path (empty string) -> inner map
        Map<String, Map<String, Property>> middle = new HashMap<>();
        middle.put("", inner);

        // outer map: config class -> middle map
        Map<Class<?>, Map<String, Map<String, Property>>> outer = new HashMap<>();
        outer.put(DummyConfig.class, middle);

        // -----------------------------------------------------------------
        // Mock static methods
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
             MockedStatic<ConfigMappingInterface> interfaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {

            // ConfigMappingLoader.getConfigMapping returns a dummy object (not used further)
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class))
                      .thenReturn(new Object());

            // ConfigMappingInterface.getProperties returns the nested map we built
            interfaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any()))
                         .thenReturn(outer);

            // -----------------------------------------------------------------
            // Act – invoke the method under test
            // -----------------------------------------------------------------
            Map<String, Property> result = ConfigMappings.getProperties(configClass);

            // -----------------------------------------------------------------
            // Assert – the result should contain the prefixed key and the same property
            // -----------------------------------------------------------------
            assertNotNull("Result map must not be null", result);
            assertEquals("Result map must contain exactly one entry", 1, result.size());

            String expectedKey = "my.prefix.prop";
            assertTrue("Result map must contain the prefixed key", result.containsKey(expectedKey));
            assertSame("The property instance must be the same as the dummy one",
                       dummyProperty, result.get(expectedKey));
        }
    }
}
