package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import io.smallrye.config.ConfigMappings.ConfigClass;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_getMappings_Test {

    // -------------------------------------------------------------------------
    private SmallRyeConfig mockConfig;

    private SmallRyeConfigBuilder.MappingBuilder mockBuilder;

    // -------------------------------------------------------------------------
    interface DummyMapping {
        // empty – only the type is important for the test
    }

    @BeforeEach
    void setupBeforeEach() {
        mockConfig = mock(SmallRyeConfig.class);
        mockBuilder = mock(SmallRyeConfigBuilder.MappingBuilder.class);
    }

    @Test
    void getMappings_ShouldReturnEmptyMapWhenBuilderProvidesNoMappings() {
        // -----------------------------------------------------------------
        // given: a builder that reports no mappings
        // -----------------------------------------------------------------
        when(mockBuilder.getMappingsInstances()).thenReturn(Collections.emptyMap());
        when(mockBuilder.getMappings()).thenReturn(Collections.emptySet());
        // -----------------------------------------------------------------
        // when: the context is created
        // -----------------------------------------------------------------
        ConfigMappingContext context = new ConfigMappingContext(mockConfig, mockBuilder);
        // -----------------------------------------------------------------
        // then: the returned map is empty
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, Object>> mappings = context.getMappings();
        assertTrue(mappings.isEmpty(), "Expected no mappings to be present");
    }

    @Test
    void getMappings_ShouldContainEntriesPopulatedFromBuilderInstances() {
        // -----------------------------------------------------------------
        // given: a ConfigClass mock that represents a mapping definition
        // -----------------------------------------------------------------
        ConfigClass configClassMock = mock(ConfigClass.class);
        // The getType() method returns a raw Class; we need to cast to satisfy Mockito's generic handling
        when(configClassMock.getType()).thenReturn((Class) DummyMapping.class);
        when(configClassMock.getPrefix()).thenReturn("my.prefix");
        when(configClassMock.getProperties()).thenReturn(Collections.emptyMap());
        // an arbitrary instance that the builder claims to have already created
        Object preCreatedInstance = new Object();
        // builder returns the above instance via getMappingsInstances()
        Map<ConfigClass, Object> instances = new HashMap<>();
        instances.put(configClassMock, preCreatedInstance);
        when(mockBuilder.getMappingsInstances()).thenReturn(instances);
        // no additional mappings that would trigger constructMapping()
        when(mockBuilder.getMappings()).thenReturn(Collections.emptySet());
        // -----------------------------------------------------------------
        // when: the context is instantiated
        // -----------------------------------------------------------------
        ConfigMappingContext context = new ConfigMappingContext(mockConfig, mockBuilder);
        // -----------------------------------------------------------------
        // then: getMappings() reflects the data supplied by the builder
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, Object>> mappings = context.getMappings();
        assertNotNull(mappings, "Mappings map must not be null");
        assertEquals(1, mappings.size(), "Exactly one top‑level type should be present");
        // verify the outer key (the mapping interface)
        assertTrue(mappings.containsKey(DummyMapping.class), "Mappings should contain the DummyMapping class");
        // verify the inner map (prefix → instance)
        Map<String, Object> inner = mappings.get(DummyMapping.class);
        assertNotNull(inner, "Inner map for DummyMapping must not be null");
        assertEquals(1, inner.size(), "Inner map should contain a single entry");
        assertSame(preCreatedInstance, inner.get("my.prefix"), "The instance stored under the prefix must be the one supplied by the builder");
    }
}
