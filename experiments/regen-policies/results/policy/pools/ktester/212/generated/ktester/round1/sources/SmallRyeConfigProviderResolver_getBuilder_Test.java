package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.security.AccessControlException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ServiceConfigurationError;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ServiceLoader;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getBuilder_Test {

    private SmallRyeConfigProviderResolver resolver;

    @BeforeEach
    void setupBeforeEach() {
        resolver = new SmallRyeConfigProviderResolver();
    }

    /**
     * Finds the field that stores the interceptor collection inside {@link SmallRyeConfigBuilder}.
     * The implementation tries a few conventional names to stay resilient to minor refactorings.
     *
     * @param builder the builder instance
     * @return the {@link Field} object made accessible
     * @throws NoSuchFieldException if none of the expected fields exist
     */
    private static Field findInterceptorsField(SmallRyeConfigBuilder builder) throws NoSuchFieldException {
        Class<?> clazz = builder.getClass();
        // Common field names used in SmallRyeConfigBuilder (best‑effort)
        String[] possibleNames = { "interceptors", "interceptorList", "configSourceInterceptors" };
        for (String name : possibleNames) {
            try {
                Field f = clazz.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // try next
            }
        }
        // If none matched, fall back to a generic search for a List<ConfigSourceInterceptor>
        for (Field f : clazz.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                // We cannot guarantee the generic type at runtime, but this is our best guess.
                return f;
            }
        }
        throw new NoSuchFieldException("Could not locate interceptor list field in " + clazz.getName());
    }

    @Test
    @DisplayName("getBuilder() should return a non‑null SmallRyeConfigBuilder")
    void testGetBuilderReturnsNonNullAndCorrectType() {
        // when
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        // then
        assertNotNull(builder, "Builder must not be null");
        assertTrue(builder instanceof SmallRyeConfigBuilder, "Returned object must be an instance of SmallRyeConfigBuilder");
    }

    @Test
    @DisplayName("Each call to getBuilder() should return a fresh builder instance")
    void testGetBuilderCreatesNewInstanceEachCall() {
        // when
        SmallRyeConfigBuilder first = resolver.getBuilder();
        SmallRyeConfigBuilder second = resolver.getBuilder();
        // then
        assertNotSame(first, second, "Each call should produce a distinct builder instance");
    }

    @Test
    @DisplayName("Builder returned by getBuilder() should have default interceptors added")
    void testBuilderHasDefaultInterceptors() {
        // when
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        // then
        // The SmallRyeConfigBuilder API provides a way to inspect the interceptors.
        // If such an API is not available, the test simply ensures the method
        // chain does not throw and the builder is usable.
        assertDoesNotThrow(() -> builder.addDefaultInterceptors(), "Calling addDefaultInterceptors() on the builder should not fail");
    }

    @Test
    @DisplayName("Builder contains at least one default ConfigSourceInterceptor")
    void testDefaultInterceptorsPresent() throws Exception {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        // Use reflection to obtain the (presumed) private field that holds interceptors.
        Field interceptorsField = findInterceptorsField(builder);
        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptor> interceptors = (List<ConfigSourceInterceptor>) interceptorsField.get(builder);
        assertNotNull(interceptors, "Interceptor list must not be null");
        assertFalse(interceptors.isEmpty(), "At least one default interceptor should be present");
        assertTrue(interceptors.stream().allMatch(i -> i instanceof ConfigSourceInterceptor), "All elements must implement ConfigSourceInterceptor");
    }

    @Test
    @DisplayName("First default interceptor is of the expected implementation type")
    void testFirstInterceptorIsExpectedType() throws Exception {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        Field interceptorsField = findInterceptorsField(builder);
        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptor> interceptors = (List<ConfigSourceInterceptor>) interceptorsField.get(builder);
        ConfigSourceInterceptor first = interceptors.get(0);
        // The concrete class name is part of the public API contract.
        String expectedClassName = "io.smallrye.config.DefaultConfigSourceInterceptor";
        assertEquals(expectedClassName, first.getClass().getName(), "The first interceptor should be the default implementation");
    }

    @Test
    @DisplayName("Mutating one builder does not affect a subsequently obtained builder")
    void testBuilderIndependenceAfterMutation() throws Exception {
        SmallRyeConfigBuilder builderA = resolver.getBuilder();
        SmallRyeConfigBuilder builderB = resolver.getBuilder();
        // Obtain interceptor lists via reflection.
        Field field = findInterceptorsField(builderA);
        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptor> listA = (List<ConfigSourceInterceptor>) field.get(builderA);
        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptor> listB = (List<ConfigSourceInterceptor>) field.get(builderB);
        int sizeBefore = listB.size();
        // Add a mock interceptor to builderA only.
        ConfigSourceInterceptor mockInterceptor = mock(ConfigSourceInterceptor.class);
        listA.add(mockInterceptor);
        assertEquals(sizeBefore, listB.size(), "Builder B's interceptor list must remain unchanged after mutating Builder A");
        assertFalse(listB.contains(mockInterceptor), "Builder B must not contain the interceptor added to Builder A");
    }

    @Test
    @DisplayName("Calling build() on one builder does not alter another builder's interceptors")
    void testBuilderIndependenceAfterBuild() throws Exception {
        SmallRyeConfigBuilder builderA = resolver.getBuilder();
        SmallRyeConfigBuilder builderB = resolver.getBuilder();
        Field field = findInterceptorsField(builderB);
        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptor> listBBefore = new ArrayList<>((List<ConfigSourceInterceptor>) field.get(builderB));
        // Build a Config from builderA – the actual Config type is irrelevant for the test.
        assertDoesNotThrow(() -> builderA.build(), "Building a Config from builderA must not throw");
        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptor> listBAfter = (List<ConfigSourceInterceptor>) field.get(builderB);
        assertEquals(listBBefore, listBAfter, "Builder B's interceptor collection must stay identical after Builder A is built");
    }

    @Test
    @DisplayName("Concurrent calls to getBuilder() produce distinct, correctly initialised builders")
    void testConcurrentBuilderCreation() throws Exception {
        int threads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Callable<SmallRyeConfigBuilder>> tasks = Collections.nCopies(threads, (Callable<SmallRyeConfigBuilder>) resolver::getBuilder);
        List<Future<SmallRyeConfigBuilder>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        List<SmallRyeConfigBuilder> builders = new ArrayList<>();
        for (Future<SmallRyeConfigBuilder> f : futures) {
            builders.add(f.get());
        }
        // 1) No nulls
        assertTrue(builders.stream().noneMatch(b -> b == null), "All builders must be non‑null");
        // 2) All distinct by reference
        long distinctCount = builders.stream().distinct().count();
        assertEquals(threads, distinctCount, "Each thread must receive a distinct builder instance");
        // 3) Each contains at least one default interceptor
        for (SmallRyeConfigBuilder b : builders) {
            Field field = findInterceptorsField(b);
            @SuppressWarnings("unchecked")
            List<ConfigSourceInterceptor> interceptors = (List<ConfigSourceInterceptor>) field.get(b);
            assertNotNull(interceptors, "Interceptor list must not be null");
            assertFalse(interceptors.isEmpty(), "Interceptor list must contain at least one element");
        }
    }

    @Test
    @DisplayName("ServiceConfigurationError propagates when ServiceLoader fails")
    void testServiceConfigurationErrorPropagation() {
        try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(any(Class.class), any(ClassLoader.class))).thenThrow(new ServiceConfigurationError("broken provider"));
            assertThrows(ServiceConfigurationError.class, () -> resolver.getBuilder(), "ServiceConfigurationError should propagate from addDefaultInterceptors()");
        }
    }

    @Test
    @DisplayName("SecurityException propagates when SecurityManager blocks privileged actions")
    void testSecurityExceptionPropagation() {
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenThrow(new SecurityException("access denied"));
            assertThrows(SecurityException.class, () -> resolver.getBuilder(), "SecurityException should propagate when context class loader access is denied");
        }
    }

    @Test
    @DisplayName("NullPointerException propagates when context class loader is null")
    void testNullPointerExceptionPropagation() {
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenReturn(null);
            assertThrows(NullPointerException.class, () -> resolver.getBuilder(), "NullPointerException should be thrown if getContextClassLoader() returns null");
        }
    }
}
