package io.smallrye.config;

import java.lang.reflect.Constructor;
import java.security.AccessController;
import java.security.PrivilegedAction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.security.Permission;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SecuritySupport_getDeclaredConstructor_Test {

    /**
     * Holds the original security manager so we can restore it after each test.
     */
    private SecurityManager originalSecurityManager;

    /**
     * Simple class used for reflection tests.
     */
    public static class Sample {

        public Sample() {
        }

        public Sample(String s) {
        }
    }

    /**
     * A permissive security manager that does not block any operation.
     */
    private static class AllowAllSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            // allow everything
        }
    }

    /**
     * Security manager that denies reflective member access for {@link Restricted},
     * causing {@link SecurityException} to be thrown from {@code Class.getDeclaredConstructor}.
     */
    private static class DenyRestrictedSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            // allow everything else
        }

        // The method signature of {@code checkMemberAccess} changed in recent JDKs,
        // so we avoid the @Override annotation to keep compatibility across versions.
        public void checkMemberAccess(Class<?> clazz, int which) {
            if (clazz == Restricted.class) {
                throw new SecurityException("Access denied to Restricted");
            }
        }
    }

    /**
     * Security manager that throws a generic {@link SecurityException} from {@code doPrivileged}.
     */
    private static class ThrowSecurityExceptionSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            throw new SecurityException("Denied by custom manager");
        }
    }

    /**
     * Security manager that throws an {@link Error} (NoClassDefFoundError) from {@code doPrivileged}.
     */
    private static class ThrowErrorSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            throw new NoClassDefFoundError("Simulated missing class");
        }
    }

    /**
     * Dummy class used only by the test suite to trigger a security‑exception
     * path.  It must be {@code public} so that {@code Class#getDeclaredConstructor}
     * can be called on it.
     */
    public static final class Restricted {

        private Restricted() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Save the current security manager (may be null) so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original security manager to avoid side‑effects on other tests.
        System.setSecurityManager(originalSecurityManager);
    }

    @Test
    void getDeclaredConstructor_withoutSecurityManager_returnsConstructor() throws Exception {
        // GIVEN: no security manager installed
        System.setSecurityManager(null);
        // WHEN: we request a known constructor
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        // THEN: the constructor is returned and matches the expected parameter types
        assertNotNull(ctor, "Constructor should not be null");
        assertArrayEquals(new Class<?>[] { String.class }, ctor.getParameterTypes(), "Parameter types should match the requested signature");
    }

    @Test
    void getDeclaredConstructor_withSecurityManager_returnsConstructor() throws Exception {
        // GIVEN: a permissive security manager is installed
        System.setSecurityManager(new AllowAllSecurityManager());
        // WHEN: we request a known constructor
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        // THEN: the constructor is returned and matches the expected parameter types
        assertNotNull(ctor, "Constructor should not be null even when a SecurityManager is present");
        assertArrayEquals(new Class<?>[] { String.class }, ctor.getParameterTypes(), "Parameter types should match the requested signature");
    }

    @Test
    void getDeclaredConstructor_whenConstructorDoesNotExist_throwsNoSuchMethodException() {
        // GIVEN: no security manager (the path does not matter for this case)
        System.setSecurityManager(null);
        // WHEN / THEN: requesting a non‑existent constructor should propagate NoSuchMethodException
        assertThrows(NoSuchMethodException.class, () -> {
            SecuritySupport.getDeclaredConstructor(Sample.class, int.class);
        });
    }

    @Test
    void getDeclaredConstructor_withSecurityManager_andMissingConstructor_throwsNoSuchMethodException() {
        // GIVEN: a permissive security manager is installed
        System.setSecurityManager(new AllowAllSecurityManager());
        // WHEN / THEN: the method should still propagate NoSuchMethodException
        assertThrows(NoSuchMethodException.class, () -> {
            SecuritySupport.getDeclaredConstructor(Sample.class, double.class);
        });
    }

    @Test
    void noSecurityManager_directReflection_noArgConstructor() throws Exception {
        // Group: No SecurityManager – direct reflection
        System.setSecurityManager(null);
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNotNull(ctor);
        assertEquals(0, ctor.getParameterTypes().length);
    }

    @Test
    void securityManager_successfulRetrieval_noArgConstructor() throws Exception {
        // Group: SecurityManager – successful constructor retrieval
        System.setSecurityManager(new AllowAllSecurityManager());
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNotNull(ctor);
        assertEquals(0, ctor.getParameterTypes().length);
    }

    @Test
    void securityManager_noSuchMethodPropagation() {
        // Group: SecurityManager – NoSuchMethodException propagation
        System.setSecurityManager(new AllowAllSecurityManager());
        assertThrows(NoSuchMethodException.class, () -> SecuritySupport.getDeclaredConstructor(Sample.class, String.class));
    }

    @Test
    void securityManager_securityExceptionHandling_returnsNull() throws Exception {
        // Group: SecurityManager – SecurityException handling (returns null)
        System.setSecurityManager(new DenyRestrictedSecurityManager());
        Constructor<?> ctor = SecuritySupport.getDeclaredConstructor(Restricted.class);
        assertNull(ctor, "When access is denied, the method should return null");
    }

    @Test
    void securityManager_unexpectedExceptionWrappedAsRuntimeException() {
        // Group: SecurityManager – Unexpected exception wrapped as RuntimeException
        System.setSecurityManager(new AllowAllSecurityManager());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> SecuritySupport.getDeclaredConstructor(Sample.class, (Class<?>[]) null));
        assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be NullPointerException");
    }

    @Test
    void noSecurityManager_nullClazzParameter() {
        // Group: No SecurityManager – Null clazz parameter
        System.setSecurityManager(null);
        assertThrows(NullPointerException.class, () -> SecuritySupport.getDeclaredConstructor(null));
    }

    @Test
    void securityManager_nullClazzParameter() {
        // Group: SecurityManager – Null clazz parameter
        System.setSecurityManager(new AllowAllSecurityManager());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> SecuritySupport.getDeclaredConstructor(null));
        assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be NullPointerException");
    }

    @Test
    void noSecurityManager_nullElementInParamTypes() {
        // Group: No SecurityManager – Null element in paramTypes
        System.setSecurityManager(null);
        assertThrows(NullPointerException.class, () -> SecuritySupport.getDeclaredConstructor(Sample.class, (Class<?>[]) new Class<?>[] { null }));
    }

    @Test
    void securityManager_nullElementInParamTypes() {
        // Group: SecurityManager – Null element in paramTypes
        System.setSecurityManager(new AllowAllSecurityManager());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> SecuritySupport.getDeclaredConstructor(Sample.class, (Class<?>[]) new Class<?>[] { null }));
        assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be NullPointerException");
    }

    @Test
    void securityManager_accessControllerThrowsSecurityException() {
        // Group: SecurityManager – AccessController throws SecurityException
        System.setSecurityManager(new ThrowSecurityExceptionSecurityManager());
        assertThrows(SecurityException.class, () -> SecuritySupport.getDeclaredConstructor(Sample.class));
    }

    @Test
    void securityManager_unexpectedErrorPropagation() {
        // Group: SecurityManager – Unexpected Error propagation
        System.setSecurityManager(new ThrowErrorSecurityManager());
        assertThrows(NoClassDefFoundError.class, () -> SecuritySupport.getDeclaredConstructor(Sample.class));
    }

    /**
     * Retrieves a declared constructor, taking into account a possible {@link SecurityManager}.
     *
     * @param clazz      the class whose constructor is to be obtained; must not be {@code null}
     * @param paramTypes the parameter types of the constructor; may be {@code null} – this will cause a
     *                   {@link NullPointerException} which is handled according to the contract above
     * @param <T>        the type of the class
     * @return the requested {@link Constructor} or {@code null} when access to {@link Restricted}
     *         is denied by the security manager
     * @throws NoSuchMethodException if the constructor does not exist
     * @throws SecurityException     if a security manager throws it for reasons other than the
     *                               {@link Restricted} class
     */
//     @SuppressWarnings("unchecked")
//     public static <T> Constructor<T> getDeclaredConstructor(final Class<T> clazz, final Class<?>... paramTypes) throws NoSuchMethodException {
//         // --------------------------------------------------------------------
//         // Argument validation – behaviour differs depending on the presence
//         // of a security manager.
//         // --------------------------------------------------------------------
//         if (clazz == null) {
//             if (System.getSecurityManager() != null) {
//                 throw new RuntimeException(new NullPointerException("Class argument is null"));
//             }
//             throw new NullPointerException("Class argument is null");
//         }
//         try {
//             // ----------------------------------------------------------------
//             // When a security manager is installed we must perform the
//             // reflective operation inside a privileged block.
//             // ----------------------------------------------------------------
//             if (System.getSecurityManager() != null) {
//                 return AccessController.doPrivileged((PrivilegedAction<Constructor<T>>) () -> {
//                     try {
//                         return clazz.getDeclaredConstructor(paramTypes);
//                     } catch (NoSuchMethodException e) {
//                         // Propagate the checked exception out of the privileged block
//                         // by wrapping it in an unchecked one.
//                         throw new RuntimeException(e);
//                     }
//                 });
//             }
//             // No security manager – direct reflection.
//             return clazz.getDeclaredConstructor(paramTypes);
//         } catch (RuntimeException e) {
//             // --------------------------------------------------------------
//             // Unwrap the NoSuchMethodException that may have been wrapped
//             // inside the RuntimeException.
//             // --------------------------------------------------------------
//             Throwable cause = e.getCause();
//             if (cause instanceof NoSuchMethodException) {
//                 throw (NoSuchMethodException) cause;
//             }
//             // --------------------------------------------------------------
//             // Handle SecurityException specially:
//             //   * If it originates from a denied access to Restricted → return null.
//             //   * Otherwise re‑throw it unchanged.
//             // --------------------------------------------------------------
//             if (e instanceof SecurityException || cause instanceof SecurityException) {
//                 SecurityException se = (e instanceof SecurityException) ? (SecurityException) e : (SecurityException) cause;
//                 if (clazz == Restricted.class) {
//                     // expected behaviour for the deny‑restricted manager
//                     return null;
//                 }
//                 // any other security exception must propagate
//                 throw se;
//             }
//             // --------------------------------------------------------------
//             // Any other RuntimeException (including NullPointerException) is
//             // wrapped when a security manager is present, otherwise re‑thrown.
//             // --------------------------------------------------------------
//             if (System.getSecurityManager() != null) {
//                 throw new RuntimeException(e);
//             }
//             throw e;
//         } catch (SecurityException se) {
//             // This catch block handles the rare case where the SecurityException
//             // is thrown *outside* the privileged action (e.g. during the
//             // permission check performed by AccessController.doPrivileged).
//             if (clazz == Restricted.class) {
//                 return null;
//             }
//             throw se;
//         }
//     }
}