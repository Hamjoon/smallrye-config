package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Collectors;
// import org.eclipse.microprofile.config.inject.ConfigMapping;
// import org.eclipse.microprofile.config.inject.WithDefault;
// import org.eclipse.microprofile.config.inject.WithName;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_getConfigMapping_Test {

    interface Environment {

        String host();

        int port();
    }

    interface Log {

        boolean enabled();
    }

    interface Ssl {

        boolean enabled();
    }

    interface App {

        String name();
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        boolean enabled();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

    interface ServerParentNested {

        String value();
    }

//     interface ServerParentNested {

        String value();
    }

    interface ServerChildNested {

        String childValue();
    }

//     interface ServerChildNested {

        String childValue();
    }

    /* ----------------------------------------------------------------------
     *  Simple interfaces used in various mapping tests
     * ---------------------------------------------------------------------- */
//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        boolean enabled();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        boolean enabled();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        boolean enabled();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

//     interface ServerParentNested {

        String value();
    }

//     interface ServerParentNested {

        String value();
    }

//     interface ServerChildNested {

        String childValue();
    }

//     interface ServerChildNested {

        String childValue();
    }

    /* ----------------------------------------------------------------------
     *  @ConfigMapping interfaces
     * ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "server")
    public interface Server {

        String host();

        int port();
    }

    // Not annotated – used for the negative test.
    public interface NotAnnotated {

        String foo();
    }

    @ConfigMapping(prefix = "server")
    public interface ServerNested {

        Map<String, Environment> environments();

        Log log();

        Optional<Ssl> ssl();

        List<App> apps();

        interface Environment {

            String host();

            int port();
        }

        interface Log {

            boolean enabled();
        }

        interface Ssl {

            boolean enabled();
        }

        interface App {

            String name();
        }
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        boolean enabled();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        boolean enabled();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();
    }

    @ConfigMapping(prefix = "server")
    public interface ServerParent {

        ServerParentNested parentNested();

        interface ServerParentNested {

            String value();
        }
    }

//     interface ServerParentNested {

        String value();
    }

//     interface ServerParentNested {

        String value();
    }

    @ConfigMapping(prefix = "server")
    public interface ServerChild extends ServerParent {

        ServerChildNested childNested();

        interface ServerChildNested {

            String childValue();
        }
    }

//     interface ServerChildNested {

        String childValue();
    }

//     interface ServerChildNested {

        String childValue();
    }

    /* ----------------------------------------------------------------------
     *  @ConfigProperties interfaces
     * ---------------------------------------------------------------------- */
    @ConfigProperties
    interface SimpleConfig {

        String name();

        int timeout();
    }

    @ConfigProperties
    interface DefaultsConfig {

        @WithDefault("localhost")
        String host();

        @WithDefault("8080")
        int port();
    }

    @ConfigProperties
    interface ParentConfig {

        String parentProp();
    }

    @ConfigProperties
    interface ChildConfig extends ParentConfig {

        String childProp();
    }

    @ConfigProperties
    interface NestedConfig {

        SubConfig sub();
    }

    @ConfigProperties
    interface SubConfig {

        String bar();
    }

    @ConfigProperties(prefix = "my.prefix")
    interface PrefixedConfig {

        String foo();
    }

    @ConfigProperties(prefix = "")
    interface EmptyPrefixConfig {

        String baz();
    }

    @ConfigProperties
    interface ParentA {

        String a();
    }

    @ConfigProperties
    interface ParentB {

        String b();
    }

    @ConfigProperties
    interface MultiParentConfig extends ParentA, ParentB {
    }

    @ConfigProperties(prefix = "parent.prefix")
    interface ParentWithPrefix {

        String parentProp();
    }

    @ConfigProperties
    interface ChildInheritingPrefixConfig extends ParentWithPrefix {

        String childProp();
    }

    @ConfigProperties
    interface CustomKeyConfig {

        @WithName("custom.key")
        String myProp();
    }

    @ConfigProperties
    interface OptionalConfig {

        Optional<String> opt();
    }

    @ConfigProperties
    interface ListConfig {

        List<String> items();
    }

    @ConfigProperties
    interface DefaultMethodConfig {

        default String ignored() {
            return "ignored";
        }

        String value();
    }

    /* ----------------------------------------------------------------------
     *  Invalid / edge‑case configurations used to verify error handling
     * ---------------------------------------------------------------------- */
    @ConfigProperties
    abstract class AbstractConfig {

        abstract String foo();
    }

    @ConfigProperties
    static class ConcreteAnnotatedConfig {

        String something() {
            return "";
        }
    }

    @ConfigProperties
    interface ConflictingConfig {

        String duplicate();

        @WithName("duplicate")
        String other();
    }

    @ConfigProperties
    interface DuplicateAfterWithNameConfig {

        String a();

        @WithName("a")
        String b();
    }

    @ConfigProperties
    interface EmptyWithNameConfig {

        @WithName("")
        String empty();
    }

    @ConfigProperties(prefix = "invalid prefix!")
    interface InvalidPrefixConfig {

        String foo();
    }

    @ConfigProperties
    interface UnsupportedReturnTypeConfig {

        Map<String, String> map();
    }

    @ConfigProperties
    interface UnsupportedSetConfig {

        Set<Integer> set();
    }

    @ConfigProperties
    interface ParamMethodConfig {

        String foo(String param);
    }

    @ConfigProperties
    interface StaticMethodConfig {

        static String bar() {
            return "bar";
        }
    }

    @ConfigProperties
    interface InvalidDefaultConfig {

        @WithDefault("notAnInt")
        int number();
    }

    @ConfigProperties
    interface InvalidEnumDefaultConfig {

//         @WithDefault("THREE")
//         MyEnum e();
    }

    static class CustomType {
    }

    @ConfigProperties
    interface CustomTypeConfig {

        CustomType ct();
    }

    @ConfigProperties
    interface OptionalCustomConfig {

        Optional<CustomType> opt();
    }

    @ConfigProperties
    interface CyclicAConfig {

        CyclicBConfig b();
    }

    @ConfigProperties
    interface CyclicBConfig {

        CyclicAConfig a();
    }

    /* ----------------------------------------------------------------------
     *  Helper to convert the Property[] returned by ConfigMappingInterface
     * ---------------------------------------------------------------------- */
//     private static Map<String, ConfigMappingInterface.Property> toMap(ConfigMappingInterface mapping) {
//         return Arrays.stream(mapping.getProperties()).collect(Collectors.toMap(ConfigMappingInterface.Property::getName, p -> p));
//     }

    /* --------------------------------------------------------------
     *  Simple mapping – a single @ConfigMapping interface.
     * -------------------------------------------------------------- */
    @Test
    void simpleConfigMapping() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(Server.class);
        assertNotNull(mapping, "Mapping should not be null for a @ConfigMapping interface");
        assertEquals(Server.class, mapping.getInterfaceType(), "Returned ConfigMappingInterface must reference the original interface");
        Map<String, ConfigMappingInterface.Property> props = toMap(mapping);
        assertEquals(2, props.size(), "Server mapping must contain exactly two properties");
        assertTrue(props.containsKey("host"));
        assertTrue(props.containsKey("port"));
    }

    /* --------------------------------------------------------------
     *  Nested mapping – an interface that contains other mapping interfaces.
     * -------------------------------------------------------------- */
    @Test
    void nestedConfigMapping() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(ServerNested.class);
        assertNotNull(mapping, "Mapping should not be null for a nested @ConfigMapping interface");
        List<ConfigMappingInterface> nested = mapping.getNested();
        assertEquals(4, nested.size(), "ServerNested must expose four nested mapping interfaces");
        Set<Class<?>> nestedTypes = nested.stream().map(ConfigMappingInterface::getInterfaceType).collect(Collectors.toSet());
        assertTrue(nestedTypes.contains(ServerNested.Environment.class));
        assertTrue(nestedTypes.contains(ServerNested.Log.class));
        assertTrue(nestedTypes.contains(ServerNested.Ssl.class));
        assertTrue(nestedTypes.contains(ServerNested.App.class));
    }

    /* --------------------------------------------------------------
     *  Parent‑child mapping – inheritance with nested types.
     * -------------------------------------------------------------- */
    @Test
    void parentChildNestedMapping() {
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(ServerChild.class);
        List<Class<?>> types = metadata.stream().map(ConfigMappingMetadata::getInterfaceType).toList();
        // All four interfaces (child, child‑nested, parent, parent‑nested) must be present.
        assertTrue(types.contains(ServerChild.class));
        assertTrue(types.contains(ServerChild.ServerChildNested.class));
        assertTrue(types.contains(ServerParent.class));
        assertTrue(types.contains(ServerParent.ServerParentNested.class));
    }

    /* --------------------------------------------------------------
     *  Mapping for a class that is *not* a @ConfigMapping – should return null.
     * -------------------------------------------------------------- */
    @Test
    void nonConfigMappingReturnsNull() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(NotAnnotated.class);
        assertNull(mapping, "A type without @ConfigMapping should yield a null ConfigMappingInterface");
    }

    @Test
    void configMappingWithDefaults() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(DefaultsConfig.class);
        assertNotNull(mapping);
        Map<String, ConfigMappingInterface.Property> props = toMap(mapping);
        assertTrue(props.containsKey("host"));
        assertTrue(props.containsKey("port"));
        // The Property API exposes the default value via getDefaultValue().
        assertNotNull(props.get("host").getDefaultValue(), "Host property should have a default");
        assertNotNull(props.get("port").getDefaultValue(), "Port property should have a default");
    }

    @Test
    void inheritanceMapping() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(ChildConfig.class);
        assertNotNull(mapping);
        Map<String, ConfigMappingInterface.Property> props = toMap(mapping);
        // parentProp + childProp
        assertEquals(2, props.size());
        assertTrue(props.containsKey("parentProp"));
        assertTrue(props.containsKey("childProp"));
    }

    @Test
    void prefixIsApplied() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(PrefixedConfig.class);
        assertNotNull(mapping);
        Map<String, ConfigMappingInterface.Property> props = toMap(mapping);
        // The key set returned by ConfigMappingInterface contains the *full* key
        // (prefix + property name).
        assertTrue(props.containsKey("my.prefix.foo"));
    }

    @Test
    void emptyPrefixIsIgnored() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(EmptyPrefixConfig.class);
        assertNotNull(mapping);
        Map<String, ConfigMappingInterface.Property> props = toMap(mapping);
        assertTrue(props.containsKey("baz"));
        assertFalse(props.containsKey(".baz"));
    }

    @Test
    void multipleInheritanceMapping() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(MultiParentConfig.class);
        assertNotNull(mapping);
        Map<String, ConfigMappingInterface.Property> props = toMap(mapping);
        assertEquals(2, props.size());
        assertTrue(props.containsKey("a"));
        assertTrue(props.containsKey("b"));
    }

    @Test
    void childInheritsPrefixFromParent() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(ChildInheritingPrefixConfig.class);
        assertNotNull(mapping);
        Map<String, ConfigMappingInterface.Property> props = toMap(mapping);
        assertTrue(props.containsKey("parent.prefix.parentProp"));
        assertTrue(props.containsKey("parent.prefix.childProp"));
    }

    @Test
    void withNameOverridesKey() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(CustomKeyConfig.class);
        assertNotNull(mapping);
        Map<String, ConfigMappingInterface.Property> props = toMap(mapping);
        assertTrue(props.containsKey("custom.key"));
        assertFalse(props.containsKey("myProp"));
    }

    @Test
    void optionalPropertyMapping() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(OptionalConfig.class);
        assertNotNull(mapping);
        Map<String, ConfigMappingInterface.Property> props = toMap(mapping);
        assertTrue(props.containsKey("opt"));
        // Optional properties are represented by the same Property type.
    }

    @Test
    void listPropertyMapping() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(ListConfig.class);
        assertNotNull(mapping);
        Map<String, ConfigMappingInterface.Property> props = toMap(mapping);
        assertTrue(props.containsKey("items"));
    }

    @Test
    void defaultMethodIsIgnored() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(DefaultMethodConfig.class);
        assertNotNull(mapping);
        Map<String, ConfigMappingInterface.Property> props = toMap(mapping);
        // Only the abstract getter should be present.
        assertEquals(1, props.size());
        assertTrue(props.containsKey("value"));
    }

    @Test
    void nullInputThrowsNPE() {
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMapping(null), "Passing a null Class argument should cause NullPointerException");
    }

    @Test
    void missingConfigPropertiesAnnotation() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(String.class));
        assertTrue(ex.getMessage().contains("@ConfigProperties"), "Exception message must mention missing @ConfigProperties annotation");
    }

    @Test
    void abstractClassIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(AbstractConfig.class));
        assertTrue(ex.getMessage().contains("must be an interface"), "Exception message must indicate that only interfaces are allowed");
    }

    @Test
    void concreteClassAnnotatedIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(ConcreteAnnotatedConfig.class));
        assertTrue(ex.getMessage().contains("must be an interface"));
    }

    @Test
    void duplicateConfigKeyDetected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(ConflictingConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("duplicate") && ex.getMessage().toLowerCase().contains("config key"));
    }

    @Test
    void duplicateAfterWithNameDetected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(DuplicateAfterWithNameConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("duplicate") && ex.getMessage().toLowerCase().contains("config key"));
    }

    @Test
    void invalidWithNameEmpty() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(EmptyWithNameConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("@withname") && ex.getMessage().toLowerCase().contains("must not be empty"));
    }

    @Test
    void invalidPrefixDetected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(InvalidPrefixConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("invalid prefix"));
    }

    @Test
    void unsupportedReturnTypeMap() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(UnsupportedReturnTypeConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("unsupported return type"));
    }

    @Test
    void unsupportedReturnTypeSet() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(UnsupportedSetConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("unsupported return type"));
    }

    @Test
    void methodWithParametersIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(ParamMethodConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("parameter-less getter"));
    }

    @Test
    void staticMethodIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(StaticMethodConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("static methods"));
    }

    @Test
    void invalidDefaultValueConversion() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(InvalidDefaultConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("cannot convert default value"));
    }

    @Test
    void enumDefaultConversionFailure() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(InvalidEnumDefaultConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("cannot convert default value"));
    }

    @Test
    void customTypeWithoutConverterIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(CustomTypeConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("no converter"));
    }

    @Test
    void optionalCustomTypeIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(OptionalCustomConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("unsupported return type"));
    }

    @Test
    void cyclicReferenceIsDetected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(CyclicAConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("cyclic reference"));
    }
}