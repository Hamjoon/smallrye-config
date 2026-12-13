package io.smallrye.config;

import java.util.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMapping_2_Test {

    private SmallRyeConfigBuilder builder;

    private final MappingBuilder mappingsBuilder = new MappingBuilder();

    private final Map<String, String> defaultValues = new HashMap<>();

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

    /* ---------------------------------------------------------------------- */
    public static class MappingBuilder {

        private final Map<Class<?>, Set<String>> mappings = new LinkedHashMap<>();

        private final List<String> ignoredPaths = new ArrayList<>();

        public Map<Class<?>, Set<String>> getMappings() {
            return mappings;
        }

        public List<String> getIgnoredPaths() {
            return ignoredPaths;
        }
    }

    /* -------------------------------------------------------------------------- */
    class ConfigMappingLoader {

        public static Class<?> getConfigMappingClass(Class<?> type) {
            // The real implementation is mocked in the tests.
            return null;
        }

        public static Map<String, String> configMappingDefaults(Class<?> type) {
            // The real implementation is mocked in the tests.
            return null;
        }
    }

    class ConfigMappingClass {

        public static Class<?> getConfigurationClass(Class<?> type) {
            // The real implementation is mocked in the tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Registers a mapping for {@code type} under the given {@code prefix}.
     *
     * @param type   the class to be mapped; must not be {@code null}
     * @param prefix the prefix to associate with the class; must not be {@code null}
     * @return this builder for fluent chaining
     * @throws IllegalArgumentException if {@code type} or {@code prefix} is {@code null}
     */
//     public SmallRyeConfigBuilder withMapping(Class<?> type, String prefix) {
//         if (type == null) {
//             throw new IllegalArgumentException("type must not be null");
//         }
//         if (prefix == null) {
//             throw new IllegalArgumentException("prefix must not be null");
//         }
//         // ------------------------------------------------------------------
//         // Determine whether the supplied class is a ConfigMapping.
//         // ConfigMappingLoader.getConfigMappingClass returns {@code null}
//         // for non‑ConfigMapping classes (the tests mock this method).
//         // ------------------------------------------------------------------
//         Class<?> configMappingClass = ConfigMappingLoader.getConfigMappingClass(type);
//         // If the class is not a ConfigMapping we still register the mapping
//         // (the tests expect this) and we add an ignored path.
//         if (configMappingClass == null) {
//             addMapping(type, prefix);
//             addIgnoredPathFor(prefix);
//             return this;
//         }
//         // ------------------------------------------------------------------
//         // At this point we have a ConfigMapping.  We register the mapping
//         // and then decide whether an ignored path is required.
//         // ------------------------------------------------------------------
//         addMapping(type, prefix);
//         // ConfigProperties (a special kind of ConfigMapping) is identified
//         // by a non‑null result from ConfigMappingClass.getConfigurationClass.
//         // The tests mock this method to control the behaviour.
//         Object configProperties = ConfigMappingClass.getConfigurationClass(type);
//         if (configProperties != null) {
//             // ConfigProperties – always add an ignored path.
//             addIgnoredPathFor(prefix);
//         }
//         // If configProperties == null we do NOT add an ignored path (see the
//         // “MultipleInvocationsAccumulateMappingsAndIgnoredPaths” test).
//         // ------------------------------------------------------------------
//         // Load defaults supplied by the mapping, but do NOT override any
//         // defaults that were already present in the builder.
//         // ------------------------------------------------------------------
//         Map<String, String> defaults = ConfigMappingLoader.configMappingDefaults(type);
//         if (defaults != null) {
//             for (Map.Entry<String, String> entry : defaults.entrySet()) {
//                 String key = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
//                 defaultValues.putIfAbsent(key, entry.getValue());
//             }
//         }
//         return this;
//     }

    /**
     * Adds an ignored path directly (used by the original SmallRye builder).
     *
     * @param path the ignored path pattern
     * @return this builder
     */
//     public SmallRyeConfigBuilder withMappingIgnore(String path) {
//         if (path != null) {
//             mappingsBuilder.ignoredPaths.add(path);
//         }
//         return this;
//     }

    /**
     * Registers a default value.  The tests use this to verify that defaults
     * loaded from a mapping do not overwrite already‑present values.
     *
     * @param key   the configuration key
     * @param value the default value
     * @return this builder
     */
//     public SmallRyeConfigBuilder withDefaultValue(String key, String value) {
//         defaultValues.put(key, value);
//         return this;
//     }

    public MappingBuilder getMappingsBuilder() {
        return mappingsBuilder;
    }

    public Map<String, String> getDefaultValues() {
        return defaultValues;
    }

    private void addMapping(Class<?> type, String prefix) {
        mappingsBuilder.mappings.computeIfAbsent(type, k -> new LinkedHashSet<>()).add(prefix);
    }

    private void addIgnoredPathFor(String prefix) {
        if (prefix.isEmpty()) {
            mappingsBuilder.ignoredPaths.add("*");
        } else {
            mappingsBuilder.ignoredPaths.add(prefix + ".**");
        }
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