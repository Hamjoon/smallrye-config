package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.security.Permission;
import java.security.PrivilegedActionException;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SecuritySupportTest {

    private SecurityManager originalSecurityManager;
    private ConfigLogging originalLogger;

    @Before
    public void setUp() throws Exception {
        // Preserve the original SecurityManager (may be null)
        originalSecurityManager = System.getSecurityManager();

        // Replace the ConfigLogging.log static field with a Mockito mock
        // The field is defined in the interface; we use reflection to set it.
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        originalLogger = (ConfigLogging) logField.get(null);
        ConfigLogging mockLog = Mockito.mock(ConfigLogging.class);
        logField.set(null, mockLog);
    }

    @After
    public void tearDown() throws Exception {
        // Restore original SecurityManager
        System.setSecurityManager(originalSecurityManager);

        // Restore original ConfigLogging.log
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, originalLogger);
    }

    /* -------------------------------------------------
     *  Tests for getContextClassLoader()
     * ------------------------------------------------- */

    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        System.setSecurityManager(null);
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Should return the thread's context class loader when no security manager",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_Succeeds() {
        // SecurityManager that allows all actions
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Should still return the thread's context class loader under a permissive security manager",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_ThrowsSecurityException() throws Exception {
        // SecurityManager that denies getClassLoader permission
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                if ("getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Denied getClassLoader");
                }
                // otherwise allow
            }
        });

        // Invoke the method; it should catch the SecurityException and return null
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertNull("When a SecurityException occurs, the method should return null", actual);

        // Verify that the logger was called
        ConfigLogging mockLog = (ConfigLogging) ConfigLogging.class.getDeclaredField("log")
                .get(null);
        Mockito.verify(mockLog).failedToRetrieveClassloader(any(Throwable.class));
    }

    /* -------------------------------------------------
     *  Tests for setAccessible()
     * ------------------------------------------------- */

    private static class Dummy {
        private String hidden = "secret";
    }

    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Field field = Dummy.class.getDeclaredField("hidden");
        // initially not accessible
        assertFalse(field.isAccessible());

        // make it accessible
        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be accessible after setAccessible(true)", field.isAccessible());

        // make it inaccessible again
        SecuritySupport.setAccessible(field, false);
        assertFalse("Field should not be accessible after setAccessible(false)", field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithSecurityManager_Allows() throws Exception {
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // allow reflect permission
                if ("suppressAccessChecks".equals(perm.getName())) {
                    // allow
                }
            }
        });
        Field field = Dummy.class.getDeclaredField("hidden");
        SecuritySupport.setAccessible(field, true);
        assertTrue("Even under a permissive security manager, setAccessible should succeed", field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithSecurityManager_Denied() throws Exception {
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // deny suppressAccessChecks permission
                if ("suppressAccessChecks".equals(perm.getName())) {
                    throw new SecurityException("Access denied for reflection");
                }
            }
        });
        Field field = Dummy.class.getDeclaredField("hidden");
        // The method should swallow the SecurityException and log it, leaving accessibility unchanged
        boolean before = field.isAccessible();
        SecuritySupport.setAccessible(field, true);
        assertEquals("Accessibility should remain unchanged when SecurityException is thrown", before, field.isAccessible());

        // Verify logging
        ConfigLogging mockLog = (ConfigLogging) ConfigLogging.class.getDeclaredField("log")
                .get(null);
        Mockito.verify(mockLog).failedToSetAccessible(any(Throwable.class), eq(field.toString()));
    }

    /* -------------------------------------------------
     *  Tests for getDeclaredConstructor()
     * ------------------------------------------------- */

    private static class Sample {
        public Sample() {}
        private Sample(String s) {}
    }

    @Test
    public void testGetDeclaredConstructor_NoSecurityManager_NoArgs() throws Exception {
        System.setSecurityManager(null);
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNotNull("Constructor should be found", ctor);
        assertEquals("Constructor should have zero parameters", 0, ctor.getParameterTypes().length);
    }

    @Test
    public void testGetDeclaredConstructor_NoSecurityManager_Private() throws Exception {
        System.setSecurityManager(null);
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        assertNotNull("Private constructor should be retrieved", ctor);
        assertEquals("Constructor should have one parameter", 1, ctor.getParameterTypes().length);
        assertEquals("Parameter type should be String", String.class, ctor.getParameterTypes()[0]);
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSecurityManager_NoSuchMethod() throws Exception {
        System.setSecurityManager(null);
        // Sample does not have a constructor with (int, int)
        SecuritySupport.getDeclaredConstructor(Sample.class, int.class, int.class);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_Succeeds() throws Exception {
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNotNull("Constructor should be retrieved under security manager", ctor);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_DeniedAccess() throws Exception {
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // Deny reflective access to constructors
                if ("suppressAccessChecks".equals(perm.getName())) {
                    throw new SecurityException("Reflective access denied");
                }
            }
        });
        // The privileged block will catch the SecurityException and log it, returning null
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class);
        assertNull("When reflective access is denied, the method should return null", ctor);

        // Verify logging
        ConfigLogging mockLog = (ConfigLogging) ConfigLogging.class.getDeclaredField("log")
                .get(null);
        Mockito.verify(mockLog).failedToRetrieveDeclaredConstructor(any(Throwable.class),
                eq(Sample.class.toString()), eq("[]"));
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_NoSuchMethod() throws Exception {
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // allow all
            }
        });
        // No such constructor; should return null (not throw) because the privileged block swallows the exception
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, int.class);
        assertNull("When constructor does not exist under a security manager, null should be returned", ctor);
    }

    @Test
    public void testGetDeclaredConstructor_PrivilegedActionExceptionWrapped() throws Exception {
        // Create a SecurityManager that throws a RuntimeException inside the privileged block
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // allow all checks
            }

            @Override
            public void checkMemberAccess(Class<?> clazz, int which) {
                // Simulate unexpected exception when reflection is attempted
                throw new RuntimeException("Unexpected failure");
            }
        });

        try {
            SecuritySupport.getDeclaredConstructor(Sample.class);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), containsString("Unexpected failure"));
        }
    }
}
