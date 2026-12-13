package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMapping_2_Test {

    private SmallRyeConfigBuilder builder;

    // ------------------------------------------------------------------------
    static class DummyConfig {
        // No fields or methods are required – the builder only needs the Class object
    }

    // ------------------------------------------------------------------------
    static class SimpleConfig {
        // plain POJO – not a ConfigMapping
    }

    static class ConfigPropertiesExample {
        // Simulates an MP ConfigProperties class
    }

    static class DefaultsConfig {
        // Simulates a ConfigMapping that defines defaults
    }

    static class FirstConfig {
    }

    static class SecondConfig {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void withMappingAddsMappingAndReturnsSameBuilder() {
        // GIVEN
        String prefix = "my.prefix";
        // WHEN
        SmallRyeConfigBuilder returned = builder.withMapping(SimpleConfig.class, prefix);
        // THEN
        assertSame(builder, returned, "withMapping should return the same builder instance for chaining");
        Map<Class<?>, Set<String>> mappings = builder.getMappingsBuilder().getMappings();
        assertNotNull(mappings, "Mappings map must not be null");
        assertTrue(mappings.containsKey(SimpleConfig.class), "Mappings should contain the provided class");
        Set<String> prefixes = mappings.get(SimpleConfig.class);
        assertNotNull(prefixes, "Prefix set for the class must not be null");
        assertTrue(prefixes.contains(prefix), "The provided prefix must be stored for the class");
    }

    @Test
    void withMappingCanBeCalledMultipleTimesForSameClass() {
        // GIVEN
        String prefix1 = "first.prefix";
        String prefix2 = "second.prefix";
        // WHEN
        builder.withMapping(SimpleConfig.class, prefix1).withMapping(SimpleConfig.class, prefix2);
        // THEN
        Map<Class<?>, Set<String>> mappings = builder.getMappingsBuilder().getMappings();
        Set<String> prefixes = mappings.get(SimpleConfig.class);
        assertNotNull(prefixes, "Prefix set must exist after multiple calls");
        assertEquals(2, prefixes.size(), "Both prefixes should be stored");
        assertTrue(prefixes.contains(prefix1), "First prefix should be present");
        assertTrue(prefixes.contains(prefix2), "Second prefix should be present");
    }

    @Test
    void withMappingAddsIgnoredPathWhenConfigMappingIsDetected() {
        // This test verifies the side‑effect on ignored paths only when the class is a
        // ConfigMapping (i.e., ConfigMappingClass.getConfigurationClass(type) != null).
        // For a regular class the ignored paths list should contain the pattern "<prefix>.**".
        // GIVEN
        String prefix = "some.prefix";
        // WHEN
        builder.withMapping(DummyConfig.class, prefix);
        // THEN
        List<String> ignored = builder.getMappingsBuilder().getIgnoredPaths();
        assertEquals(1, ignored.size(), "Exactly one ignored path expected");
        assertEquals(prefix + ".**", ignored.get(0), "Ignored path must be '<prefix>.**'");
    }

    // ------------------------------------------------------------------------
    @Test
    void withMappingNullClassThrowsException() {
        // GIVEN
        String prefix = "my.prefix";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(null, prefix), "Expected IllegalArgumentException when class argument is null");
    }

    @Test
    void withMappingNullPrefixThrowsException() {
        // GIVEN
        // Using a valid class, the prefix is null
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(SimpleConfig.class, null), "Expected IllegalArgumentException when prefix argument is null");
    }

    // ------------------------------------------------------------------------
    @Test
    void withMappingEmptyPrefixAddsWildcardIgnoredPath() {
        // GIVEN
        try (MockedStatic<ConfigMappingLoader> cfgLoader = mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingClass> cfgClass = mockStatic(ConfigMappingClass.class)) {
            cfgLoader.when(() -> ConfigMappingLoader.getConfigMappingClass(SimpleConfig.class)).thenReturn(SimpleConfig.class);
            // Simulate a ConfigProperties class (non‑null ConfigMappingClass)
            ConfigMappingClass cfgMappingClassMock = mock(ConfigMappingClass.class);
            cfgClass.when(() -> ConfigMappingClass.getConfigurationClass(SimpleConfig.class)).thenReturn(cfgMappingClassMock);
            // WHEN
            builder.withMapping(SimpleConfig.class, "");
            // THEN
            Map<Class<?>, Set<String>> mappings = builder.getMappingsBuilder().getMappings();
            assertTrue(mappings.containsKey(SimpleConfig.class), "Mapping should be registered");
            assertTrue(mappings.get(SimpleConfig.class).contains(""), "Empty prefix must be stored");
            List<String> ignored = builder.getMappingsBuilder().getIgnoredPaths();
            assertEquals(1, ignored.size(), "Exactly one ignored path expected");
            assertEquals("*", ignored.get(0), "Empty prefix should translate to wildcard \"*\"");
        }
    }

    // ------------------------------------------------------------------------
    @Test
    void withMappingConfigPropertiesAddsIgnoredPath() {
        // GIVEN
        String prefix = "app.config";
        try (MockedStatic<ConfigMappingLoader> cfgLoader = mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingClass> cfgClass = mockStatic(ConfigMappingClass.class)) {
            cfgLoader.when(() -> ConfigMappingLoader.getConfigMappingClass(ConfigPropertiesExample.class)).thenReturn(ConfigPropertiesExample.class);
            // Return a non‑null ConfigMappingClass mock to indicate a ConfigProperties mapping
            ConfigMappingClass cfgMappingClassMock = mock(ConfigMappingClass.class);
            cfgClass.when(() -> ConfigMappingClass.getConfigurationClass(ConfigPropertiesExample.class)).thenReturn(cfgMappingClassMock);
            // WHEN
            builder.withMapping(ConfigPropertiesExample.class, prefix);
            // THEN
            Map<Class<?>, Set<String>> mappings = builder.getMappingsBuilder().getMappings();
            assertTrue(mappings.containsKey(ConfigPropertiesExample.class), "Mapping should be registered");
            assertTrue(mappings.get(ConfigPropertiesExample.class).contains(prefix), "Provided prefix must be stored");
            List<String> ignored = builder.getMappingsBuilder().getIgnoredPaths();
            assertEquals(1, ignored.size(), "One ignored path expected for ConfigProperties");
            assertEquals(prefix + ".**", ignored.get(0), "Ignored path must be '<prefix>.**'");
        }
    }

    // ------------------------------------------------------------------------
    @Test
    void withMappingLoadsDefaultsWithoutOverridingExistingValues() {
        // GIVEN
        String prefix = "service";
        Map<String, String> defaults = new HashMap<>();
        defaults.put("timeout", "30");
        defaults.put("mode", "fast");
        // Pre‑populate a default that would clash with a mapping default
        builder.withDefaultValue("service.timeout", "60");
        try (MockedStatic<ConfigMappingLoader> cfgLoader = mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingClass> cfgClass = mockStatic(ConfigMappingClass.class)) {
            cfgLoader.when(() -> ConfigMappingLoader.getConfigMappingClass(DefaultsConfig.class)).thenReturn(DefaultsConfig.class);
            cfgLoader.when(() -> ConfigMappingLoader.configMappingDefaults(DefaultsConfig.class)).thenReturn(defaults);
            cfgClass.when(() -> ConfigMappingClass.getConfigurationClass(DefaultsConfig.class)).thenReturn(null);
            // WHEN
            builder.withMapping(DefaultsConfig.class, prefix);
            // THEN
            Map<Class<?>, Set<String>> mappings = builder.getMappingsBuilder().getMappings();
            assertTrue(mappings.containsKey(DefaultsConfig.class), "Mapping should be present");
            assertTrue(mappings.get(DefaultsConfig.class).contains(prefix), "Prefix must be stored");
            Map<String, String> defaultValues = builder.getDefaultValues();
            // Existing value must stay untouched
            assertEquals("60", defaultValues.get("service.timeout"), "Existing default value must not be overridden by mapping defaults");
            // New default must be added with proper prefix
            assertEquals("fast", defaultValues.get("service.mode"), "Mapping default should be added with the correct prefixed key");
        }
    }

    // ------------------------------------------------------------------------
    @Test
    void withMappingMultipleInvocationsAccumulateMappingsAndIgnoredPaths() {
        // GIVEN
        try (MockedStatic<ConfigMappingLoader> cfgLoader = mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingClass> cfgClass = mockStatic(ConfigMappingClass.class)) {
            cfgLoader.when(() -> ConfigMappingLoader.getConfigMappingClass(FirstConfig.class)).thenReturn(FirstConfig.class);
            cfgLoader.when(() -> ConfigMappingLoader.getConfigMappingClass(SecondConfig.class)).thenReturn(SecondConfig.class);
            cfgClass.when(() -> ConfigMappingClass.getConfigurationClass(FirstConfig.class)).thenReturn(null);
            cfgClass.when(() -> ConfigMappingClass.getConfigurationClass(SecondConfig.class)).thenReturn(null);
            // WHEN
            builder.withMapping(FirstConfig.class, "first").withMapping(SecondConfig.class, "second");
            // THEN
            Map<Class<?>, Set<String>> mappings = builder.getMappingsBuilder().getMappings();
            assertEquals(2, mappings.size(), "Two distinct mapping entries expected");
            assertTrue(mappings.get(FirstConfig.class).contains("first"));
            assertTrue(mappings.get(SecondConfig.class).contains("second"));
            // No ignored paths should be added because neither class is a ConfigProperties
            assertTrue(builder.getMappingsBuilder().getIgnoredPaths().isEmpty(), "Ignored paths list should remain empty");
        }
    }

    // ------------------------------------------------------------------------
    @Test
    void withMappingReturnsSameBuilderForFluentChaining() {
        // GIVEN
        String prefix = "fluent";
        // WHEN
        SmallRyeConfigBuilder result = builder.withMapping(SimpleConfig.class, prefix);
        // THEN
        assertSame(builder, result, "withMapping must return the original builder for fluent usage");
    }

    // ------------------------------------------------------------------------
    @Test
    void withMappingFailsWhenConfigMappingClassIsNull() {
        // GIVEN
        try (MockedStatic<ConfigMappingLoader> cfgLoader = mockStatic(ConfigMappingLoader.class)) {
            cfgLoader.when(() -> ConfigMappingLoader.getConfigMappingClass(Object.class)).thenReturn(null);
            // WHEN
            // No exception is expected; the builder should simply ignore the mapping
            builder.withMapping(Object.class, "valid.prefix");
            // THEN
            Map<Class<?>, Set<String>> mappings = builder.getMappingsBuilder().getMappings();
            assertFalse(mappings.containsKey(Object.class), "Mapping should not be added when ConfigMappingClass is null");
        }
    }
}
