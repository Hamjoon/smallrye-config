package io.smallrye.config;

import static io.smallrye.config.ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
/* Import the nested class so it can be referenced directly */
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class ConfigMappings_mappedProperties_Test {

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

    /* --------------------------------------------------------------------- */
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

    @ConfigMapping(prefix = "my.prefix")
    interface TestConfig {

        String prop1();

        String prop2();
    }

    @ConfigMapping(prefix = "any.prefix")
    interface EmptyConfig {
        // No mapping methods – represents a class without mapping definitions
    }

    // -----------------------------------------------------------------
    static Object[][] basicBranchCoverageProvider() {
        return new Object[][] { // empty input → empty result
        { configClassWithPrefix(TestConfig.class, "my.prefix"), Collections.emptySet(), Collections.emptySet() }, // all properties match
        { configClassWithPrefix(TestConfig.class, "my.prefix"), Set.of("my.prefix.prop1", "my.prefix.prop2"), Set.of("my.prefix.prop1", "my.prefix.prop2") }, // mixed match / non‑match
        { configClassWithPrefix(TestConfig.class, "my.prefix"), Set.of("my.prefix.prop1", "unmapped.prop"), Set.of("my.prefix.prop1") }, // no matches at all
        { configClassWithPrefix(TestConfig.class, "my.prefix"), Set.of("unknown1", "unknown2"), Collections.emptySet() }, // single exact match
        { configClassWithPrefix(TestConfig.class, "my.prefix"), Set.of("my.prefix.prop1"), Set.of("my.prefix.prop1") } };
    }

    @Test
    void mappedPropertiesReturnsOnlyMappedNames() {
        ConfigClassWithPrefix configClass = configClassWithPrefix(MappedProperties.class);
        Set<String> input = Set.of("mapped.value", "mapped.nested.value", "mapped.collection[0].value", "mapped.unknown", "other.prefix.value");
        Set<String> result = ConfigMappings.mappedProperties(configClass, input);
        // Expected: three properties that really belong to the mapping
        assertEquals(3, result.size(), "Only the three defined properties should be returned");
        assertTrue(result.contains("mapped.value"));
        assertTrue(result.contains("mapped.nested.value"));
        assertTrue(result.contains("mapped.collection[0].value"));
        assertFalse(result.contains("mapped.unknown"));
        assertFalse(result.contains("other.prefix.value"));
    }

    @Test
    void mappedPropertiesWithEmptyInputReturnsEmptySet() {
        ConfigClassWithPrefix configClass = configClassWithPrefix(MappedProperties.class);
        Set<String> empty = Set.of();
        Set<String> result = ConfigMappings.mappedProperties(configClass, empty);
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Empty input should produce an empty result");
    }

    @Test
    void mappedPropertiesWhenNoPropertyMatchesPrefix() {
        ConfigClassWithPrefix configClass = configClassWithPrefix(MappedProperties.class);
        Set<String> input = Set.of("other.value", "another.nested.value");
        Set<String> result = ConfigMappings.mappedProperties(configClass, input);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Properties with a different prefix must be filtered out");
    }

    @Test
    void mappedPropertiesIsImmutableFromCallerPerspective() {
        ConfigClassWithPrefix configClass = configClassWithPrefix(MappedProperties.class);
        Set<String> mutable = new HashSet<>();
        mutable.add("mapped.value");
        mutable.add("mapped.nested.value");
        Set<String> result = ConfigMappings.mappedProperties(configClass, mutable);
        // Mutate the original set after the call – the result must stay unchanged
        mutable.add("mapped.collection[0].value");
        assertEquals(2, result.size());
        assertTrue(result.contains("mapped.value"));
        assertTrue(result.contains("mapped.nested.value"));
        assertFalse(result.contains("mapped.collection[0].value"));
    }

    @ParameterizedTest(name = "[{index}] basic branch coverage")
    @MethodSource("basicBranchCoverageProvider")
    void mappedProperties_basicBranchCoverage(ConfigMappings.ConfigClassWithPrefix configClass, Set<String> input, Set<String> expected) {
        Set<String> result = ConfigMappings.mappedProperties(configClass, input);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @Test
    void mappedProperties_nullConfigClass_throwsNPE() {
        Set<String> props = Set.of("any");
        assertThrows(NullPointerException.class, () -> ConfigMappings.mappedProperties(null, props), "Passing a null configClass must throw NPE");
    }

    @Test
    void mappedProperties_nullPropertiesSet_throwsNPE() {
        ConfigClassWithPrefix cfg = configClassWithPrefix(TestConfig.class, "my.prefix");
        assertThrows(NullPointerException.class, () -> ConfigMappings.mappedProperties(cfg, null), "Passing a null properties set must throw NPE");
    }

    @Test
    void mappedProperties_propertiesContainsNullElement_throwsNPE() {
        ConfigClassWithPrefix cfg = configClassWithPrefix(TestConfig.class, "my.prefix");
        Set<String> props = new HashSet<>();
        props.add(null);
        assertThrows(NullPointerException.class, () -> ConfigMappings.mappedProperties(cfg, props), "A null element inside the properties set must cause NPE");
    }

    // -----------------------------------------------------------------
    @Test
    void mappedProperties_classWithoutMappingDefinitions_returnsEmpty() {
        ConfigClassWithPrefix cfg = configClassWithPrefix(EmptyConfig.class, "any.prefix");
        Set<String> props = Set.of("any.prefix.prop1", "any.prefix.prop2");
        Set<String> result = ConfigMappings.mappedProperties(cfg, props);
        assertTrue(result.isEmpty(), "When no mapping definitions exist, result must be empty");
    }

    // -----------------------------------------------------------------
    @Test
    void mappedProperties_caseSensitivity_noMatch() {
        ConfigClassWithPrefix cfg = configClassWithPrefix(TestConfig.class, "my.prefix");
        // upper‑case prefix
        Set<String> props = Set.of("MY.PREFIX.prop1");
        Set<String> result = ConfigMappings.mappedProperties(cfg, props);
        assertTrue(result.isEmpty(), "Property names are case‑sensitive – upper‑case should not match");
    }

    // -----------------------------------------------------------------
    @Test
    void mappedProperties_nullPrefixInConfigClass_throwsNPE() {
        ConfigClassWithPrefix cfg = configClassWithPrefix(TestConfig.class, null);
        Set<String> props = Set.of("my.prefix.prop1");
        assertThrows(NullPointerException.class, () -> ConfigMappings.mappedProperties(cfg, props), "Null prefix must cause NPE inside ConfigMappingNames processing");
    }

    // -----------------------------------------------------------------
    @Test
    void mappedProperties_nullKlassInConfigClass_throwsNPE() {
        ConfigClassWithPrefix cfg = configClassWithPrefix(null, "my.prefix");
        Set<String> props = Set.of("any.property");
        assertThrows(NullPointerException.class, () -> ConfigMappings.mappedProperties(cfg, props), "Null klass must cause NPE when getKlass().getName() is accessed");
    }

    // -----------------------------------------------------------------
    @Test
    void mappedProperties_ConfigMappingNamesReturnsNull_throwsNPE() {
        ConfigClassWithPrefix cfg = configClassWithPrefix(TestConfig.class, "my.prefix");
        Set<String> props = Set.of("my.prefix.prop1");
        // Mock the static method ConfigMappings.getNames to return an empty map.
        // This will make ConfigMappingNames.get(...) return null (as per its contract).
        try (MockedStatic<ConfigMappings> mocked = Mockito.mockStatic(ConfigMappings.class)) {
            mocked.when(() -> ConfigMappings.getNames(cfg)).thenReturn(Collections.emptyMap());
            assertThrows(NullPointerException.class, () -> ConfigMappings.mappedProperties(cfg, props), "When ConfigMappingNames.get returns null a NPE should be thrown");
        }
    }

    // -----------------------------------------------------------------
    @Test
    void mappedProperties_propertiesContainsEmptyString_returnsEmpty() {
        ConfigClassWithPrefix cfg = configClassWithPrefix(TestConfig.class, "my.prefix");
        Set<String> props = Set.of("");
        Set<String> result = ConfigMappings.mappedProperties(cfg, props);
        assertTrue(result.isEmpty(), "Empty string property should not match any mapping name");
    }
}