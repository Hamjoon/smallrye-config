package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.security.Permission;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SecuritySupport}.
 *
 * <p>The tests cover the three public static methods under both
 * “no security manager” and “security manager present” scenarios.
 * A lightweight {@link TestConfigLogging} implementation is injected
 * via reflection to capture logging calls without using any mocking
 * framework.</p>
 *
 * <p>All side‑effects (the installed {@link SecurityManager} and the
 * static {@code ConfigLogging.log} field) are restored after each test
 * to keep the test suite isolated.</p>
 */
public class SecuritySupportTest {

    /** Simple logger that records every call made by {@link SecuritySupport}. */
    private static class TestConfigLogging implements ConfigLogging {
        final List<String> messages = new ArrayList<>();

        @Override public void failedToRetrieveClassloader(Throwable cause) {
            messages.add("failedToRetrieveClassloader:" + cause);
        }

        @Override public void lookup(String name, String source, String value) {}
        @Override public void notFound(String name) {}
        @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {
            messages.add("failedToRetrieveDeclaredConstructor:" + cause + "|" + clazz + "|" + paramTypes);
        }
        @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {
            messages.add("failedToSetAccessible:" + cause + "|" + accessibleObject);
        }
        @Override public void configLocationsNotFound(String name, String value) {}
        @Override public void loadedConfigSource(String name, int ordinal) {}
        @Override public void duplicateValue(String key, String sourceName, String oldValue) {}

        // BasicLogger methods (default no‑op implementations)
        @Override public void debug(String s) {}
        @Override public void info(String s) {}
        @Override public void warn(String s) {}
        @Override public void error(String s) {}
        @Override public void trace(String s) {}

        // The interface declares a public static field `log`; we will set it via reflection.
        public static ConfigLogging log;
    }

    /** Security manager that can be tuned to throw {@link SecurityException}
     *  for specific permission checks. */
    private static class TunableSecurityManager extends SecurityManager {
        private boolean denyGetClassLoader = false;
        private boolean denyReflectPermission = false;

        void denyGetClassLoader(boolean deny) { this.denyGetClassLoader = deny; }
        void denyReflectPermission(boolean deny) { this.denyReflectPermission = deny; }

        @Override
        public void checkPermission(Permission perm) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            // Allow everything else.
        }

        @Override
        public void checkPermission(java.security.RuntimePermission perm) {
            if (denyGetClassLoader && "getClassLoader".equals(perm.getName())) {
                throw new SecurityException("Denied getClassLoader");
            }
            super.checkPermission(perm);
        }

        @Override
        public void checkPermission(java.lang.reflect.ReflectPermission perm) {
            if (denyReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
                throw new SecurityException("Denied suppressAccessChecks");
            }
            super.checkPermission(perm);
        }
    }

    private static SecurityManager originalSecurityManager;
    private static TestConfigLogging testLogger;
    private static TunableSecurityManager tunableSM;

    @BeforeClass
    public static void injectLogger() throws Exception {
        // Preserve original logger (if any) and replace it with our test logger.
        testLogger = new TestConfigLogging();

        // The ConfigLogging interface contains a static field `log`.
        // Use reflection to set it.
        java.lang.reflect.Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, testLogger);
    }

    @AfterClass
    public static void restoreLogger() throws Exception {
        // Restore the original logger (null is fine for the purposes of this test suite).
        java.lang.reflect.Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, null);
    }

    @Before
    public void setUp() {
        // Save the current security manager and start with a fresh, permissive one.
        originalSecurityManager = System.getSecurityManager();
        tunableSM = new TunableSecurityManager();
        System.setSecurityManager(tunableSM);
        testLogger.messages.clear();
    }

    @After
    public void tearDown() {
        // Restore original security manager after each test.
        System.setSecurityManager(originalSecurityManager);
    }

    /* -------------------------------------------------------------
     *  Tests for getContextClassLoader()
     * ------------------------------------------------------------- */

    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        // Remove any security manager for this test.
        System.setSecurityManager(null);
        ClassLoader expected = Thread.currentThread().getContextClassLoader();

        ClassLoader actual = SecuritySupport.getContextClassLoader();

        assertSame("Should return the thread's context class loader when no SM is present", expected, actual);
        assertTrue("No logging should have occurred", testLogger.messages.isEmpty());
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_Allowed() {
        // Security manager present but does not deny getClassLoader.
        tunableSM.denyGetClassLoader(false);
        ClassLoader expected = Thread.currentThread().getContextClassLoader();

        ClassLoader actual = SecuritySupport.getContextClassLoader();

        assertSame("Should still retrieve the context class loader when permission is granted", expected, actual);
        assertTrue("No logging should have occurred", testLogger.messages.isEmpty());
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_Denied() {
        // Deny the getClassLoader permission – the privileged block will catch the exception.
        tunableSM.denyGetClassLoader(true);

        ClassLoader actual = SecuritySupport.getContextClassLoader();

        assertNull("When getClassLoader is denied, method should return null", actual);
        assertEquals("Exactly one log entry expected", 1, testLogger.messages.size());
        assertTrue("Log entry should be about failedToRetrieveClassloader",
                testLogger.messages.get(0).startsWith("failedToRetrieveClassloader:"));
    }

    /* -------------------------------------------------------------
     *  Tests for setAccessible()
     * ------------------------------------------------------------- */

    private static class PrivateMember {
        private String secret = "hidden";
    }

    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Field field = PrivateMember.class.getDeclaredField("secret");
        assertFalse("Field should initially be inaccessible", field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should become accessible", field.isAccessible());
        assertTrue("No logging should have occurred", testLogger.messages.isEmpty());
    }

    @Test
    public void testSetAccessible_WithSecurityManager_Allowed() throws Exception {
        tunableSM.denyReflectPermission(false);
        Field field = PrivateMember.class.getDeclaredField("secret");
        assertFalse(field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should become accessible when permission is granted", field.isAccessible());
        assertTrue("No logging should have occurred", testLogger.messages.isEmpty());
    }

    @Test
    public void testSetAccessible_WithSecurityManager_Denied() throws Exception {
        tunableSM.denyReflectPermission(true);
        Field field = PrivateMember.class.getDeclaredField("secret");
        assertFalse(field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertFalse("Field should remain inaccessible when permission is denied", field.isAccessible());

        assertEquals("Exactly one log entry expected", 1, testLogger.messages.size());
        String log = testLogger.messages.get(0);
        assertTrue("Log entry should be about failedToSetAccessible",
                log.startsWith("failedToSetAccessible:"));
        assertTrue("Log should contain the field's toString()", log.contains(field.toString()));
    }

    /* -------------------------------------------------------------
     *  Tests for getDeclaredConstructor()
     * ------------------------------------------------------------- */

    /** Simple class with a private constructor used for reflection tests. */
    private static class SampleClass {
        private SampleClass() {}
        private SampleClass(String s) {}
    }

    @Test
    public void testGetDeclaredConstructor_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Constructor<SampleClass> ctor = SecuritySupport.getDeclaredConstructor(SampleClass.class);
        assertNotNull("Constructor should be found", ctor);
        assertFalse("Constructor should be private", ctor.isAccessible());
        // Verify we can instantiate via reflection.
        ctor.setAccessible(true);
        SampleClass instance = ctor.newInstance();
        assertNotNull("Instance created via private constructor", instance);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_Allowed() throws Exception {
        tunableSM.denyReflectPermission(false);
        Constructor<SampleClass> ctor = SecuritySupport.getDeclaredConstructor(SampleClass.class);
        assertNotNull("Constructor should be retrieved when permission is granted", ctor);
        assertFalse(ctor.isAccessible());
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_Denied() throws Exception {
        tunableSM.denyReflectPermission(true);
        Constructor<SampleClass> ctor = SecuritySupport.getDeclaredConstructor(SampleClass.class);
        // When permission is denied the privileged block catches SecurityException and returns null.
        assertNull("Constructor should be null when permission is denied", ctor);
        assertEquals(1, testLogger.messages.size());
        String log = testLogger.messages.get(0);
        assertTrue("Log entry should be about failedToRetrieveDeclaredConstructor",
                log.startsWith("failedToRetrieveDeclaredConstructor:"));
        assertTrue("Log should contain class name", log.contains(SampleClass.class.getName()));
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSuchMethod() throws Exception {
        // No security manager – expect the original exception to be propagated.
        System.setSecurityManager(null);
        SecuritySupport.getDeclaredConstructor(SampleClass.class, int.class);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_NoSuchMethod() throws Exception {
        tunableSM.denyReflectPermission(false);
        try {
            SecuritySupport.getDeclaredConstructor(SampleClass.class, int.class);
            fail("Expected NoSuchMethodException");
        } catch (NoSuchMethodException expected) {
            // Expected path – ensure no logging of a SecurityException.
            assertTrue("No logging should have occurred for NoSuchMethodException", testLogger.messages.isEmpty());
        }
    }
}
