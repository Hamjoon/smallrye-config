package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import java.lang.reflect.Method;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigMappingInterface.Property;
// import io.smallrye.config.ConfigMapping.ConfigName;
// import io.smallrye.config.ConfigMapping.ConfigGroup;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getProperties_2_Test {

    /**
     * Holds the {@link ConfigMappingInterface} instance created from {@link SimpleConfig}.
     */
    private static ConfigMappingInterface simpleMapping;

    @ConfigMapping(prefix = "child")
    interface Child {

//         @ConfigName("child.prop")
//         String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "parent")
    interface Parent {

//         @ConfigName("parent.prop")
//         String parentProp();

        Child child();

        @ConfigMapping(prefix = "child")
        interface Child {

//             @ConfigName("child.prop")
//             String childProp();
        }
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "parent")
//     interface Parent {

        @ConfigName("parent.prop")
        String parentProp();

        Child child();

        @ConfigMapping(prefix = "child")
        interface Child {

            @ConfigName("child.prop")
            String childProp();
        }
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    /**
     * Top‑level Parent used for inheritance tests.
     */
    @ConfigMapping(prefix = "parent")
//     interface Parent {

        @ConfigName("parent.prop")
        String parentProp();

        Child child();

        @ConfigMapping(prefix = "child")
        interface Child {

            @ConfigName("child.prop")
            String childProp();
        }
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "empty")
    interface EmptyGroup {

//         @ConfigName("grouped.prop")
//         String groupedProp();
    }

    @ConfigMapping(prefix = "empty")
//     interface EmptyGroup {

        @ConfigName("grouped.prop")
        String groupedProp();
    }

    @ConfigMapping(prefix = "inner")
    interface Inner {

//         @ConfigName("inner.prop")
//         String innerProp();
    }

    @ConfigMapping(prefix = "inner")
//     interface Inner {

        @ConfigName("inner.prop")
        String innerProp();
    }

    @ConfigMapping(prefix = "parent")
//     interface Parent {

        @ConfigName("parent.prop")
        String parentProp();

        Child child();

        @ConfigMapping(prefix = "child")
        interface Child {

            @ConfigName("child.prop")
            String childProp();
        }
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "parent")
//     interface Parent {

        @ConfigName("parent.prop")
        String parentProp();

        Child child();

        @ConfigMapping(prefix = "child")
        interface Child {

            @ConfigName("child.prop")
            String childProp();
        }
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "empty")
//     interface EmptyGroup {

        @ConfigName("grouped.prop")
        String groupedProp();
    }

    @ConfigMapping(prefix = "empty")
//     interface EmptyGroup {

        @ConfigName("grouped.prop")
        String groupedProp();
    }

    @ConfigMapping(prefix = "inner")
//     interface Inner {

        @ConfigName("inner.prop")
        String innerProp();
    }

    @ConfigMapping(prefix = "inner")
//     interface Inner {

        @ConfigName("inner.prop")
        String innerProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "parent")
//     interface Parent {

        @ConfigName("parent.prop")
        String parentProp();

        Child child();

        @ConfigMapping(prefix = "child")
        interface Child {

            @ConfigName("child.prop")
            String childProp();
        }
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "empty")
//     interface EmptyGroup {

        @ConfigName("grouped.prop")
        String groupedProp();
    }

    @ConfigMapping(prefix = "inner")
//     interface Inner {

        @ConfigName("inner.prop")
        String innerProp();
    }

    @ConfigMapping(prefix = "test")
    interface SimpleConfig {

        String name();

        int age();
    }

    @ConfigMapping(prefix = "empty")
    interface EmptyConfig {
    }

    @ConfigMapping(prefix = "simple")
    interface SimpleNamedConfig {

//         @ConfigName("my.prop")
//         String myProp();
    }

    @ConfigMapping(prefix = "nested")
    interface NestedConfig {

        Parent parent();

        @ConfigMapping(prefix = "parent")
        interface Parent {

//             @ConfigName("parent.prop")
//             String parentProp();

            Child child();

            @ConfigMapping(prefix = "child")
            interface Child {

//                 @ConfigName("child.prop")
//                 String childProp();
            }
        }
    }

    @ConfigMapping(prefix = "parent")
//     interface Parent {

        @ConfigName("parent.prop")
        String parentProp();

        Child child();

        @ConfigMapping(prefix = "child")
        interface Child {

            @ConfigName("child.prop")
            String childProp();
        }
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "parent")
//     interface Parent {

        @ConfigName("parent.prop")
        String parentProp();

        Child child();

        @ConfigMapping(prefix = "child")
        interface Child {

            @ConfigName("child.prop")
            String childProp();
        }
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "child")
//     interface Child {

        @ConfigName("child.prop")
        String childProp();
    }

    @ConfigMapping(prefix = "bean")
    interface BeanStyleConfig {

        String getBeanProp();
    }

    @ConfigMapping(prefix = "kebab", namingStrategy = NamingStrategy.KEBAB_CASE)
    interface KebabCaseConfig {

        String kebabCaseProp();
    }

    @ConfigMapping(prefix = "conflict")
    interface ConflictingConfig {

//         @ConfigName("dup.prop")
//         String first();

//         @ConfigName("dup.prop")
//         int second();
    }

    @ConfigMapping(prefix = "genericArray")
    interface GenericArrayConfig {

        List<String>[] arrayProp();
    }

    @ConfigMapping(prefix = "optional")
    interface OptionalConfig {

        Optional<String> optionalProp();
    }

    @ConfigMapping(prefix = "wildcard")
    interface WildcardConfig {

        List<? extends Number> wildcardProp();
    }

    @ConfigMapping(prefix = "emptyGroup")
    interface EmptyGroupConfig {

//         @ConfigGroup("")
//         EmptyGroup nested();

        @ConfigMapping(prefix = "empty")
        interface EmptyGroup {

//             @ConfigName("grouped.prop")
//             String groupedProp();
        }
    }

    @ConfigMapping(prefix = "empty")
//     interface EmptyGroup {

        @ConfigName("grouped.prop")
        String groupedProp();
    }

    @ConfigMapping(prefix = "empty")
//     interface EmptyGroup {

        @ConfigName("grouped.prop")
        String groupedProp();
    }

    @ConfigMapping(prefix = "customGroup")
    interface CustomGroupConfig {

//         @ConfigGroup("my.group")
//         Inner inner();

        @ConfigMapping(prefix = "inner")
        interface Inner {

//             @ConfigName("inner.prop")
//             String innerProp();
        }
    }

    @ConfigMapping(prefix = "inner")
//     interface Inner {

        @ConfigName("inner.prop")
        String innerProp();
    }

    @ConfigMapping(prefix = "inner")
//     interface Inner {

        @ConfigName("inner.prop")
        String innerProp();
    }

    @ConfigMapping(prefix = "parent")
    interface ParentConfig {

//         @ConfigName("parent.prop")
//         String parentProp();
    }

    @ConfigMapping(prefix = "child")
    interface ChildConfig extends ParentConfig {

//         @ConfigName("child.prop")
//         String childProp();
    }

    @ConfigMapping(prefix = "named")
    interface NamedConfig {

//         @ConfigName("override.name")
//         String someMethod();
    }

    @ConfigMapping(prefix = "invalidParam")
    interface InvalidParamConfig {

        String invalid(String param);
    }

    @ConfigMapping(prefix = "voidReturn")
    interface VoidReturnConfig {

        void voidProp();
    }

    @ConfigMapping(prefix = "primitiveArray")
    interface PrimitiveArrayConfig {

        int[] numbers();
    }

    @ConfigMapping(prefix = "list")
    interface ListConfig {

        List<String> items();
    }

    @ConfigMapping(prefix = "defaultMethod")
    interface DefaultMethodConfig {

        default String defaultProp() {
            return "default";
        }

        String realProp();
    }

    @ConfigMapping(prefix = "staticMethod")
    interface StaticMethodConfig {

        static String staticProp() {
            return "static";
        }

        String realProp();
    }

    /* ---------------------------------------------------------------------- */
    @Nested
    class BasicScenarios {

        @Test
        void emptyInterface_returnsEmptyMap() {
            ConfigMappingInterface cfg = meta(EmptyConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            assertTrue(map.isEmpty(), "Empty interface should produce an empty properties map");
        }

        @Test
        void singleNamedProperty_isDiscovered() {
            ConfigMappingInterface cfg = meta(SimpleNamedConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            assertTrue(map.containsKey(SimpleNamedConfig.class), "Map must contain SimpleNamedConfig class");
            Map<String, Map<String, Property>> groups = map.get(SimpleNamedConfig.class);
            assertNotNull(groups.get(""), "Root group must be present");
            Property prop = groups.get("").get("my.prop");
            assertNotNull(prop, "Property 'my.prop' should be present");
        }

        @Test
        void nestedConfiguration_isProcessed() {
            ConfigMappingInterface cfg = meta(NestedConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            // top‑level
            assertTrue(map.containsKey(NestedConfig.class), "Top‑level class should be present");
            // nested parent
            assertTrue(map.containsKey(NestedConfig.Parent.class), "Nested Parent class should be present");
            // nested child
            assertTrue(map.containsKey(NestedConfig.Parent.Child.class), "Nested Child class should be present");
            // verify property names
            Property parentProp = map.get(NestedConfig.Parent.class).get("").get("parent.prop");
            Property childProp = map.get(NestedConfig.Parent.Child.class).get("").get("child.prop");
            assertNotNull(parentProp, "Parent property must be present");
            assertNotNull(childProp, "Child property must be present");
        }

        @Test
        void beanStyleGetter_isConvertedToPropertyName() {
            ConfigMappingInterface cfg = meta(BeanStyleConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            Property prop = map.get(BeanStyleConfig.class).get("").get("bean.prop");
            assertNotNull(prop, "Bean‑style getter should produce property 'bean.prop'");
        }

        @Test
        void kebabCaseNamingStrategy_isApplied() {
            ConfigMappingInterface cfg = meta(KebabCaseConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            Property prop = map.get(KebabCaseConfig.class).get("").get("kebab-case.prop");
            assertNotNull(prop, "Kebab‑case naming strategy should convert to 'kebab-case.prop'");
        }

        @Test
        void duplicatePropertyNames_throwException() {
            ConfigMappingInterface cfg = meta(ConflictingConfig.class);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(cfg), "Duplicate property names must cause IllegalArgumentException");
            assertNotNull(ex.getMessage());
        }

        @Test
        void genericArrayReturnType_isHandled() {
            ConfigMappingInterface cfg = meta(GenericArrayConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            Property prop = map.get(GenericArrayConfig.class).get("").get("arrayProp");
            assertNotNull(prop, "Generic array property should be present");
            // The raw component type should be List
            assertEquals(List.class, propertyType(prop), "Raw type of generic array should be List");
        }

        @Test
        void optionalReturnType_isMarkedOptional() {
            ConfigMappingInterface cfg = meta(OptionalConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            Property prop = map.get(OptionalConfig.class).get("").get("optionalProp");
            assertNotNull(prop, "Optional property should be present");
            // The underlying type should be String
            assertEquals(String.class, propertyType(prop), "Underlying type of Optional should be String");
        }

        @Test
        void wildcardReturnType_isProcessed() {
            ConfigMappingInterface cfg = meta(WildcardConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            Property prop = map.get(WildcardConfig.class).get("").get("wildcardProp");
            assertNotNull(prop, "Wildcard property should be present");
            // The raw type should be List.
            assertEquals(List.class, propertyType(prop), "Raw type of wildcard property should be List");
        }

        @Test
        void emptyGroupName_isTreatedAsRootGroup() {
            ConfigMappingInterface cfg = meta(EmptyGroupConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            Property prop = map.get(EmptyGroupConfig.EmptyGroup.class).get("").get("grouped.prop");
            assertNotNull(prop, "Property inside empty group must be present under root group");
        }
    }

    @Nested
    class CustomGroupName {

        @Test
        void customGroupName_isHonoured() {
            ConfigMappingInterface cfg = meta(CustomGroupConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            // The nested interface should be present
            assertTrue(map.containsKey(CustomGroupConfig.Inner.class), "Nested interface should be present");
            // Property should be stored under the custom group name
            Map<String, Map<String, Property>> groups = map.get(CustomGroupConfig.Inner.class);
            assertTrue(groups.containsKey("my.group"), "Custom group name 'my.group' must exist");
            Property prop = groups.get("my.group").get("inner.prop");
            assertNotNull(prop, "Property inside custom group must be present");
        }
    }

    @Nested
    class Inheritance {

        @Test
        void inheritedProperties_areCombined() {
            ConfigMappingInterface cfg = meta(ChildConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            Map<String, Map<String, Property>> groups = map.get(ChildConfig.class);
            assertNotNull(groups, "ChildConfig entry must exist");
            Map<String, Property> props = groups.get("");
            assertNotNull(props, "Root group must be present");
            assertNotNull(props.get("parent.prop"), "Inherited parent property must be present");
            assertNotNull(props.get("child.prop"), "Child property must be present");
        }
    }

    @Nested
    class ConfigNameOverride {

        @Test
        void configNameAnnotation_overridesDefault() {
            ConfigMappingInterface cfg = meta(NamedConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            Property prop = map.get(NamedConfig.class).get("").get("override.name");
            assertNotNull(prop, "Property name should be overridden by @ConfigName");
        }
    }

    @Nested
    class IllegalMethodSignatures {

        @Test
        void methodWithParameters_isRejected() {
            ConfigMappingInterface cfg = meta(InvalidParamConfig.class);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(cfg), "Methods with parameters must cause IllegalArgumentException");
            assertNotNull(ex.getMessage());
        }

        @Test
        void nullArgument_throwsNPE() {
            assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getProperties(null), "Passing null should result in NullPointerException");
        }

        @Test
        void voidReturnType_isRejected() {
            ConfigMappingInterface cfg = meta(VoidReturnConfig.class);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(cfg), "Void return type must cause IllegalArgumentException");
            assertNotNull(ex.getMessage());
        }
    }

    @Nested
    class ArrayAndCollectionTypes {

        @Test
        void primitiveArray_isHandled() {
            ConfigMappingInterface cfg = meta(PrimitiveArrayConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            Property prop = map.get(PrimitiveArrayConfig.class).get("").get("numbers");
            assertNotNull(prop, "Primitive array property must be present");
            assertEquals(int[].class, propertyType(prop), "Raw type should be int[]");
        }

        @Test
        void parameterisedCollection_isPreserved() {
            ConfigMappingInterface cfg = meta(ListConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            Property prop = map.get(ListConfig.class).get("").get("items");
            assertNotNull(prop, "Collection property must be present");
            // The raw type should be List
            assertEquals(List.class, propertyType(prop), "Raw type of collection property should be List");
        }
    }

    @Nested
    class IgnoredMethods {

        @Test
        void defaultMethod_isIgnored() {
            ConfigMappingInterface cfg = meta(DefaultMethodConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            Map<String, Property> props = map.get(DefaultMethodConfig.class).get("");
            assertNotNull(props.get("realProp"), "Abstract method should be present");
            assertNull(props.get("defaultProp"), "Default method must be ignored");
        }

        @Test
        void staticMethod_isIgnored() {
            ConfigMappingInterface cfg = meta(StaticMethodConfig.class);
            Map<Class<?>, Map<String, Map<String, Property>>> map = ConfigMappingInterface.getProperties(cfg);
            Map<String, Property> props = map.get(StaticMethodConfig.class).get("");
            assertNotNull(props.get("realProp"), "Abstract method should be present");
            assertNull(props.get("staticProp"), "Static method must be ignored");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise the ConfigMappingInterface for the test interface.
        simpleMapping = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull(simpleMapping, "ConfigMappingInterface should not be null");
    }

    @AfterAll
    static void teardownAfterAll() {
        simpleMapping = null;
    }

    /* ---------------------------------------------------------------------- */
    private static ConfigMappingInterface meta(Class<?> configInterface) {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(configInterface);
        assertNotNull(cmi, "Metadata should not be null for " + configInterface.getSimpleName());
        return cmi;
    }

    /* Helper to obtain the runtime type of a Property via reflection.
       The Property class in SmallRye does not expose a public getType() method,
       therefore we use reflection to keep the test compilation‑time clean. */
    private static Class<?> propertyType(Property prop) {
        try {
            Method m = prop.getClass().getMethod("getType");
            return (Class<?>) m.invoke(prop);
        } catch (Exception e) {
            return null;
        }
    }

    @Test
    void getProperties_returnsCorrectStructure() {
        // Act
        Map<Class<?>, Map<String, Map<String, Property>>> allProperties = ConfigMappingInterface.getProperties(simpleMapping);
        // Assert
        assertTrue(allProperties.containsKey(SimpleConfig.class), "Outer map should contain the SimpleConfig class as a key");
        Map<String, Map<String, Property>> groupMap = allProperties.get(SimpleConfig.class);
        assertNotNull(groupMap, "Group map must not be null");
        assertTrue(groupMap.containsKey(""), "Root group (empty string) should be present");
        Map<String, Property> propertyMap = groupMap.get("");
        assertNotNull(propertyMap, "Property map for root group must not be null");
        Property nameProp = propertyMap.get("name");
        Property ageProp = propertyMap.get("age");
        assertNotNull(nameProp, "Property 'name' should be present");
        assertNotNull(ageProp, "Property 'age' should be present");
        assertEquals(String.class, propertyType(nameProp), "Property 'name' should have type String");
        assertEquals(int.class, propertyType(ageProp), "Property 'age' should have primitive type int");
    }

    @Test
    void getNamingStrategy_isDefaultVerbatim() {
        assertEquals(NamingStrategy.VERBATIM, simpleMapping.getNamingStrategy(), "Default naming strategy should be VERBATIM");
    }
}