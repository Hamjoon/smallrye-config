package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Group;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SBTest {

    // a dummy class used only as a key in the returned map
    private static class DummyConfig {}

    @Test
    public void testGetProperties() {
        // -----------------------------------------------------------------
        // 1. Prepare a mock ConfigClassWithPrefix
        // -----------------------------------------------------------------
        ConfigMappings.ConfigClassWithPrefix configClass = Mockito.mock(ConfigMappings.ConfigClassWithPrefix.class);
        // the generic type of getKlass() is Class<?>, so we need an explicit generic on the when()
        Mockito.<Class<?>>when(configClass.getKlass()).thenReturn(DummyConfig.class);
        Mockito.when(configClass.getPrefix()).thenReturn("my.prefix.");

        // -----------------------------------------------------------------
        // 2. Prepare a mock ConfigMappingInterface that reports no properties
        // -----------------------------------------------------------------
        ConfigMappingInterface configMapping = Mockito.mock(ConfigMappingInterface.class);
        // any naming strategy – it does not matter for an empty mapping
        Mockito.when(configMapping.getNamingStrategy())
                .thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);
        // the private traversal code asks for groups and leaf properties;
        // returning empty collections makes the algorithm produce an empty result
        Mockito.when(configMapping.getGroups())
                .thenReturn(Collections.<Group>emptyList());
        Mockito.when(configMapping.getProperties())
                .thenReturn(Collections.<Property>emptyList());

        // -----------------------------------------------------------------
        // 3. Stub the static ConfigMappingLoader#getConfigMapping method
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigMappingLoader> mockedLoader = Mockito.mockStatic(ConfigMappingLoader.class)) {
            mockedLoader.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class))
                        .thenReturn(configMapping);

            // -----------------------------------------------------------------
            // 4. Call the method under test
            // -----------------------------------------------------------------
            Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);

            // -----------------------------------------------------------------
            // 5. Verify the result – it should contain the class key with an empty map
            // -----------------------------------------------------------------
            assertNotNull("Result map must not be null", result);
            assertTrue("Result must contain the DummyConfig class as a key", result.containsKey(DummyConfig.class));

            Map<String, Map<String, Property>> inner = result.get(DummyConfig.class);
            assertNotNull("Inner map must not be null", inner);
            assertTrue("Inner map must be empty because the mapping has no groups or properties", inner.isEmpty());
        }
    }
}
