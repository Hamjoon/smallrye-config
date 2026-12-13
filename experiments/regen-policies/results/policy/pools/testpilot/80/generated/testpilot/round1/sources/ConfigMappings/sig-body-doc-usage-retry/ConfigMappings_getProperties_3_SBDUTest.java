package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SBDUTest {

    @Test
    public void testGetProperties() {
        // ----- arrange -------------------------------------------------------
        // a dummy mapping class – the actual type is irrelevant for the test
        interface DummyMapping {}

        // mock the ConfigClassWithPrefix that will be passed to the method under test
        ConfigClassWithPrefix configClass = Mockito.mock(ConfigClassWithPrefix.class);
        // getKlass() returns a raw Class<?>, so we need to cast the concrete class
        Mockito.when(configClass.getKlass()).thenReturn((Class<?>) DummyMapping.class);
        Mockito.when(configClass.getPrefix()).thenReturn("my.prefix");

        // create a mock Property that will be returned from the inner map
        Property mockProperty = Mockito.mock(Property.class);

        // build the nested map structure expected by ConfigMappings#getProperties
        // outer map: Class -> (path -> (propertyName -> Property))
        Map<String, Property> innerMost = new HashMap<>();
        innerMost.put("prop1", mockProperty);               // property without prefix

        Map<String, Map<String, Property>> inner = new HashMap<>();
        inner.put("", innerMost);                           // empty path key

        Map<Class<?>, Map<String, Map<String, Property>>> outer = new HashMap<>();
        outer.put(DummyMapping.class, inner);

        // mock static calls
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
             MockedStatic<ConfigMappingInterface> interfaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {

            // ConfigMappingLoader.getConfigMapping(Class) can return any object – it is ignored by our stub
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(DummyMapping.class))
                      .thenReturn(new Object());

            // ConfigMappingInterface.getProperties(Object) returns the prepared nested map
            interfaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any()))
                         .thenReturn(outer);

            // ----- act ---------------------------------------------------------
            Map<String, Property> result = ConfigMappings.getProperties(configClass);

            // ----- assert ------------------------------------------------------
            assertNotNull("Result map must not be null", result);
            assertEquals("Result map should contain exactly one entry", 1, result.size());

            String expectedKey = "my.prefix.prop1";
            assertTrue("Result map should contain the prefixed key", result.containsKey(expectedKey));
            assertSame("The property instance should be the mocked one", mockProperty, result.get(expectedKey));
        }
    }
}
