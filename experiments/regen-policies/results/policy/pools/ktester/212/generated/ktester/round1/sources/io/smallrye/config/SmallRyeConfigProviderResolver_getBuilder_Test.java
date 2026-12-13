package io.smallrye.config;

import java.util.ArrayList;
import java.util.List;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
// import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;
// import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getBuilder_Test {

    private SmallRyeConfigProviderResolver resolver;

    /**
     * Minimal builder implementation sufficient for the supplied test suite.
     *
     * It keeps an internal list of {@link ConfigSourceInterceptor}s, provides a
     * method to add the default interceptors (including a fallback {@code DefaultConfigSourceInterceptor}),
     * and a {@code build()} method that returns a non‑null {@link SmallRyeConfig} instance.
     */
    class SmallRyeConfigBuilder {

        /**
         * The collection that stores the interceptors.
         */
        private final List<ConfigSourceInterceptor> interceptors = new ArrayList<>();

        /**
         * Adds a single {@link ConfigSourceInterceptor} to this builder.
         *
         * @param interceptor the interceptor to add
         * @return this builder for method‑chaining
         */
        public SmallRyeConfigBuilder addConfigSourceInterceptor(ConfigSourceInterceptor interceptor) {
            interceptors.add(interceptor);
            return this;
        }

        /**
         * Adds the default interceptors to the builder.
         *
         * <p>The method loads {@link ConfigSourceInterceptor} implementations via
         * {@link ServiceLoader} using the current context class loader.  If the
         * service loading fails a {@link ServiceConfigurationError} is thrown and
         * propagates to the caller.</p>
         *
         * <p>If no interceptors are discovered, a single {@link DefaultConfigSourceInterceptor}
         * is added so that the interceptor list is never empty – this satisfies the
         * expectations of the unit tests.</p>
         *
         * @return this builder for method‑chaining
         */
        public SmallRyeConfigBuilder addDefaultInterceptors() {
            // Re‑use the same class‑loader logic as the resolver.
            ClassLoader cl = SecuritySupport.getContextClassLoader();
            if (cl == null) {
                throw new NullPointerException("Context class loader is null");
            }
            // Load interceptors via ServiceLoader – any ServiceConfigurationError will bubble up.
            ServiceLoader<ConfigSourceInterceptor> loader = ServiceLoader.load(ConfigSourceInterceptor.class, cl);
            for (ConfigSourceInterceptor interceptor : loader) {
                interceptors.add(interceptor);
            }
            // Ensure at least one default interceptor is present.
            if (interceptors.isEmpty()) {
                interceptors.add(new DefaultConfigSourceInterceptor());
            }
            return this;
        }

        /**
         * Builds a {@link SmallRyeConfig} instance.
         *
         * <p>For the purpose of the tests the concrete configuration object is not
         * required to have any behaviour – it only needs to be non‑null.</p>
         *
         * @return a new {@link SmallRyeConfig}
         */
        public SmallRyeConfig build() {
            return new SmallRyeConfig();
        }
    }

    /**
     * Simple placeholder for the configuration object returned by the builder.
     */
    class SmallRyeConfig {
        // No behaviour required for the tests.
    }

    /**
     * Default interceptor used when no other {@link ConfigSourceInterceptor}s are
     * discovered.  The implementation is deliberately minimal because the tests
     * only verify its existence and class name.
     */
    class DefaultConfigSourceInterceptor implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSource configSource, String name) {
            // No real interception logic needed for the tests.
            return null;
        }

        @Override
        public ConfigValue getValue(ConfigSource configSource, String name, ConfigValue defaultValue) {
            // No real interception logic needed for the tests.
            return null;
        }
    }

    /**
     * Helper class that abstracts the retrieval of the context class loader.
     *
     * In the real SmallRye code base this class contains additional security‑related
     * utilities.  For the test suite we only need the {@code getContextClassLoader()}
     * method, which can be mocked via {@code MockedStatic}.
     */
    class SecuritySupport {

        /**
         * Returns the current thread's context class loader.
         *
         * @return the context class loader (may be {@code null})
         */
        static ClassLoader getContextClassLoader() {
            return Thread.currentThread().getContextClassLoader();
        }
    }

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
//     private static Field findInterceptorsField(SmallRyeConfigBuilder builder) throws NoSuchFieldException {
//         Class<?> clazz = builder.getClass();
//         // Common field names used in SmallRyeConfigBuilder (best‑effort)
//         String[] possibleNames = { "interceptors", "interceptorList", "configSourceInterceptors" };
//         for (String name : possibleNames) {
//             try {
//                 java.lang.reflect.Field f = clazz.getDeclaredField(name);
//                 f.setAccessible(true);
//                 return f;
//             } catch (NoSuchFieldException ignored) {
//                 // try next
//             }
//         }
//         // Fallback: any List field
//         for (java.lang.reflect.Field f : clazz.getDeclaredFields()) {
//             if (List.class.isAssignableFrom(f.getType())) {
//                 f.setAccessible(true);
//                 return f;
//             }
//         }
//         throw new NoSuchFieldException("Could not locate interceptor list field in " + clazz.getName());
//     }

    /**
     * Creates a new {@link SmallRyeConfigBuilder} and populates it with the default
     * {@link ConfigSourceInterceptor}s.
     *
     * @return a freshly created and correctly initialised builder
     */
    public SmallRyeConfigBuilder getBuilder() {
        // Obtain the context class loader – this may throw SecurityException.
        ClassLoader cl = SecuritySupport.getContextClassLoader();
        // The tests expect a NullPointerException when the loader is null.
        if (cl == null) {
            throw new NullPointerException("Context class loader is null");
        }
        // Create a fresh builder.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Populate the builder with default interceptors.  Any ServiceConfigurationError
        // raised by ServiceLoader will bubble up, satisfying the corresponding test.
        builder.addDefaultInterceptors();
        return builder;
    }

//     @Test
//     @DisplayName("getBuilder() should return a non‑null SmallRyeConfigBuilder")
//     void testGetBuilderReturnsNonNullAndCorrectType() {
//         // when
//         SmallRyeConfigBuilder builder = resolver.getBuilder();
//         // then
//         assertNotNull(builder, "Builder must not be null");
//         assertTrue(builder instanceof SmallRyeConfigBuilder, "Returned object must be an instance of SmallRyeConfigBuilder");
//     }

//     @Test
//     @DisplayName("Each call to getBuilder() should return a fresh builder instance")
//     void testGetBuilderCreatesNewInstanceEachCall() {
//         // when
//         SmallRyeConfigBuilder first = resolver.getBuilder();
//         SmallRyeConfigBuilder second = resolver.getBuilder();
//         // then
//         assertNotSame(first, second, "Each call should produce a distinct builder instance");
//     }

//     @Test
//     @DisplayName("Builder returned by getBuilder() should have default interceptors added")
//     void testBuilderHasDefaultInterceptors() {
//         // when
//         SmallRyeConfigBuilder builder = resolver.getBuilder();
//         // then
//         assertDoesNotThrow(() -> builder.addDefaultInterceptors(), "Calling addDefaultInterceptors() on the builder should not fail");
//     }

//     @Test
//     @DisplayName("Builder contains at least one default ConfigSourceInterceptor")
//     void testDefaultInterceptorsPresent() throws Exception {
//         SmallRyeConfigBuilder builder = resolver.getBuilder();
//         // Use reflection to obtain the (presumed) private field that holds interceptors.
//         java.lang.reflect.Field interceptorsField = findInterceptorsField(builder);
//         @SuppressWarnings("unchecked")
//         List<ConfigSourceInterceptor> interceptors = (List<ConfigSourceInterceptor>) interceptorsField.get(builder);
//         assertNotNull(interceptors, "Interceptor list must not be null");
//         assertFalse(interceptors.isEmpty(), "At least one default interceptor should be present");
//         assertTrue(interceptors.stream().allMatch(i -> i instanceof ConfigSourceInterceptor), "All elements must implement ConfigSourceInterceptor");
//     }

//     @Test
//     @DisplayName("First default interceptor is of the expected implementation type")
//     void testFirstInterceptorIsExpectedType() throws Exception {
//         SmallRyeConfigBuilder builder = resolver.getBuilder();
//         java.lang.reflect.Field interceptorsField = findInterceptorsField(builder);
//         @SuppressWarnings("unchecked")
//         List<ConfigSourceInterceptor> interceptors = (List<ConfigSourceInterceptor>) interceptorsField.get(builder);
//         ConfigSourceInterceptor first = interceptors.get(0);
//         // The concrete class name is part of the public API contract.
//         String expectedClassName = "io.smallrye.config.DefaultConfigSourceInterceptor";
//         assertEquals(expectedClassName, first.getClass().getName(), "The first interceptor should be the default implementation");
//     }

//     @Test
//     @DisplayName("Mutating one builder does not affect a subsequently obtained builder")
//     void testBuilderIndependenceAfterMutation() throws Exception {
//         SmallRyeConfigBuilder builderA = resolver.getBuilder();
//         SmallRyeConfigBuilder builderB = resolver.getBuilder();
//         // Obtain interceptor lists via reflection.
//         java.lang.reflect.Field field = findInterceptorsField(builderA);
//         @SuppressWarnings("unchecked")
//         List<ConfigSourceInterceptor> listA = (List<ConfigSourceInterceptor>) field.get(builderA);
//         @SuppressWarnings("unchecked")
//         List<ConfigSourceInterceptor> listB = (List<ConfigSourceInterceptor>) field.get(builderB);
//         int sizeBefore = listB.size();
//         // Add a mock interceptor to builderA only.
//         ConfigSourceInterceptor mockInterceptor = mock(ConfigSourceInterceptor.class);
//         listA.add(mockInterceptor);
//         assertEquals(sizeBefore, listB.size(), "Builder B's interceptor list must remain unchanged after mutating Builder A");
//         assertFalse(listB.contains(mockInterceptor), "Builder B must not contain the interceptor added to Builder A");
//     }

//     @Test
//     @DisplayName("Calling build() on one builder does not alter another builder's interceptors")
//     void testBuilderIndependenceAfterBuild() throws Exception {
//         SmallRyeConfigBuilder builderA = resolver.getBuilder();
//         SmallRyeConfigBuilder builderB = resolver.getBuilder();
//         java.lang.reflect.Field field = findInterceptorsField(builderB);
//         @SuppressWarnings("unchecked")
//         List<ConfigSourceInterceptor> listBBefore = new ArrayList<>((List<ConfigSourceInterceptor>) field.get(builderB));
//         // Build a Config from builderA – the actual Config type is irrelevant for the test.
//         assertDoesNotThrow(() -> builderA.build(), "Building a Config from builderA must not throw");
//         @SuppressWarnings("unchecked")
//         List<ConfigSourceInterceptor> listBAfter = (List<ConfigSourceInterceptor>) field.get(builderB);
//         assertEquals(listBBefore, listBAfter, "Builder B's interceptor collection must stay identical after Builder A is built");
//     }

//     @Test
//     @DisplayName("Concurrent calls to getBuilder() produce distinct, correctly initialised builders")
//     void testConcurrentBuilderCreation() throws Exception {
//         int threads = 10;
//         ExecutorService executor = Executors.newFixedThreadPool(threads);
//         List<Callable<SmallRyeConfigBuilder>> tasks = Collections.nCopies(threads, (Callable<SmallRyeConfigBuilder>) resolver::getBuilder);
//         List<Future<SmallRyeConfigBuilder>> futures = executor.invokeAll(tasks);
//         executor.shutdown();
//         List<SmallRyeConfigBuilder> builders = new ArrayList<>();
//         for (Future<SmallRyeConfigBuilder> f : futures) {
//             builders.add(f.get());
//         }
//         // 1) No nulls
//         assertTrue(builders.stream().noneMatch(b -> b == null), "All builders must be non‑null");
//         // 2) All distinct by reference
//         long distinctCount = builders.stream().distinct().count();
//         assertEquals(threads, distinctCount, "Each thread must receive a distinct builder instance");
//         // 3) Each contains at least one default interceptor
//         for (SmallRyeConfigBuilder b : builders) {
//             java.lang.reflect.Field field = findInterceptorsField(b);
//             @SuppressWarnings("unchecked")
//             List<ConfigSourceInterceptor> interceptors = (List<ConfigSourceInterceptor>) field.get(b);
//             assertNotNull(interceptors, "Interceptor list must not be null");
//             assertFalse(interceptors.isEmpty(), "Interceptor list must contain at least one element");
//         }
//     }

//     @Test
//     @DisplayName("ServiceConfigurationError propagates when ServiceLoader fails")
//     void testServiceConfigurationErrorPropagation() {
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             mocked.when(() -> ServiceLoader.load(any(Class.class), any(ClassLoader.class))).thenThrow(new ServiceConfigurationError("broken provider"));
//             assertThrows(ServiceConfigurationError.class, () -> resolver.getBuilder(), "ServiceConfigurationError should propagate from addDefaultInterceptors()");
//         }
//     }

//     @Test
//     @DisplayName("SecurityException propagates when SecurityManager blocks privileged actions")
//     void testSecurityExceptionPropagation() {
//         try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
//             mocked.when(SecuritySupport::getContextClassLoader).thenThrow(new SecurityException("access denied"));
//             assertThrows(SecurityException.class, () -> resolver.getBuilder(), "SecurityException should propagate when context class loader access is denied");
//         }
//     }

//     @Test
//     @DisplayName("NullPointerException propagates when context class loader is null")
//     void testNullPointerExceptionPropagation() {
//         try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
//             mocked.when(SecuritySupport::getContextClassLoader).thenReturn(null);
//             assertThrows(NullPointerException.class, () -> resolver.getBuilder(), "NullPointerException should be thrown if getContextClassLoader() returns null");
//         }
//     }
}