package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.lang.reflect.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getNested_Test {

    /* --------------------------------------------------------------------- */
    @ConfigMapping(prefix = "dummy")
    interface DummyConfig {

        // a simple property – the actual content is irrelevant for the test
        String value();
    }

    @ConfigMapping(prefix = "parent")
    interface ParentConfig {

        // The presence of this method creates a nested configuration interface.
        DummyConfig dummy();
    }

    @ConfigMapping(prefix = "nestedA")
    interface NestedA {

        String a();
    }

    @ConfigMapping(prefix = "nestedB")
    interface NestedB {

        String b();
    }

    @ConfigMapping(prefix = "parentDup")
    interface ParentDup {

        NestedA a1();

        NestedA a2();

        NestedB b();
    }

    @ConfigMapping(prefix = "onlyPrimitives")
    interface OnlyPrimitives {

        int intValue();

        String stringValue();

        boolean boolValue();
    }

    @ConfigMapping(prefix = "listParent")
    interface ParentWithList {

        List<NestedConfig> nestedList();
    }

    @ConfigMapping(prefix = "optionalParent")
    interface ParentWithOptional {

        Optional<NestedConfig> optionalNested();
    }

    @ConfigMapping(prefix = "arrayParent")
    interface ParentWithArray {

        NestedConfig[] nestedArray();
    }

    @ConfigMapping(prefix = "nested")
    interface NestedConfig {

        String name();
    }

    @ConfigMapping(prefix = "level3")
    interface Level3 {

        String leaf();
    }

    @ConfigMapping(prefix = "level2")
    interface Level2 {

        Level3 level3();
    }

    @ConfigMapping(prefix = "level1")
    interface Level1 {

        Level2 level2();
    }

    @ConfigMapping(prefix = "parentDupGeneric")
    interface ParentDupGeneric {

        Optional<NestedConfig> opt();

        List<NestedConfig> list();
    }

    @ConfigMapping(prefix = "base")
    interface BaseConfig {

        String base();
    }

    @ConfigMapping(prefix = "derived")
    interface DerivedConfig extends BaseConfig {

        String derived();
    }

    @ConfigMapping(prefix = "parentSuper")
    interface ParentSuper {

        BaseConfig base();

        DerivedConfig derived();
    }

    @ConfigMapping(prefix = "concreteParent")
    interface ParentWithConcrete {

        ConcreteConfig concrete();
    }

    @ConfigMapping(prefix = "concrete")
    static class ConcreteConfig {

        String something() {
            return "x";
        }
    }

    @ConfigMapping(prefix = "unmarkedParent")
    interface ParentUnmarked {

        UnmarkedConfig unmarked();
    }

    interface UnmarkedConfig {

        String foo();
    }

    @ConfigMapping(prefix = "wildcardParent")
    interface ParentWildcard {

        List<? extends NestedConfig> wildcardList();
    }

    @ConfigMapping(prefix = "cyclicA")
    interface CyclicA {

        CyclicB b();
    }

    @ConfigMapping(prefix = "cyclicB")
    interface CyclicB {

        CyclicA a();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedReturnsEmptyWhenNoNestedProperties() throws Exception {
        // Build a ConfigMappingInterface instance with an empty property array.
        ConfigMappingInterface cfg = (ConfigMappingInterface) ConfigMappingInterface.class.getDeclaredConstructor(Class.class, ConfigMappingInterface[].class, ConfigMappingInterface.Property[].class).newInstance(Object.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[0]);
        List<ConfigMappingInterface> nested = cfg.getNested();
        assertNotNull(nested, "The returned list must never be null");
        assertTrue(nested.isEmpty(), "When there are no nested properties the list must be empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedDetectsNestedConfigurationInterface() {
        // The parent configuration interface – it contains a method that returns
        // DummyConfig, therefore DummyConfig is a *nested* configuration interface.
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentConfig.class);
        assertNotNull(parent, "Parent configuration metadata must be created");
        // The expected nested configuration metadata instance.
        ConfigMappingInterface expectedNested = ConfigMappingInterface.getConfigurationInterface(DummyConfig.class);
        assertNotNull(expectedNested, "Nested configuration metadata must be created");
        // Invoke the package‑private method under test.
        List<ConfigMappingInterface> nested = parent.getNested();
        // Verify that the nested list contains exactly the expected element.
        assertEquals(1, nested.size(), "Exactly one nested configuration interface should be discovered");
        assertEquals(expectedNested, nested.get(0), "The discovered nested configuration must match the expected one");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedDeduplicatesMultipleNestedProperties() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentDup.class);
        ConfigMappingInterface nestedA = ConfigMappingInterface.getConfigurationInterface(NestedA.class);
        ConfigMappingInterface nestedB = ConfigMappingInterface.getConfigurationInterface(NestedB.class);
        List<ConfigMappingInterface> nested = parent.getNested();
        assertEquals(2, nested.size(), "Duplicates must be removed, leaving two distinct nested types");
        assertTrue(nested.containsAll(List.of(nestedA, nestedB)), "Result must contain both NestedA and NestedB");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedTreatsNullPropertyArrayAsEmpty() throws Exception {
        // Create a normal instance first
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(OnlyPrimitives.class);
        // Force the private 'properties' field to null via reflection
        Field propsField = ConfigMappingInterface.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        propsField.set(cfg, null);
        List<ConfigMappingInterface> nested = cfg.getNested();
        assertNotNull(nested);
        assertTrue(nested.isEmpty(), "Null property array should result in an empty nested list");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedFindsRecursiveHierarchy() {
        ConfigMappingInterface level1 = ConfigMappingInterface.getConfigurationInterface(Level1.class);
        ConfigMappingInterface level2 = ConfigMappingInterface.getConfigurationInterface(Level2.class);
        ConfigMappingInterface level3 = ConfigMappingInterface.getConfigurationInterface(Level3.class);
        List<ConfigMappingInterface> nested = level1.getNested();
        // Expect Level2 and Level3 in insertion order
        assertEquals(List.of(level2, level3), nested, "Recursive hierarchy should return nested interfaces in insertion order");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedIgnoresPrimitiveAndSimpleTypes() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(OnlyPrimitives.class);
        List<ConfigMappingInterface> nested = cfg.getNested();
        assertTrue(nested.isEmpty(), "Interfaces with only primitive/simple return types must yield no nested configs");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedIgnoresCollectionOfNestedConfig() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(ParentWithList.class);
        List<ConfigMappingInterface> nested = cfg.getNested();
        assertTrue(nested.isEmpty(), "A List<NestedConfig> property must not be considered a nested config according to current implementation");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedDetectsOptionalNestedConfig() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentWithOptional.class);
        ConfigMappingInterface expected = ConfigMappingInterface.getConfigurationInterface(NestedConfig.class);
        List<ConfigMappingInterface> nested = parent.getNested();
        assertEquals(1, nested.size());
        assertEquals(expected, nested.get(0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedDetectsArrayNestedConfig() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentWithArray.class);
        ConfigMappingInterface expected = ConfigMappingInterface.getConfigurationInterface(NestedConfig.class);
        List<ConfigMappingInterface> nested = parent.getNested();
        assertEquals(1, nested.size());
        assertEquals(expected, nested.get(0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedSkipsNullEntriesInPropertiesArray() throws Exception {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(ParentConfig.class);
        // Replace the internal properties array with [null, validProperty]
        Field propsField = ConfigMappingInterface.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        ConfigMappingInterface.Property[] original = (ConfigMappingInterface.Property[]) propsField.get(cfg);
        ConfigMappingInterface.Property[] mixed = new ConfigMappingInterface.Property[original.length + 1];
        // explicit null entry
        mixed[0] = null;
        System.arraycopy(original, 0, mixed, 1, original.length);
        propsField.set(cfg, mixed);
        List<ConfigMappingInterface> nested = cfg.getNested();
        ConfigMappingInterface expected = ConfigMappingInterface.getConfigurationInterface(DummyConfig.class);
        assertEquals(1, nested.size());
        assertEquals(expected, nested.get(0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedHandlesSuperTypeAndDerivedMappings() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentSuper.class);
        ConfigMappingInterface base = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        ConfigMappingInterface derived = ConfigMappingInterface.getConfigurationInterface(DerivedConfig.class);
        List<ConfigMappingInterface> nested = parent.getNested();
        assertEquals(2, nested.size());
        assertTrue(nested.containsAll(List.of(base, derived)), "Both BaseConfig and DerivedConfig must be present");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedDeduplicatesAcrossDifferentGenerics() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentDupGeneric.class);
        ConfigMappingInterface expected = ConfigMappingInterface.getConfigurationInterface(NestedConfig.class);
        List<ConfigMappingInterface> nested = parent.getNested();
        assertEquals(1, nested.size());
        assertEquals(expected, nested.get(0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedThrowsWhenNestedTypeIsConcreteClass() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentWithConcrete.class);
        assertThrows(IllegalArgumentException.class, parent::getNested, "A concrete class used as nested config must cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedThrowsWhenNestedInterfaceLacksAnnotation() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentUnmarked.class);
        assertThrows(IllegalArgumentException.class, parent::getNested, "An unannotated interface used as nested config must cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedThrowsOnWildcardGenericProperty() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentWildcard.class);
        assertThrows(IllegalArgumentException.class, parent::getNested, "Wildcard generic signatures must cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedPrivateHelperThrowsWhenSetIsNull() throws Exception {
        // Obtain a non‑null Property[] from a simple config interface via reflection
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(DummyConfig.class);
        Field propsField = ConfigMappingInterface.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        ConfigMappingInterface.Property[] props = (ConfigMappingInterface.Property[]) propsField.get(cfg);
        Method privateHelper = ConfigMappingInterface.class.getDeclaredMethod("getNested", ConfigMappingInterface.Property[].class, Set.class);
        privateHelper.setAccessible(true);
        assertThrows(NullPointerException.class, () -> privateHelper.invoke(null, props, null), "Passing a null Set to the private helper must result in NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedDetectsCyclicConfigurationAndThrows() {
        ConfigMappingInterface a = ConfigMappingInterface.getConfigurationInterface(CyclicA.class);
        assertThrows(IllegalStateException.class, a::getNested, "A cycle in nested configuration interfaces must be detected and cause IllegalStateException");
    }
}
