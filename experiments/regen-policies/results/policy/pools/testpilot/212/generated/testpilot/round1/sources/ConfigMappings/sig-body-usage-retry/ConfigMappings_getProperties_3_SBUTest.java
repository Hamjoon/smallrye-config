package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigClass;               // <-- added import
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SBUTest {

    // Dummy configuration mapping interface used only for the test
    interface MyConfig {
        String prop();
    }

    @Test
    public void testGetProperties() {
        // -----------------------------------------------------------------
        // Arrange – mock ConfigClass
        // -----------------------------------------------------------------
        ConfigClass configClassMock = Mockito.mock(ConfigClass.class);
        Mockito.when(configClassMock.getPrefix()).thenReturn("my");
        Mockito.when(configClassMock.getType()).thenReturn(MyConfig.class);

        // -----------------------------------------------------------------
        // Arrange – create a dummy Property instance
        // -----------------------------------------------------------------
        Property dummyProperty = Mockito.mock(Property.class);

        // -----------------------------------------------------------------
        // Arrange – build the nested map structure expected by
        // ConfigMappingInterface.getProperties(...)
        // -----------------------------------------------------------------
        // Map<String, Property> for the empty path ("")
        Map<String, Property> emptyPathMap = new HashMap<>();
        emptyPathMap.put("prop", dummyProperty);

        // Map<String, Map<String, Property>> keyed by path ("" in our case)
        Map<String, Map<String, Property>> pathMap = new HashMap<>();
        pathMap.put("", emptyPathMap);

        // Outer map keyed by the configuration interface class
        Map<Class<?>, Map<String, Map<String, Property>>> outerMap = new HashMap<>();
        outerMap.put(MyConfig.class, pathMap);

        // -----------------------------------------------------------------
        // Arrange – mock the static methods of ConfigMappingLoader and
        // ConfigMappingInterface
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
             MockedStatic<ConfigMappingInterface> interfaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {

            // ConfigMappingLoader.getConfigMapping(Class) returns any non‑null object
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(MyConfig.class))
                      .thenReturn(new Object());

            // ConfigMappingInterface.getProperties(Object) returns the prepared map
            interfaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any()))
                         .thenReturn(outerMap);

            // -----------------------------------------------------------------
            // Act – invoke the method under test
            // -----------------------------------------------------------------
            Map<String, Property> result = ConfigMappings.getProperties(configClassMock);

            // -----------------------------------------------------------------
            // Assert – verify the result contains the correctly prefixed key
            // -----------------------------------------------------------------
            assertNotNull("Result map must not be null", result);
            assertEquals("Result map must contain exactly one entry", 1, result.size());
            assertTrue("Result map must contain the prefixed key 'my.prop'",
                       result.containsKey("my.prop"));
            assertSame("The property instance must be the same as the dummy one",
                       dummyProperty, result.get("my.prop"));
        }
    }
}
