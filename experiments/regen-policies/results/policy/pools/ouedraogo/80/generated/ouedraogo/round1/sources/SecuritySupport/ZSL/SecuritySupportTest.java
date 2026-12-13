package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.ReflectPermission;
import java.security.Permission;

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

    // ----------------------------------------------------------------------
    // Helper classes / security managers
    // ----------------------------------------------------------------------
    static class SampleClass {
        public SampleClass() {}
        public SampleClass(String s, int i) {}
        private SampleClass(double d) {}
    }

    /** SecurityManager that denies reflective access (suppressAccessChecks). */
    static class DenyReflectPermissionSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // Allow everything else
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            // Allow everything else
        }

        @Override
        public void checkPermission(Permission perm, Object context, boolean allow) {
            // Not needed for our tests
        }

        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof ReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
                throw new SecurityException("ReflectPermission denied by test SecurityManager");
            }
        }
    }

    /** SecurityManager that does nothing (allows all). */
    static class AllowAllSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // no checks -> allow everything
        }
    }

    // ----------------------------------------------------------------------
    // Tests for getContextClassLoader()
    // ----------------------------------------------------------------------
    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        System.setSecurityManager(null);
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("ContextClassLoader should be returned directly when no SecurityManager", expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager() {
        System.setSecurityManager(new AllowAllSecurityManager());
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("ContextClassLoader should be returned via privileged block when SecurityManager is present", expected, actual);
    }

    // ----------------------------------------------------------------------
    // Tests for setAccessible()
    // ----------------------------------------------------------------------
    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Field f = SampleClass.class.getDeclaredField("d");
        // ensure it starts inaccessible
        f.setAccessible(false);
        assertFalse("Field should start as not accessible", f.isAccessible());

        SecuritySupport.setAccessible(f, true);
        assertTrue("Field should be made accessible", f.isAccessible());

        // clean up
        f.setAccessible(false);
    }

    @Test
    public void testSetAccessible_WithSecurityManager_Allows() throws Exception {
        System.setSecurityManager(new AllowAllSecurityManager());
        Field f = SampleClass.class.getDeclaredField("d");
        f.setAccessible(false);
        assertFalse(f.isAccessible());

        SecuritySupport.setAccessible(f, true);
        assertTrue("Field should be made accessible when ReflectPermission is granted", f.isAccessible());

        // clean up
        f.setAccessible(false);
    }

    @Test
    public void testSetAccessible_WithSecurityManager_Denied() throws Exception {
        System.setSecurityManager(new DenyReflectPermissionSecurityManager());
        Field f = SampleClass.class.getDeclaredField("d");
        f.setAccessible(false);
        assertFalse(f.isAccessible());

        // The method should swallow the SecurityException and leave the field inaccessible
        SecuritySupport.setAccessible(f, true);
        assertFalse("Field should remain inaccessible because ReflectPermission was denied", f.isAccessible());
    }

    // ----------------------------------------------------------------------
    // Tests for getDeclaredConstructor()
    // ----------------------------------------------------------------------
    @Test
    public void testGetDeclaredConstructor_NoSecurityManager_Success() throws Exception {
        System.setSecurityManager(null);
        Constructor<? extends SampleClass> ctor = SecuritySupport.getDeclaredConstructor(SampleClass.class, String.class, int.class);
        assertNotNull("Constructor should be found", ctor);
        assertEquals("Parameter count should be 2", 2, ctor.getParameterCount());
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSecurityManager_NoSuchMethod() throws Exception {
        System.setSecurityManager(null);
        // No constructor with (int, int) exists
        SecuritySupport.getDeclaredConstructor(SampleClass.class, int.class, int.class);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_Success() throws Exception {
        System.setSecurityManager(new AllowAllSecurityManager());
        Constructor<? extends SampleClass> ctor = SecuritySupport.getDeclaredConstructor(SampleClass.class, String.class, int.class);
        assertNotNull("Constructor should be found under SecurityManager", ctor);
        assertEquals(2, ctor.getParameterCount());
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_DeniedReflectPermission() throws Exception {
        System.setSecurityManager(new DenyReflectPermissionSecurityManager());
        // Even though the constructor exists, the reflective call is blocked
        Constructor<? extends SampleClass> ctor = SecuritySupport.getDeclaredConstructor(SampleClass.class);
        assertNull("Constructor retrieval should return null when ReflectPermission is denied", ctor);
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_WithSecurityManager_NoSuchMethod() throws Exception {
        System.setSecurityManager(new AllowAllSecurityManager());
        SecuritySupport.getDeclaredConstructor(SampleClass.class, int.class, int.class);
    }
}
