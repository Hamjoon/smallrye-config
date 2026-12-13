package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.AccessibleObject;
import java.security.Permission;
import java.security.SecurityPermission;
import java.security.RuntimePermission;
import java.security.AccessControlException;

import static org.junit.Assert.*;

public class SecuritySupportTest {

    private SecurityManager originalSecurityManager;

    @Before
    public void saveOriginalSecurityManager() {
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void restoreOriginalSecurityManager() {
        System.setSecurityManager(originalSecurityManager);
    }

    /* -------------------------------------------------
     * Helper SecurityManager implementations
     * ------------------------------------------------- */

    /** A permissive security manager that does not block anything. */
    private static class PermissiveSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // allow everything
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            // allow everything
        }
    }

    /** A security manager that denies getting the context class loader. */
    private static class DenyGetClassLoaderSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                throw new SecurityException("getClassLoader denied");
            }
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    /** A security manager that denies reflective access checks (setAccessible). */
    private static class DenyReflectPermissionSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                // allow class loader access – we only care about suppressAccessChecks
                return;
            }
            if (perm instanceof java.lang.reflect.ReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
                throw new SecurityException("suppressAccessChecks denied");
            }
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    /** A security manager that denies access to declared members (constructor lookup). */
    private static class DenyDeclaredMembersSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof RuntimePermission && "accessDeclaredMembers".equals(perm.getName())) {
                throw new SecurityException("accessDeclaredMembers denied");
            }
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    /* -------------------------------------------------
     * Test fixtures
     * ------------------------------------------------- */

    /** Simple class used for reflective tests. */
    private static class Dummy {
        private String secret = "hidden";

        private Dummy() {
        }

        private Dummy(String value) {
            this.secret = value;
        }
    }

    /* -------------------------------------------------
     * getContextClassLoader() tests
     * ------------------------------------------------- */

    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        System.setSecurityManager(null);
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("When no security manager is present the thread context class loader should be returned",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithPermissiveSecurityManager() {
        System.setSecurityManager(new PermissiveSecurityManager());
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("With a permissive security manager the same class loader should be returned",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithDeniedSecurityManager() {
        System.setSecurityManager(new DenyGetClassLoaderSecurityManager());
        // The privileged block catches the SecurityException and returns null
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertNull("When getContextClassLoader is denied, the method should return null", actual);
    }

    /* -------------------------------------------------
     * setAccessible(AccessibleObject, boolean) tests
     * ------------------------------------------------- */

    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Field field = Dummy.class.getDeclaredField("secret");
        // ensure the flag is false before the call
        assertFalse("Field should initially be not accessible", field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be accessible after setAccessible(true) with no security manager", field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithPermissiveSecurityManager() throws Exception {
        System.setSecurityManager(new PermissiveSecurityManager());
        Field field = Dummy.class.getDeclaredField("secret");
        field.setAccessible(false);
        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be accessible after setAccessible(true) with permissive security manager", field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithDeniedSecurityManager() throws Exception {
        System.setSecurityManager(new DenyReflectPermissionSecurityManager());
        Field field = Dummy.class.getDeclaredField("secret");
        field.setAccessible(false);
        // The method should swallow the SecurityException and leave the flag unchanged
        SecuritySupport.setAccessible(field, true);
        assertFalse("Field should remain not accessible when suppressAccessChecks is denied", field.isAccessible());
    }

    /* -------------------------------------------------
     * getDeclaredConstructor(Class<T>, Class<?>...) tests
     * ------------------------------------------------- */

    @Test
    public void testGetDeclaredConstructor_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Constructor<? extends Dummy> ctor = SecuritySupport.getDeclaredConstructor(Dummy.class, String.class);
        assertNotNull("Constructor should be retrieved when no security manager is present", ctor);
        assertEquals("Constructor should have exactly one parameter", 1, ctor.getParameterCount());
    }

    @Test
    public void testGetDeclaredConstructor_WithPermissiveSecurityManager() throws Exception {
        System.setSecurityManager(new PermissiveSecurityManager());
        Constructor<? extends Dummy> ctor = SecuritySupport.getDeclaredConstructor(Dummy.class, String.class);
        assertNotNull("Constructor should be retrieved with permissive security manager", ctor);
        assertEquals("Constructor should have exactly one parameter", 1, ctor.getParameterCount());
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSuchMethod() throws Exception {
        System.setSecurityManager(null);
        // Dummy does not have a constructor that takes an Integer
        SecuritySupport.getDeclaredConstructor(Dummy.class, Integer.class);
    }

    @Test
    public void testGetDeclaredConstructor_WithDeniedSecurityManager() throws Exception {
        System.setSecurityManager(new DenyDeclaredMembersSecurityManager());
        // The security manager blocks accessDeclaredMembers, the privileged action catches the
        // SecurityException and returns null. The method therefore returns null (no exception).
        Constructor<? extends Dummy> ctor = SecuritySupport.getDeclaredConstructor(Dummy.class, String.class);
        assertNull("When accessDeclaredMembers is denied, the method should return null", ctor);
    }

    @Test(expected = RuntimeException.class)
    public void testGetDeclaredConstructor_UncheckedExceptionPropagation() throws Exception {
        // Create a security manager that throws a generic SecurityException that is not
        // NoSuchMethodException. The code wraps it into a RuntimeException.
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                if (perm instanceof RuntimePermission && "accessDeclaredMembers".equals(perm.getName())) {
                    throw new SecurityException("forced failure");
                }
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }
        });
        // The privileged block will catch the SecurityException and return null,
        // which is not a NoSuchMethodException, so the outer catch re‑throws as RuntimeException.
        SecuritySupport.getDeclaredConstructor(Dummy.class, String.class);
    }
}
