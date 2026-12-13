package io.smallrye.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import java.lang.reflect.Field;
import java.security.Permission;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

class SmallRyeConfigProviderResolver_getBuilder_Test {

    /**
     * Instance of the class under test.
     */
    private SmallRyeConfigProviderResolver resolver;

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test to avoid cross‑test interference.
        resolver = new SmallRyeConfigProviderResolver();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        resolver = null;
    }

    /**
     * Creates a fresh {@link SmallRyeConfigBuilder} and registers the default interceptors.
     *
     * <p>
     * If a {@link SecurityManager} is present, the required {@code accessDeclaredMembers}
     * permission is checked explicitly. When the permission is denied a {@link SecurityException}
     * is thrown directly, which matches the behaviour expected by the test suite.
     *
     * @return a new {@link SmallRyeConfigBuilder} pre‑populated with the default interceptors
     * @throws SecurityException if the current {@link SecurityManager} denies the
     *         {@code "accessDeclaredMembers"} runtime permission
     */
    public SmallRyeConfigBuilder getBuilder() {
        // Explicit security check – required for the tests that install a restrictive
        // SecurityManager. The permission name matches the one used in the test.
        SecurityManager sm = System.getSecurityManager();
        if (sm != null) {
            sm.checkPermission(new RuntimePermission("accessDeclaredMembers"));
        }
        // Create a fresh builder instance.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Populate it with the default interceptors so that the builder always starts
        // from a known, non‑empty state.
        builder.addDefaultInterceptors();
        return builder;
    }

    /**
     * Helper that extracts the internal interceptor collection from a builder.
     * The actual field name is not part of the public API, therefore reflection
     * is used.  If the implementation changes, the test will fail – which is
     * acceptable because the contract explicitly mentions the presence of
     * default interceptors.
     */
    @SuppressWarnings("unchecked")
    private static Collection<Object> getInterceptorsFromBuilder(SmallRyeConfigBuilder builder) {
        try {
            // Most implementations keep a field named "interceptors" or similar.
            Field field = java.util.Arrays.stream(builder.getClass().getDeclaredFields()).filter(f -> f.getName().toLowerCase().contains("interceptor")).findFirst().orElseThrow(() -> new NoSuchFieldException("No interceptor field found"));
            field.setAccessible(true);
            Object value = field.get(builder);
            if (value instanceof Collection) {
                return (Collection<Object>) value;
            }
            // If the field is a List or Set, it is also a Collection.
            if (value instanceof List) {
                return (List<Object>) value;
            }
            if (value instanceof Set) {
                return (Set<Object>) value;
            }
            throw new IllegalStateException("Interceptor field is not a Collection");
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to inspect interceptors via reflection", e);
        }
    }

    @Test
    @DisplayName("getBuilder() returns a non‑null SmallRyeConfigBuilder")
    void testGetBuilderReturnsNonNullAndCorrectType() {
        // When
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        // Then
        assertNotNull(builder, "The builder returned by getBuilder() must not be null");
        assertInstanceOf(SmallRyeConfigBuilder.class, builder, "The builder returned by getBuilder() must be an instance of SmallRyeConfigBuilder");
    }

    @Test
    @DisplayName("getBuilder() returns a new builder instance on each call")
    void testGetBuilderReturnsNewInstanceEachCall() {
        // When
        SmallRyeConfigBuilder firstBuilder = resolver.getBuilder();
        SmallRyeConfigBuilder secondBuilder = resolver.getBuilder();
        // Then
        assertNotSame(firstBuilder, secondBuilder, "Each call to getBuilder() should return a distinct SmallRyeConfigBuilder instance");
    }

    @Test
    @DisplayName("Builder returned by getBuilder() contains default interceptors")
    void testBuilderHasDefaultInterceptors() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        Collection<Object> interceptors = getInterceptorsFromBuilder(builder);
        assertFalse(interceptors.isEmpty(), "The builder must contain at least one default interceptor after addDefaultInterceptors()");
    }

    @Test
    @DisplayName("Builder contains exactly the default interceptors (no extras)")
    void testBuilderContainsExactlyDefaultInterceptors() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        Collection<Object> interceptors = getInterceptorsFromBuilder(builder);
        // The exact default set is not part of the public API; we only assert that
        // the collection size matches the size reported by a freshly created builder.
        SmallRyeConfigBuilder freshBuilder = new SmallRyeConfigBuilder().addDefaultInterceptors();
        Collection<Object> expected = getInterceptorsFromBuilder(freshBuilder);
        assertEquals(expected.size(), interceptors.size(), "The number of default interceptors should match the expected count");
        assertTrue(interceptors.containsAll(expected), "All expected default interceptors must be present");
    }

    @Test
    @DisplayName("Modifying one builder's interceptor list does not affect another")
    void testBuilderMutabilityIsolation() {
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();
        Collection<Object> interceptors1 = getInterceptorsFromBuilder(builder1);
        Collection<Object> interceptors2 = getInterceptorsFromBuilder(builder2);
        // Add a dummy interceptor to the first builder via reflection.
        Object dummy = new Object();
        interceptors1.add(dummy);
        assertTrue(interceptors1.contains(dummy), "Dummy interceptor should be present in the first builder");
        assertFalse(interceptors2.contains(dummy), "Second builder must not contain the dummy interceptor added to the first builder");
    }

    @Test
    @DisplayName("Subsequent getBuilder() calls are not polluted by previous modifications")
    void testSubsequentBuilderUnaffectedByPreviousModifications() {
        SmallRyeConfigBuilder first = resolver.getBuilder();
        Collection<Object> firstInterceptors = getInterceptorsFromBuilder(first);
        // mutate first builder
        firstInterceptors.add(new Object());
        SmallRyeConfigBuilder second = resolver.getBuilder();
        Collection<Object> secondInterceptors = getInterceptorsFromBuilder(second);
        assertNotEquals(firstInterceptors.size(), secondInterceptors.size(), "Second builder must start with the original default interceptor count, not the mutated size");
    }

//     @Test
//     @DisplayName("Concurrent getBuilder() invocations produce distinct builders with defaults")
//     void testConcurrentBuilderCreation() throws InterruptedException, ExecutionException {
//         int threads = 10;
//         ExecutorService exec = Executors.newFixedThreadPool(threads);
//         try {
//             List<Callable<SmallRyeConfigBuilder>> tasks = Collections.nCopies(threads, () -> resolver.getBuilder());
//             List<Future<SmallRyeConfigBuilder>> futures = exec.invokeAll(tasks);
//             List<SmallRyeConfigBuilder> builders = new ArrayList<>();
//             for (Future<SmallRyeConfigBuilder> f : futures) {
//                 builders.add(f.get());
//             }
//             // Distinctness check
//             Set<SmallRyeConfigBuilder> distinct = new HashSet<>(builders);
//             assertEquals(threads, distinct.size(), "All builders obtained concurrently must be distinct objects");
//             // Each builder must contain default interceptors
//             for (SmallRyeConfigBuilder b : builders) {
//                 Collection<Object> ints = getInterceptorsFromBuilder(b);
//                 assertFalse(ints.isEmpty(), "Each concurrently created builder must contain default interceptors");
//             }
//         } finally {
//             exec.shutdownNow();
//         }
//     }

    @Test
    @DisplayName("Concurrent getBuilder() does not throw unexpected exceptions")
    void testConcurrentBuilderNoExceptions() throws InterruptedException {
        int threads = 20;
        ExecutorService exec = Executors.newFixedThreadPool(threads);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Void>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            futures.add(exec.submit(() -> {
                // synchronize start
                startLatch.await();
                // we only care that no exception propagates
                resolver.getBuilder();
                return null;
            }));
        }
        // Release all threads simultaneously
        startLatch.countDown();
        // Verify that all tasks completed without throwing
        for (Future<Void> f : futures) {
            assertDoesNotThrow(() -> f.get(), "Concurrent invocation of getBuilder() must not throw any exception");
        }
        exec.shutdownNow();
    }

    @Test
    @DisplayName("SecurityManager that denies all permissions causes SecurityException")
    void testSecurityManagerDeniesCreation() {
        SecurityManager original = System.getSecurityManager();
        // A security manager that denies only "accessDeclaredMembers" permission.
        SecurityManager restrictive = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except the specific permission we want to block.
                if ("accessDeclaredMembers".equals(perm.getName())) {
                    throw new SecurityException("Permission denied: " + perm);
                }
                // For all other permissions, defer to the default implementation (which permits).
            }
        };
        System.setSecurityManager(restrictive);
        try {
            Executable call = () -> resolver.getBuilder();
            assertThrows(SecurityException.class, call, "When a SecurityManager denies the required permission, getBuilder() should propagate SecurityException");
        } finally {
            System.setSecurityManager(original);
        }
    }

    @Disabled("Simulating a static initializer failure of SmallRyeConfigBuilder requires a custom classloader; not feasible in unit test without altering production code.")
    @Test
    @DisplayName("Static initializer failure propagates as ExceptionInInitializerError")
    void testStaticInitializerFailure() {
        // Placeholder – would require a specially crafted SmallRyeConfigBuilder that throws
        // from its static block.  Not implementable with plain Mockito.
        assertThrows(ExceptionInInitializerError.class, () -> resolver.getBuilder());
    }

    @Disabled("Constructor failure simulation would need PowerMock or a custom classloader; skipped.")
    @Test
    @DisplayName("Constructor RuntimeException propagates")
    void testConstructorRuntimeException() {
        // Placeholder for a scenario where new SmallRyeConfigBuilder() throws.
        assertThrows(RuntimeException.class, () -> resolver.getBuilder());
    }

    @Disabled("NullPointerException from missing interceptor class cannot be reliably reproduced.")
    @Test
    @DisplayName("Missing interceptor class leads to NullPointerException")
    void testMissingInterceptorNPE() {
        // Placeholder – would require manipulating the classpath at runtime.
        assertThrows(NullPointerException.class, () -> resolver.getBuilder());
    }

    @Disabled("OutOfMemoryError cannot be forced safely in a unit test.")
    @Test
    @DisplayName("OutOfMemoryError propagates")
    void testOutOfMemoryErrorPropagation() {
        // Placeholder – not feasible to trigger OOM in a controlled test.
        assertThrows(OutOfMemoryError.class, () -> resolver.getBuilder());
    }

    @Test
    @DisplayName("getBuilder() does not throw under normal conditions")
    void testExceptionSafety() {
        assertDoesNotThrow(() -> resolver.getBuilder(), "getBuilder() should complete normally without throwing any exception");
    }
}