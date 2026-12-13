package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.Arrays;
// import org.eclipse.microprofile.config.inject.ConfigMapping;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_getConfigMapping_Test {

    interface ChildA {

        String valueA();
    }

    interface ChildB {

        String valueB();
    }

//     interface ChildA {

        String valueA();
    }

//     interface ChildB {

        String valueB();
    }

//     interface ChildA {

        String valueA();
    }

//     interface ChildB {

        String valueB();
    }

//     interface ChildA {

        String valueA();
    }

//     interface ChildB {

        String valueB();
    }

//     interface ChildA {

        String valueA();
    }

//     interface ChildB {

        String valueB();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "simple")
    interface SimpleConfig {

        String host();

        int port();
    }

    /* ---------------------------------------------------------------------- */
    interface NotAConfigMapping {

        String foo();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "parent")
    interface ParentConfig {

        String name();

        ChildA childA();

        ChildB childB();

        interface ChildA {

            String valueA();
        }

        interface ChildB {

            String valueB();
        }
    }

//     interface ChildA {

        String valueA();
    }

//     interface ChildB {

        String valueB();
    }

//     interface ChildA {

        String valueA();
    }

//     interface ChildB {

        String valueB();
    }

    /* ---------------------------------------------------------------------- */
    interface NoConfigProperties {

        String something();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "")
    interface EmptyPrefixConfig {

        String any();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "parent")
    interface ParentWithProp {

        String parentProp();
    }

    @ConfigMapping(prefix = "child")
    interface ChildConfig extends ParentWithProp {

        String childProp();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "bad")
    interface UnsupportedReturnTypeConfig {

        java.util.Date date();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "default")
    interface DefaultMethodConfig {

        String name();

        default String defaultGreeting() {
            return "hello";
        }
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "fail")
    interface FailingClassLoadConfig {

        String whatever();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "param")
    interface MethodWithParametersConfig {

        String greet(String name);
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "void")
    interface VoidReturnConfig {

        void doSomething();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "dup")
    interface DuplicateKeyConfig {

        @ConfigProperty(name = "same")
        String first();

        @ConfigProperty(name = "same")
        String second();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "generic")
    interface GenericConfig<T> {

        T value();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "super")
    interface SuperConfig {

        String superProp();
    }

    interface ChildWithoutAnnotationConfig extends SuperConfig {

        String childProp();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "duration")
    interface DurationConfig {

        Duration timeout();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "opt")
    interface OptionalStringConfig {

        Optional<String> maybe();
    }

    /* ---------------------------------------------------------------------- */
    @ConfigMapping(prefix = "static")
    interface StaticMethodConfig {

        String name();

        static String staticHelper() {
            return "static";
        }
    }

    /**
     * Verify that a simple {@code @ConfigMapping} interface is correctly turned into a
     * {@link ConfigMappingInterface} instance.
     */
//     @Test
//     void getConfigMapping_simpleInterface() {
//         ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(SimpleConfig.class);
//         assertNotNull(mapping, "ConfigMappingInterface should not be null for a valid @ConfigMapping");
//         assertEquals(SimpleConfig.class, mapping.getInterfaceType(), "Returned ConfigMappingInterface must reference the original interface type");
//         List<String> propertyNames = Arrays.stream(mapping.getProperties()).map(p -> p.name()).collect(Collectors.toList());
//         assertTrue(propertyNames.contains("host"), "Property 'host' should be present");
//         assertTrue(propertyNames.contains("port"), "Property 'port' should be present");
//         assertEquals(2, propertyNames.size(), "Exactly two properties are expected");
//     }

    /**
     * Verify that calling {@code getConfigMapping} with a type that is not annotated with
     * {@code @ConfigMapping} returns {@code null}.
     */
    @Test
    void getConfigMapping_nonConfigMapping_returnsNull() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(NotAConfigMapping.class);
        assertNull(mapping, "Mapping should be null for a type that is not a @ConfigMapping");
    }

    /**
     * Verify that nested configuration mappings are correctly discovered.
     */
    @Test
    void getConfigMapping_withNestedMappings() {
        ConfigMappingInterface root = ConfigMappingLoader.getConfigMapping(ParentConfig.class);
        assertNotNull(root, "Root mapping must not be null");
        List<ConfigMappingInterface> nested = root.getNested();
        assertEquals(2, nested.size(), "Exactly two nested mappings are expected");
        List<Class<?>> nestedTypes = nested.stream().map(ConfigMappingInterface::getInterfaceType).collect(Collectors.toList());
        assertTrue(nestedTypes.contains(ParentConfig.ChildA.class), "ChildA should be discovered as nested");
        assertTrue(nestedTypes.contains(ParentConfig.ChildB.class), "ChildB should be discovered as nested");
    }

    /**
     * 1. Null argument handling
     */
    @Test
    void getConfigMapping_nullArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMapping(null), "Passing null should result in NullPointerException");
    }

    /**
     * 2. Non‑interface type
     */
    @Test
    void getConfigMapping_nonInterface_throwsIAE() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(String.class));
        assertTrue(ex.getMessage().toLowerCase().contains("must be an interface"), "Exception message should mention that the type must be an interface");
    }

    /**
     * 3. Interface without @ConfigProperties (i.e. without @ConfigMapping)
     */
    @Test
    void getConfigMapping_missingAnnotation_throwsIAE() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(NoConfigProperties.class));
        assertTrue(ex.getMessage().contains("@ConfigProperties") || ex.getMessage().contains("@ConfigMapping"), "Exception message should mention missing @ConfigProperties/@ConfigMapping");
    }

    /**
     * 4. Interface with @ConfigProperties but empty prefix
     */
    @Test
    void getConfigMapping_emptyPrefix_returnsNonNull() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(EmptyPrefixConfig.class);
        assertNotNull(mapping, "Mapping should be non‑null even when prefix is empty");
    }

    /**
     * 5. Valid config mapping – simple properties (already covered, but kept for completeness)
     */
//     @Test
//     void getConfigMapping_validSimpleConfig_returnsNonNull() {
//         ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(SimpleConfig.class);
//         assertNotNull(mapping, "Valid simple config mapping must not be null");
//         // The loader returns a proxy that implements the interface; we obtain it via a cast.
//         SimpleConfig proxy = (SimpleConfig) mapping.getConfiguration(SimpleConfig.class);
//         assertNotNull(proxy, "Proxy instance should be obtainable");
//     }

    /**
     * 6. Valid config mapping – inheritance hierarchy
     */
//     @Test
//     void getConfigMapping_inheritanceHierarchy_mergesProperties() {
//         ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(ChildConfig.class);
//         assertNotNull(mapping, "Mapping for inheriting interface must not be null");
//         List<String> propertyNames = Arrays.stream(mapping.getProperties()).map(p -> p.name()).collect(Collectors.toList());
//         assertTrue(propertyNames.contains("parentProp"));
//         assertTrue(propertyNames.contains("childProp"));
//     }

    /**
     * 7. Interface with unsupported return type
     */
    @Test
    void getConfigMapping_unsupportedReturnType_throwsIAE() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(UnsupportedReturnTypeConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("unsupported return type"), "Message must mention unsupported return type");
    }

    /**
     * 8. Interface with default method – default methods are ignored
     */
//     @Test
//     void getConfigMapping_defaultMethod_ignoresAndReturnsMapping() {
//         ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(DefaultMethodConfig.class);
//         assertNotNull(mapping, "Mapping should be created even if interface contains default methods");
//         assertFalse(Arrays.stream(mapping.getProperties()).anyMatch(p -> p.name().equals("defaultGreeting")), "Default methods must not be treated as configuration properties");
//     }

    /**
     * 9. Interface causing class‑loading failure – expect UndeclaredThrowableException
     */
    @Test
    void getConfigMapping_classLoadingFailure_throwsUndeclaredThrowable() {
        UndeclaredThrowableException ex = assertThrows(UndeclaredThrowableException.class, () -> ConfigMappingLoader.getConfigMapping(FailingClassLoadConfig.class));
        assertTrue(ex.getCause() instanceof ClassNotFoundException, "Cause should be a ClassNotFoundException");
    }

    /**
     * 10. Caching behavior – repeated calls return the same instance
     */
    @Test
    void getConfigMapping_caching_returnsSameInstance() {
        ConfigMappingInterface first = ConfigMappingLoader.getConfigMapping(SimpleConfig.class);
        ConfigMappingInterface second = ConfigMappingLoader.getConfigMapping(SimpleConfig.class);
        assertSame(first, second, "Subsequent calls for the same type must return the cached instance");
    }

    /**
     * 11. Method with parameters – illegal
     */
    @Test
    void getConfigMapping_methodWithParameters_throwsIAE() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(MethodWithParametersConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("must be a no‑arg method"), "Exception message must mention no‑arg requirement");
    }

    /**
     * 12. Method returning void – illegal
     */
    @Test
    void getConfigMapping_voidReturn_throwsIAE() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(VoidReturnConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("void return type"), "Exception message must mention void return type");
    }

    /**
     * 13. Duplicate property name – illegal
     */
    @Test
    void getConfigMapping_duplicateKey_throwsIAE() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(DuplicateKeyConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("duplicate"), "Exception message must contain the word 'duplicate'");
    }

    /**
     * 14. Interface with generic type parameter – illegal
     */
    @Test
    void getConfigMapping_genericInterface_throwsIAE() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(GenericConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("generic"), "Exception message must mention generic type parameters");
    }

    /**
     * 15. Interface inheriting @ConfigProperties from superinterface – illegal
     */
    @Test
    void getConfigMapping_inheritedAnnotation_throwsIAE() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(ChildWithoutAnnotationConfig.class));
        assertTrue(ex.getMessage().contains("@ConfigProperties") || ex.getMessage().contains("@ConfigMapping"), "Exception message must mention missing @ConfigProperties/@ConfigMapping on the concrete interface");
    }

    /**
     * 16. Supported java.time.Duration return type
     */
//     @Test
//     void getConfigMapping_durationReturn_supported() {
//         ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(DurationConfig.class);
//         assertNotNull(mapping, "Mapping for Duration return type must be created");
//         assertTrue(Arrays.stream(mapping.getProperties()).anyMatch(p -> p.name().equals("timeout")), "Property 'timeout' should be present");
//     }

    /**
     * 17. Supported java.util.Optional return type
     */
//     @Test
//     void getConfigMapping_optionalReturn_supported() {
//         ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(OptionalStringConfig.class);
//         assertNotNull(mapping, "Mapping for Optional<String> must be created");
//         assertTrue(Arrays.stream(mapping.getProperties()).anyMatch(p -> p.name().equals("maybe")), "Property 'maybe' should be present");
//     }

    /**
     * 18. Concurrent access – caching consistency
     */
    @Test
    void getConfigMapping_concurrentCalls_returnSameInstance() throws ExecutionException, InterruptedException {
        var executor = Executors.newFixedThreadPool(2);
        try {
            CompletableFuture<ConfigMappingInterface> f1 = CompletableFuture.supplyAsync(() -> ConfigMappingLoader.getConfigMapping(SimpleConfig.class), executor);
            CompletableFuture<ConfigMappingInterface> f2 = CompletableFuture.supplyAsync(() -> ConfigMappingLoader.getConfigMapping(SimpleConfig.class), executor);
            ConfigMappingInterface i1 = f1.get();
            ConfigMappingInterface i2 = f2.get();
            assertSame(i1, i2, "Both threads must receive the same cached ConfigMappingInterface instance");
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * 19. Static method in config interface – illegal
     */
    @Test
    void getConfigMapping_staticMethod_throwsIAE() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(StaticMethodConfig.class));
        assertTrue(ex.getMessage().toLowerCase().contains("static method"), "Exception message must mention static methods");
    }
}