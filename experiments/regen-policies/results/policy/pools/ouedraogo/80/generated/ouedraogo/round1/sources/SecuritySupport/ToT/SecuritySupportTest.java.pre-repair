package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.security.Permission;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class SecuritySupportTest {

    /* ----------------------------------------------------------------------
     * Minimal stubs required to compile the test without pulling the whole
     * library.  They provide no‑op implementations that satisfy the compiler
     * and allow the static logger field (ConfigLogging.log) to be replaced
     * with a safe dummy instance.
     * ---------------------------------------------------------------------- */
    public interface BasicLogger { /* no methods needed for the test */ }

    public static class DummyConfigLogging implements ConfigLogging {
        public static final DummyConfigLogging INSTANCE = new DummyConfigLogging();

        @Override public ConfigLogging log() { return this; }

        // All logging methods are no‑ops.
        @Override public void failedToRetrieveClassloader(Throwable cause) { }
        @Override public void lookup(String name, String source, String value) { }
        @Override public void notFound(String name) { }
        @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) { }
        @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) { }
        @Override public void configLocationsNotFound(String name, String value) { }
        @Override public void loadedConfigSource(String name, int ordinal) { }
    }

    /* ----------------------------------------------------------------------
     * Helper classes used in the tests
     * ---------------------------------------------------------------------- */
    private static class SampleClass {
        private SampleClass() { }
        private SampleClass(String s) { }
    }

    private static class WithPrivateField {
        private String hidden = "secret";
    }

    /* ----------------------------------------------------------------------
     * Install a dummy logger before any test runs.  The logger field in the
     * ConfigLogging interface is a public static final field; we replace its
     * value via reflection (the field is final but can be modified for test
     * purposes).
     * ---------------------------------------------------------------------- */
    @BeforeClass
    public static void setUpLogger() throws Exception {
        // ConfigLogging.log is a static field of the interface; replace it.
        java.lang.reflect.Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);

        // Remove final modifier
        java.lang.reflect.Field modifiers = java.lang.reflect.Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(logField, logField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);

        logField.set(null, DummyConfigLogging.INSTANCE);
    }

    @AfterClass
    public static void restoreLogger() throws Exception {
        // Restore to null (the original state in this isolated test environment)
        java.lang.reflect.Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, null);
    }

    @After
    public void clearSecurityManager() {
        System.setSecurityManager(null);
    }

    /* ----------------------------------------------------------------------
     * SecurityManager implementations that either allow everything or deny a
     * specific permission.
     * ---------------------------------------------------------------------- */
    private static class DenyGetClassLoaderSM extends SecurityManager {
        @Override public void checkPermission(Permission perm) { /* allow all */ }
        @Override public void checkPermission(Permission perm, Object context) { /* allow all */ }
        @Override public void checkPropertyAccess(String key) { /* allow */ }

        @Override public void checkPermission(RuntimePermission perm) {
            if ("getClassLoader".equals(perm.getName())) {
                throw new SecurityException("Denied getClassLoader");
            }
        }
    }

    private static class DenySuppressAccessChecksSM extends SecurityManager {
        @Override public void checkPermission(Permission perm) { /* allow all */ }
        @Override public void checkPermission(Permission perm, Object context) { /* allow all */ }
        @Override public void checkPropertyAccess(String key) { /* allow */ }

        @Override public void checkPermission(java.lang.RuntimePermission perm) {
            // no special handling
        }

        @Override public void checkPermission(java.lang.reflect.ReflectPermission perm) {
            if ("suppressAccessChecks".equals(perm.getName())) {
                throw new SecurityException("Denied suppressAccessChecks");
            }
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for getContextClassLoader()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("When no SecurityManager is installed, the TCCL should be returned directly",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_Allows() {
        System.setSecurityManager(new SecurityManager()); // permissive
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("With a permissive SecurityManager, the TCCL should still be returned", expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_Denied() {
        System.setSecurityManager(new DenyGetClassLoaderSM());
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertNull("When the SecurityManager denies getClassLoader, the method should return null",
                actual);
    }

    /* ----------------------------------------------------------------------
     * Tests for setAccessible()
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        Field field = WithPrivateField.class.getDeclaredField("hidden");
        assertFalse("Field should initially be inaccessible", field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be made accessible when no SecurityManager is present", field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithSecurityManager_Denied() throws Exception {
        System.setSecurityManager(new DenySuppressAccessChecksSM());

        Field field = WithPrivateField.class.getDeclaredField("hidden");
        assertFalse("Field should initially be inaccessible", field.isAccessible());

        // The call should swallow the SecurityException and leave the field unchanged.
        SecuritySupport.setAccessible(field, true);
        assertFalse("Field must remain inaccessible when the SecurityManager denies access", field.isAccessible());
    }

    /* ----------------------------------------------------------------------
     * Tests for getDeclaredConstructor()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetDeclaredConstructor_NoSecurityManager_NoArgs() throws Exception {
        Constructor<? extends SampleClass> ctor = SecuritySupport.getDeclaredConstructor(SampleClass.class);
        assertNotNull("Constructor should be found", ctor);
        assertEquals("Constructor should have no parameters", 0, ctor.getParameterTypes().length);
    }

    @Test
    public void testGetDeclaredConstructor_NoSecurityManager_WithArgs() throws Exception {
        Constructor<? extends SampleClass> ctor = SecuritySupport.getDeclaredConstructor(SampleClass.class, String.class);
        assertNotNull("Constructor with a String argument should be found", ctor);
        assertArrayEquals("Parameter types must match", new Class<?>[]{String.class}, ctor.getParameterTypes());
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSecurityManager_NoSuchMethod() throws Exception {
        SecuritySupport.getDeclaredConstructor(SampleClass.class, int.class);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_DeniedAccess() throws Exception {
        System.setSecurityManager(new DenySuppressAccessChecksSM());

        // The security manager will block the reflective operation; the method should
        // return null rather than throwing.
        Constructor<? extends SampleClass> ctor = SecuritySupport.getDeclaredConstructor(SampleClass.class);
        assertNull("When access is denied, the method should return null", ctor);
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_WithSecurityManager_NoSuchMethod() throws Exception {
        System.setSecurityManager(new DenySuppressAccessChecksSM());
        // Even though access is denied, a missing constructor must still surface as
        // NoSuchMethodException.
        SecuritySupport.getDeclaredConstructor(SampleClass.class, int.class);
    }
}
