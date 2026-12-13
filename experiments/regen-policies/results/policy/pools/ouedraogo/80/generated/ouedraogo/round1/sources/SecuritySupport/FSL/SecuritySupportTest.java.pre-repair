package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.security.Permission;
import java.security.SecurityException;

import static org.junit.Assert.*;

public class SecuritySupportTest {

    private SecurityManager originalSecurityManager;

    @Before
    public void saveSecurityManager() {
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void restoreSecurityManager() {
        System.setSecurityManager(originalSecurityManager);
    }

    // -----------------------------------------------------------------
    // Helper classes used in the tests
    // -----------------------------------------------------------------
    static class Sample {
        private String secret = "hidden";

        private Sample() {
        }

        private Sample(int value) {
        }
    }

    // A SecurityManager that denies reflective access (ReflectPermission)
    static class DenyingSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // Deny any ReflectPermission (used by setAccessible / getDeclaredConstructor)
            if (perm instanceof java.lang.reflect.ReflectPermission) {
                throw new SecurityException("Reflective access denied by test SecurityManager");
            }
            // Allow everything else
        }
    }

    // -----------------------------------------------------------------
    // Tests for getContextClassLoader()
    // -----------------------------------------------------------------
    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        // Ensure default security manager is null for this test
        System.setSecurityManager(null);
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Context class loader should be the thread's class loader when no SecurityManager", expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager() {
        System.setSecurityManager(new SecurityManager());
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Context class loader should be retrieved via privileged action when a SecurityManager is present", expected, actual);
    }

    // -----------------------------------------------------------------
    // Tests for setAccessible()
    // -----------------------------------------------------------------
    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Field field = Sample.class.getDeclaredField("secret");
        assertFalse("Field should not be accessible initially", field.isAccessible());

        // Use SecuritySupport to make it accessible
        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be accessible after setAccessible(true)", field.isAccessible());

        // Verify we can read the value
        Sample instance = new Sample();
        Object value = field.get(instance);
        assertEquals("hidden", value);
    }

    @Test
    public void testSetAccessible_WithSecurityManager_DeniedReflectPermission() throws Exception {
        System.setSecurityManager(new DenyingSecurityManager());
        Field field = Sample.class.getDeclaredField("secret");
        boolean originallyAccessible = field.isAccessible();

        // The call must NOT throw; the SecurityException is caught inside SecuritySupport
        SecuritySupport.setAccessible(field, true);

        // Because the reflective permission was denied, the field should remain in its original state
        assertEquals("Field accessibility should remain unchanged when reflective access is denied",
                originallyAccessible, field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithSecurityManager_AllowedReflectPermission() throws Exception {
        // A permissive SecurityManager that still triggers the privileged path
        System.setSecurityManager(new SecurityManager());

        Field field = Sample.class.getDeclaredField("secret");
        assertFalse("Field should not be accessible initially", field.isAccessible());

        // Should succeed without propagating any exception
        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be accessible after privileged setAccessible", field.isAccessible());

        Sample instance = new Sample();
        Object value = field.get(instance);
        assertEquals("hidden", value);
    }

    // -----------------------------------------------------------------
    // Tests for getDeclaredConstructor()
    // -----------------------------------------------------------------
    @Test
    public void testGetDeclaredConstructor_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, int.class);
        assertNotNull("Constructor should be found when no SecurityManager is present", ctor);
        assertEquals("Constructor parameter count should be 1", 1, ctor.getParameterTypes().length);
        assertEquals("Parameter type should be int", int.class, ctor.getParameterTypes()[0]);
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSuchMethod_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        // No constructor with (String) exists
        SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager() throws Exception {
        System.setSecurityManager(new SecurityManager());
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNotNull("Public (actually private) no‑arg constructor should be obtained via privileged action", ctor);
        assertEquals("Constructor should have zero parameters", 0, ctor.getParameterTypes().length);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_DeniedReflectPermission() throws Exception {
        System.setSecurityManager(new DenyingSecurityManager());
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, int.class);
        assertNull("When reflective access is denied, the method should return null", ctor);
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSuchMethod_WithSecurityManager() throws Exception {
        System.setSecurityManager(new SecurityManager());
        // No such constructor; the privileged block will propagate the NoSuchMethodException
        SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
    }
}
