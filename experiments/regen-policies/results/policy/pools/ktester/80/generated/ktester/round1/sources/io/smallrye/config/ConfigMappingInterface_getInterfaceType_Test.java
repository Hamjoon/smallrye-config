package io.smallrye.config;

import static org.mockito.Mockito.mock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getInterfaceType_Test {

    @ConfigMapping(prefix = "inner")
    static interface InnerConfig {

        String inner();
    }

    @ConfigMapping(prefix = "inner")
//     static interface InnerConfig {

        String inner();
    }

    // Top‑level static interface (different from Outer.InnerConfig)
    @ConfigMapping(prefix = "inner")
//     static interface InnerConfig {

        String inner();
    }

    // ----------------------------------------------------------------------
    @ConfigMapping(prefix = "inner")
//     static interface InnerConfig {

        String inner();
    }

    @ConfigMapping(prefix = "inner")
//     static interface InnerConfig {

        String inner();
    }

    @ConfigMapping(prefix = "inner")
//     static interface InnerConfig {

        String inner();
    }

    @ConfigMapping(prefix = "sample")
    interface SampleConfig {

        String value();
    }

    @ConfigMapping(prefix = "parent")
    interface ParentConfig {

        String parentValue();
    }

    @ConfigMapping(prefix = "child")
    interface ChildConfig extends ParentConfig {

        String childValue();
    }

    @ConfigMapping(prefix = "props")
    interface WithPropertiesConfig {

        String prop();
    }

    // Simple config for caching tests
    @ConfigMapping(prefix = "simple")
    interface SimpleConfig {

        String hello();
    }

    // Nested inheritance example
    @ConfigMapping(prefix = "base")
    interface BaseConfig {

        String base();
    }

    @ConfigMapping(prefix = "nested")
    interface NestedConfig extends BaseConfig {

        String nested();
    }

    // Multiple inheritance example
    @ConfigMapping(prefix = "a")
    interface ConfigA {

        String a();
    }

    @ConfigMapping(prefix = "b")
    interface ConfigB {

        String b();
    }

    @ConfigMapping(prefix = "multi")
    interface MultiConfig extends ConfigA, ConfigB {

        String multi();
    }

    // Generic inheritance example
    @ConfigMapping(prefix = "generic")
    interface GenericConfig<T> {

        T get();
    }

    @ConfigMapping(prefix = "childgeneric")
    interface ChildGenericConfig<T> extends GenericConfig<T> {

        T childGet();
    }

    // Naming strategy annotation example
    @ConfigMapping(prefix = "annotated", namingStrategy = ConfigMapping.NamingStrategy.SNAKE_CASE)
    interface AnnotatedConfig {

        String someValue();
    }

    // Outer class with a static nested configuration interface
    static class Outer {

        @ConfigMapping(prefix = "inner")
        static interface InnerConfig {

            String inner();
        }
    }

    @ConfigMapping(prefix = "inner")
//     static interface InnerConfig {

        String inner();
    }

    @ConfigMapping(prefix = "inner")
//     static interface InnerConfig {

        String inner();
    }

    /**
     * Simple sanity check – the interface type supplied to the constructor must be
     * returned unchanged by {@code getInterfaceType()}.
     */
    @Test
    void getInterfaceType_returnsProvidedClass() {
        // given
        Class<?> iface = SampleConfig.class;
        ConfigMappingInterface[] emptySuper = ConfigMappingInterface.NO_TYPES;
        ConfigMappingInterface.Property[] emptyProps = ConfigMappingInterface.NO_PROPERTIES;
        // when
        ConfigMappingInterface mapping = new ConfigMappingInterface(iface, emptySuper, emptyProps);
        // then
        assertSame(iface, mapping.getInterfaceType(), "getInterfaceType() should return the exact class supplied to the constructor");
    }

    /**
     * Verify that the presence of super‑type metadata does not affect the value
     * returned by {@code getInterfaceType()}.
     */
    @Test
    void getInterfaceType_ignoresSuperTypes() {
        // given: a parent interface and its ConfigMappingInterface representation
        ConfigMappingInterface parent = new ConfigMappingInterface(ParentConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // child configuration interface that declares the parent as a super‑type
        ConfigMappingInterface[] superTypes = new ConfigMappingInterface[] { parent };
        ConfigMappingInterface.Property[] emptyProps = ConfigMappingInterface.NO_PROPERTIES;
        ConfigMappingInterface child = new ConfigMappingInterface(ChildConfig.class, superTypes, emptyProps);
        // when / then
        assertEquals(ChildConfig.class, child.getInterfaceType(), "Child mapping should return its own interface type, not that of its super‑type");
    }

    /**
     * Verify that the presence of property metadata does not affect the value
     * returned by {@code getInterfaceType()}.
     */
    @Test
    void getInterfaceType_ignoresProperties() {
        // given: a mock property (the concrete type of Property is not relevant for this test)
        ConfigMappingInterface.Property mockProperty = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property[] properties = new ConfigMappingInterface.Property[] { mockProperty };
        ConfigMappingInterface mapping = new ConfigMappingInterface(WithPropertiesConfig.class, ConfigMappingInterface.NO_TYPES, properties);
        // when / then
        assertEquals(WithPropertiesConfig.class, mapping.getInterfaceType(), "Mapping should return the interface type irrespective of the supplied properties");
    }

    @Test
    void getConfigurationInterface_cachingSameInstance_SimpleConfig() {
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertSame(first, second, "Repeated calls for the same interface must return the cached instance");
        assertSame(SimpleConfig.class, first.getInterfaceType(), "The cached instance must still expose the original interface class");
    }

    @Test
    void getConfigurationInterface_cachingSameInstance_NestedConfig() {
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(NestedConfig.class);
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(NestedConfig.class);
        assertSame(first, second, "Repeated calls for NestedConfig must return the cached instance");
        assertSame(NestedConfig.class, first.getInterfaceType(), "Cached instance must return the correct interface type for NestedConfig");
    }

    @Test
    void getInterfaceType_multipleInheritance() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(MultiConfig.class);
        assertSame(MultiConfig.class, mapping.getInterfaceType(), "Interface type must be the concrete class even when multiple super‑interfaces are present");
    }

    @Test
    void getInterfaceType_genericInheritance() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(ChildGenericConfig.class);
        assertSame(ChildGenericConfig.class, mapping.getInterfaceType(), "Raw interface class must be returned even for generic inheritance hierarchies");
    }

    @Test
    void getInterfaceType_namingStrategyAnnotationIgnored() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(AnnotatedConfig.class);
        assertSame(AnnotatedConfig.class, mapping.getInterfaceType(), "Naming strategy annotation must not alter the returned interface type");
    }

    @Test
    void getConfigurationInterface_concurrentAccessReturnsSameInstance() throws InterruptedException, ExecutionException {
        int threads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Callable<ConfigMappingInterface>> tasks = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            tasks.add(() -> ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class));
        }
        List<Future<ConfigMappingInterface>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        ConfigMappingInterface first = futures.get(0).get();
        for (Future<ConfigMappingInterface> f : futures) {
            assertSame(first, f.get(), "All concurrent calls must receive the same cached ConfigMappingInterface instance");
        }
        assertSame(SimpleConfig.class, first.getInterfaceType(), "The shared instance must still expose the original interface class");
    }

    @Test
    void getInterfaceType_nestedStaticInterface() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(Outer.InnerConfig.class);
        assertSame(Outer.InnerConfig.class, mapping.getInterfaceType(), "Nested static interface must be returned exactly as supplied");
    }

    @Test
    void getInterfaceType_identityVerification() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(GenericConfig.class);
        Class<?> iface = mapping.getInterfaceType();
        assertTrue(iface == GenericConfig.class, "The Class object returned must be the same reference as the one supplied");
    }
}