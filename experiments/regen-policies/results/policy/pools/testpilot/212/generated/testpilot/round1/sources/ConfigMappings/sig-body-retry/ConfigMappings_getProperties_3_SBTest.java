package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SBTest {

    // Dummy config mapping interface – the actual content is irrelevant for the test
    interface MyConfig {}

    @Test
    public void testGetProperties() {
        // -----------------------------------------------------------------
        // Arrange – mock the ConfigClass that is passed to ConfigMappings
        // -----------------------------------------------------------------
        ConfigClass configClass = Mockito.mock(ConfigClass.class);
        Mockito.when(configClass.getType()).thenReturn(MyConfig.class);
        Mockito.when(configClass.getPrefix()).thenReturn("my.prefix");

        // -----------------------------------------------------------------
        // Arrange – mock the ConfigMappingInterface returned by the loader
        // -----------------------------------------------------------------
        ConfigMappingInterface configMapping = Mockito.mock(ConfigMappingInterface.class);

        // -----------------------------------------------------------------
        // Arrange – build the nested map structure expected from
        // ConfigMappingInterface.getProperties(...)
        // -----------------------------------------------------------------
        Property mockProperty = Mockito.mock(Property.class);
        Map<String, Property> leaf = new HashMap<>();
        leaf.put("prop", mockProperty);               // entry key = "prop"

        Map<String, Map<String, Property>> middle = new HashMap<>();
        middle.put("", leaf);                         // the empty string key as used by the code

        Map<Class<?>, Map<String, Map<String, Property>>> outer = new HashMap<>();
        outer.put(MyConfig.class, middle);

        // -----------------------------------------------------------------
        // Mock static methods: ConfigMappingLoader.getConfigMapping(...)
        // and ConfigMappingInterface.getProperties(...)
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
             MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {

            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(MyConfig.class))
                      .thenReturn(configMapping);

            ifaceMock.when(() -> ConfigMappingInterface.getProperties(configMapping))
                     .thenReturn(outer);

            // -----------------------------------------------------------------
            // Act – invoke the method under test
            // -----------------------------------------------------------------
            Map<String, Property> result = ConfigMappings.getProperties(configClass);

            // -----------------------------------------------------------------
            // Assert – the map should contain the prefixed key and the same value
            // -----------------------------------------------------------------
            assertEquals("Result map should contain exactly one entry", 1, result.size());
            String expectedKey = "my.prefix.prop";
            assertTrue("Result map should contain the prefixed key", result.containsKey(expectedKey));
            assertSame("The property instance should be the same as the mocked one",
                       mockProperty, result.get(expectedKey));
        }
    }
}
