package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.security.Permission;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class SecuritySupportTest {

    /* ----------------------------------------------------------------------
     *  List of public (package‑private static) methods in SecuritySupport
     * ----------------------------------------------------------------------
     *
     *   static ClassLoader getContextClassLoader()
     *
     *   static void setAccessible(AccessibleObject object, boolean flag)
     *
     *   static <T> Constructor<? extends T> getDeclaredConstructor(
     *           Class<T> clazz, Class<?>... paramTypes) throws NoSuchMethodException
     *
     * ---------------------------------------------------------------------- */

    private SecurityManager originalSecurityManager;
    private ClassLoader originalContextClassLoader;

    @Before
    public void saveOriginalState() {
        originalSecurityManager = System.getSecurityManager();
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @After
    public void restoreOriginalState() {
        System.setSecurityManager(originalSecurityManager);
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    /* --------------------------------------------------------------
     *  Helper SecurityManager that can be configured to throw a
     *  SecurityException for reflection related permissions.
     * -------------------------------------------------------------- */
    private static class ThrowingSecurityManager extends SecurityManager {
        private final boolean denySuppressAccessChecks;

        ThrowingSecurityManager(boolean denySuppressAccessChecks) {
            this.denySuppressAccessChecks = denySuppressAccessChecks;
        }

        @Override
        public void checkPermission(Permission perm) {
            // Allow everything else
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            // Allow everything else
        }

        @Override
        public void checkPermission(java.security.SecurityPermission perm) {
            // Allow everything else
        }

        @Override
        public void checkPermission(java.lang.RuntimePermission perm) {
            // Allow everything else
        }

        @Override
        public void checkPermission(java.util.PropertyPermission perm) {
            // Allow everything else
        }

        @Override
        public void checkPermission(java.lang.reflect.ReflectPermission perm) {
            if (denySuppressAccessChecks && "suppressAccessChecks".equals(perm.getName())) {
                throw new SecurityException("Access denied for suppressAccessChecks");
            }
        }
    }

    /* ----------------------- getContextClassLoader ----------------------- */

    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        System.setSecurityManager(null);
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Should return the thread's context class loader when no security manager", expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_ReturnsClassLoader() {
        System.setSecurityManager(new ThrowingSecurityManager(false));
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Should still return the thread's context class loader under a permissive security manager", expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_NullClassLoader() {
        System.setSecurityManager(new ThrowingSecurityManager(false));
        Thread.currentThread().setContextClassLoader(null);
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertNull("When the thread's context class loader is null, the method should return null", actual);
    }

    /* ----------------------- setAccessible ----------------------- */

    private static class Dummy {
        private String secret = "hidden";
    }

    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Field field = Dummy.class.getDeclaredField("secret");
        assertFalse("Field should not be accessible initially", field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be made accessible", field.isAccessible());

        // cleanup
        field.setAccessible(false);
    }

    @Test
    public void testSetAccessible_WithSecurityManager_Success() throws Exception {
        System.setSecurityManager(new ThrowingSecurityManager(false));
        Field field = Dummy.class.getDeclaredField("secret");
        assertFalse(field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be accessible when security manager permits suppressAccessChecks", field.isAccessible());

        // cleanup
        field.setAccessible(false);
    }

    @Test
    public void testSetAccessible_WithSecurityManager_SecurityException() throws Exception {
        System.setSecurityManager(new ThrowingSecurityManager(true));
        Field field = Dummy.class.getDeclaredField("secret");
        assertFalse(field.isAccessible());

        // The method should swallow the SecurityException and leave the field inaccessible
        SecuritySupport.setAccessible(field, true);
        assertFalse("Field should remain inaccessible after SecurityException is swallowed", field.isAccessible());
    }

    /* ----------------------- getDeclaredConstructor ----------------------- */

    private static class Sample {
        public Sample() { }
        private Sample(String s) { }
    }

    @Test
    public void testGetDeclaredConstructor_NoSecurityManager_PublicCtor() throws Exception {
        System.setSecurityManager(null);
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNotNull("Should retrieve the public no‑arg constructor", ctor);
        assertEquals("Constructor should belong to Sample class", Sample.class, ctor.getDeclaringClass());
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSecurityManager_NoSuchMethod() throws Exception {
        System.setSecurityManager(null);
        // Asking for a constructor that does not exist
        SecuritySupport.getDeclaredConstructor(Sample.class, int.class);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_Success() throws Exception {
        System.setSecurityManager(new ThrowingSecurityManager(false));
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        assertNotNull("Should retrieve private constructor when security manager permits", ctor);
        assertEquals("Parameter type should be String", String.class, ctor.getParameterTypes()[0]);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_SecurityException() throws Exception {
        System.setSecurityManager(new ThrowingSecurityManager(true));
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        // Because the reflective operation is blocked, the method returns null (after logging)
        assertNull("When reflection is denied, method should return null", ctor);
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_WithSecurityManager_NoSuchMethod() throws Exception {
        System.setSecurityManager(new ThrowingSecurityManager(false));
        // Non‑existent constructor, should propagate NoSuchMethodException
        SecuritySupport.getDeclaredConstructor(Sample.class, int.class);
    }
}
