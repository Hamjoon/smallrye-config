package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMappingLoader;               // added import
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
        // Dummy class used as the mapping class
        class DummyMapping {}

        // Mock the ConfigClassWithPrefix to return the dummy class and a prefix
        ConfigClassWithPrefix configClass = Mockito.mock(ConfigClassWithPrefix.class);
        // getKlass() returns a Class<? extends ConfigMappingInterface>; we need an unchecked cast here
        @SuppressWarnings("unchecked")
        Class<? extends ConfigMappingInterface> dummyClass = (Class<? extends ConfigMappingInterface>) (Class<?>) DummyMapping.class;
        Mockito.when(configClass.getKlass()).thenReturn(dummyClass);
        Mockito.when(configClass.getPrefix()).thenReturn("my.prefix");

        // Create a dummy Property instance
        Property dummyProperty = Mockito.mock(Property.class);

        // Build the nested map structure expected by ConfigMappings#getProperties
        // inner map: property name -> Property
        Map<String, Property> innerMap = new HashMap<>();
        innerMap.put("myprop", dummyProperty);

        // root map: "" (empty path) -> inner map
        Map<String, Map<String, Property>> rootMap = new HashMap<>();
        rootMap.put("", innerMap);

        // outer map: mapping class -> root map
        Map<Class<?>, Map<String, Map<String, Property>>> outerMap = new HashMap<>();
        outerMap.put(DummyMapping.class, rootMap);

        // Mock static calls
        try (MockedStatic<ConfigMappingInterface> cfgInterfaceMock = Mockito.mockStatic(ConfigMappingInterface.class);
             MockedStatic<ConfigMappingLoader> cfgLoaderMock = Mockito.mockStatic(ConfigMappingLoader.class)) {

            // ConfigMappingLoader.getConfigMapping returns any non‑null object (the actual value is irrelevant)
            cfgLoaderMock.when(() -> ConfigMappingLoader.getConfigMapping(DummyMapping.class))
                         .thenReturn(new Object());

            // ConfigMappingInterface.getProperties returns the prepared nested map
            cfgInterfaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any()))
                            .thenReturn(outerMap);

            // ----- Act ---------------------------------------------------------
            Map<String, Property> result = ConfigMappings.getProperties(configClass);

            // ----- Assert ------------------------------------------------------
            // We expect exactly one entry with the prefixed key
            assertEquals("Result map should contain exactly one property", 1, result.size());

            String expectedKey = "my.prefix.myprop";
            assertTrue("Result map should contain the prefixed key", result.containsKey(expectedKey));
            assertSame("The property instance should be the same as the dummy one",
                       dummyProperty, result.get(expectedKey));
        }
    }
}
