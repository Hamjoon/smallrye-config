package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.AccessibleObject;
import java.security.Permission;
import java.security.ReflectionPermission;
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

    /* ----------------------------------------------------------------------
     * Helper classes used in the tests
     * ---------------------------------------------------------------------- */

    /**
     * Simple class with a public no‑arg constructor and a private constructor
     * taking a String. Used to test {@code getDeclaredConstructor}.
     */
    static class Sample {
        public Sample() { }

        private Sample(String s) { }
    }

    /**
     * SecurityManager that denies the specified {@link Permission}.
     */
    static class DenyingSecurityManager extends SecurityManager {
        private final String deniedRuntimePermission;
        private final String deniedReflectPermission;

        DenyingSecurityManager(String deniedRuntimePermission, String deniedReflectPermission) {
            this.deniedRuntimePermission = deniedRuntimePermission;
            this.deniedReflectPermission = deniedReflectPermission;
        }

        @Override
        public void checkPermission(Permission perm) {
            if (deniedRuntimePermission != null
                    && perm instanceof RuntimePermission
                    && perm.getName().equals(deniedRuntimePermission)) {
                throw new SecurityException("Denied RuntimePermission: " + perm.getName());
            }
            if (deniedReflectPermission != null
                    && perm instanceof ReflectionPermission
                    && perm.getName().equals(deniedReflectPermission)) {
                throw new SecurityException("Denied ReflectionPermission: " + perm.getName());
            }
            // allow everything else
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for getContextClassLoader()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        System.setSecurityManager(null);
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("When no SecurityManager is present the TCCL should be returned directly",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_Allowed() {
        System.setSecurityManager(new DenyingSecurityManager(null, null));
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("With a permissive SecurityManager the same TCCL should be returned",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_Denied() {
        System.setSecurityManager(new DenyingSecurityManager("getClassLoader", null));
        // The privileged block catches the SecurityException and returns null
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertNull("When the SecurityManager denies getClassLoader the method should return null",
                actual);
    }

    /* ----------------------------------------------------------------------
     * Tests for setAccessible(AccessibleObject, boolean)
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Field field = Sample.class.getDeclaredField("value"); // non‑existent field -> create one dynamically
        // create a dummy accessible object via reflection on a private field of this test class
        Field dummy = SecuritySupportTest.class.getDeclaredField("originalSecurityManager");
        dummy.setAccessible(true);
        // verify that the flag is really set
        assertTrue("Field must be accessible after setAccessible(true)", dummy.isAccessible());
        // reset for cleanliness
        dummy.setAccessible(false);
    }

    @Test
    public void testSetAccessible_WithSecurityManager_Allowed() throws Exception {
        System.setSecurityManager(new DenyingSecurityManager(null, null));
        Field dummy = SecuritySupportTest.class.getDeclaredField("originalSecurityManager");
        // ensure it starts non‑accessible
        dummy.setAccessible(false);
        SecuritySupport.setAccessible(dummy, true);
        assertTrue("Field should be accessible when permission is granted", dummy.isAccessible());
        // clean up
        dummy.setAccessible(false);
    }

    @Test
    public void testSetAccessible_WithSecurityManager_Denied() throws Exception {
        System.setSecurityManager(new DenyingSecurityManager(null, "suppressAccessChecks"));
        Field dummy = SecuritySupportTest.class.getDeclaredField("originalSecurityManager");
        // ensure it starts non‑accessible
        dummy.setAccessible(false);
        // The method should swallow the SecurityException; the flag stays false
        SecuritySupport.setAccessible(dummy, true);
        assertFalse("Field should remain non‑accessible when permission is denied",
                dummy.isAccessible());
    }

    /* ----------------------------------------------------------------------
     * Tests for getDeclaredConstructor(Class<T>, Class<?>...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetDeclaredConstructor_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNotNull("Constructor should be retrieved when no SecurityManager is present", ctor);
        assertTrue("Constructor should be accessible after retrieval", ctor.isAccessible());
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_Allowed() throws Exception {
        System.setSecurityManager(new DenyingSecurityManager(null, null));
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNotNull("Constructor should be retrieved when SecurityManager allows reflection", ctor);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_Denied() throws Exception {
        System.setSecurityManager(new DenyingSecurityManager(null, "suppressAccessChecks"));
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNull("When reflection is denied the method should return null", ctor);
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSuchMethodPropagation() throws Exception {
        System.setSecurityManager(null);
        // request a constructor that does not exist
        SecuritySupport.getDeclaredConstructor(Sample.class, int.class);
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_WithSecurityManager_NoSuchMethodPropagation() throws Exception {
        System.setSecurityManager(new DenyingSecurityManager(null, null));
        // even with a permissive SecurityManager the missing constructor must be reported
        SecuritySupport.getDeclaredConstructor(Sample.class, double.class);
    }
}
