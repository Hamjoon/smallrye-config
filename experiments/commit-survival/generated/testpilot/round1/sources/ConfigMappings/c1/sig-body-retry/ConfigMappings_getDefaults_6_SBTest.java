package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getDefaults_6_SBTest {

    // a dummy class to act as the config mapping class
    private static class DummyConfig {}

    @Test
    public void testGetDefaults() {
        // -----------------------------------------------------------------
        // Prepare a ConfigClassWithPrefix instance (the class under test)
        // -----------------------------------------------------------------
        ConfigClassWithPrefix configClass = new ConfigClassWithPrefix(DummyConfig.class, "my.prefix");

        // -----------------------------------------------------------------
        // Build the structure that ConfigMappings.getProperties(...) is expected
        // to return:
        //   Map<Class<?>, Map<String, Map<String, Property>>>
        // -----------------------------------------------------------------
        Property defaultProp = Mockito.mock(Property.class);
        Mockito.when(defaultProp.hasDefaultValue()).thenReturn(true);
        Mockito.when(defaultProp.getDefaultValue()).thenReturn("default-value");

        Property noDefaultProp = Mockito.mock(Property.class);
        Mockito.when(noDefaultProp.hasDefaultValue()).thenReturn(false);

        Map<String, Property> inner = new HashMap<>();
        // keys are the *property names* without the prefix
        inner.put("my.prop.with.default", defaultProp);
        inner.put("my.prop.no.default", noDefaultProp);

        Map<String, Map<String, Property>> prefixMap = new HashMap<>();
        // the key here is the prefix that will be prepended by getDefaults(...)
        prefixMap.put("my.prefix", inner);

        Map<Class<?>, Map<String, Map<String, Property>>> outer = new HashMap<>();
        outer.put(DummyConfig.class, prefixMap);

        // -----------------------------------------------------------------
        // Mock the static method ConfigMappings.getProperties(...)
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigMappings> mocked = Mockito.mockStatic(ConfigMappings.class)) {
            mocked.when(() -> ConfigMappings.getProperties(configClass)).thenReturn(outer);

            // -----------------------------------------------------------------
            // Call the method under test
            // -----------------------------------------------------------------
            Map<String, String> defaults = ConfigMappings.getDefaults(configClass);

            // -----------------------------------------------------------------
            // Verify the result
            // -----------------------------------------------------------------
            assertNotNull("Result map must not be null", defaults);
            assertEquals("Only one property has a default value", 1, defaults.size());

            // The key returned by getDefaults includes the prefix
            String expectedKey = "my.prefix.my.prop.with.default";
            assertTrue("The map must contain the expected key", defaults.containsKey(expectedKey));
            assertEquals("The default value must be returned correctly",
                    "default-value", defaults.get(expectedKey));
        }
    }
}
