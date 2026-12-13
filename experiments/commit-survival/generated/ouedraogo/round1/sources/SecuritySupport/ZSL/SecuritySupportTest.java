package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.security.Permission;
import java.security.RuntimePermission;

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

    /**
     * Helper SecurityManager that denies a specific RuntimePermission.
     */
    private static class DenyPermissionSecurityManager extends SecurityManager {
        private final String deniedPermission;

        DenyPermissionSecurityManager(String deniedPermission) {
            this.deniedPermission = deniedPermission;
        }

        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof RuntimePermission && perm.getName().equals(deniedPermission)) {
                throw new SecurityException("Denied permission: " + deniedPermission);
            }
            // allow everything else
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    /* -------------------------------------------------------------
     *  Tests for getContextClassLoader()
     * ------------------------------------------------------------- */

    @Test
    public void getContextClassLoader_NoSecurityManager_ReturnsThreadContextClassLoader() {
        // Ensure no security manager is installed
        System.setSecurityManager(null);
        ClassLoader expected = Thread.currentThread().getContextClassLoader();

        ClassLoader actual = SecuritySupport.getContextClassLoader();

        assertSame("Should return the thread context class loader when no SecurityManager", expected, actual);
    }

    @Test
    public void getContextClassLoader_WithSecurityManager_DeniedReturnsNull() {
        // Install a SecurityManager that denies the "getClassLoader" RuntimePermission
        System.setSecurityManager(new DenyPermissionSecurityManager("getClassLoader"));

        ClassLoader result = SecuritySupport.getContextClassLoader();

        assertNull("When access to the context class loader is denied, the method should return null", result);
    }

    /* -------------------------------------------------------------
     *  Tests for setAccessible()
     * ------------------------------------------------------------- */

    private static class PrivateMember {
        private String secret = "hidden";
    }

    @Test
    public void setAccessible_NoSecurityManager_SetsFlag() throws Exception {
        System.setSecurityManager(null);
        Field field = PrivateMember.class.getDeclaredField("secret");
        assertFalse("Initially the field should not be accessible", field.isAccessible());

        SecuritySupport.setAccessible(field, true);

        assertTrue("Field should be made accessible when no SecurityManager", field.isAccessible());
    }

    @Test
    public void setAccessible_WithSecurityManager_DeniedDoesNotChangeFlag() throws Exception {
        // Deny the reflective permission required to suppress access checks
        System.setSecurityManager(new DenyPermissionSecurityManager("suppressAccessChecks"));
        Field field = PrivateMember.class.getDeclaredField("secret");
        assertFalse("Initially the field should not be accessible", field.isAccessible());

        SecuritySupport.setAccessible(field, true);

        // The call should have been caught; the flag must remain false
        assertFalse("Field should remain inaccessible when access is denied", field.isAccessible());
    }

    /* -------------------------------------------------------------
     *  Tests for getDeclaredConstructor()
     * ------------------------------------------------------------- */

    // A sample class with a private constructor used for reflection tests
    private static class Sample {
        private Sample() {}
        private Sample(String s) {}
    }

    @Test
    public void getDeclaredConstructor_NoSecurityManager_ReturnsConstructor() throws Exception {
        System.setSecurityManager(null);

        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNotNull("Constructor should be retrieved when no SecurityManager", ctor);
        assertEquals("Constructor should be the no‑arg private constructor", 0, ctor.getParameterCount());
    }

    @Test
    public void getDeclaredConstructor_NoSecurityManager_WithParameters_ReturnsConstructor() throws Exception {
        System.setSecurityManager(null);

        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        assertNotNull("Constructor with parameters should be retrieved", ctor);
        assertEquals("Constructor should have one parameter", 1, ctor.getParameterCount());
        assertEquals("Parameter type should be String", String.class, ctor.getParameterTypes()[0]);
    }

    @Test(expected = NoSuchMethodException.class)
    public void getDeclaredConstructor_NoSuchMethod_Throws() throws Exception {
        System.setSecurityManager(null);
        // Sample does not have a constructor taking Integer
        SecuritySupport.getDeclaredConstructor(Sample.class, Integer.class);
    }

    @Test
    public void getDeclaredConstructor_WithSecurityManager_DeniedReturnsNull() throws Exception {
        // Deny reflective access, causing a SecurityException inside the privileged block
        System.setSecurityManager(new DenyPermissionSecurityManager("suppressAccessChecks"));

        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNull("When reflective access is denied, the method should return null", ctor);
    }

    @Test
    public void getDeclaredConstructor_WithSecurityManager_ExistingConstructorReturned() throws Exception {
        // In this scenario we *allow* reflective access, so the constructor should be returned.
        // We install a SecurityManager that does NOT deny any permission.
        System.setSecurityManager(new SecurityManager());

        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNotNull("Constructor should be returned when SecurityManager does not deny access", ctor);
        assertEquals(0, ctor.getParameterCount());
    }
}
