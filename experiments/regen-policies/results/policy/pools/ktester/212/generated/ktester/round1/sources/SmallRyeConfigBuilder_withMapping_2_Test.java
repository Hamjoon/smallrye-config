package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.ConfigMappingLoader.ConfigMappingClass;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.Converter;
import org.mockito.MockedStatic;
import java.util.*;
import io.smallrye.config.SmallRyeConfigBuilder.MappingBuilder;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMapping_2_Test {

    private SmallRyeConfigBuilder builder;

    // Dummy classes to represent ConfigProperties mappings in tests
    private static class MyConfigProperties {
    }

    private static class RootConfigProperties {
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
        // intentional reset
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Verifies that the {@code ConfigClass} passed to {@code withMapping}
     * is stored inside the builder's {@link MappingBuilder}.
     */
    @Test
    void withMappingAddsConfigClassToMappings() {
        // Arrange
        ConfigMappings.ConfigClass configClass = mock(ConfigMappings.ConfigClass.class);
        when(configClass.getProperties()).thenReturn(Collections.emptyMap());
        when(configClass.getPrefix()).thenReturn("my.prefix");
        // not used directly
        when(configClass.getType()).thenReturn((Class) Object.class);
        // Act
        builder.withMapping(configClass);
        // Assert
        MappingBuilder mappingBuilder = builder.getMappingsBuilder();
        Set<ConfigMappings.ConfigClass> mappings = mappingBuilder.getMappings();
        assertTrue(mappings.contains(configClass), "MappingBuilder should contain the supplied ConfigClass");
    }

    /**
     * When the prefix of the {@code ConfigClass} is empty, the ignored path
     * should be the wildcard {@code "*"}.
     */
    @Test
    void withMappingAddsWildcardIgnoredPathForEmptyPrefix() {
        // Arrange
        ConfigMappings.ConfigClass configClass = mock(ConfigMappings.ConfigClass.class);
        when(configClass.getProperties()).thenReturn(Collections.emptyMap());
        when(configClass.getPrefix()).thenReturn("");
        when(configClass.getType()).thenReturn((Class) Object.class);
        // Act
        builder.withMapping(configClass);
        // Assert
        MappingBuilder mappingBuilder = builder.getMappingsBuilder();
        Set<String> ignored = mappingBuilder.getIgnoredPaths();
        assertTrue(ignored.contains("*"), "Ignored paths should contain wildcard '*' when ConfigClass prefix is empty");
    }

    /**
     * When the prefix of the {@code ConfigClass} is non‑empty, the ignored path
     * should be {@code "<prefix>.**"}.
     */
    @Test
    void withMappingAddsIgnoredPathForNonEmptyPrefix() {
        // Arrange
        ConfigMappings.ConfigClass configClass = mock(ConfigMappings.ConfigClass.class);
        when(configClass.getProperties()).thenReturn(Collections.emptyMap());
        when(configClass.getPrefix()).thenReturn("my.prefix");
        when(configClass.getType()).thenReturn((Class) Object.class);
        // Act
        builder.withMapping(configClass);
        // Assert
        MappingBuilder mappingBuilder = builder.getMappingsBuilder();
        Set<String> ignored = mappingBuilder.getIgnoredPaths();
        assertTrue(ignored.contains("my.prefix.**"), "Ignored paths should contain '<prefix>.**' when ConfigClass prefix is non‑empty");
    }

    /**
     * Ensure that default values supplied by the {@code ConfigClass} are
     * merged into the builder's default values map without overriding any
     * values already present.
     */
    @Test
    void withMappingMergesDefaultValuesWithoutOverridingExistingOnes() {
        // Arrange
        Map<String, String> classProperties = new HashMap<>();
        classProperties.put("my.prop", "classDefault");
        ConfigMappings.ConfigClass configClass = mock(ConfigMappings.ConfigClass.class);
        when(configClass.getProperties()).thenReturn(classProperties);
        when(configClass.getPrefix()).thenReturn("my.prefix");
        when(configClass.getType()).thenReturn((Class) Object.class);
        // Pre‑populate a default value that should take precedence.
        builder.withDefaultValue("my.prop", "builderDefault");
        // Act
        builder.withMapping(configClass);
        // Assert
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals("builderDefault", defaults.get("my.prop"), "Existing builder default should not be overridden by ConfigClass defaults");
    }

    /* -------------------------------------------------
     *  1. Null argument validation
     * ------------------------------------------------- */
    @Test
    void withMapping_nullParameter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withMapping((ConfigClass) null), "withMapping(null) must throw NullPointerException from Assert.checkNotNullParam");
    }

    /* -------------------------------------------------
     *  2. Valid mapping – no defaults, no ignored paths
     * ------------------------------------------------- */
    @Test
    void withMapping_noDefaults_noIgnoredPaths() {
        ConfigClass configClass = mock(ConfigClass.class);
        when(configClass.getProperties()).thenReturn(Collections.emptyMap());
        when(configClass.getPrefix()).thenReturn("");
        // not a ConfigProperties mapping
        when(configClass.getType()).thenReturn((Class) Object.class);
        // Mock static lookup to return null → not a ConfigProperties mapping
        try (MockedStatic<ConfigMappingClass> mocked = mockStatic(ConfigMappingClass.class)) {
            mocked.when(() -> ConfigMappingClass.getConfigurationClass(Object.class)).thenReturn(null);
            SmallRyeConfigBuilder returned = builder.withMapping(configClass);
            assertSame(builder, returned, "withMapping must return the same builder instance");
            SmallRyeConfigBuilder.MappingBuilder mb = builder.getMappingsBuilder();
            assertTrue(mb.getMappings().contains(configClass), "Mapping set must contain the supplied ConfigClass");
            assertTrue(mb.getIgnoredPaths().isEmpty(), "Ignored paths must stay empty");
            assertTrue(builder.getDefaultValues().isEmpty(), "Default values map must stay empty");
        }
    }

    /* -------------------------------------------------
     *  3. Valid mapping – with a default value (non‑ConfigProperties)
     * ------------------------------------------------- */
    @Test
    void withMapping_withDefaultValue_nonConfigProperties() {
        ConfigClass configClass = mock(ConfigClass.class);
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "defaultVal");
        when(configClass.getProperties()).thenReturn(props);
        when(configClass.getPrefix()).thenReturn("my.prefix");
        // not a ConfigProperties mapping
        when(configClass.getType()).thenReturn((Class) Object.class);
        try (MockedStatic<ConfigMappingClass> mocked = mockStatic(ConfigMappingClass.class)) {
            mocked.when(() -> ConfigMappingClass.getConfigurationClass(Object.class)).thenReturn(null);
            builder.withMapping(configClass);
            SmallRyeConfigBuilder.MappingBuilder mb = builder.getMappingsBuilder();
            assertTrue(mb.getMappings().contains(configClass), "Mapping set must contain the supplied ConfigClass");
            assertTrue(mb.getIgnoredPaths().isEmpty(), "Ignored paths must stay empty for non‑ConfigProperties");
            Map<String, String> defaults = builder.getDefaultValues();
            assertEquals("defaultVal", defaults.get("my.prop"), "Default value from ConfigClass must be stored in builder's default values");
        }
    }

    /* -------------------------------------------------
     *  4. ConfigProperties – ignored path for non‑empty prefix
     * ------------------------------------------------- */
    @Test
    void withMapping_configProperties_nonEmptyPrefix_addsIgnoredPath() {
        ConfigClass configClass = mock(ConfigClass.class);
        Map<String, String> props = Map.of("app.name", "myApp");
        when(configClass.getProperties()).thenReturn(props);
        when(configClass.getPrefix()).thenReturn("app");
        when(configClass.getType()).thenReturn((Class) MyConfigProperties.class);
        try (MockedStatic<ConfigMappingClass> mocked = mockStatic(ConfigMappingClass.class)) {
            // Simulate that MyConfigProperties is a ConfigProperties mapping
            mocked.when(() -> ConfigMappingClass.getConfigurationClass(MyConfigProperties.class)).thenReturn(MyConfigProperties.class);
            builder.withMapping(configClass);
            SmallRyeConfigBuilder.MappingBuilder mb = builder.getMappingsBuilder();
            assertTrue(mb.getMappings().contains(configClass), "Mapping set must contain the supplied ConfigClass");
            assertTrue(mb.getIgnoredPaths().contains("app.**"), "Ignored paths must contain '<prefix>.**' for ConfigProperties with non‑empty prefix");
            assertEquals("myApp", builder.getDefaultValues().get("app.name"), "Default value must be merged");
        }
    }

    /* -------------------------------------------------
     *  5. ConfigProperties – ignored path for empty prefix
     * ------------------------------------------------- */
    @Test
    void withMapping_configProperties_emptyPrefix_addsWildcardIgnoredPath() {
        ConfigClass configClass = mock(ConfigClass.class);
        Map<String, String> props = Map.of("root.prop", "rootVal");
        when(configClass.getProperties()).thenReturn(props);
        when(configClass.getPrefix()).thenReturn("");
        when(configClass.getType()).thenReturn((Class) RootConfigProperties.class);
        try (MockedStatic<ConfigMappingClass> mocked = mockStatic(ConfigMappingClass.class)) {
            // Simulate that RootConfigProperties is a ConfigProperties mapping
            mocked.when(() -> ConfigMappingClass.getConfigurationClass(RootConfigProperties.class)).thenReturn(RootConfigProperties.class);
            builder.withMapping(configClass);
            SmallRyeConfigBuilder.MappingBuilder mb = builder.getMappingsBuilder();
            assertTrue(mb.getMappings().contains(configClass), "Mapping set must contain the supplied ConfigClass");
            assertTrue(mb.getIgnoredPaths().contains("*"), "Ignored paths must contain wildcard '*' for ConfigProperties with empty prefix");
            assertEquals("rootVal", builder.getDefaultValues().get("root.prop"), "Default value must be merged");
        }
    }

    /* -------------------------------------------------
     *  6. Fluent interface – method returns the builder itself
     * ------------------------------------------------- */
    @Test
    void withMapping_returnsSameBuilderInstance() {
        ConfigClass configClass = mock(ConfigClass.class);
        when(configClass.getProperties()).thenReturn(Collections.emptyMap());
        when(configClass.getPrefix()).thenReturn("another");
        when(configClass.getType()).thenReturn((Class) Object.class);
        try (MockedStatic<ConfigMappingClass> mocked = mockStatic(ConfigMappingClass.class)) {
            mocked.when(() -> ConfigMappingClass.getConfigurationClass(Object.class)).thenReturn(null);
            SmallRyeConfigBuilder result = builder.withMapping(configClass);
            assertSame(builder, result, "withMapping must return the same builder instance for chaining");
        }
    }

    /* -------------------------------------------------
     *  7. Duplicate mapping – Set must stay idempotent
     * ------------------------------------------------- */
    @Test
    void withMapping_duplicateConfigClass_isIdempotent() {
        ConfigClass configClass = mock(ConfigClass.class);
        when(configClass.getProperties()).thenReturn(Collections.emptyMap());
        when(configClass.getPrefix()).thenReturn("dup");
        when(configClass.getType()).thenReturn((Class) Object.class);
        try (MockedStatic<ConfigMappingClass> mocked = mockStatic(ConfigMappingClass.class)) {
            mocked.when(() -> ConfigMappingClass.getConfigurationClass(Object.class)).thenReturn(null);
            builder.withMapping(configClass);
            // second call
            builder.withMapping(configClass);
            SmallRyeConfigBuilder.MappingBuilder mb = builder.getMappingsBuilder();
            assertEquals(1, mb.getMappings().size(), "Mapping set size must remain 1 after adding the same ConfigClass twice");
        }
    }

    /* -------------------------------------------------
     *  8. Default values – first mapping wins
     * ------------------------------------------------- */
    @Test
    void withMapping_defaultValuesNotOverridden_bySecondMapping() {
        // first mapping
        ConfigClass first = mock(ConfigClass.class);
        Map<String, String> firstProps = Map.of("first.prop", "firstVal");
        when(first.getProperties()).thenReturn(firstProps);
        when(first.getPrefix()).thenReturn("first");
        when(first.getType()).thenReturn((Class) Object.class);
        // second mapping with same property name but different default
        ConfigClass second = mock(ConfigClass.class);
        Map<String, String> secondProps = Map.of("first.prop", "secondVal");
        when(second.getProperties()).thenReturn(secondProps);
        when(second.getPrefix()).thenReturn("second");
        when(second.getType()).thenReturn((Class) Object.class);
        try (MockedStatic<ConfigMappingClass> mocked = mockStatic(ConfigMappingClass.class)) {
            mocked.when(() -> ConfigMappingClass.getConfigurationClass(Object.class)).thenReturn(null);
            builder.withMapping(first);
            builder.withMapping(second);
        }
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals("firstVal", defaults.get("first.prop"), "Existing default value must not be overridden by a later mapping");
        SmallRyeConfigBuilder.MappingBuilder mb = builder.getMappingsBuilder();
        assertTrue(mb.getMappings().containsAll(Set.of(first, second)), "Both ConfigClass objects must be present in the mapping set");
    }

    /* -------------------------------------------------
     *  9. Null properties map – NPE while iterating defaults
     * ------------------------------------------------- */
    @Test
    void withMapping_nullPropertiesMap_throwsNPE() {
        ConfigClass configClass = mock(ConfigClass.class);
        // deliberately null
        when(configClass.getProperties()).thenReturn(null);
        when(configClass.getPrefix()).thenReturn("test");
        when(configClass.getType()).thenReturn((Class) Object.class);
        try (MockedStatic<ConfigMappingClass> mocked = mockStatic(ConfigMappingClass.class)) {
            mocked.when(() -> ConfigMappingClass.getConfigurationClass(Object.class)).thenReturn(null);
            assertThrows(NullPointerException.class, () -> builder.withMapping(configClass), "Iterating over a null properties map must throw NullPointerException");
        }
    }

    /* -------------------------------------------------
     * 10. Null prefix – NPE when constructing ignored path
     * ------------------------------------------------- */
    @Test
    void withMapping_nullPrefix_throwsNPE() {
        ConfigClass configClass = mock(ConfigClass.class);
        when(configClass.getProperties()).thenReturn(Collections.emptyMap());
        // null prefix
        when(configClass.getPrefix()).thenReturn(null);
        when(configClass.getType()).thenReturn((Class) Object.class);
        try (MockedStatic<ConfigMappingClass> mocked = mockStatic(ConfigMappingClass.class)) {
            mocked.when(() -> ConfigMappingClass.getConfigurationClass(Object.class)).thenReturn(null);
            assertThrows(NullPointerException.class, () -> builder.withMapping(configClass), "Null prefix should cause NullPointerException when building ignored path");
        }
    }

    /* -------------------------------------------------
     * 11. Null type – NPE inside ConfigMappingLoader lookup
     * ------------------------------------------------- */
    @Test
    void withMapping_nullType_throwsNPE() {
        ConfigClass configClass = mock(ConfigClass.class);
        when(configClass.getProperties()).thenReturn(Collections.emptyMap());
        when(configClass.getPrefix()).thenReturn("");
        // null type
        when(configClass.getType()).thenReturn(null);
        // No need to mock static method – the call will receive null and throw NPE inside the loader
        assertThrows(NullPointerException.class, () -> builder.withMapping(configClass), "Null type should propagate NullPointerException from ConfigMappingLoader lookup");
    }

    /* -------------------------------------------------
     * 12. Null property name inside map – NPE when inserting into defaultValues
     * ------------------------------------------------- */
    @Test
    void withMapping_nullPropertyNameInMap_throwsNPE() {
        ConfigClass configClass = mock(ConfigClass.class);
        Map<String, String> props = new HashMap<>();
        // null key
        props.put(null, "someDefault");
        when(configClass.getProperties()).thenReturn(props);
        when(configClass.getPrefix()).thenReturn("p");
        when(configClass.getType()).thenReturn((Class) Object.class);
        try (MockedStatic<ConfigMappingClass> mocked = mockStatic(ConfigMappingClass.class)) {
            mocked.when(() -> ConfigMappingClass.getConfigurationClass(Object.class)).thenReturn(null);
            assertThrows(NullPointerException.class, () -> builder.withMapping(configClass), "Putting a null property name into defaultValues must throw NullPointerException");
        }
    }
}
