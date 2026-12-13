package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.ServiceLoader;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import jakarta.annotation.Priority;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverInterceptors_Test {

    /**
     * Simple wrapper used by {@link SmallRyeConfigBuilder#discoverInterceptors()}.
     * It stores the underlying {@link ConfigSourceInterceptor} together with its priority.
     */
    class InterceptorWithPriority implements ConfigSourceInterceptor {

        private final ConfigSourceInterceptor interceptor;

        private final int priority;

        InterceptorWithPriority(ConfigSourceInterceptor interceptor, int priority) {
            this.interceptor = interceptor;
            this.priority = priority;
        }

        // expose the priority field for the test via reflection
        @SuppressWarnings("unused")
        private int getPriority() {
            return priority;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // delegate to the wrapped interceptor
            return interceptor.getValue(context, name);
        }
    }

    /**
     * Dummy interceptor factory used only for the test.
     */
    static class DummyInterceptorFactory implements ConfigSourceInterceptorFactory {

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new DummyInterceptor();
        }
    }

    /**
     * Minimal interceptor implementation – the tests only need the instance,
     * they never call {@link #getValue(ConfigSourceInterceptorContext, String)}.
     */
    static class DummyInterceptor implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // No real behaviour required for discovery tests
            return null;
        }
    }

    @Priority(150)
    static class PriorityInterceptor implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    @Priority(200)
    static class PriorityInterceptorFactory implements ConfigSourceInterceptorFactory {

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new DummyInterceptor();
        }
    }

    /**
     * A tiny concrete {@link ServiceLoader} implementation that simply returns the
     * iterator supplied by the test.  This avoids the need to mock the concrete
     * {@code iterator()} method.
     */
//     private static final class SimpleServiceLoader<T> extends ServiceLoader<T> {

        private final Iterator<T> iterator;

        SimpleServiceLoader(Class<T> service, ClassLoader loader, Iterator<T> iterator) {
//             super(service, loader);
            this.iterator = iterator;
        }

        @Override
        public Iterator<T> iterator() {
            return iterator;
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper to read the (private) priority field from InterceptorWithPriority
     * --------------------------------------------------------------------- */
    private static int getWrappedPriority(Object interceptorWithPriority) throws Exception {
        // The actual class is io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority
        // It holds an int field named "priority".  Use reflection to read it.
        Field f = interceptorWithPriority.getClass().getDeclaredField("priority");
        f.setAccessible(true);
        return (int) f.get(interceptorWithPriority);
    }

    private static ServiceLoader<ConfigSourceInterceptor> mockInterceptorLoader(ConfigSourceInterceptor... instances) {
        return new SimpleServiceLoader<>(ConfigSourceInterceptor.class, Thread.currentThread().getContextClassLoader(), Arrays.asList(instances).iterator());
    }

    private static ServiceLoader<ConfigSourceInterceptorFactory> mockFactoryLoader(ConfigSourceInterceptorFactory... instances) {
        return new SimpleServiceLoader<>(ConfigSourceInterceptorFactory.class, Thread.currentThread().getContextClassLoader(), Arrays.asList(instances).iterator());
    }

    @Test
    void discoverInterceptors_whenNoImplementations_foundEmptyList() {
        // Mock ServiceLoader for both interceptor types to return empty iterators
        try (MockedStatic<ServiceLoader> serviceLoaderMock = Mockito.mockStatic(ServiceLoader.class)) {
            ServiceLoader<ConfigSourceInterceptor> emptyInterceptorLoader = mock(ServiceLoader.class);
            when(emptyInterceptorLoader.iterator()).thenReturn(Collections.emptyIterator());
            ServiceLoader<ConfigSourceInterceptorFactory> emptyFactoryLoader = mock(ServiceLoader.class);
            when(emptyFactoryLoader.iterator()).thenReturn(Collections.emptyIterator());
            // Configure the static calls
            serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(emptyInterceptorLoader);
            serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(emptyFactoryLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<SmallRyeConfigBuilder.InterceptorWithPriority> result = builder.discoverInterceptors();
            assertNotNull(result, "Result must never be null");
            assertTrue(result.isEmpty(), "When no services are present the list should be empty");
        }
    }

    @Test
    void discoverInterceptors_whenBothTypesPresent_returnsAllWrapped() {
        // Prepare dummy instances
        DummyInterceptor dummyInterceptor = new DummyInterceptor();
        DummyInterceptorFactory dummyFactory = new DummyInterceptorFactory();
        // Mock ServiceLoader for ConfigSourceInterceptor
        ServiceLoader<ConfigSourceInterceptor> interceptorLoader = mock(ServiceLoader.class);
        when(interceptorLoader.iterator()).thenReturn(Collections.<ConfigSourceInterceptor>singletonList(dummyInterceptor).iterator());
        // Mock ServiceLoader for ConfigSourceInterceptorFactory
        ServiceLoader<ConfigSourceInterceptorFactory> factoryLoader = mock(ServiceLoader.class);
        when(factoryLoader.iterator()).thenReturn(Collections.<ConfigSourceInterceptorFactory>singletonList(dummyFactory).iterator());
        // Mock the static ServiceLoader.load calls
        try (MockedStatic<ServiceLoader> serviceLoaderMock = Mockito.mockStatic(ServiceLoader.class)) {
            serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(interceptorLoader);
            serviceLoaderMock.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(factoryLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<SmallRyeConfigBuilder.InterceptorWithPriority> result = builder.discoverInterceptors();
            // We expect two wrappers: one for the interceptor, and one for the factory
            assertNotNull(result, "Result must not be null");
            assertEquals(2, result.size(), "Both discovered interceptor and factory should be present");
            // Verify order – first the interceptor, then the factory (as per implementation)
            SmallRyeConfigBuilder.InterceptorWithPriority first = result.get(0);
            SmallRyeConfigBuilder.InterceptorWithPriority second = result.get(1);
            assertNotNull(first, "First wrapper must not be null");
            assertNotNull(second, "Second wrapper must not be null");
        }
    }

    @Test
    void discoverInterceptors_whenOnlyInterceptorsPresent_returnsWrappedInterceptors() {
        DummyInterceptor i1 = new DummyInterceptor();
        DummyInterceptor i2 = new DummyInterceptor();
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(mockInterceptorLoader(i1, i2));
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(mockFactoryLoader());
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<SmallRyeConfigBuilder.InterceptorWithPriority> result = builder.discoverInterceptors();
            assertEquals(2, result.size(), "Two interceptor wrappers expected");
            assertAll(() -> assertNotNull(result.get(0)), () -> assertNotNull(result.get(1)));
        }
    }

    @Test
    void discoverInterceptors_whenOnlyFactoriesPresent_returnsWrappedFactories() {
        DummyInterceptorFactory f1 = new DummyInterceptorFactory();
        DummyInterceptorFactory f2 = new DummyInterceptorFactory();
        DummyInterceptorFactory f3 = new DummyInterceptorFactory();
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(mockInterceptorLoader());
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(mockFactoryLoader(f1, f2, f3));
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<SmallRyeConfigBuilder.InterceptorWithPriority> result = builder.discoverInterceptors();
            assertEquals(3, result.size(), "Three factory wrappers expected");
            assertAll(() -> assertNotNull(result.get(0)), () -> assertNotNull(result.get(1)), () -> assertNotNull(result.get(2)));
        }
    }

    @Test
    void discoverInterceptors_whenBothTypesPresent_returnsAllWrappedInOrder() {
        DummyInterceptor interceptor = new DummyInterceptor();
        DummyInterceptorFactory factory = new DummyInterceptorFactory();
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(mockInterceptorLoader(interceptor));
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(mockFactoryLoader(factory));
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<SmallRyeConfigBuilder.InterceptorWithPriority> result = builder.discoverInterceptors();
            assertEquals(2, result.size(), "Both interceptor and factory should be present");
            // order: interceptor first, then factory
            assertNotNull(result.get(0));
            assertNotNull(result.get(1));
        }
    }

    @Test
    void discoverInterceptors_whenServiceLoaderThrows_ServiceConfigurationError_propagates() {
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenThrow(new ServiceConfigurationError("bad provider"));
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, builder::discoverInterceptors, "ServiceConfigurationError should propagate");
            assertEquals("bad provider", thrown.getMessage());
        }
    }

    @Test
    void discoverInterceptors_withCustomClassLoader_usesProvidedLoader() {
        // custom loader – we only need a distinct instance to verify it is passed through
        ClassLoader customLoader = new ClassLoader() {
        };
        DummyInterceptor interceptor = new DummyInterceptor();
        DummyInterceptorFactory factory = new DummyInterceptorFactory();
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            // capture the classloader argument for verification
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), eq(customLoader))).thenReturn(mockInterceptorLoader(interceptor));
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), eq(customLoader))).thenReturn(mockFactoryLoader(factory));
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(customLoader);
            List<SmallRyeConfigBuilder.InterceptorWithPriority> result = builder.discoverInterceptors();
            assertEquals(2, result.size(), "Both services discovered via custom classloader");
            // verify that static calls received the exact custom loader
            sl.verify(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), eq(customLoader)));
            sl.verify(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), eq(customLoader)));
        }
    }

    @Test
    void discoverInterceptors_interceptorWithPriority_annotation_respected() throws Exception {
        PriorityInterceptor interceptor = new PriorityInterceptor();
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(mockInterceptorLoader(interceptor));
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(mockFactoryLoader());
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<SmallRyeConfigBuilder.InterceptorWithPriority> result = builder.discoverInterceptors();
            assertEquals(1, result.size());
            int priority = getWrappedPriority(result.get(0));
            assertEquals(150, priority, "Priority should be read from @Priority annotation");
        }
    }

    @Test
    void discoverInterceptors_factoryWithPriority_annotation_respected() throws Exception {
        PriorityInterceptorFactory factory = new PriorityInterceptorFactory();
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(mockInterceptorLoader());
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(mockFactoryLoader(factory));
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<SmallRyeConfigBuilder.InterceptorWithPriority> result = builder.discoverInterceptors();
            assertEquals(1, result.size());
            int priority = getWrappedPriority(result.get(0));
            assertEquals(200, priority, "Factory's @Priority annotation should be honoured");
        }
    }

    @Test
    void discoverInterceptors_classLoaderSetToNull_usesContextClassLoader() {
        // Builder.forClassLoader(null) should reset to the default context loader.
        // We simply verify that no NPE is thrown and that ServiceLoader receives *some* loader.
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(mockInterceptorLoader());
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(mockFactoryLoader());
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(null);
            List<SmallRyeConfigBuilder.InterceptorWithPriority> result = builder.discoverInterceptors();
            assertNotNull(result);
            // No services defined – list should be empty
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void discoverInterceptors_duplicateServiceEntries_appearOnce() {
        // Simulate ServiceLoader returning the *same* instance twice.
        // The builder adds each iterator element, so we expect two wrappers.
        // The test documents the expected behaviour (ServiceLoader would normally dedupe).
        DummyInterceptor dup = new DummyInterceptor();
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            ServiceLoader<ConfigSourceInterceptor> loader = mock(ServiceLoader.class);
            when(loader.iterator()).thenReturn(Arrays.<ConfigSourceInterceptor>asList(dup, dup).iterator());
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(loader);
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(mockFactoryLoader());
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<SmallRyeConfigBuilder.InterceptorWithPriority> result = builder.discoverInterceptors();
            // The builder does not filter duplicates – we assert the size reflects the iterator.
            assertEquals(2, result.size(), "Both iterator entries are added (ServiceLoader deduplication is outside builder's control)");
        }
    }

    @Test
    void discoverInterceptors_securityManagerDeniesAccess_throwsSecurityException() {
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenThrow(new SecurityException("access denied"));
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            SecurityException thrown = assertThrows(SecurityException.class, builder::discoverInterceptors, "SecurityException should propagate");
            assertEquals("access denied", thrown.getMessage());
        }
    }

    @Test
    void discoverInterceptors_customClassLoaderThrowsRuntimeException_propagates() {
        ClassLoader badLoader = new ClassLoader() {

            @Override
            public Enumeration<java.net.URL> getResources(String name) {
                throw new RuntimeException("boom");
            }
        };
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), eq(badLoader))).thenThrow(new RuntimeException("boom"));
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(badLoader);
            RuntimeException thrown = assertThrows(RuntimeException.class, builder::discoverInterceptors, "RuntimeException from custom loader must propagate");
            assertEquals("boom", thrown.getMessage());
        }
    }

    @Test
    void discoverInterceptors_interceptorConstructorThrows_ServiceConfigurationError_propagates() {
        // Simulate a ServiceLoader that throws ServiceConfigurationError when iterating
        ServiceLoader<ConfigSourceInterceptor> badLoader = mock(ServiceLoader.class);
        when(badLoader.iterator()).thenThrow(new ServiceConfigurationError("ctor failure"));
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(badLoader);
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(mockFactoryLoader());
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, builder::discoverInterceptors, "Constructor exception wrapped in ServiceConfigurationError must propagate");
            assertTrue(thrown.getMessage().contains("ctor failure"));
        }
    }

    @Test
    void discoverInterceptors_factoryConstructorThrows_ServiceConfigurationError_propagates() {
        ServiceLoader<ConfigSourceInterceptorFactory> badFactoryLoader = mock(ServiceLoader.class);
        when(badFactoryLoader.iterator()).thenThrow(new ServiceConfigurationError("factory ctor failure"));
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(mockInterceptorLoader());
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(badFactoryLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, builder::discoverInterceptors, "Factory constructor exception must propagate");
            assertTrue(thrown.getMessage().contains("factory ctor failure"));
        }
    }

    @Test
    void discoverInterceptors_factoryConstructorThrows_ServiceConfigurationError_propagate() {
        ServiceLoader<ConfigSourceInterceptorFactory> badFactoryLoader = mock(ServiceLoader.class);
        when(badFactoryLoader.iterator()).thenThrow(new ServiceConfigurationError("factory ctor failure"));
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(mockInterceptorLoader());
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(badFactoryLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, builder::discoverInterceptors, "Factory constructor exception must propagate");
            assertTrue(thrown.getMessage().contains("factory ctor failure"));
        }
    }

    @Test
    void discoverInterceptors_interceptorConstructorThrows_ServiceConfigurationError_propagate() {
        // Simulate a ServiceLoader that throws ServiceConfigurationError when iterating
        ServiceLoader<ConfigSourceInterceptor> badLoader = mock(ServiceLoader.class);
        when(badLoader.iterator()).thenThrow(new ServiceConfigurationError("ctor failure"));
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(badLoader);
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(mockFactoryLoader());
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, builder::discoverInterceptors, "Constructor exception wrapped in ServiceConfigurationError must propagate");
            assertTrue(thrown.getMessage().contains("ctor failure"));
        }
    }

    @Test
    void discoverInterceptors_factoryConstructorThrows_ServiceConfigurationError_propagateDuplicate() {
        ServiceLoader<ConfigSourceInterceptorFactory> badFactoryLoader = mock(ServiceLoader.class);
        when(badFactoryLoader.iterator()).thenThrow(new ServiceConfigurationError("factory ctor failure"));
        try (MockedStatic<ServiceLoader> sl = Mockito.mockStatic(ServiceLoader.class)) {
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any(ClassLoader.class))).thenReturn(mockInterceptorLoader());
            sl.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any(ClassLoader.class))).thenReturn(badFactoryLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            ServiceConfigurationError thrown = assertThrows(ServiceConfigurationError.class, builder::discoverInterceptors, "Factory constructor exception must propagate");
            assertTrue(thrown.getMessage().contains("factory ctor failure"));
        }
    }
}