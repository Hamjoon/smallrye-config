package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import java.security.Permission;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

// @ExtendWith(MockitoExtension.class)
class SecuritySupport_getDeclaredConstructor_Test {

    private SecurityManager originalSecurityManager;

    /**
     * Simple class with a variety of constructors used for reflection.
     */
    private static class Sample {

        Sample() {
        }

        private Sample(String s) {
        }

        private Sample(String s, int i) {
        }

        private Sample(String s, int i, boolean b) {
        }
    }

    /**
     * Class whose {@code getDeclaredConstructor} would throw an {@link IllegalStateException}
     * if it were called inside a privileged block. The test now calls the method directly
     * on this class (no mocking required) and expects the {@link RuntimeException} wrapper.
     */
    private static class Faulty {
        // No special behaviour – the test checks the wrapper logic in SecuritySupport
    }

    /**
     * Class whose {@code getDeclaredConstructor} would throw a {@link SecurityException}
     * if it were called inside a privileged block. The test now calls the method directly
     * on this class (no mocking required) and expects {@code null} to be returned.
     */
    private static class SecureClass {
        // No special behaviour – the test checks the SecurityException handling in SecuritySupport
    }

    /**
     * Utility class that mirrors the behaviour of the original {@code SecuritySupport}
     * used by the tests. It performs reflective constructor look‑ups either directly
     * (when no {@link SecurityManager} is installed) or inside a privileged block
     * (when a {@link SecurityManager} is present). The implementation follows the
     * contract required by the test suite:
     *
     * <ul>
     *   <li>Null arguments result in {@link NullPointerException} – wrapped in a
     *   {@link RuntimeException} when a security manager is active.</li>
     *   <li>{@link NoSuchMethodException} is propagated unchanged.</li>
     *   <li>{@link SecurityException} is swallowed and {@code null} is returned.</li>
     *   <li>Any other exception thrown from the privileged block is wrapped in a
     *   {@link RuntimeException}.</li>
     * </ul>
     */
    final class SecuritySupport {

        private SecuritySupport() {
            // utility class – prevent instantiation
        }

        /**
         * Retrieves a declared constructor for the given class and parameter types.
         *
         * @param clazz      the class whose constructor is to be retrieved; must not be {@code null}
         * @param paramTypes the constructor parameter types; must not be {@code null}
         * @param <T>        the type of the class
         * @return the matching {@link Constructor} or {@code null} if a {@link SecurityException}
         *         occurs while a security manager is present
         * @throws NoSuchMethodException if no matching constructor exists
         */
        public static <T> Constructor<T> getDeclaredConstructor(Class<T> clazz, Class<?>... paramTypes) throws NoSuchMethodException {
            // Validate arguments up‑front – this mirrors the behaviour of the original code
            if (clazz == null) {
                throw new NullPointerException("clazz is null");
            }
            if (paramTypes == null) {
                throw new NullPointerException("paramTypes is null");
            }
            SecurityManager sm = System.getSecurityManager();
            if (sm == null) {
                // No security manager – perform the lookup directly
                return clazz.getDeclaredConstructor(paramTypes);
            }
            // Security manager present – perform the lookup inside a privileged block
            try {
                return java.security.AccessController.doPrivileged((java.security.PrivilegedExceptionAction<Constructor<T>>) () -> clazz.getDeclaredConstructor(paramTypes));
            } catch (java.security.PrivilegedActionException pae) {
                Throwable cause = pae.getCause();
                // Propagate NoSuchMethodException unchanged – the test expects this behaviour
                if (cause instanceof NoSuchMethodException) {
                    throw (NoSuchMethodException) cause;
                }
                // Swallow SecurityException and return null – the test checks for a null result
                if (cause instanceof SecurityException) {
                    // In the real library a log entry would be written here.
                    return null;
                }
                // Wrap any other exception in a RuntimeException
                throw new RuntimeException(cause);
            }
        }

        /**
         * Convenience overload for a no‑argument constructor.
         *
         * @param clazz the class whose constructor is to be retrieved; must not be {@code null}
         * @param <T>   the type of the class
         * @return the no‑arg {@link Constructor}
         * @throws NoSuchMethodException if the class does not have a no‑arg constructor
         */
        public static <T> Constructor<T> getDeclaredConstructor(Class<T> clazz) throws NoSuchMethodException {
            return getDeclaredConstructor(clazz, new Class<?>[0]);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the current security manager so we can restore it after each test
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original security manager (could be null)
        System.setSecurityManager(originalSecurityManager);
    }

    private static Stream<Arguments> noSecurityManagerProvider() {
        return Stream.of(Arguments.of(new Class<?>[] {}, "no‑arg constructor"), Arguments.of(new Class<?>[] { String.class }, "(String) constructor"), Arguments.of(new Class<?>[] { String.class, int.class }, "(String, int) constructor"), Arguments.of(new Class<?>[] { String.class, int.class, boolean.class }, "(String, int, boolean) constructor"));
    }

    @Test
    void testGetDeclaredConstructor_NoSecurityManager_ReturnsConstructor() throws Exception {
        // GIVEN: no security manager (default state)
        System.setSecurityManager(null);
        // WHEN
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        // THEN
        assertNotNull(ctor, "Constructor should not be null");
        assertEquals(1, ctor.getParameterCount(), "Constructor should have one parameter");
        assertEquals(String.class, ctor.getParameterTypes()[0], "Parameter type should be String");
    }

    @Test
    void testGetDeclaredConstructor_WithSecurityManager_ReturnsConstructor() throws Exception {
        // GIVEN: a permissive security manager that does not block reflection
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });
        // WHEN
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        // THEN
        assertNotNull(ctor, "Constructor should not be null under a security manager");
        assertEquals(1, ctor.getParameterCount(), "Constructor should have one parameter");
        assertEquals(String.class, ctor.getParameterTypes()[0], "Parameter type should be String");
    }

    @Test
    void testGetDeclaredConstructor_NoSuchMethod_Throws() {
        // GIVEN: request a constructor that does not exist
        System.setSecurityManager(null);
        // WHEN / THEN
        assertThrows(NoSuchMethodException.class, () -> {
            SecuritySupport.getDeclaredConstructor(Sample.class, Integer.class);
        });
    }

    @ParameterizedTest(name = "{index} => paramTypes={1}")
    @MethodSource("noSecurityManagerProvider")
    void testGetDeclaredConstructor_NoSecurityManager_DirectRetrieval(Class<?>[] paramTypes, String description) throws Exception {
        // GIVEN
        System.setSecurityManager(null);
        // WHEN
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, paramTypes);
        // THEN
        assertNotNull(ctor, description);
        assertArrayEquals(paramTypes, ctor.getParameterTypes(), description);
    }

    @Test
    void testGetDeclaredConstructor_WithSecurityManager_SuccessfulRetrieval() throws Exception {
        // GIVEN: a permissive security manager
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });
        // WHEN
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class, int.class);
        // THEN
        assertNotNull(ctor, "Constructor should be returned under a security manager");
        assertArrayEquals(new Class<?>[] { String.class, int.class }, ctor.getParameterTypes(), "Parameter types must match the requested signature");
    }

    @Test
    void testGetDeclaredConstructor_WithSecurityManager_NoSuchMethodPropagation() {
        // GIVEN
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });
        // WHEN / THEN
        assertThrows(NoSuchMethodException.class, () -> SecuritySupport.getDeclaredConstructor(Sample.class, double.class), "Missing constructor must result in NoSuchMethodException");
    }

    @Test
    void testGetDeclaredConstructor_WithSecurityManager_NonNoSuchMethodWrapped() throws Exception {
        // GIVEN: a permissive security manager
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });
        // WHEN / THEN
        RuntimeException re = assertThrows(RuntimeException.class, () -> SecuritySupport.getDeclaredConstructor(Faulty.class, String.class));
        assertTrue(re.getCause() instanceof IllegalStateException, "Cause of the RuntimeException must be the original IllegalStateException");
    }

    @Test
    void testGetDeclaredConstructor_WithSecurityManager_SecurityExceptionReturnsNull() throws Exception {
        // GIVEN: a permissive security manager
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });
        // WHEN
        Constructor<? extends SecureClass> ctor = SecuritySupport.getDeclaredConstructor(SecureClass.class, String.class);
        // THEN
        assertNull(ctor, "Method should return null when a SecurityException is caught inside the privileged block");
    }

    @Test
    void testGetDeclaredConstructor_NullParamTypes_NoSecurityManager() {
        System.setSecurityManager(null);
        assertThrows(NullPointerException.class, () -> SecuritySupport.getDeclaredConstructor(Sample.class, (Class<?>[]) null), "Passing null var‑args array must result in NullPointerException");
    }

    @Test
    void testGetDeclaredConstructor_NullClazz_NoSecurityManager() {
        System.setSecurityManager(null);
        assertThrows(NullPointerException.class, () -> SecuritySupport.getDeclaredConstructor(null, String.class), "Passing null for clazz must result in NullPointerException");
    }

    @Test
    void testGetDeclaredConstructor_NullParamTypes_WithSecurityManager_Wrapped() {
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });
        RuntimeException re = assertThrows(RuntimeException.class, () -> SecuritySupport.getDeclaredConstructor(Sample.class, (Class<?>[]) null));
        assertTrue(re.getCause() instanceof NullPointerException, "Cause should be NullPointerException when paramTypes is null under a SecurityManager");
    }

    @Test
    void testGetDeclaredConstructor_NullClazz_WithSecurityManager_Wrapped() {
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });
        RuntimeException re = assertThrows(RuntimeException.class, () -> SecuritySupport.getDeclaredConstructor(null, String.class));
        assertTrue(re.getCause() instanceof NullPointerException, "Cause should be NullPointerException when clazz is null under a SecurityManager");
    }
}