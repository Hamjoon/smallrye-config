/*
 * Test suite for {@link SecuritySupport}.
 *
 * The tests cover:
 * <ul>
 *   <li>Retrieving the context class loader with and without a {@link SecurityManager}.</li>
 *   <li>Setting accessibility on {@link java.lang.reflect.AccessibleObject} with and without a {@link SecurityManager}.</li>
 *   <li>Retrieving declared constructors under normal conditions, under a {@link SecurityManager}, and when the constructor does not exist.</li>
 * </ul>
 *
 * The test deliberately installs simple {@link SecurityManager} implementations that deny
 * the specific permissions required by the code paths (e.g. {@code RuntimePermission("getClassLoader")}
 * and {@code ReflectPermission("suppressAccessChecks")}).
 *
 * No mocking of library classes is performed – only real JDK classes and the public
 * contracts of the library are used.
 */
package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.security.Permission;
import java.security.ReflectPermission;
import java.security.RuntimePermission;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecuritySupportTest {

    // ----------------------------------------------------------------------
    // Helper security manager implementations
    // ----------------------------------------------------------------------
    /**
     * Denies the {@code RuntimePermission("getClassLoader")} permission.
     */
    private static class DenyGetClassLoaderSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                throw new SecurityException("Denied getClassLoader permission");
            }
            // Allow everything else
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    /**
     * Denies the {@code ReflectPermission("suppressAccessChecks")} permission.
     */
    private static class DenyReflectAccessSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof ReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
                throw new SecurityException("Denied suppressAccessChecks permission");
            }
            // Allow everything else
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    /**
     * Restores the original security manager after each test.
     */
    @After
    public void tearDown() {
        System.setSecurityManager(null);
    }

    // ----------------------------------------------------------------------
    // Test cases for getContextClassLoader()
    // ----------------------------------------------------------------------
    @Test
    public void testGetContextClassLoader_NoSecurityManager_ReturnsThreadContextClassLoader() {
        // Ensure no security manager is installed
        System.setSecurityManager(null);

        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();

        assertSame("When no SecurityManager is present, the method must return the thread's context ClassLoader",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_DeniedReturnsNull() {
        // Install a security manager that denies the getClassLoader permission
        System.setSecurityManager(new DenyGetClassLoaderSecurityManager());

        ClassLoader actual = SecuritySupport.getContextClassLoader();

        assertNull("When the permission is denied, the method should swallow the SecurityException and return null",
                actual);
    }

    // ----------------------------------------------------------------------
    // Test cases for setAccessible()
    // ----------------------------------------------------------------------
    /**
     * Simple class with a private field used to test {@link AccessibleObject#setAccessible(boolean)}.
     */
    private static class PrivateFieldHolder {
        private String secret = "hidden";
    }

    @Test
    public void testSetAccessible_NoSecurityManager_SetsFlag() throws Exception {
        System.setSecurityManager(null); // no security manager

        Field field = PrivateFieldHolder.class.getDeclaredField("secret");
        assertFalse("Field should initially be non‑accessible", field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field must be accessible after calling setAccessible without a SecurityManager", field.isAccessible());

        // Reset for cleanliness
        field.setAccessible(false);
        assertFalse(field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithSecurityManager_DeniedDoesNotChangeFlag() throws Exception {
        // Install a security manager that denies reflective access checks
        System.setSecurityManager(new DenyReflectAccessSecurityManager());

        Field field = PrivateFieldHolder.class.getDeclaredField("secret");
        // Ensure the field starts as non‑accessible
        field.setAccessible(false);
        assertFalse(field.isAccessible());

        // Attempt to make it accessible – the SecurityException should be caught inside the method
        SecuritySupport.setAccessible(field, true);

        // The flag must remain unchanged because the operation was blocked
        assertFalse("When the permission is denied, the accessible flag must stay false", field.isAccessible());

        // Clean up: restore default security manager so other tests are not affected
        System.setSecurityManager(null);
    }

    // ----------------------------------------------------------------------
    // Test cases for getDeclaredConstructor()
    // ----------------------------------------------------------------------
    /**
     * Class with a private no‑arg constructor used for reflection tests.
     */
    private static class PrivateNoArg {
        private PrivateNoArg() {
        }
    }

    @Test
    public void testGetDeclaredConstructor_NoSecurityManager_ReturnsConstructor() throws Exception {
        System.setSecurityManager(null); // no security manager

        Constructor<? extends PrivateNoArg> ctor = SecuritySupport.getDeclaredConstructor(PrivateNoArg.class);
        assertNotNull("Constructor must be found when no SecurityManager is present", ctor);
        assertEquals("Constructor should be the private no‑arg one", 0, ctor.getParameterTypes().length);
        // Verify we can instantiate via the constructor after making it accessible
        SecuritySupport.setAccessible(ctor, true);
        PrivateNoArg instance = ctor.newInstance();
        assertNotNull("Instance created via reflected constructor must not be null", instance);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_ReturnsConstructor() throws Exception {
        // Install a security manager that does NOT deny reflective access, only the getClassLoader permission
        System.setSecurityManager(new DenyGetClassLoaderSecurityManager());

        Constructor<? extends PrivateNoArg> ctor = SecuritySupport.getDeclaredConstructor(PrivateNoArg.class);
        assertNotNull("Even with a SecurityManager, the constructor should be returned when permission is granted", ctor);
        assertEquals("Constructor should be the private no‑arg one", 0, ctor.getParameterTypes().length);

        // Make it accessible and instantiate to prove it works
        SecuritySupport.setAccessible(ctor, true);
        PrivateNoArg instance = ctor.newInstance();
        assertNotNull("Instance created via reflected constructor must not be null", instance);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_NoSuchConstructor_Throws() throws Exception {
        // Install a security manager that denies reflective access checks – this will cause the
        // privileged block to catch the SecurityException and return null, but we also need a
        // NoSuchMethodException path. To trigger NoSuchMethodException we ask for a constructor
        // with a parameter type that does not exist.
        System.setSecurityManager(new DenyReflectAccessSecurityManager());

        try {
            // PrivateNoArg has only a no‑arg constructor; request a constructor with a single String argument.
            SecuritySupport.getDeclaredConstructor(PrivateNoArg.class, String.class);
            fail("Expected NoSuchMethodException because the requested constructor does not exist");
        } catch (NoSuchMethodException expected) {
            // Expected outcome – the method must unwrap the PrivilegedActionException and re‑throw.
        }
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_SecurityException_ReturnsNull() throws Exception {
        // This test verifies the branch where a SecurityException is caught inside the privileged action
        // and the method returns null. We achieve this by denying the reflective access permission.
        System.setSecurityManager(new DenyReflectAccessSecurityManager());

        Constructor<? extends PrivateNoArg> ctor = SecuritySupport.getDeclaredConstructor(PrivateNoArg.class);
        assertNull("When reflective access is denied, the method should return null", ctor);
    }
}
