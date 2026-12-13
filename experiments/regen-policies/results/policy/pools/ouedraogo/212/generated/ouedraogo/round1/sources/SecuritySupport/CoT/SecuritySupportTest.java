package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.security.Permission;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SecuritySupportTest {

    private SecurityManager originalSecurityManager;
    private ConfigLogging originalLogger;

    @Before
    public void setUp() {
        // Preserve original security manager and logger
        originalSecurityManager = System.getSecurityManager();
        originalLogger = ConfigLogging.log;
        // Install a mock logger so we can verify logging calls
        ConfigLogging mockLogger = Mockito.mock(ConfigLogging.class);
        ConfigLogging.log = mockLogger;
    }

    @After
    public void tearDown() {
        // Restore original security manager and logger
        System.setSecurityManager(originalSecurityManager);
        ConfigLogging.log = originalLogger;
    }

    /* --------------------------------------------------------------------- */
    /*  getContextClassLoader()                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetContextClassLoader_NoSecurityManager_ReturnsCurrentThreadClassLoader() {
        System.setSecurityManager(null);
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Should return the thread's context class loader when no security manager is present",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_ReturnsCurrentThreadClassLoader() {
        System.setSecurityManager(new AllowAllSecurityManager());
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Should return the thread's context class loader when a security manager is present",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager_DeniedPermission_LogsAndReturnsNull() {
        System.setSecurityManager(new DenyGetClassLoaderSecurityManager());
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertNull("When getContextClassLoader is denied, method should return null", actual);
        Mockito.verify(ConfigLogging.log).failedToRetrieveClassloader(Mockito.any(SecurityException.class));
    }

    /* --------------------------------------------------------------------- */
    /*  setAccessible(AccessibleObject, boolean)                             */
    /* --------------------------------------------------------------------- */

    private static class Dummy {
        private String secret = "hidden";
        private Dummy() {}
    }

    @Test
    public void testSetAccessible_NoSecurityManager_SetsFlag() throws Exception {
        System.setSecurityManager(null);
        Field field = Dummy.class.getDeclaredField("secret");
        assertFalse("Field should initially be not accessible", field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field must be accessible after setAccessible call", field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithSecurityManager_AllowsSetting() throws Exception {
        System.setSecurityManager(new AllowAllSecurityManager());
        Field field = Dummy.class.getDeclaredField("secret");
        assertFalse(field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue(field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithSecurityManager_DeniedPermission_LogsAndKeepsOriginal() throws Exception {
        System.setSecurityManager(new DenyReflectPermissionSecurityManager());
        Field field = Dummy.class.getDeclaredField("secret");
        assertFalse(field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        // The call should have been caught; the flag stays unchanged
        assertFalse("Field must remain not accessible when permission is denied", field.isAccessible());

        Mockito.verify(ConfigLogging.log).failedToSetAccessible(Mockito.any(SecurityException.class), eq(field.toString()));
    }

    @Test(expected = NullPointerException.class)
    public void testSetAccessible_NullObject_ThrowsNPE() {
        SecuritySupport.setAccessible((AccessibleObject) null, true);
    }

    /* --------------------------------------------------------------------- */
    /*  getDeclaredConstructor(Class<T>, Class<?>...)                         */
    /* --------------------------------------------------------------------- */

    private static class Sample {
        public Sample() {}
        public Sample(String s, int i) {}
    }

    @Test
    public void testGetDeclaredConstructor_NoSecurityManager_ReturnsConstructor() throws Exception {
        System.setSecurityManager(null);
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class, int.class);
        assertNotNull("Constructor should be found", ctor);
        assertEquals("Constructor parameter count must match", 2, ctor.getParameterCount());
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSuchMethod_ThrowsException() throws Exception {
        System.setSecurityManager(null);
        SecuritySupport.getDeclaredConstructor(Sample.class, double.class);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_ReturnsConstructor() throws Exception {
        System.setSecurityManager(new AllowAllSecurityManager());
        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class, int.class);
        assertNotNull("Constructor should be found even with a security manager", ctor);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_DeniedPermission_LogsAndReturnsNull() throws Exception {
        System.setSecurityManager(new DenyReflectPermissionSecurityManager());

        Constructor<Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, String.class, int.class);
        assertNull("When reflection is denied, method should return null", ctor);
        Mockito.verify(ConfigLogging.log).failedToRetrieveDeclaredConstructor(
                Mockito.any(SecurityException.class),
                eq(Sample.class.toString()),
                eq("[class java.lang.String, int]"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetDeclaredConstructor_NullClass_ThrowsNPE() throws Exception {
        SecuritySupport.getDeclaredConstructor(null, String.class);
    }

    @Test(expected = NullPointerException.class)
    public void testGetDeclaredConstructor_NullParamTypes_ThrowsNPE() throws Exception {
        SecuritySupport.getDeclaredConstructor(Sample.class, (Class<?>[]) null);
    }

    /* --------------------------------------------------------------------- */
    /*  Helper SecurityManager implementations for testing                 */
    /* --------------------------------------------------------------------- */

    /**
     * A permissive SecurityManager that allows all checks.
     */
    private static class AllowAllSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // allow everything
        }
    }

    /**
     * Denies the RuntimePermission "getClassLoader" used by Thread.getContextClassLoader().
     */
    private static class DenyGetClassLoaderSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                throw new SecurityException("Access to getClassLoader denied");
            }
        }
    }

    /**
     * Denies ReflectPermission "suppressAccessChecks" used by setAccessible() and reflective
     * constructor look‑ups.
     */
    private static class DenyReflectPermissionSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof java.lang.reflect.ReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
                throw new SecurityException("Reflect permission denied");
            }
        }
    }
}
