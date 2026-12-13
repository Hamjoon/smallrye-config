package io.smallrye.config;

import static io.smallrye.config.ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import org.junit.jupiter.api.Test;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

class ConfigMappings_getKeys_Test {

    interface Sub {

        String baz();
    }

    interface Group {

        String inner();

        boolean enabled();
    }

//     interface Group {

        String inner();

        boolean enabled();
    }

//     interface Sub {

        String baz();
    }

//     interface Sub {

        String baz();
    }

//     interface Group {

        String inner();

        boolean enabled();
    }

//     interface Group {

        String inner();

        boolean enabled();
    }

    /**
     * Simple config‑mapping used only for the {@code getKeys} tests.
     */
    @ConfigMapping(prefix = "sample")
    interface SampleMapping {

        String foo();

        int bar();

        Sub sub();

        interface Sub {

            String baz();
        }
    }

//     interface Sub {

        String baz();
    }

//     interface Sub {

        String baz();
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "my")
    interface MyConfig {

        String foo();

        String bar();
    }

    @ConfigMapping(prefix = "")
    interface MyConfigWithEmptyPrefix {

        String alpha();
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "empty")
    interface EmptyConfig {
        // no methods
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "nested")
    interface NestedConfig {

        Group group();

        interface Group {

            String inner();

            boolean enabled();
        }
    }

//     interface Group {

        String inner();

        boolean enabled();
    }

//     interface Group {

        String inner();

        boolean enabled();
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "col")
    interface CollectionConfig {

        List<String> items();
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "app.db")
    interface DottedPrefixConfig {

        String url();

        String username();

        String password();
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "parent")
    interface ParentConfig {

        String common();
    }

    @ConfigMapping(prefix = "child")
    interface ChildConfig extends ParentConfig {

        String specific();
    }

    // Plain POJO (not an interface)
    static class PlainClass {

        public String something() {
            return "value";
        }
    }

    // Interface without @ConfigMapping
    interface UnannotatedConfig {

        String foo();
    }

    @Test
    void getKeysShouldReturnAllTopLevelPropertyNames() {
        // given
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(SampleMapping.class);
        // when
        Set<String> keys = ConfigMappings.getKeys(configClass);
        // then
        // The map returned by {@code ConfigMappings#getProperties} contains a map whose
        // key set is the set of *top‑level* property names (i.e. without the prefix).
        // For {@code SampleMapping} those are "foo", "bar" and "sub".
        assertEquals(3, keys.size(), "Unexpected number of keys");
        assertTrue(keys.contains("foo"));
        assertTrue(keys.contains("bar"));
        assertTrue(keys.contains("sub"));
    }

    @Test
    void getKeysShouldWorkWhenPrefixIsProvidedExplicitly() {
        // given – explicitly pass the prefix instead of relying on the annotation
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(SampleMapping.class, "sample");
        // when
        Set<String> keys = ConfigMappings.getKeys(configClass);
        // then
        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(Set.of("foo", "bar", "sub")));
    }

    @Test
    void getKeysShouldThrowNPEWhenNullIsPassed() {
        assertThrows(NullPointerException.class, () -> ConfigMappings.getKeys(null));
    }

    @Test
    @DisplayName("Normal behaviour – mapped configuration interface")
    void normalBehaviourMappedConfigurationInterface() {
        // case 1 – explicit prefix "my"
        ConfigMappings.ConfigClassWithPrefix cfg1 = configClassWithPrefix(MyConfig.class, "my");
        Set<String> keys1 = ConfigMappings.getKeys(cfg1);
        assertEquals(Set.of("foo", "bar"), keys1, "Keys for MyConfig do not match expected");
        // case 2 – empty prefix
        ConfigMappings.ConfigClassWithPrefix cfg2 = configClassWithPrefix(MyConfigWithEmptyPrefix.class, "");
        Set<String> keys2 = ConfigMappings.getKeys(cfg2);
        assertEquals(Set.of("alpha"), keys2, "Keys for MyConfigWithEmptyPrefix do not match expected");
    }

    @Test
    @DisplayName("Edge case – interface with no properties")
    void edgeCaseEmptyConfig() {
        ConfigMappings.ConfigClassWithPrefix cfg = configClassWithPrefix(EmptyConfig.class, "empty");
        Set<String> keys = ConfigMappings.getKeys(cfg);
        assertTrue(keys.isEmpty(), "Expected empty key set for EmptyConfig");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Error handling – null ConfigClassWithPrefix")
    void errorHandlingNullConfigClassWithPrefix() {
        assertThrows(NullPointerException.class, () -> ConfigMappings.getKeys(null));
    }

    @Test
    @DisplayName("Error handling – null underlying Class")
    void errorHandlingNullUnderlyingClass() {
        ConfigMappings.ConfigClassWithPrefix cfg = configClassWithPrefix(null, "prefix");
        assertThrows(NullPointerException.class, () -> ConfigMappings.getKeys(cfg));
    }

    @Test
    @DisplayName("Error handling – null prefix inside ConfigClassWithPrefix")
    void errorHandlingNullPrefixInsideConfigClass() {
        ConfigMappings.ConfigClassWithPrefix cfg = configClassWithPrefix(MyConfig.class, null);
        assertThrows(NullPointerException.class, () -> ConfigMappings.getKeys(cfg));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Unknown prefix handling – non‑existent prefix")
    void unknownPrefixHandling() {
        ConfigMappings.ConfigClassWithPrefix cfg = configClassWithPrefix(MyConfig.class, "nonexistent");
        assertThrows(NullPointerException.class, () -> ConfigMappings.getKeys(cfg));
    }

    @Test
    @DisplayName("Nested group properties – dot‑notation keys")
    void nestedGroupProperties() {
        ConfigMappings.ConfigClassWithPrefix cfg = configClassWithPrefix(NestedConfig.class, "nested");
        Set<String> keys = ConfigMappings.getKeys(cfg);
        assertEquals(Set.of("group.inner", "group.enabled"), keys, "Nested group keys were not resolved as expected");
    }

    @Test
    @DisplayName("Collection property handling – single key for collection")
    void collectionPropertyHandling() {
        ConfigMappings.ConfigClassWithPrefix cfg = configClassWithPrefix(CollectionConfig.class, "col");
        Set<String> keys = ConfigMappings.getKeys(cfg);
        assertEquals(Set.of("items"), keys, "Collection property should appear as a single key");
    }

    @Test
    @DisplayName("Prefix with dot notation – keys without prefix part")
    void dottedPrefixHandling() {
        ConfigMappings.ConfigClassWithPrefix cfg = configClassWithPrefix(DottedPrefixConfig.class, "app.db");
        Set<String> keys = ConfigMappings.getKeys(cfg);
        assertEquals(Set.of("url", "username", "password"), keys, "Keys for dotted prefix configuration are incorrect");
    }

    @Test
    @DisplayName("Inheritance – child interface exposes inherited and own properties")
    void inheritanceHandling() {
        ConfigMappings.ConfigClassWithPrefix cfg = configClassWithPrefix(ChildConfig.class, "child");
        Set<String> keys = ConfigMappings.getKeys(cfg);
        assertEquals(Set.of("common", "specific"), keys, "Inherited and own properties should both be present");
    }

    @Test
    @DisplayName("Error handling – plain class (not a config mapping)")
    void errorHandlingPlainClass() {
        ConfigMappings.ConfigClassWithPrefix cfg = configClassWithPrefix(PlainClass.class, "plain");
        assertThrows(IllegalArgumentException.class, () -> ConfigMappings.getKeys(cfg));
    }

    @Test
    @DisplayName("Error handling – interface without @ConfigMapping")
    void errorHandlingUnannotatedInterface() {
        ConfigMappings.ConfigClassWithPrefix cfg = configClassWithPrefix(UnannotatedConfig.class, "unannotated");
        assertThrows(IllegalArgumentException.class, () -> ConfigMappings.getKeys(cfg));
    }
}