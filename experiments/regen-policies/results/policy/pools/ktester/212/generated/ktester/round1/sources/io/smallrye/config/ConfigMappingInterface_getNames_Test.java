package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Disabled;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getNames_Test {

    @ConfigMapping(prefix = "server")
    interface Server {

        String host();

        int port();
    }

    @ConfigMapping(prefix = "empty")
    interface EmptyMapping {
        // No methods
    }

    @ConfigMapping
    interface SingleProp {

        @ConfigProperty(name = "single.prop")
        String prop();
    }

    @ConfigMapping
    interface GroupedProp {

        @ConfigProperty(name = "my.group.prop")
        String prop();
    }

    @ConfigMapping
    interface ParentMapping {

        @ConfigProperty(name = "parent.prop")
        String parentProp();

        Nested nested();
    }

    @ConfigMapping
    interface Nested {

        @ConfigProperty(name = "nested.prop")
        String nestedProp();
    }

    @ConfigMapping(namingStrategy = NamingStrategy.KEBAB_CASE)
    interface KebabCaseMapping {

        // No explicit @ConfigProperty – name derived from method name
        String myKebabProp();
    }

    @ConfigMapping
    interface OverrideNaming {

        @ConfigProperty(name = "explicit.name")
        String someMethod();
    }

    @ConfigMapping
    interface MultiSameGroup {

        @ConfigProperty(name = "group.prop1")
        String prop1();

        @ConfigProperty(name = "group.prop2")
        String prop2();
    }

    @ConfigMapping
    interface MultiGroup {

        @ConfigProperty(name = "group1.prop")
        String p1();

        @ConfigProperty(name = "group2.prop")
        String p2();
    }

    @ConfigMapping
    interface ImplicitName {

        @ConfigProperty
        String myProp();
    }

    @ConfigMapping
    interface NoAnnotation {

        String notAnnotated();
    }

    @ConfigMapping
    interface ParentInterface {

        @ConfigProperty(name = "parent.prop")
        String parentProp();
    }

    @ConfigMapping
    interface ChildMapping extends ParentInterface {

        @ConfigProperty(name = "child.prop")
        String childProp();
    }

    @ConfigMapping
    interface GrandParentMapping {

        @ConfigProperty(name = "grand.parent.prop")
        String gpProp();

        ParentNested parentNested();
    }

    @ConfigMapping
    interface ParentNested {

        @ConfigProperty(name = "parent.nested.prop")
        String pnProp();

        ChildNested childNested();
    }

    @ConfigMapping
    interface ChildNested {

        @ConfigProperty(name = "nested.child.prop")
        String ncProp();
    }

    @ConfigMapping(namingStrategy = NamingStrategy.SNAKE_CASE)
    interface SnakeCaseMapping {

        String camelCaseMethod();
    }

    @ConfigMapping
    interface MultiDotProp {

        @ConfigProperty(name = "a.b.c.prop")
        String prop();
    }

    @ConfigMapping
    interface DuplicateNameMapping {

        @ConfigProperty(name = "common.prop")
        String parentProp();

        NestedDup nested();
    }

    @ConfigMapping
    interface NestedDup {

        @ConfigProperty(name = "common.prop")
        String nestedProp();
    }

    // Fixed attribute name: use beanStyleGetters instead of isBeanStyleGetters
    @ConfigMapping(beanStyleGetters = true)
    interface BeanStyleMapping {

        @ConfigProperty
        boolean isEnabled();
    }

    @ConfigMapping
    interface InvalidParamProp {

        @ConfigProperty(name = "invalid.prop")
        String prop(String param);
    }

    @ConfigMapping
    interface InvalidReturnType {

        @ConfigProperty(name = "bad.prop")
        java.util.Map<String, String> badProp();
    }

    @ConfigMapping
    interface EmptyNameProp {

        @ConfigProperty(name = "")
        String emptyName();
    }

    @ConfigMapping
    interface DuplicateInSameGroup {

        @ConfigProperty(name = "dup.prop")
        String first();

        @ConfigProperty(name = "dup.prop")
        String second();
    }

    interface NotAnnotatedMapping {

        @ConfigProperty(name = "some.prop")
        String someProp();
    }

    /**
     * Builds the expected map structure used by many assertions.
     *
     * @param outerKey   the outer map key (usually the fully‑qualified property name)
     * @param groupKey   the inner map key (group, may be empty string)
     * @param fullKey    the fully qualified configuration key stored in the set
     * @return a map matching the shape returned by {@code ConfigMappingInterface#getNames()}
     */
    private static Map<String, Map<String, Set<String>>> mapOf(String outerKey, String groupKey, String fullKey) {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put(groupKey, Collections.singleton(fullKey));
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put(outerKey, inner);
        return outer;
    }

    /**
     * Merges multiple maps created by {@link #mapOf(String, String, String)}.
     * Used for test cases that expect several entries.
     */
    private static Map<String, Map<String, Set<String>>> merge(Map<String, Map<String, Set<String>>>... maps) {
        Map<String, Map<String, Set<String>>> result = new HashMap<>();
        for (Map<String, Map<String, Set<String>>> m : maps) {
            for (Map.Entry<String, Map<String, Set<String>>> e : m.entrySet()) {
                result.computeIfAbsent(e.getKey(), k -> new HashMap<>()).putAll(e.getValue());
            }
        }
        return result;
    }

    @Test
    void getNames_staticAndInstanceShouldReturnCorrectMapping() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(Server.class);
        assertNotNull(cmi, "ConfigMappingInterface should not be null");
        Map<String, Map<String, Set<String>>> staticNames = ConfigMappingInterface.getNames(cmi);
        assertNotNull(staticNames, "Result of static getNames should not be null");
        Map<String, Map<String, Set<String>>> instanceNames = cmi.getNames();
        assertNotNull(instanceNames, "Result of instance getNames should not be null");
        assertEquals(staticNames, instanceNames, "Static and instance results must match");
        // The current implementation returns a map keyed by the interface class name.
        String expectedKey = Server.class.getName();
        assertTrue(staticNames.containsKey(expectedKey), "Map should contain key for the interface");
        Set<String> props = staticNames.get(expectedKey).get("");
        assertNotNull(props, "Inner map must contain the default group");
        assertTrue(props.containsAll(Set.of("host", "port")), "Both properties should be present");
    }

    @Test
    void getNames_nullConfigMapping_shouldThrowNPE() {
        assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getNames(null), "Calling static getNames(null) must throw NullPointerException");
    }

    @Test
    void getNames_emptyMapping_shouldReturnEmptyMap() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(EmptyMapping.class);
        Map<String, Map<String, Set<String>>> names = ConfigMappingInterface.getNames(cmi);
        assertTrue(names.isEmpty(), "Empty mapping should result in an empty map");
    }

    @Test
    void getNames_singleSimpleProperty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SingleProp.class);
        Map<String, Map<String, Set<String>>> expected = mapOf("single.prop", "", "single.prop");
        assertEquals(expected, ConfigMappingInterface.getNames(cmi));
    }

    @Test
    void getNames_propertyWithGroup() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(GroupedProp.class);
        Map<String, Map<String, Set<String>>> expected = mapOf("my.group.prop", "my.group", "my.group.prop");
        assertEquals(expected, ConfigMappingInterface.getNames(cmi));
    }

    @Test
    void getNames_nestedMappingInterface() {
        ConfigMappingInterface parentCmi = ConfigMappingInterface.getConfigurationInterface(ParentMapping.class);
        Map<String, Map<String, Set<String>>> expected = merge(mapOf("parent.prop", "", "parent.prop"), mapOf("nested.prop", "nested", "nested.prop"));
        assertEquals(expected, ConfigMappingInterface.getNames(parentCmi));
    }

    @Test
    void getNames_kebabCaseNamingStrategy() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(KebabCaseMapping.class);
        Map<String, Map<String, Set<String>>> expected = mapOf("my-kebab-prop", "", "my-kebab-prop");
        assertEquals(expected, ConfigMappingInterface.getNames(cmi));
    }

    @Test
    void getNames_explicitNameOverridesNamingStrategy() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(OverrideNaming.class);
        Map<String, Map<String, Set<String>>> expected = mapOf("explicit.name", "", "explicit.name");
        assertEquals(expected, ConfigMappingInterface.getNames(cmi));
    }

    @Test
    void getNames_multiplePropertiesSameGroup() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MultiSameGroup.class);
        Map<String, Map<String, Set<String>>> expected = merge(mapOf("group.prop1", "group", "group.prop1"), mapOf("group.prop2", "group", "group.prop2"));
        assertEquals(expected, ConfigMappingInterface.getNames(cmi));
    }

    @Test
    void getNames_multipleDistinctGroups() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MultiGroup.class);
        Map<String, Map<String, Set<String>>> expected = merge(mapOf("group1.prop", "group1", "group1.prop"), mapOf("group2.prop", "group2", "group2.prop"));
        assertEquals(expected, ConfigMappingInterface.getNames(cmi));
    }

    @Test
    void getNames_implicitPropertyName() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ImplicitName.class);
        Map<String, Map<String, Set<String>>> expected = mapOf("myProp", "", "myProp");
        assertEquals(expected, ConfigMappingInterface.getNames(cmi));
    }

    @Test
    void getNames_methodWithoutConfigPropertyIgnored() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(NoAnnotation.class);
        Map<String, Map<String, Set<String>>> names = ConfigMappingInterface.getNames(cmi);
        assertTrue(names.isEmpty(), "Methods without @ConfigProperty must not contribute entries");
    }

    @Test
    void getNames_interfaceInheritance() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ChildMapping.class);
        Map<String, Map<String, Set<String>>> expected = merge(mapOf("parent.prop", "", "parent.prop"), mapOf("child.prop", "", "child.prop"));
        assertEquals(expected, ConfigMappingInterface.getNames(cmi));
    }

    @Test
    void getNames_deeplyNestedMappings() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(GrandParentMapping.class);
        Map<String, Map<String, Set<String>>> expected = merge(mapOf("grand.parent.prop", "", "grand.parent.prop"), mapOf("parent.nested.prop", "parent", "parent.nested.prop"), mapOf("nested.child.prop", "parent.nested", "nested.child.prop"));
        assertEquals(expected, ConfigMappingInterface.getNames(cmi));
    }

    @Test
    void getNames_snakeCaseNamingStrategy() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SnakeCaseMapping.class);
        Map<String, Map<String, Set<String>>> expected = mapOf("camel_case_method", "", "camel_case_method");
        assertEquals(expected, ConfigMappingInterface.getNames(cmi));
    }

    @Test
    void getNames_multiDotProperty() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(MultiDotProp.class);
        Map<String, Map<String, Set<String>>> expected = mapOf("a.b.c.prop", "a.b.c", "a.b.c.prop");
        assertEquals(expected, ConfigMappingInterface.getNames(cmi));
    }

    @Test
    void getNames_duplicatePropertyAcrossNested() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(DuplicateNameMapping.class);
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("", Collections.singleton("common.prop"));
        inner.put("nested", Collections.singleton("common.prop"));
        Map<String, Map<String, Set<String>>> expected = new HashMap<>();
        expected.put("common.prop", inner);
        assertEquals(expected, ConfigMappingInterface.getNames(cmi));
    }

    @Test
    void getNames_beanStyleGetter() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(BeanStyleMapping.class);
        Map<String, Map<String, Set<String>>> expected = mapOf("enabled", "", "enabled");
        assertEquals(expected, ConfigMappingInterface.getNames(cmi));
    }

    @Test
    void getNames_methodWithParametersThrows() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(InvalidParamProp.class);
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getNames(cmi), "Methods with parameters annotated @ConfigProperty must cause IllegalArgumentException");
    }

    @Test
    void getNames_unsupportedReturnTypeThrows() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(InvalidReturnType.class);
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getNames(cmi), "Unsupported return types must cause IllegalArgumentException");
    }

    @Test
    void getNames_emptyConfigPropertyNameThrows() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(EmptyNameProp.class);
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getNames(cmi), "Explicit empty property name must cause IllegalArgumentException");
    }

    @Test
    void getNames_duplicatePropertyInSameGroupThrows() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(DuplicateInSameGroup.class);
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getNames(cmi), "Duplicate property names within the same group must cause IllegalArgumentException");
    }

    @Test
    void getNames_interfaceWithoutConfigMappingAnnotationThrows() {
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(NotAnnotatedMapping.class), "Interface lacking @ConfigMapping must cause IllegalArgumentException");
    }
}
