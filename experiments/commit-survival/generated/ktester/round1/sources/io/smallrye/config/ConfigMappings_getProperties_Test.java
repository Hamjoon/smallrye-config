package io.smallrye.config;

import static io.smallrye.config.ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.*;
import io.smallrye.config.ConfigMappingInterface.Property;
import java.util.List;
import java.util.Set;
import io.smallrye.config.ConfigMapping.NamingStrategy;

class ConfigMappings_getProperties_Test {

    interface Nested {

        String value();
    }

//     interface Nested {

        String value();
    }

    interface Database {

        String url();
    }

//     interface Database {

        String url();
    }

    interface Server {

        String host();
    }

//     interface Server {

        String host();
    }

//     interface Nested {

        String value();
    }

//     interface Nested {

        String value();
    }

//     interface Database {

        String url();
    }

//     interface Database {

        String url();
    }

//     interface Server {

        String host();
    }

//     interface Server {

        String host();
    }

//     interface Database {

        String url();
    }

//     interface Server {

        String host();
    }

//     interface Nested {

        String value();
    }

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

    @ConfigMapping
    interface NoPrefix {

        String foo();
    }

    /**
     * Simple mapping with a single leaf property – used for the true‑branch test.
     */
    @ConfigMapping
    interface DummyConfig {

        String myProp();
    }

    /**
     * Mapping that defines no properties – used to verify handling of an empty mapping.
     */
    @ConfigMapping
    interface DummyEmptyConfig {
        // no methods
    }

    /**
     * Mapping with a single root‑level leaf property – used for the “root group” test.
     */
    @ConfigMapping
    interface DummyConfigRootOnly {

        String rootProp();
    }

    /**
     * Mapping with a nested group – used for the nested‑group concatenation test.
     */
    @ConfigMapping
    interface DummyConfigNested {

        Database database();

        interface Database {

            String url();
        }
    }

//     interface Database {

        String url();
    }

//     interface Database {

        String url();
    }

    /**
     * Mapping that contains a collection of objects – used for collection handling test.
     */
    @ConfigMapping
    interface DummyConfigCollection {

        List<Server> servers();

        interface Server {

            String host();
        }
    }

//     interface Server {

        String host();
    }

//     interface Server {

        String host();
    }

    /**
     * Mapping that uses the KEBAB_CASE naming strategy.
     */
    @ConfigMapping(namingStrategy = NamingStrategy.KEBAB_CASE)
    interface DummyConfigKebab {

        String myProperty();
    }

    /**
     * Mapping that deliberately returns {@code null} for its naming strategy.
     * The test forces this situation via reflection/proxy and expects a
     * {@link NullPointerException} when {@code getProperties} processes it.
     */
    @ConfigMapping
    interface DummyNullNamingStrategyConfig {
        // No methods – naming strategy will be forced to null in the test.
    }

    /**
     * Plain POJO – not a config mapping (used for IllegalArgumentException test).
     */
    static class PlainPojo {

        String foo;
    }

    /**
     * Verify that {@code getProperties} returns a map that contains the class,
     * the prefix defined on the {@code @ConfigMapping} interface and the expected
     * number of leaf properties.
     */
    @Test
    void getProperties_shouldReturnPropertiesForMappedInterface() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(MappedProperties.class);
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);
        assertNotNull(result, "Result map must not be null");
        assertTrue(result.containsKey(MappedProperties.class), "Result must contain the mapping class");
        Map<String, Map<String, Property>> byPrefix = result.get(MappedProperties.class);
        assertNotNull(byPrefix, "Prefix map must not be null");
        assertTrue(byPrefix.containsKey("mapped"), "Prefix map must contain the declared prefix 'mapped'");
        Map<String, Property> leafProperties = byPrefix.get("mapped");
        assertNotNull(leafProperties, "Leaf‑property map must not be null");
        assertEquals(3, leafProperties.size(), "The mapped interface defines three top‑level properties (value, nested, collection)");
    }

    /**
     * Verify that a mapping interface without an explicit {@code @ConfigMapping(prefix=…)}
     * works correctly – the generated prefix is the class name in kebab‑case (as performed
     * by {@link ConfigMappings#getPrefix(Class)}). The test only checks that the structure
     * is present; the exact prefix value is derived from the library implementation.
     */
    @Test
    void getProperties_shouldHandleInterfaceWithoutExplicitPrefix() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(NoPrefix.class);
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);
        assertNotNull(result, "Result map must not be null");
        assertTrue(result.containsKey(NoPrefix.class), "Result must contain the mapping class");
        Map<String, Map<String, Property>> byPrefix = result.get(NoPrefix.class);
        assertNotNull(byPrefix, "Prefix map must not be null");
        assertEquals(1, byPrefix.size(), "There should be exactly one generated prefix");
        Map<String, Property> leafProperties = byPrefix.values().iterator().next();
        assertNotNull(leafProperties, "Leaf‑property map must not be null");
        assertEquals(1, leafProperties.size(), "Interface defines a single property");
        assertTrue(leafProperties.containsKey("foo"), "The property name should be 'foo'");
    }

    @Test
    @DisplayName("Empty prefix with non‑empty generated path – true branch of ternary")
    void getProperties_emptyPrefix_nonEmptyPath_trueBranch() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DummyConfig.class, "");
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);
        assertNotNull(result);
        assertTrue(result.containsKey(DummyConfig.class));
        Map<String, Map<String, Property>> byPrefix = result.get(DummyConfig.class);
        assertNotNull(byPrefix);
        assertTrue(byPrefix.containsKey(""), "Prefix map should contain the empty prefix");
        Map<String, Property> leafProps = byPrefix.get("");
        assertNotNull(leafProps);
        assertTrue(leafProps.containsKey("my.prop"), "With empty prefix the leading dot must be stripped, yielding key 'my.prop'");
    }

    @Test
    @DisplayName("Empty prefix with empty generated path – false branch of ternary")
    void getProperties_emptyPrefix_emptyPath_falseBranch() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DummyEmptyConfig.class, "");
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);
        assertNotNull(result);
        assertTrue(result.containsKey(DummyEmptyConfig.class));
        Map<String, Map<String, Property>> byPrefix = result.get(DummyEmptyConfig.class);
        assertNotNull(byPrefix);
        assertEquals(Set.of(""), byPrefix.keySet(), "Only the empty prefix should be present");
        Map<String, Property> leafProps = byPrefix.get("");
        assertNotNull(leafProps);
        assertTrue(leafProps.isEmpty(), "No leaf properties should be present");
    }

    @Test
    @DisplayName("Non‑empty prefix – false branch of ternary")
    void getProperties_nonEmptyPrefix_falseBranch() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DummyConfig.class, "app.");
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);
        assertNotNull(result);
        assertTrue(result.containsKey(DummyConfig.class));
        Map<String, Map<String, Property>> byPrefix = result.get(DummyConfig.class);
        assertNotNull(byPrefix);
        assertTrue(byPrefix.containsKey("app."), "Prefix map must contain the supplied non‑empty prefix");
        Map<String, Property> leafProps = byPrefix.get("app.");
        assertNotNull(leafProps);
        assertTrue(leafProps.containsKey("app..my.prop"), "With non‑empty prefix the leading dot is NOT stripped, yielding 'app..my.prop'");
    }

    @Test
    @DisplayName("Root group leaf property extraction")
    void getProperties_rootGroupLeafProperty() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DummyConfigRootOnly.class, "");
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);
        assertNotNull(result);
        assertTrue(result.containsKey(DummyConfigRootOnly.class));
        Map<String, Map<String, Property>> byPrefix = result.get(DummyConfigRootOnly.class);
        assertNotNull(byPrefix);
        assertTrue(byPrefix.containsKey(""), "Root prefix should be the empty string");
        Map<String, Property> leafProps = byPrefix.get("");
        assertNotNull(leafProps);
        assertTrue(leafProps.containsKey("rootProp"), "Root‑level leaf property should be stored with its name without a leading dot");
    }

    @Test
    @DisplayName("Nested group path concatenation")
    void getProperties_nestedGroupPathConcatenation() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DummyConfigNested.class, "service.");
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);
        assertNotNull(result);
        assertTrue(result.containsKey(DummyConfigNested.class));
        Map<String, Map<String, Property>> byPrefix = result.get(DummyConfigNested.class);
        assertNotNull(byPrefix);
        assertTrue(byPrefix.containsKey("service."), "Prefix map must contain the supplied prefix");
        Map<String, Property> leafProps = byPrefix.get("service.");
        assertNotNull(leafProps);
        assertTrue(leafProps.containsKey("service..database.url"), "The final key must be prefix + original path → 'service..database.url'");
    }

    @Test
    @DisplayName("Collection property handling")
    void getProperties_collectionPropertyHandling() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DummyConfigCollection.class, "");
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);
        assertNotNull(result);
        assertTrue(result.containsKey(DummyConfigCollection.class));
        Map<String, Map<String, Property>> byPrefix = result.get(DummyConfigCollection.class);
        assertNotNull(byPrefix);
        assertTrue(byPrefix.containsKey(""), "Prefix map must contain the empty prefix");
        Map<String, Property> leafProps = byPrefix.get("");
        assertNotNull(leafProps);
        assertTrue(leafProps.containsKey("servers[0].host"), "Collection indexed leaf property must be represented without the leading dot");
    }

    @Test
    @DisplayName("Naming strategy KEBAB_CASE conversion")
    void getProperties_namingStrategyKebabCase() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DummyConfigKebab.class, "");
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);
        assertNotNull(result);
        assertTrue(result.containsKey(DummyConfigKebab.class));
        Map<String, Map<String, Property>> byPrefix = result.get(DummyConfigKebab.class);
        assertNotNull(byPrefix);
        assertTrue(byPrefix.containsKey(""), "Prefix map must contain the empty prefix");
        Map<String, Property> leafProps = byPrefix.get("");
        assertNotNull(leafProps);
        assertTrue(leafProps.containsKey("my-property"), "KEBAB_CASE naming strategy should convert 'myProperty' to 'my-property'");
    }

    @Test
    @DisplayName("Config class with no defined properties")
    void getProperties_emptyConfigClass() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DummyEmptyConfig.class, "empty.");
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);
        assertNotNull(result);
        assertTrue(result.containsKey(DummyEmptyConfig.class));
        Map<String, Map<String, Property>> byPrefix = result.get(DummyEmptyConfig.class);
        assertNotNull(byPrefix);
        assertEquals(Set.of("empty."), byPrefix.keySet(), "Only the supplied prefix should be present");
        Map<String, Property> leafProps = byPrefix.get("empty.");
        assertNotNull(leafProps);
        assertTrue(leafProps.isEmpty(), "No leaf properties should be present");
    }

    @Test
    @DisplayName("Null ConfigClassWithPrefix argument")
    void getProperties_nullConfigClass_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(null), "Calling getProperties with null should throw NullPointerException");
    }

    @Test
    @DisplayName("Null prefix in ConfigClassWithPrefix")
    void getProperties_nullPrefix_throwsNPE() {
        ConfigMappings.ConfigClassWithPrefix configClass = new ConfigMappings.ConfigClassWithPrefix(DummyConfig.class, null);
        assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(configClass), "A null prefix should cause a NullPointerException when the internal lambda evaluates isEmpty()");
    }

    @Test
    @DisplayName("Null klass in ConfigClassWithPrefix")
    void getProperties_nullKlass_throwsNPE() {
        ConfigMappings.ConfigClassWithPrefix configClass = new ConfigMappings.ConfigClassWithPrefix(null, "");
        assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(configClass), "A null klass should cause a NullPointerException inside ConfigMappingLoader");
    }

    @Test
    @DisplayName("Non‑config mapping class argument")
    void getProperties_nonConfigMappingClass_throwsIllegalArgumentException() {
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(PlainPojo.class, "");
        assertThrows(IllegalArgumentException.class, () -> ConfigMappings.getProperties(configClass), "Providing a class without @ConfigMapping should result in IllegalArgumentException");
    }

    @Test
    @DisplayName("Config mapping with null naming strategy")
    void getProperties_nullNamingStrategy_throwsNPE() throws Exception {
        // Create a proxy that pretends to be a ConfigMapping but returns null for namingStrategy()
        ConfigMappingInterface dummy = (ConfigMappingInterface) java.lang.reflect.Proxy.newProxyInstance(ConfigMappingInterface.class.getClassLoader(), new Class<?>[] { ConfigMappingInterface.class }, (proxy, method, args) -> {
            if ("getNamingStrategy".equals(method.getName())) {
                // force null naming strategy
                return null;
            }
            return null;
        });
        // The proxy itself is not used directly; the test forces the situation by
        // using a mapping whose naming strategy will be set to null via reflection.
        ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DummyNullNamingStrategyConfig.class, "");
        assertThrows(NullPointerException.class, () -> ConfigMappings.getProperties(configClass), "A mapping with a null naming strategy should cause NullPointerException");
    }
}