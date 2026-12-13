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
import java.security.PrivilegedActionException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SecuritySupportTest {

    /** Simple logger implementation that records every call for verification. */
    private static class RecordingLogger implements ConfigLogging {
        final List<String> messages = Collections.synchronizedList(new ArrayList<>());

        @Override public void failedToRetrieveClassloader(Throwable cause) {
            messages.add("failedToRetrieveClassloader:" + cause);
        }
        @Override public void lookup(String name, String source, String value) { }
        @Override public void notFound(String name) { }
        @Override public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {
            messages.add("failedToRetrieveDeclaredConstructor:" + cause + ":" + clazz + ":" + paramTypes);
        }
        @Override public void failedToSetAccessible(Throwable cause, String accessibleObject) {
            messages.add("failedToSetAccessible:" + cause + ":" + accessibleObject);
        }
        @Override public void configLocationsNotFound(String name, String value) { }
        @Override public void loadedConfigSource(String name, int ordinal) { }

        // The interface defines a static field `log`.  We do not need to implement it here.
    }

    private SecurityManager originalSecurityManager;
    private ConfigLogging originalLogger;
    private RecordingLogger testLogger = new RecordingLogger();

    @Before
    public void setUp() throws Exception {
        // Preserve original SecurityManager (may be null)
        originalSecurityManager = System.getSecurityManager();

        // Replace the static ConfigLogging.log with our test logger via reflection
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        originalLogger = (ConfigLogging) logField.get(null);
        logField.set(null, testLogger);
    }

    @After
    public void tearDown() throws Exception {
        // Restore original SecurityManager
        System.setSecurityManager(originalSecurityManager);

        // Restore original logger
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, originalLogger);
    }

    /** Helper security manager that throws SecurityException for a given permission class. */
    private static class PermissionBlockingSecurityManager extends SecurityManager {
        private final Class<? extends Permission> blockedPermission;

        PermissionBlockingSecurityManager(Class<? extends Permission> blockedPermission) {
            this.blockedPermission = blockedPermission;
        }

        @Override
        public void checkPermission(Permission perm) {
            if (blockedPermission.isInstance(perm)) {
                throw new SecurityException("Blocked permission: " + perm);
            }
            // allow everything else
        }
    }

    // -------------------------------------------------------------------------
    // Tests for getContextClassLoader()
    // -------------------------------------------------------------------------

    @Test
    public void getContextClassLoader_withoutSecurityManager_returnsThreadTCCL() {
        System.setSecurityManager(null); // ensure no SM
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Should return the thread's context class loader", expected, actual);
        assertTrue("No logging should have occurred", testLogger.messages.isEmpty());
    }

    @Test
    public void getContextClassLoader_withSecurityManager_allowsAccess() {
        System.setSecurityManager(new PermissionBlockingSecurityManager(RuntimePermission.class) {
            // Override to block only a different permission, not getClassLoader
            @Override
            public void checkPermission(Permission perm) {
                // Do NOT block RuntimePermission "getClassLoader"
                // Allow everything
            }
        });
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Should still retrieve the thread's context class loader under SM", expected, actual);
        assertTrue("No logging should have occurred", testLogger.messages.isEmpty());
    }

    @Test
    public void getContextClassLoader_withSecurityManager_andSecurityException_logsAndReturnsNull() throws Exception {
        // Block RuntimePermission "getClassLoader" which causes Thread.getContextClassLoader() to throw
        System.setSecurityManager(new PermissionBlockingSecurityManager(RuntimePermission.class) {
            @Override
            public void checkPermission(Permission perm) {
                if ("getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Denied getClassLoader");
                }
            }
        });
        ClassLoader result = SecuritySupport.getContextClassLoader();
        assertNull("When a SecurityException is thrown, method should return null", result);
        assertEquals(1, testLogger.messages.size());
        assertTrue(testLogger.messages.get(0).startsWith("failedToRetrieveClassloader:java.lang.SecurityException"));
    }

    // -------------------------------------------------------------------------
    // Tests for setAccessible()
    // -------------------------------------------------------------------------

    private static class PrivateDummy {
        private String secret = "hidden";
    }

    @Test
    public void setAccessible_withoutSecurityManager_setsFlag() throws Exception {
        System.setSecurityManager(null);
        Field field = PrivateDummy.class.getDeclaredField("secret");
        assertFalse("Initially not accessible", field.isAccessible());
        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be accessible after call", field.isAccessible());
        assertTrue("No logging should have occurred", testLogger.messages.isEmpty());
    }

    @Test
    public void setAccessible_withSecurityManager_allowsAccess() throws Exception {
        // Do not block ReflectPermission "suppressAccessChecks"
        System.setSecurityManager(new PermissionBlockingSecurityManager(RuntimePermission.class) {
            @Override public void checkPermission(Permission perm) { /* allow all */ }
        });
        Field field = PrivateDummy.class.getDeclaredField("secret");
        assertFalse(field.isAccessible());
        SecuritySupport.setAccessible(field, true);
        assertTrue(field.isAccessible());
        assertTrue(testLogger.messages.isEmpty());
    }

    @Test
    public void setAccessible_withSecurityManager_andSecurityException_logs() throws Exception {
        // Block ReflectPermission "suppressAccessChecks" which causes setAccessible to throw
        System.setSecurityManager(new PermissionBlockingSecurityManager(java.lang.reflect.ReflectPermission.class) {
            @Override public void checkPermission(Permission perm) {
                if ("suppressAccessChecks".equals(perm.getName())) {
                    throw new SecurityException("Denied suppressAccessChecks");
                }
            }
        });
        Field field = PrivateDummy.class.getDeclaredField("secret");
        assertFalse(field.isAccessible());
        SecuritySupport.setAccessible(field, true);
        // The flag should remain unchanged because the call failed
        assertFalse("Field should remain not accessible after blocked setAccessible", field.isAccessible());
        assertEquals(1, testLogger.messages.size());
        assertTrue(testLogger.messages.get(0).startsWith("failedToSetAccessible:java.lang.SecurityException"));
    }

    // -------------------------------------------------------------------------
    // Tests for getDeclaredConstructor()
    // -------------------------------------------------------------------------

    private static class Sample {
        public Sample() {}
        private Sample(String s) {}
    }

    @Test
    public void getDeclaredConstructor_withoutSecurityManager_returnsConstructor() throws Exception {
        System.setSecurityManager(null);
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNotNull("Constructor should be found", ctor);
        assertEquals("Should be the no‑arg constructor", 0, ctor.getParameterCount());
        assertTrue(testLogger.messages.isEmpty());
    }

    @Test
    public void getDeclaredConstructor_withoutSecurityManager_withParameters_returnsCorrectConstructor() throws Exception {
        System.setSecurityManager(null);
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        assertNotNull(ctor);
        assertEquals(1, ctor.getParameterCount());
        assertTrue(testLogger.messages.isEmpty());
    }

    @Test(expected = NoSuchMethodException.class)
    public void getDeclaredConstructor_withoutSecurityManager_missingConstructor_throws() throws Exception {
        System.setSecurityManager(null);
        SecuritySupport.getDeclaredConstructor(Sample.class, int.class);
    }

    @Test
    public void getDeclaredConstructor_withSecurityManager_allowsAccess() throws Exception {
        // Allow all permissions, just have a security manager present
        System.setSecurityManager(new PermissionBlockingSecurityManager(RuntimePermission.class) {
            @Override public void checkPermission(Permission perm) { /* allow */ }
        });
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        assertNotNull(ctor);
        assertEquals(1, ctor.getParameterCount());
        assertTrue(testLogger.messages.isEmpty());
    }

    @Test
    public void getDeclaredConstructor_withSecurityManager_andSecurityException_logsAndReturnsNull() throws Exception {
        // Block ReflectPermission "suppressAccessChecks" which makes getDeclaredConstructor throw SecurityException
        System.setSecurityManager(new PermissionBlockingSecurityManager(java.lang.reflect.ReflectPermission.class) {
            @Override public void checkPermission(Permission perm) {
                if ("suppressAccessChecks".equals(perm.getName())) {
                    throw new SecurityException("Denied suppressAccessChecks");
                }
            }
        });
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        assertNull("When access is denied, the method should return null", ctor);
        assertEquals(1, testLogger.messages.size());
        assertTrue(testLogger.messages.get(0).startsWith("failedToRetrieveDeclaredConstructor:java.lang.SecurityException"));
    }

    @Test(expected = NoSuchMethodException.class)
    public void getDeclaredConstructor_withSecurityManager_missingConstructor_propagates() throws Exception {
        // Security manager present but no blocking of reflection permissions
        System.setSecurityManager(new PermissionBlockingSecurityManager(RuntimePermission.class) {
            @Override public void checkPermission(Permission perm) { /* allow all */ }
        });
        // Request a constructor that does not exist – should be wrapped in PrivilegedActionException and re‑thrown
        SecuritySupport.getDeclaredConstructor(Sample.class, int.class);
    }
}
