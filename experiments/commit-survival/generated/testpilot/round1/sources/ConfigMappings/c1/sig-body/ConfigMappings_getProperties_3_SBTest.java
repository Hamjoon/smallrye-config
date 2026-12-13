package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SBTest {

    // a dummy config interface – the actual content is irrelevant for this test
    interface DummyConfig {
    }

    // simple implementation of the required ConfigClassWithPrefix holder
    static class DummyConfigClassWithPrefix implements ConfigMappings.ConfigClassWithPrefix {
        private final Class<?> klass;
        private final String prefix;

        DummyConfigClassWithPrefix(Class<?> klass, String prefix) {
            this.klass = klass;
            this.prefix = prefix;
        }

        @Override
        public Class<?> getKlass() {
            return klass;
        }

        @Override
        public String getPrefix() {
            return prefix;
        }
    }

    @Test
    public void testGetProperties() {
        // ------------------------------------------------------------
        // Arrange – mock the ConfigMapping infrastructure
        // ------------------------------------------------------------
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        ConfigMapping.NamingStrategy mockStrategy = Mockito.mock(ConfigMapping.NamingStrategy.class);

        // the mapping reports an empty set of properties – we only care about the
        // structure of the returned map, not the actual property content
        Mockito.when(mockMapping.getNamingStrategy()).thenReturn(mockStrategy);
        Mockito.when(mockMapping.getProperties()).thenReturn(Collections.emptyMap());
        Mockito.when(mockMapping.getGroups()).thenReturn(Collections.emptyMap());
        Mockito.when(mockMapping.getCollections()).thenReturn(Collections.emptyMap());

        // mock the static loader to return our mocked mapping
        try (MockedStatic<ConfigMappingLoader> mockedLoader = Mockito.mockStatic(ConfigMappingLoader.class)) {
            mockedLoader.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class))
                        .thenReturn(mockMapping);

            // ------------------------------------------------------------
            // Act – invoke the method under test
            // ------------------------------------------------------------
            ConfigMappings.ConfigClassWithPrefix configClass =
                    new DummyConfigClassWithPrefix(DummyConfig.class, "my.prefix.");

            Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> result =
                    ConfigMappings.getProperties(configClass);

            // ------------------------------------------------------------
            // Assert – verify the structure of the result
            // ------------------------------------------------------------
            // the outer map must contain an entry for the supplied class
            assertTrue("Result must contain the config class as a key", result.containsKey(DummyConfig.class));

            // the inner map (prefix → property‑map) must be present and not null
            Map<String, Map<String, ConfigMappingInterface.Property>> inner = result.get(DummyConfig.class);
            assertNotNull("Inner map for the class must not be null", inner);

            // because the mocked mapping has no properties, the property‑map for the
            // supplied prefix should be empty (but the prefix entry itself must exist)
            assertTrue("Inner map must contain the supplied prefix", inner.containsKey("my.prefix."));
            assertTrue("Property map for the prefix must be empty", inner.get("my.prefix.").isEmpty());

            // verify that the static loader was indeed called with the correct class
            mockedLoader.verify(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class));
        }
    }
}
