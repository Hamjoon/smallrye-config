package io.smallrye.config;

import static io.smallrye.config.ConfigMappings.ConfigClass.configClass;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ConfigMappings_getProperties_Test {

    /* ---------------------------------------------------------------------- */
    private MockedStatic<ConfigMappingLoader> mappingLoaderMock;

    private MockedStatic<ConfigMappingInterface> mappingInterfaceMock;

    interface Nested {

        String value();
    }

//     interface Nested {

        String value();
    }

//     interface Nested {

        String value();
    }

//     interface Nested {

        String value();
    }

    @ConfigMapping(prefix = "mapped")
    interface MappedProperties {

        String value();

        Nested nested();

        java.util.List<Nested> collection();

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

    @ConfigMapping(prefix = "inner")
    interface CustomMapping {

        String value();
    }

    // Simple interface without any prefix – used for empty‑prefix test
    interface EmptyPrefixConfig {
    }

    @ConfigMapping(prefix = "myapp")
    interface PrefixedConfig {
    }

    @ConfigMapping(prefix = "myapp.service")
    interface NestedPrefixConfig {
    }

    // No properties at all
    @ConfigMapping(prefix = "any")
    interface EmptyPropertiesConfig {
    }

    // Bracket‑style paths (e.g., "[0].host")
    @ConfigMapping(prefix = "servers")
    interface BracketPathConfig {
    }

    @ConfigMapping(prefix = "myapp.")
    interface TrailingDotConfig {
    }

    @ConfigMapping(prefix = ".myapp")
    interface LeadingDotConfig {
    }

    // Underlying mapping reports an empty key ("")
    @ConfigMapping(prefix = "base")
    interface EmptyKeyConfig {
    }

    // @ConfigProperties with UNCONFIGURED_PREFIX – treated as empty
    @ConfigProperties(prefix = ConfigProperties.UNCONFIGURED_PREFIX)
    interface UnconfiguredPrefixConfig {
    }

    // Class without any mapping annotation – used to trigger missing mapping
    static class NoMappingClass {
    }

    // Mapping that would cause ConfigMappingInterface.getProperties to return null
    static class MappingWithNullProperties {
    }

    // Mapping where the root‑path map does not contain the empty string key
    static class MappingWithoutRootPath {
    }

    @BeforeEach
    void initMocks() {
        mappingLoaderMock = Mockito.mockStatic(ConfigMappingLoader.class);
        mappingInterfaceMock = Mockito.mockStatic(ConfigMappingInterface.class);
    }

    @AfterEach
    void closeMocks() {
        mappingLoaderMock.close();
        mappingInterfaceMock.close();
    }

    /**
     * Creates a dummy {@link ConfigMappingInterface.Property}.  The actual
     * property value is irrelevant for the tests – only the key matters.
     */
    private static ConfigMappingInterface.Property dummyProperty(String dummy) {
        ConfigMappingInterface.Property p = Mockito.mock(ConfigMappingInterface.Property.class);
        // no behaviour required
        return p;
    }

    /**
     * Prepares the static mocks so that {@code ConfigMappings.getProperties}
     * sees the supplied {@code rawProperties} for the given {@code configClass}.
     *
     * @param configClass   the {@link ConfigMappings.ConfigClass} under test
     * @param rawProperties map of raw property name → dummy {@link Property}
     */
    private void mockMappingFor(ConfigMappings.ConfigClass configClass, Map<String, ConfigMappingInterface.Property> rawProperties) {
        // Mock the ConfigMapping returned by ConfigMappingLoader – it must be a
        // ConfigMappingInterface, not a plain Object.
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        mappingLoaderMock.when(() -> ConfigMappingLoader.getConfigMapping(configClass.getType())).thenReturn(mockMapping);
        // Build the nested map structure expected by ConfigMappings#getProperties
        // outer: Map<Class<?>, Map<String, Map<String, Property>>>
        Map<String, Map<String, ConfigMappingInterface.Property>> rootPathMap = new HashMap<>();
        // The inner map is keyed by the empty string (the root path) as per the
        // implementation of ConfigMappings#getProperties.
        rootPathMap.put("", rawProperties);
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> outer = new HashMap<>();
        outer.put(configClass.getType(), rootPathMap);
        mappingInterfaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
    }

    private static Stream<Arguments> emptyPrefixProvider() {
        return Stream.of(Arguments.of(configClass(EmptyPrefixConfig.class, ""), Map.of("host", "localhost", "port", "8080")));
    }

    private static Stream<Arguments> nonEmptyPrefixProvider() {
        return Stream.of(// simple prefix
        Arguments.of(configClass(PrefixedConfig.class, "myapp"), Map.of("myapp.host", "localhost", "myapp.port", "8080")), // prefix containing dots
        Arguments.of(configClass(NestedPrefixConfig.class, "myapp.service"), Map.of("myapp.service.host", "localhost", "myapp.service.port", "8080")));
    }

    private static Stream<Arguments> emptyUnderlyingProvider() {
        return Stream.of(Arguments.of(configClass(EmptyPropertiesConfig.class, "any"), Collections.emptyMap()));
    }

    private static Stream<Arguments> bracketPathProvider() {
        return Stream.of(// prefix + bracketed path
        Arguments.of(configClass(BracketPathConfig.class, "servers"), Map.of("servers[0].host", "localhost", "servers[0].port", "8080")), // empty prefix + bracketed path
        Arguments.of(configClass(BracketPathConfig.class, ""), Map.of("[0].host", "localhost", "[0].port", "8080")));
    }

    private static Stream<Arguments> trailingDotProvider() {
        return Stream.of(Arguments.of(configClass(TrailingDotConfig.class, "myapp."), Map.of("myapp.host", "localhost", "myapp.port", "8080")));
    }

    private static Stream<Arguments> leadingDotProvider() {
        return Stream.of(Arguments.of(configClass(LeadingDotConfig.class, ".myapp"), Map.of(".myapp.host", "localhost", ".myapp.port", "8080")));
    }

    private static Stream<Arguments> emptyKeyProvider() {
        return Stream.of(// non‑empty prefix, empty underlying key
        Arguments.of(configClass(EmptyKeyConfig.class, "base"), Map.of("base", "rootValue")), // both empty
        Arguments.of(configClass(EmptyKeyConfig.class, ""), Map.of("", "rootValue")));
    }

    private static Stream<Arguments> unconfiguredPrefixProvider() {
        return Stream.of(Arguments.of(configClass(UnconfiguredPrefixConfig.class, ""), Map.of("host", "localhost", "port", "8080")));
    }

    /**
     * Verifies that {@code getProperties} correctly prefixes the property names
     * using the prefix defined on a {@code @ConfigMapping} interface.
     */
    @Test
    void propertiesFromAnnotatedMapping() {
        ConfigMappings.ConfigClass configClass = configClass(MappedProperties.class);
        // Prepare a mock mapping that returns the three expected raw keys
        Map<String, ConfigMappingInterface.Property> raw = new HashMap<>();
        raw.put("value", dummyProperty("v"));
        raw.put("nested.value", dummyProperty("nv"));
        raw.put("collection[*].value", dummyProperty("cv"));
        mockMappingFor(configClass, raw);
        Map<String, ConfigMappingInterface.Property> properties = ConfigMappings.getProperties(configClass);
        assertEquals(3, properties.size(), "Expected three properties for the mapping");
        assertTrue(properties.containsKey("mapped.nested.value"));
        assertTrue(properties.containsKey("mapped.value"));
        assertTrue(properties.containsKey("mapped.collection[*].value"));
    }

    /**
     * Verifies that a custom prefix supplied to {@link ConfigMappings.ConfigClass}
     * is applied in front of the property keys returned by {@code getProperties}.
     */
    @Test
    void propertiesWithCustomPrefix() {
        ConfigMappings.ConfigClass configClass = configClass(CustomMapping.class, "custom");
        Map<String, ConfigMappingInterface.Property> raw = new HashMap<>();
        raw.put("value", dummyProperty("v"));
        mockMappingFor(configClass, raw);
        Map<String, ConfigMappingInterface.Property> properties = ConfigMappings.getProperties(configClass);
        assertEquals(1, properties.size(), "Expected a single property for the custom mapping");
        assertTrue(properties.containsKey("custom.value"));
    }

    @ParameterizedTest(name = "[{index}] Empty prefix handling")
    @MethodSource("emptyPrefixProvider")
    void emptyPrefixHandling(ConfigMappings.ConfigClass configClass, Map<String, String> expected) {
        // arrange – raw properties (no prefix)
        Map<String, ConfigMappingInterface.Property> raw = new HashMap<>();
        expected.keySet().forEach(k -> raw.put(k, dummyProperty("value")));
        mockMappingFor(configClass, raw);
        // act
        Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
        // assert – only the keys are relevant
        assertEquals(expected.keySet(), result.keySet(), "Keys must be identical to raw property names when prefix is empty");
    }

    @ParameterizedTest(name = "[{index}] Non‑empty prefix handling")
    @MethodSource("nonEmptyPrefixProvider")
    void nonEmptyPrefixHandling(ConfigMappings.ConfigClass configClass, Map<String, String> expected) {
        // arrange – raw property names without any prefix
        Map<String, ConfigMappingInterface.Property> raw = new HashMap<>();
        // strip the expected prefix to obtain raw keys
        String prefix = configClass.getPrefix();
        expected.keySet().forEach(k -> {
            String rawKey = prefix.isEmpty() ? k : k.substring(prefix.length() + 1);
            raw.put(rawKey, dummyProperty("value"));
        });
        mockMappingFor(configClass, raw);
        // act
        Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
        // assert
        assertEquals(expected.keySet(), result.keySet(), "All keys must be correctly prefixed with '" + prefix + "'");
    }

    @ParameterizedTest(name = "[{index}] Empty underlying properties")
    @MethodSource("emptyUnderlyingProvider")
    void emptyUnderlyingProperties(ConfigMappings.ConfigClass configClass, Map<String, String> expected) {
        mockMappingFor(configClass, Collections.emptyMap());
        Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
        assertTrue(result.isEmpty(), "Result must be empty when underlying mapping has no properties");
    }

    @ParameterizedTest(name = "[{index}] Bracket‑style path handling")
    @MethodSource("bracketPathProvider")
    void bracketPathHandling(ConfigMappings.ConfigClass configClass, Map<String, String> expected) {
        // raw property names are the part after the prefix (including the leading '[')
        Map<String, ConfigMappingInterface.Property> raw = new HashMap<>();
        expected.keySet().forEach(k -> {
            String rawKey = configClass.getPrefix().isEmpty() ? k : k.substring(configClass.getPrefix().length());
            raw.put(rawKey, dummyProperty("value"));
        });
        mockMappingFor(configClass, raw);
        Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
        assertEquals(expected.keySet(), result.keySet(), "Bracketed paths must be concatenated without an extra dot");
    }

    @ParameterizedTest(name = "[{index}] Trailing dot prefix handling")
    @MethodSource("trailingDotProvider")
    void trailingDotPrefixHandling(ConfigMappings.ConfigClass configClass, Map<String, String> expected) {
        // raw keys are without the trailing dot
        Map<String, ConfigMappingInterface.Property> raw = new HashMap<>();
        expected.keySet().forEach(k -> raw.put(k.substring("myapp.".length()), dummyProperty("value")));
        mockMappingFor(configClass, raw);
        Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
        assertEquals(expected.keySet(), result.keySet(), "A trailing dot in the prefix must not produce a double dot");
    }

    @ParameterizedTest(name = "[{index}] Leading dot prefix handling")
    @MethodSource("leadingDotProvider")
    void leadingDotPrefixHandling(ConfigMappings.ConfigClass configClass, Map<String, String> expected) {
        Map<String, ConfigMappingInterface.Property> raw = new HashMap<>();
        expected.keySet().forEach(k -> raw.put(k.substring(".myapp".length()), dummyProperty("value")));
        mockMappingFor(configClass, raw);
        Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
        assertEquals(expected.keySet(), result.keySet(), "A leading dot in the prefix must be kept as‑is");
    }

    @ParameterizedTest(name = "[{index}] Empty underlying property key")
    @MethodSource("emptyKeyProvider")
    void emptyUnderlyingPropertyKey(ConfigMappings.ConfigClass configClass, Map<String, String> expected) {
        // underlying map contains a single entry with key "" (empty string)
        Map<String, ConfigMappingInterface.Property> raw = new HashMap<>();
        raw.put("", dummyProperty("rootValue"));
        mockMappingFor(configClass, raw);
        Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
        assertEquals(expected.keySet(), result.keySet(), "When underlying key is empty the result key must be the prefix (or empty)");
    }

    @ParameterizedTest(name = "[{index}] ConfigProperties UNCONFIGURED_PREFIX handling")
    @MethodSource("unconfiguredPrefixProvider")
    void unconfiguredPrefixHandling(ConfigMappings.ConfigClass configClass, Map<String, String> expected) {
        Map<String, ConfigMappingInterface.Property> raw = new HashMap<>();
        expected.keySet().forEach(k -> raw.put(k, dummyProperty("value")));
        mockMappingFor(configClass, raw);
        Map<String, ConfigMappingInterface.Property> result = ConfigMappings.getProperties(configClass);
        assertEquals(expected.keySet(), result.keySet(), "UNCONFIGURED_PREFIX should be treated as an empty prefix");
    }

    @Test
    void nullArgumentHandling() {
        assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(null), "Calling getProperties(null) must throw NPE");
    }

    @Test
    void missingConfigMappingHandling() {
        ConfigMappings.ConfigClass cfg = configClass(NoMappingClass.class, "any");
        // simulate ConfigMappingLoader returning null
        mappingLoaderMock.when(() -> ConfigMappingLoader.getConfigMapping(cfg.getType())).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(cfg), "If ConfigMappingLoader returns null a NPE should be thrown");
    }

    @Test
    void nullPropertiesMapHandling() {
        ConfigMappings.ConfigClass cfg = configClass(MappingWithNullProperties.class, "test");
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        mappingLoaderMock.when(() -> ConfigMappingLoader.getConfigMapping(cfg.getType())).thenReturn(mockMapping);
        // ConfigMappingInterface.getProperties returns null
        mappingInterfaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(cfg), "A null map from ConfigMappingInterface.getProperties must cause NPE");
    }

    @Test
    void missingRootPathMapHandling() {
        ConfigMappings.ConfigClass cfg = configClass(MappingWithoutRootPath.class, "root");
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        mappingLoaderMock.when(() -> ConfigMappingLoader.getConfigMapping(cfg.getType())).thenReturn(mockMapping);
        // Build a map that lacks the "" entry
        Map<String, Map<String, ConfigMappingInterface.Property>> rootMap = new HashMap<>();
        // deliberately omit the empty string key
        rootMap.put("someOtherPath", Collections.emptyMap());
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> outer = new HashMap<>();
        outer.put(cfg.getType(), rootMap);
        mappingInterfaceMock.when(() -> ConfigMappingInterface.getProperties(Mockito.any())).thenReturn(outer);
        assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(cfg), "Missing root path entry must cause NPE");
    }
}