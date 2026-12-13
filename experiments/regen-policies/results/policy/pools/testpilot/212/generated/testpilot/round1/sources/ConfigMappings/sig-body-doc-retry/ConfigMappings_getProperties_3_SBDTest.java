package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SBDTest {

    @Test
    public void testGetProperties() {
        // ----- Arrange -------------------------------------------------------
        // Dummy mapping class
        class DummyConfig {}

        // Mock ConfigClass – it only needs getType() and getPrefix()
        ConfigClass configClass = Mockito.mock(ConfigClass.class);
        Mockito.when(configClass.getType()).thenReturn(DummyConfig.class);
        Mockito.when(configClass.getPrefix()).thenReturn("my.prefix");

        // Mock Property that will be returned for the single property
        Property property = Mockito.mock(Property.class);

        // Build the nested map structure expected by ConfigMappings#getProperties
        // inner: property name -> Property
        Map<String, Property> inner = new HashMap<>();
        inner.put("prop", property);

        // middle: path (empty string) -> inner map
        Map<String, Map<String, Property>> middle = new HashMap<>();
        middle.put("", inner);

        // outer: Config class -> middle map
        Map<Class<?>, Map<String, Map<String, Property>>> outer = new HashMap<>();
        outer.put(DummyConfig.class, middle);

        // Mock static ConfigMappingLoader.getConfigMapping(...)
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
             MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {

            // The loader returns a dummy ConfigMappingInterface instance (can be any object)
            ConfigMappingInterface dummyMapping = Mockito.mock(ConfigMappingInterface.class);
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class))
                      .thenReturn(dummyMapping);

            // The interface static method returns the prepared nested map
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(dummyMapping))
                     .thenReturn(outer);

            // ----- Act ---------------------------------------------------------
            Map<String, Property> result = ConfigMappings.getProperties(configClass);

            // ----- Assert ------------------------------------------------------
            assertNotNull("Result map must not be null", result);
            assertEquals("Result map must contain exactly one entry", 1, result.size());

            String expectedKey = "my.prefix.prop";
            assertTrue("Result map must contain the prefixed key", result.containsKey(expectedKey));
            assertSame("The property instance must be the one we supplied", property, result.get(expectedKey));
        }
    }
}
