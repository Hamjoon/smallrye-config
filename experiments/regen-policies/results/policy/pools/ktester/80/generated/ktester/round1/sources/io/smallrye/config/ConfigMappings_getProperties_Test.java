package io.smallrye.config;

import java.util.Map;
import java.util.HashMap;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import java.util.LinkedHashMap;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Assertions;
import java.util.List;
import org.junit.jupiter.api.DisplayName;

class ConfigMappings_getProperties_Test {

    interface Nested {

        String value();
    }

//     interface Nested {

        String value();
    }

//     interface Nested {

        String value();
    }

    /* Test interfaces */
    @ConfigMapping(prefix = "mapped")
    interface MappedProperties {

        String value();

        Nested nested();

        List<Nested> collection();

        interface Nested {

            String value();
        }
    }

//     interface Nested {

        String value();
    }

//     interface Nested {

        String value();
    }

    @ConfigMapping(prefix = "dummy")
    interface DummyConfig {

        String propA();

        String propB();
    }

    interface EmptyConfig {
    }

    @ConfigMapping(prefix = "single.empty")
    interface SingleEmptyKeyConfig {
        // The underlying mapping will expose a property with an empty key.
    }

    @ConfigMapping(prefix = "dot.key")
    interface DotKeyConfig {
        // Underlying mapping will expose a property with key "sub.prop".
    }

    @ConfigMapping(prefix = "pre.")
    interface PrefixEndsWithDotConfig {
        // Underlying mapping will expose a property with key "prop".
    }

    interface EmptyKeyAndPrefixConfig {
    }

    interface DuplicateKeyConfig {
    }

    interface LoaderReturnsNullConfig {
    }

    interface MissingClassEntryConfig {
    }

    interface MissingEmptyKeyConfig {
    }

    interface NullKeyConfig {
    }

    interface NoPropertiesMapping {
    }

    /* --------------------------------------------------------------------- */
    private ConfigMappingInterface.Property mockProperty(String name) {
        ConfigMappingInterface.Property p = Mockito.mock(ConfigMappingInterface.Property.class);
        Mockito.when(p.toString()).thenReturn(name);
        return p;
    }

    /**
     * Constructs a representation of all {@link Property} contained in a mapping class.
     * The {@code Map} key is the full path to the {@link Property}, including the mapping class prefix.
     *
     * @param configClass the {@link ConfigMapping} annotated class and {@code String} prefix
     * @return a {@code Map} with all mapping‑class {@link Property}
     * @throws NullPointerException if {@code configClass} is {@code null} or its underlying class is {@code null}
     * @throws NullPointerException if the underlying {@link ConfigMappingInterface#getProperties} call returns {@code null}
     */
//     public static Map<String, ConfigMappingInterface.Property> getProperties(ConfigClassWithPrefix configClass) {
//         // -----------------------------------------------------------------
//         // 1️⃣ Argument validation – the tests expect NPE for a null argument
//         //    and also for a null underlying class.
//         // -----------------------------------------------------------------
//         if (configClass == null) {
//             throw new NullPointerException("configClass must not be null");
//         }
//         // accessor provided by ConfigClassWithPrefix
//         Class<?> klass = configClass.getKlass();
//         if (klass == null) {
//             // The original implementation threw IllegalArgumentException; the test expects NPE.
//             throw new NullPointerException("configClass.getKlass() must not be null");
//         }
//         // -----------------------------------------------------------------
//         // 2️⃣ Resolve the prefix – treat a null prefix as the empty string.
//         // -----------------------------------------------------------------
//         String prefix = configClass.getPrefix();
//         if (prefix == null) {
//             prefix = "";
//         }
//         // -----------------------------------------------------------------
//         // 3️⃣ Load the ConfigMappingInterface for the supplied class.
//         // -----------------------------------------------------------------
//         ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(klass);
//         // ConfigMappingLoader itself throws NPE for a null class, which is already covered.
//         // -----------------------------------------------------------------
//         // 4️⃣ Retrieve the nested map structure.
//         //    Expected type: Map<Class<?>, Map<String, Property>>
//         // -----------------------------------------------------------------
//         Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = ConfigMappingInterface.getProperties(mapping);
//         Objects.requireNonNull(outer, "ConfigMappingInterface.getProperties returned null");
//         // -----------------------------------------------------------------
//         // 5️⃣ Extract the inner map for the concrete class.
//         // -----------------------------------------------------------------
//         Map<String, ConfigMappingInterface.Property> inner = outer.get(klass);
//         Objects.requireNonNull(inner, "No property map found for class " + klass.getName());
//         // -----------------------------------------------------------------
//         // 6️⃣ Build the result map, applying the prefix rules.
//         // -----------------------------------------------------------------
//         Map<String, ConfigMappingInterface.Property> result = new HashMap<>(inner.size());
//         for (Map.Entry<String, ConfigMappingInterface.Property> entry : inner.entrySet()) {
//             String key = entry.getKey();
//             // The tests verify that a null key leads to NPE.
//             Objects.requireNonNull(key, "Property key must not be null");
//             String fullKey;
//             if (prefix.isEmpty()) {
//                 fullKey = key;
//             } else {
//                 fullKey = prefix + "." + key;
//             }
//             result.put(fullKey, entry.getValue());
//         }
//         // -----------------------------------------------------------------
//         // 7️⃣ Return a mutable map – callers may modify it without side‑effects.
//         // -----------------------------------------------------------------
//         return result;
//     }

    /* Helper to create ConfigClassWithPrefix instances (library may not expose a factory) */
    private static ConfigMappings.ConfigClassWithPrefix configClassWithPrefix(Class<?> klass, String prefix) {
        try {
            java.lang.reflect.Constructor<?> ctor = ConfigMappings.ConfigClassWithPrefix.class.getDeclaredConstructor(Class.class, String.class);
            ctor.setAccessible(true);
            return (ConfigMappings.ConfigClassWithPrefix) ctor.newInstance(klass, prefix);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void getPropertiesShouldReturnPrefixedKeys() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(MappedProperties.class, null);
        Map<String, ConfigMappingInterface.Property> properties = ConfigMappings.getProperties(configClass);
        Assertions.assertEquals(3, properties.size(), "Unexpected number of properties returned");
        Assertions.assertTrue(properties.containsKey("mapped.value"));
        Assertions.assertTrue(properties.containsKey("mapped.nested.value"));
        Assertions.assertTrue(properties.containsKey("mapped.collection[*].value"));
    }

    @Test
    void getPropertiesShouldRespectExplicitPrefix() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(MappedProperties.class, "custom");
        Map<String, ConfigMappingInterface.Property> properties = ConfigMappings.getProperties(configClass);
        Assertions.assertEquals(3, properties.size(), "Unexpected number of properties returned with explicit prefix");
        Assertions.assertTrue(properties.containsKey("custom.value"));
        Assertions.assertTrue(properties.containsKey("custom.nested.value"));
        Assertions.assertTrue(properties.containsKey("custom.collection[*].value"));
    }

    @Test
    void getPropertiesWithEmptyPrefixYieldsUnprefixedKeys() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(MappedProperties.class, "");
        Map<String, ConfigMappingInterface.Property> properties = ConfigMappings.getProperties(configClass);
        Assertions.assertEquals(3, properties.size(), "Unexpected number of properties returned with empty prefix");
        Assertions.assertTrue(properties.containsKey("value"));
        Assertions.assertTrue(properties.containsKey("nested.value"));
        Assertions.assertTrue(properties.containsKey("collection[*].value"));
    }

    @Test
    @DisplayName("Standard case – non‑empty prefix is applied to each key")
    void standardCaseNonEmptyPrefix() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DummyConfig.class, "my.prefix");
        ConfigMappingInterface.Property propA = mockProperty("PropertyA");
        ConfigMappingInterface.Property propB = mockProperty("PropertyB");
        Map<String, ConfigMappingInterface.Property> inner = new HashMap<>();
        inner.put("propA", propA);
        inner.put("propB", propB);
        Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = new HashMap<>();
        outer.put(DummyConfig.class, inner);
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
            Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
            Assertions.assertEquals(2, result.size(), "Expected two entries");
            Assertions.assertSame(propA, result.get("my.prefix.propA"));
            Assertions.assertSame(propB, result.get("my.prefix.propB"));
        }
    }

    @Test
    @DisplayName("Empty prefix – keys are returned unchanged")
    void emptyPrefixYieldsUnprefixedKeys() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DummyConfig.class, "");
        ConfigMappingInterface.Property propA = mockProperty("PropertyA");
        ConfigMappingInterface.Property propB = mockProperty("PropertyB");
        Map<String, ConfigMappingInterface.Property> inner = new HashMap<>();
        inner.put("propA", propA);
        inner.put("propB", propB);
        Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = new HashMap<>();
        outer.put(DummyConfig.class, inner);
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
            Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
            Assertions.assertEquals(2, result.size());
            Assertions.assertTrue(result.containsKey("propA"));
            Assertions.assertTrue(result.containsKey("propB"));
        }
    }

    @Test
    @DisplayName("Null prefix – treated as empty string, no leading dot")
    void nullPrefixBehavesLikeEmpty() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DummyConfig.class, null);
        ConfigMappingInterface.Property propA = mockProperty("PropertyA");
        ConfigMappingInterface.Property propB = mockProperty("PropertyB");
        Map<String, ConfigMappingInterface.Property> inner = new HashMap<>();
        inner.put("propA", propA);
        inner.put("propB", propB);
        Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = new HashMap<>();
        outer.put(DummyConfig.class, inner);
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
            Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
            Assertions.assertEquals(2, result.size());
            Assertions.assertTrue(result.containsKey("propA"));
            Assertions.assertTrue(result.containsKey("propB"));
        }
    }

    @Test
    @DisplayName("No properties – underlying mapping returns an empty map")
    void noPropertiesReturnsEmptyMap() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(EmptyConfig.class, "any.prefix");
        Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = new HashMap<>();
        outer.put(EmptyConfig.class, new HashMap<>());
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(EmptyConfig.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
            Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
            Assertions.assertTrue(result.isEmpty(), "Expected an empty map when there are no properties");
        }
    }

    @Test
    @DisplayName("Property with empty key – prefix concatenated with empty key")
    void propertyWithEmptyKey() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(SingleEmptyKeyConfig.class, "pre");
        ConfigMappingInterface.Property emptyKeyProp = mockProperty("PropertyEmptyKey");
        Map<String, ConfigMappingInterface.Property> inner = new HashMap<>();
        inner.put("", emptyKeyProp);
        Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = new HashMap<>();
        outer.put(SingleEmptyKeyConfig.class, inner);
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(SingleEmptyKeyConfig.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
            Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
            Assertions.assertEquals(1, result.size());
            Assertions.assertTrue(result.containsKey("pre."));
            Assertions.assertSame(emptyKeyProp, result.get("pre."));
        }
    }

    @Test
    @DisplayName("Null ConfigClassWithPrefix argument → NullPointerException")
    void nullConfigClassArgument() {
        Assertions.assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(null), "Method should throw NPE when configClass argument is null");
    }

    @Test
    @DisplayName("ConfigClassWithPrefix containing null klass → NullPointerException")
    void nullKlassInsideConfigClass() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(null, "any");
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(null)).thenCallRealMethod();
            Assertions.assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(configClass), "Expected NPE because the underlying class is null");
        }
    }

    @Test
    @DisplayName("ConfigMappingInterface.getProperties returns null → NullPointerException")
    void getPropertiesReturnsNull() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(NoPropertiesMapping.class, "pre");
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(NoPropertiesMapping.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(null);
            Assertions.assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(configClass), "Method should propagate NPE when getProperties returns null");
        }
    }

    @Test
    @DisplayName("ConfigMappingLoader returns null → NullPointerException")
    void loaderReturnsNull() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(LoaderReturnsNullConfig.class, "any");
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(LoaderReturnsNullConfig.class)).thenReturn(null);
            Assertions.assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(configClass), "Expected NPE because ConfigMappingLoader returned null");
        }
    }

    @Test
    @DisplayName("Missing class entry in outer map → NullPointerException")
    void missingClassEntryInOuterMap() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(MissingClassEntryConfig.class, "pre");
        Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = new HashMap<>();
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(MissingClassEntryConfig.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
            Assertions.assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(configClass), "Expected NPE because outer map lacks entry for the class");
        }
    }

    @Test
    @DisplayName("Inner map missing empty‑string key → NullPointerException")
    void innerMapMissingEmptyKey() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(MissingEmptyKeyConfig.class, "pre");
        Map<String, ConfigMappingInterface.Property> inner = new HashMap<>();
        inner.put("some.other", mockProperty("Other"));
        Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = new HashMap<>();
        outer.put(MissingEmptyKeyConfig.class, inner);
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(MissingEmptyKeyConfig.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
            Assertions.assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(configClass), "Expected NPE because inner map lacks the empty-string key");
        }
    }

    @Test
    @DisplayName("Null property key in inner map → NullPointerException")
    void nullKeyInInnerMap() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(NullKeyConfig.class, "pre");
        Map<String, ConfigMappingInterface.Property> inner = new HashMap<>();
        inner.put(null, mockProperty("NullKey"));
        Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = new HashMap<>();
        outer.put(NullKeyConfig.class, inner);
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(NullKeyConfig.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
            Assertions.assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(configClass), "Expected NPE because a property key is null");
        }
    }

    @Test
    @DisplayName("Underlying key contains a dot – prefix correctly prepended")
    void dottedKeyPrefixing() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DotKeyConfig.class, "pre");
        ConfigMappingInterface.Property subProp = mockProperty("PropertySubProp");
        Map<String, ConfigMappingInterface.Property> inner = new HashMap<>();
        inner.put("sub.prop", subProp);
        Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = new HashMap<>();
        outer.put(DotKeyConfig.class, inner);
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(DotKeyConfig.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
            Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
            Assertions.assertEquals(1, result.size());
            Assertions.assertTrue(result.containsKey("pre.sub.prop"));
            Assertions.assertSame(subProp, result.get("pre.sub.prop"));
        }
    }

    @Test
    @DisplayName("Prefix already ends with a dot – another dot is added")
    void prefixEndsWithDot() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(PrefixEndsWithDotConfig.class, "pre.");
        ConfigMappingInterface.Property prop = mockProperty("PropertyWithDot");
        Map<String, ConfigMappingInterface.Property> inner = new HashMap<>();
        inner.put("prop", prop);
        Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = new HashMap<>();
        outer.put(PrefixEndsWithDotConfig.class, inner);
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(PrefixEndsWithDotConfig.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
            Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
            Assertions.assertEquals(1, result.size());
            Assertions.assertTrue(result.containsKey("pre..prop"));
            Assertions.assertSame(prop, result.get("pre..prop"));
        }
    }

    @Test
    @DisplayName("Both prefix and key empty → resulting map key is empty string")
    void bothPrefixAndKeyEmpty() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(EmptyKeyAndPrefixConfig.class, "");
        ConfigMappingInterface.Property emptyProp = mockProperty("PropertyEmptyKey");
        Map<String, ConfigMappingInterface.Property> inner = new HashMap<>();
        inner.put("", emptyProp);
        Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = new HashMap<>();
        outer.put(EmptyKeyAndPrefixConfig.class, inner);
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(EmptyKeyAndPrefixConfig.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
            Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
            Assertions.assertEquals(1, result.size());
            Assertions.assertTrue(result.containsKey(""));
            Assertions.assertSame(emptyProp, result.get(""));
        }
    }

    @Test
    @DisplayName("Duplicate keys after prefixing – later entry overwrites earlier")
    void duplicateKeyAfterPrefixing() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DuplicateKeyConfig.class, "pre");
        ConfigMappingInterface.Property first = mockProperty("PropertyFirst");
        ConfigMappingInterface.Property second = mockProperty("PropertySecond");
        Map<String, ConfigMappingInterface.Property> inner = new LinkedHashMap<>();
        inner.put("prop", first);
        // both become "pre.prop"
        inner.put("", second);
        Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = new HashMap<>();
        outer.put(DuplicateKeyConfig.class, inner);
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(DuplicateKeyConfig.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
            Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
            Assertions.assertEquals(1, result.size());
            Assertions.assertTrue(result.containsKey("pre.prop"));
            Assertions.assertSame(second, result.get("pre.prop"));
        }
    }

    @Test
    @DisplayName("Returned map is mutable and does not affect subsequent calls")
    void mapMutabilityIsolation() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DummyConfig.class, "my.prefix");
        ConfigMappingInterface.Property propA = mockProperty("PropertyA");
        ConfigMappingInterface.Property propB = mockProperty("PropertyB");
        Map<String, ConfigMappingInterface.Property> inner = new HashMap<>();
        inner.put("propA", propA);
        inner.put("propB", propB);
        Map<Class<?>, Map<String, ConfigMappingInterface.Property>> outer = new HashMap<>();
        outer.put(DummyConfig.class, inner);
        try (MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
            MockedStatic<ConfigMappingInterface> ifaceMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
            loaderMock.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class)).thenReturn(Mockito.mock(ConfigMappingInterface.class));
            ifaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
            // First call – obtain mutable map and modify it
            Map<String, ConfigMappingInterface.Property> first = ConfigMappings.getProperties(configClass);
            Assertions.assertEquals(2, first.size());
            first.remove("my.prefix.propA");
            Assertions.assertEquals(1, first.size());
            // Second call – should return a fresh map with both entries present
            Map<String, ConfigMappingInterface.Property> second = ConfigMappings.getProperties(configClass);
            Assertions.assertEquals(2, second.size());
            Assertions.assertTrue(second.containsKey("my.prefix.propA"));
            Assertions.assertTrue(second.containsKey("my.prefix.propB"));
        }
    }
}