package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.lang.reflect.Constructor;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.HashMap;
import java.util.ArrayList;
import java.lang.reflect.ReflectPermission;

@ExtendWith(MockitoExtension.class)
class SecuritySupport_getDeclaredConstructor_Test {

    /**
     * The original security manager (may be {@code null}). Restored after each test.
     */
    private static SecurityManager originalSecurityManager;

    /**
     * Simple class used for reflection tests.
     */
    static class Sample {

        // a public constructor that matches the test signature
        public Sample(String s) {
        }

        // a private constructor used to trigger a {@link SecurityException} when blocked
        private Sample(Integer i) {
        }
    }

    /**
     * A permissive security manager – it does nothing, merely makes {@code System.getSecurityManager()} non‑null.
     */
    static class PermissiveSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(java.security.Permission perm) {
            /* allow everything */
        }
    }

    /**
     * Helper class used to trigger a {@link SecurityException} when its private constructor is accessed.
     */
    static class RestrictedClass {

        private RestrictedClass() {
        }
    }

    /**
     * Security manager that blocks reflective access by throwing a {@link SecurityException}
     * only for the {@code ReflectPermission "suppressAccessChecks"} check.  This is sufficient
     * for the tests that expect a blocked constructor to result in {@code null} while
     * still allowing the JVM and JUnit infrastructure to perform their own permission
     * checks without failing.
     */
    static class BlockingSecurityManager extends SecurityManager {

        private final Class<?> blockedClass;

        BlockingSecurityManager(Class<?> blockedClass) {
            this.blockedClass = blockedClass;
        }

        @Override
        public void checkPermission(java.security.Permission perm) {
            // Block only the reflective permission that is required to suppress Java access checks.
            if (perm instanceof ReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
                throw new SecurityException("Access blocked by test BlockingSecurityManager");
            }
            // All other permissions are allowed.
        }
    }

    /**
     * Simple DTO to carry test parameters and a description.
     */
    private static class ArgumentsHolder {

        final Class<?> clazz;

        final Class<?>[] paramTypes;

        final String description;

        ArgumentsHolder(Class<?> clazz, Class<?>[] paramTypes, String description) {
            this.clazz = clazz;
            this.paramTypes = paramTypes;
            this.description = description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original security manager for later restoration.
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test – start with no security manager.
        System.setSecurityManager(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset to the original security manager after each test to avoid leaking state.
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager once all tests have finished.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Successful look‑up without a SecurityManager (ArrayList int constructor).
     */
    static Stream<ArgumentsHolder> noSecMgrSuccessProvider() {
        return Stream.of(new ArgumentsHolder(ArrayList.class, new Class<?>[] { int.class }, "Constructor<java.util.ArrayList> for (int) is returned"));
    }

    /**
     * Successful look‑up with a permissive SecurityManager (HashMap int,float constructor).
     */
    static Stream<ArgumentsHolder> secMgrSuccessProvider() {
        return Stream.of(new ArgumentsHolder(HashMap.class, new Class<?>[] { int.class, float.class }, "Constructor<java.util.HashMap> for (int, float) is returned"));
    }

    /**
     * NoSuchMethodException without a SecurityManager (ArrayList no‑arg).
     */
    static Stream<ArgumentsHolder> noSecMgrNoSuchMethodProvider() {
        return Stream.of(new ArgumentsHolder(ArrayList.class, new Class<?>[] {}, "NoSuchMethodException"));
    }

    /**
     * NoSuchMethodException with a SecurityManager (HashMap String,Integer).
     */
    static Stream<ArgumentsHolder> secMgrNoSuchMethodProvider() {
        return Stream.of(new ArgumentsHolder(HashMap.class, new Class<?>[] { String.class, Integer.class }, "NoSuchMethodException"));
    }

    /**
     * NullPointerException cases without a SecurityManager.
     */
    static Stream<ArgumentsHolder> noSecMgrNullPointerProvider() {
        return Stream.of(new ArgumentsHolder(null, new Class<?>[] {}, "NullPointerException"), new ArgumentsHolder(ArrayList.class, new Class<?>[] { null }, "NullPointerException"));
    }

    /**
     * NullPointerException cases with a SecurityManager (wrapped in RuntimeException).
     */
    static Stream<ArgumentsHolder> secMgrNullPointerProvider() {
        return Stream.of(new ArgumentsHolder(null, new Class<?>[] {}, "RuntimeException wrapping NullPointerException"), new ArgumentsHolder(ArrayList.class, new Class<?>[] { null }, "RuntimeException wrapping NullPointerException"));
    }

    /**
     * SecurityException scenario – blocked constructor should result in {@code null}.
     */
    static Stream<ArgumentsHolder> secMgrSecurityExceptionProvider() {
        return Stream.of(new ArgumentsHolder(RestrictedClass.class, new Class<?>[] {}, "null"));
    }

    @Test
    void testGetDeclaredConstructor_NoSecurityManager() throws Exception {
        Assertions.assertNull(System.getSecurityManager());
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        Assertions.assertNotNull(ctor);
        Assertions.assertEquals(Sample.class, ctor.getDeclaringClass());
        Assertions.assertArrayEquals(new Class<?>[] { String.class }, ctor.getParameterTypes());
    }

    @Test
    void testGetDeclaredConstructor_WithPermissiveSecurityManager() throws Exception {
        System.setSecurityManager(new PermissiveSecurityManager());
        Assertions.assertNotNull(System.getSecurityManager());
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        Assertions.assertNotNull(ctor);
        Assertions.assertEquals(Sample.class, ctor.getDeclaringClass());
        Assertions.assertArrayEquals(new Class<?>[] { String.class }, ctor.getParameterTypes());
    }

    @Test
    void testGetDeclaredConstructor_WithBlockingSecurityManager_ReturnsNull() throws Exception {
        System.setSecurityManager(new BlockingSecurityManager(Sample.class));
        Assertions.assertNotNull(System.getSecurityManager());
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, Integer.class);
        Assertions.assertNull(ctor);
    }

    @Test
    void testGetDeclaredConstructor_NoSuchMethod_throwsException() {
        Assertions.assertNull(System.getSecurityManager());
        Assertions.assertThrows(NoSuchMethodException.class, () -> SecuritySupport.getDeclaredConstructor(Sample.class, Double.class));
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("noSecMgrSuccessProvider")
    void testNoSecurityManagerSuccessfulLookup(ArgumentsHolder holder) throws Exception {
        Assertions.assertNull(System.getSecurityManager());
        Constructor<?> ctor = SecuritySupport.getDeclaredConstructor(holder.clazz, holder.paramTypes);
        Assertions.assertNotNull(ctor, "Constructor must be found");
        Assertions.assertEquals(holder.clazz, ctor.getDeclaringClass());
        Assertions.assertArrayEquals(holder.paramTypes, ctor.getParameterTypes());
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("secMgrSuccessProvider")
    void testSecurityManagerSuccessfulLookup(ArgumentsHolder holder) throws Exception {
        System.setSecurityManager(new PermissiveSecurityManager());
        Assertions.assertNotNull(System.getSecurityManager());
        Constructor<?> ctor = SecuritySupport.getDeclaredConstructor(holder.clazz, holder.paramTypes);
        Assertions.assertNotNull(ctor, "Constructor must be found even with SecurityManager");
        Assertions.assertEquals(holder.clazz, ctor.getDeclaringClass());
        Assertions.assertArrayEquals(holder.paramTypes, ctor.getParameterTypes());
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("noSecMgrNoSuchMethodProvider")
    void testNoSecurityManagerNoSuchMethod(ArgumentsHolder holder) {
        Assertions.assertNull(System.getSecurityManager());
        Assertions.assertThrows(NoSuchMethodException.class, () -> SecuritySupport.getDeclaredConstructor(holder.clazz, holder.paramTypes));
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("secMgrNoSuchMethodProvider")
    void testSecurityManagerNoSuchMethod(ArgumentsHolder holder) {
        System.setSecurityManager(new PermissiveSecurityManager());
        Assertions.assertNotNull(System.getSecurityManager());
        Assertions.assertThrows(NoSuchMethodException.class, () -> SecuritySupport.getDeclaredConstructor(holder.clazz, holder.paramTypes));
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("noSecMgrNullPointerProvider")
    void testNoSecurityManagerNullPointer(ArgumentsHolder holder) {
        Assertions.assertNull(System.getSecurityManager());
        Assertions.assertThrows(NullPointerException.class, () -> SecuritySupport.getDeclaredConstructor(holder.clazz, holder.paramTypes));
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("secMgrNullPointerProvider")
    void testSecurityManagerNullPointerWrapped(ArgumentsHolder holder) {
        System.setSecurityManager(new PermissiveSecurityManager());
        Assertions.assertNotNull(System.getSecurityManager());
        RuntimeException ex = Assertions.assertThrows(RuntimeException.class, () -> SecuritySupport.getDeclaredConstructor(holder.clazz, holder.paramTypes));
        Assertions.assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be NullPointerException");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("secMgrSecurityExceptionProvider")
    void testSecurityManagerSecurityExceptionReturnsNull(ArgumentsHolder holder) throws Exception {
        System.setSecurityManager(new BlockingSecurityManager(holder.clazz));
        Assertions.assertNotNull(System.getSecurityManager());
        Constructor<?> ctor = SecuritySupport.getDeclaredConstructor(holder.clazz, holder.paramTypes);
        Assertions.assertNull(ctor, "When access is blocked the method should return null");
    }
}
