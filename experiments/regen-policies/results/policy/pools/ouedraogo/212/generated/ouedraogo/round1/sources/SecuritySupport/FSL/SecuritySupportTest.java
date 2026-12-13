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
import java.lang.reflect.Modifier;
import java.security.Security;
import java.util.concurrent.Callable;

import static org.junit.Assert.*;

public class SecuritySupportTest {

    // ----------------------------------------------------------------------
    // Helper logger implementation to avoid NPEs when SecuritySupport logs
    // ----------------------------------------------------------------------
    private static class TestConfigLogging implements ConfigLogging {
        // BasicLogger methods – no‑op
        @Override public void info(String format, Object... args) {}
        @Override public void debug(String format, Object... args) {}
        @Override public void trace(String format, Object... args) {}
        @Override public void warn(String format, Object... args) {}
        @Override public void error(String format, Object... args) {}

        // ConfigLogging methods – no‑op
        @Override public void failedToRetrieveClassloader(Throwable cause) {}
        @Override public void lookup(String name, String source, String value) {}
        @Override public void notFound(String name) {}
        @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {}
        @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {}
        @Override public void configLocationsNotFound(String name, String value) {}
        @Override public void loadedConfigSource(String name, int ordinal) {}
        @Override public void duplicateValue(String key, String sourceName, String oldValue) {}
    }

    private static ConfigLogging originalLogger;
    private static SecurityManager originalSecurityManager;

    @BeforeClass
    public static void setUpClass() throws Exception {
        // Replace the static final logger with a test implementation
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);

        // Remove final modifier (required for Java 8+)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);

        originalLogger = (ConfigLogging) logField.get(null);
        logField.set(null, new TestConfigLogging());
    }

    @AfterClass
    public static void tearDownClass() throws Exception {
        // Restore original logger
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, originalLogger);
    }

    @Before
    public void setUp() {
        // Preserve any existing security manager
        originalSecurityManager = System.getSecurityManager();
        // Ensure tests start with a null security manager unless a test explicitly installs one
        System.setSecurityManager(null);
    }

    @After
    public void tearDown() {
        // Restore original security manager after each test
        System.setSecurityManager(originalSecurityManager);
    }

    // ----------------------------------------------------------------------
    // getContextClassLoader tests
    // ----------------------------------------------------------------------
    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("When no SecurityManager is present the TCCL should be returned directly",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_AllowsAccess() {
        System.setSecurityManager(new SecurityManager() {
            @Override public void checkPermission(java.security.Permission perm) {
                // allow everything
            }
        });
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("With a permissive SecurityManager the TCCL should still be retrieved", expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_Denied() {
        System.setSecurityManager(new SecurityManager() {
            @Override public void checkPermission(java.security.Permission perm) {
                if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Denied getClassLoader");
                }
            }
        });
        // The privileged block catches the SecurityException and returns null
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertNull("When access to the TCCL is denied the method should return null", actual);
    }

    // ----------------------------------------------------------------------
    // setAccessible tests
    // ----------------------------------------------------------------------
    private static class PrivateDummy {
        private String secret = "hidden";
    }

    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        Field field = PrivateDummy.class.getDeclaredField("secret");
        assertFalse("Field should not be accessible initially", field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be made accessible", field.isAccessible());

        // Reset for cleanliness
        SecuritySupport.setAccessible(field, false);
        assertFalse("Field should be reset to non‑accessible", field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithSecurityManager_AllowsAccess() throws Exception {
        System.setSecurityManager(new SecurityManager() {
            @Override public void checkPermission(java.security.Permission perm) {
                // allow everything
            }
        });
        Field field = PrivateDummy.class.getDeclaredField("secret");
        assertFalse(field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Even under a SecurityManager the field should become accessible", field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithSecurityManager_Denied() throws Exception {
        System.setSecurityManager(new SecurityManager() {
            @Override public void checkPermission(java.security.Permission perm) {
                if (perm instanceof java.lang.reflect.ReflectPermission &&
                    "suppressAccessChecks".equals(perm.getName())) {
                    throw new SecurityException("Denied suppressAccessChecks");
                }
            }
        });
        Field field = PrivateDummy.class.getDeclaredField("secret");
        boolean original = field.isAccessible();

        // The privileged block should swallow the SecurityException and leave the flag unchanged
        SecuritySupport.setAccessible(field, true);
        assertEquals("When access is denied the accessible flag must stay unchanged",
                original, field.isAccessible());
    }

    // ----------------------------------------------------------------------
    // getDeclaredConstructor tests
    // ----------------------------------------------------------------------
    private static class Sample {
        public Sample() {}
        private Sample(String s) {}
    }

    @Test
    public void testGetDeclaredConstructor_NoSecurityManager_PublicCtor() throws Exception {
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNotNull("Public no‑arg constructor should be retrieved", ctor);
        assertEquals("Constructor should belong to Sample", Sample.class, ctor.getDeclaringClass());
    }

    @Test
    public void testGetDeclaredConstructor_NoSecurityManager_PrivateCtor() throws Exception {
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        assertNotNull("Private constructor with String parameter should be retrieved", ctor);
        assertEquals("Constructor should belong to Sample", Sample.class, ctor.getDeclaringClass());
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_PublicCtor() throws Exception {
        System.setSecurityManager(new SecurityManager() {
            @Override public void checkPermission(java.security.Permission perm) {
                // allow everything
            }
        });
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNotNull("Public constructor should be retrieved under a permissive SecurityManager", ctor);
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_WithSecurityManager_NoSuchMethod() throws Exception {
        System.setSecurityManager(new SecurityManager() {
            @Override public void checkPermission(java.security.Permission perm) {
                // allow everything
            }
        });
        // There is no constructor Sample(int)
        SecuritySupport.getDeclaredConstructor(Sample.class, int.class);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_DeniedAccess() throws Exception {
        System.setSecurityManager(new SecurityManager() {
            @Override public void checkPermission(java.security.Permission perm) {
                if (perm instanceof java.lang.reflect.ReflectPermission &&
                    "suppressAccessChecks".equals(perm.getName())) {
                    throw new SecurityException("Denied reflect access");
                }
            }
        });
        // The privileged block catches the SecurityException and returns null
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        assertNull("When reflection is denied the method should return null", ctor);
    }
}
