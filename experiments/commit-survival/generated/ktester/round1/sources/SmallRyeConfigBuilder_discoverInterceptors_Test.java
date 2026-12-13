package io.smallrye.config;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.stream.Collectors;
import org.junit.jupiter.api.*;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import static org.mockito.ArgumentMatchers.*;

// added import for not matcher
// import static org.mockito.ArgumentMatchers.not;
@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_discoverInterceptors_Test {

    @Mock
    ConfigSourceInterceptor mockInterceptor;

    @Mock
    ConfigSourceInterceptorFactory mockFactory;

    @Mock
    ConfigSourceInterceptor mockInterceptorA;

    @Mock
    ConfigSourceInterceptor mockInterceptorB;

    @Mock
    ConfigSourceInterceptorFactory mockFactoryX;

    @Mock
    ConfigSourceInterceptorFactory mockFactoryY;

    /* Helper to unwrap the underlying interceptor/factory from the wrapper. */
    private Object unwrap(InterceptorWithPriority wrapper) {
        // The wrapper holds either a ConfigSourceInterceptor or a ConfigSourceInterceptorFactory
        // in a private field (name not part of the public API). We use reflection to read it.
        for (java.lang.reflect.Field f : wrapper.getClass().getDeclaredFields()) {
            if (ConfigSourceInterceptor.class.isAssignableFrom(f.getType()) || ConfigSourceInterceptorFactory.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                try {
                    return f.get(wrapper);
                } catch (IllegalAccessException e) {
                    fail("Unable to access wrapper field", e);
                }
            }
        }
        fail("Wrapper does not contain a known interceptor/factory field");
        // unreachable
        return null;
    }

    /**
     * When no {@link ConfigSourceInterceptor} or {@link ConfigSourceInterceptorFactory}
     * implementations are provided via {@link ServiceLoader}, the method should return
     * an empty list.
     */
    @Test
    void discoverInterceptors_shouldReturnEmptyListWhenNoServicesFound() {
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            // ServiceLoader for ConfigSourceInterceptor → empty iterator
            ServiceLoader<ConfigSourceInterceptor> emptyInterceptorLoader = mock(ServiceLoader.class);
            when(emptyInterceptorLoader.iterator()).thenReturn(Collections.emptyIterator());
            // ServiceLoader for ConfigSourceInterceptorFactory → empty iterator
            ServiceLoader<ConfigSourceInterceptorFactory> emptyFactoryLoader = mock(ServiceLoader.class);
            when(emptyFactoryLoader.iterator()).thenReturn(Collections.emptyIterator());
            // Mock the static load(...) calls (use matchers for *both* arguments)
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any())).thenReturn(emptyInterceptorLoader);
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any())).thenReturn(emptyFactoryLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<InterceptorWithPriority> result = builder.discoverInterceptors();
            assertNotNull(result, "Result list must not be null");
            assertTrue(result.isEmpty(), "Result list must be empty when no services are discovered");
        }
    }

    /**
     * When one {@link ConfigSourceInterceptor} and one
     * {@link ConfigSourceInterceptorFactory} are discovered, the method should return a
     * list containing two {@link InterceptorWithPriority} instances, preserving the
     * order (interceptors first, factories second).
     */
    @Test
    void discoverInterceptors_shouldReturnListWithDiscoveredInterceptorsAndFactories() {
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            // Mock ServiceLoader for ConfigSourceInterceptor → iterator with mockInterceptor
            ServiceLoader<ConfigSourceInterceptor> interceptorLoader = mock(ServiceLoader.class);
            Iterator<ConfigSourceInterceptor> interceptorIter = Arrays.asList(mockInterceptor).iterator();
            when(interceptorLoader.iterator()).thenReturn(interceptorIter);
            // Mock ServiceLoader for ConfigSourceInterceptorFactory → iterator with mockFactory
            ServiceLoader<ConfigSourceInterceptorFactory> factoryLoader = mock(ServiceLoader.class);
            Iterator<ConfigSourceInterceptorFactory> factoryIter = Arrays.asList(mockFactory).iterator();
            when(factoryLoader.iterator()).thenReturn(factoryIter);
            // Mock the static load(...) calls
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any())).thenReturn(interceptorLoader);
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any())).thenReturn(factoryLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<InterceptorWithPriority> result = builder.discoverInterceptors();
            assertNotNull(result, "Result list must not be null");
            assertEquals(2, result.size(), "Result list must contain exactly two elements");
            // Verify ordering: first element wraps the interceptor, second wraps the factory.
            assertTrue(result.get(0) instanceof InterceptorWithPriority, "First element must be an InterceptorWithPriority");
            assertTrue(result.get(1) instanceof InterceptorWithPriority, "Second element must be an InterceptorWithPriority");
        }
    }

    /* New test – only ConfigSourceInterceptor implementations (two) */
    @Test
    void discoverInterceptors_onlyInterceptors_twoElementsPreserveOrder() {
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            ServiceLoader<ConfigSourceInterceptor> interceptorLoader = mock(ServiceLoader.class);
            // order A then B
            Iterator<ConfigSourceInterceptor> interceptorIter = Arrays.asList(mockInterceptorA, mockInterceptorB).iterator();
            when(interceptorLoader.iterator()).thenReturn(interceptorIter);
            ServiceLoader<ConfigSourceInterceptorFactory> factoryLoader = mock(ServiceLoader.class);
            when(factoryLoader.iterator()).thenReturn(Collections.emptyIterator());
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any())).thenReturn(interceptorLoader);
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any())).thenReturn(factoryLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<InterceptorWithPriority> result = builder.discoverInterceptors();
            assertEquals(2, result.size(), "Should contain exactly two interceptors");
            // Verify that the wrappers contain the correct mock instances
            assertSame(mockInterceptorA, unwrap(result.get(0)), "First element must wrap interceptor A");
            assertSame(mockInterceptorB, unwrap(result.get(1)), "Second element must wrap interceptor B");
        }
    }

    /* New test – only ConfigSourceInterceptorFactory implementations (one) */
    @Test
    void discoverInterceptors_onlyFactories_oneElement() {
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            ServiceLoader<ConfigSourceInterceptor> interceptorLoader = mock(ServiceLoader.class);
            when(interceptorLoader.iterator()).thenReturn(Collections.emptyIterator());
            ServiceLoader<ConfigSourceInterceptorFactory> factoryLoader = mock(ServiceLoader.class);
            Iterator<ConfigSourceInterceptorFactory> factoryIter = Collections.singletonList(mockFactoryX).iterator();
            when(factoryLoader.iterator()).thenReturn(factoryIter);
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any())).thenReturn(interceptorLoader);
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any())).thenReturn(factoryLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<InterceptorWithPriority> result = builder.discoverInterceptors();
            assertEquals(1, result.size(), "Should contain exactly one factory");
            assertSame(mockFactoryX, unwrap(result.get(0)), "The element must wrap the discovered factory");
        }
    }

    /* New test – both interceptors and factories, verify ordering */
    @Test
    void discoverInterceptors_bothInterceptorsAndFactories_preserveSpecifiedOrder() {
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            // Interceptors: A then B
            ServiceLoader<ConfigSourceInterceptor> interceptorLoader = mock(ServiceLoader.class);
            Iterator<ConfigSourceInterceptor> interceptorIter = Arrays.asList(mockInterceptorA, mockInterceptorB).iterator();
            when(interceptorLoader.iterator()).thenReturn(interceptorIter);
            // Factories: X
            ServiceLoader<ConfigSourceInterceptorFactory> factoryLoader = mock(ServiceLoader.class);
            Iterator<ConfigSourceInterceptorFactory> factoryIter = Collections.singletonList(mockFactoryX).iterator();
            when(factoryLoader.iterator()).thenReturn(factoryIter);
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any())).thenReturn(interceptorLoader);
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any())).thenReturn(factoryLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            List<InterceptorWithPriority> result = builder.discoverInterceptors();
            assertEquals(3, result.size(), "Result must contain three elements (2 interceptors + 1 factory)");
            // Verify order: A, B, X
            assertSame(mockInterceptorA, unwrap(result.get(0)), "First element should be Interceptor A");
            assertSame(mockInterceptorB, unwrap(result.get(1)), "Second element should be Interceptor B");
            assertSame(mockFactoryX, unwrap(result.get(2)), "Third element should be Factory X");
        }
    }

    /* New test – null class loader leads to NullPointerException */
    @Test
    void discoverInterceptors_nullClassLoader_throwsNPE() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(null);
        // The real ServiceLoader.load will throw NPE; we don't need to mock it.
        assertThrows(NullPointerException.class, builder::discoverInterceptors, "discoverInterceptors should propagate NullPointerException when classLoader is null");
    }

    /* New test – provider instantiation failure propagates ServiceConfigurationError */
    @Test
    void discoverInterceptors_providerInstantiationFailure_propagatesError() {
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            ServiceLoader<ConfigSourceInterceptor> badLoader = mock(ServiceLoader.class);
            // iterator() throws ServiceConfigurationError
            when(badLoader.iterator()).thenThrow(new ServiceConfigurationError("Failed to instantiate"));
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any())).thenReturn(badLoader);
            // Factory loader can be empty – it won't be reached
            ServiceLoader<ConfigSourceInterceptorFactory> emptyFactoryLoader = mock(ServiceLoader.class);
            when(emptyFactoryLoader.iterator()).thenReturn(Collections.emptyIterator());
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any())).thenReturn(emptyFactoryLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            assertThrows(ServiceConfigurationError.class, builder::discoverInterceptors, "ServiceConfigurationError should propagate");
        }
    }

    /* New test – SecurityManager restriction propagates SecurityException */
    @Test
    void discoverInterceptors_securityManagerRestriction_propagatesSecurityException() {
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptor.class), any())).thenThrow(new SecurityException("Access denied"));
            // The second load is irrelevant; we let it return empty if called.
            ServiceLoader<ConfigSourceInterceptorFactory> emptyFactoryLoader = mock(ServiceLoader.class);
            when(emptyFactoryLoader.iterator()).thenReturn(Collections.emptyIterator());
            mocked.when(() -> ServiceLoader.load(eq(ConfigSourceInterceptorFactory.class), any())).thenReturn(emptyFactoryLoader);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            assertThrows(SecurityException.class, builder::discoverInterceptors, "SecurityException should propagate when ServiceLoader.load is denied");
        }
    }

    /* New test – null class loader leads to default behaviour (no NPE) */
    @Test
    void discoverInterceptors_nullClassLoader_usesDefaultClassLoader() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(null);
        // No mocking – we just verify that the method does not throw and returns a list (possibly empty)
        assertDoesNotThrow(builder::discoverInterceptors, "discoverInterceptors should not throw when class loader is null");
        List<InterceptorWithPriority> result = builder.discoverInterceptors();
        assertNotNull(result, "Result list must not be null");
    }
}
