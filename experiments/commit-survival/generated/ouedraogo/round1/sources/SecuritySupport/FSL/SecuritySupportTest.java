package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.security.Permission;
import java.security.SecurityException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class SecuritySupportTest {

    private SecurityManager originalSecurityManager;
    private ConfigLogging originalLogger;

    @Before
    public void setUp() throws Exception {
        // keep the original security manager so we can restore it later
        originalSecurityManager = System.getSecurityManager();

        // replace the static logger with a Mockito mock
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);

        // remove final modifier (required for Java 9+)
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);

        originalLogger = (ConfigLogging) logField.get(null);
        ConfigLogging mockLogger = mock(ConfigLogging.class);
        logField.set(null, mockLogger);
    }

    @After
    public void tearDown() throws Exception {
        // restore original security manager
        System.setSecurityManager(originalSecurityManager);

        // restore the original logger
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);
        logField.set(null, originalLogger);
    }

    /* --------------------------------------------------------------------- */
    /* Helper SecurityManager implementations                               */
    /* --------------------------------------------------------------------- */

    /** Allows everything – used to force the privileged‑action path without
     *  triggering a SecurityException. */
    private static class PermissiveSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // do nothing – all permissions are granted
        }
    }

    /** Denies the RuntimePermission "getClassLoader". */
    private static class DenyGetClassLoaderSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            if ("getClassLoader".equals(perm.getName())) {
                throw new SecurityException("Denied getClassLoader");
            }
        }
    }

    /** Denies the ReflectPermission "suppressAccessChecks". */
    private static class DenyReflectPermissionSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof java.lang.reflect.ReflectPermission &&
                "suppressAccessChecks".equals(perm.getName())) {
                throw new SecurityException("Denied suppressAccessChecks");
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /* Tests for getContextClassLoader()                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void getContextClassLoader_withoutSecurityManager_returnsThreadCL() {
        System.setSecurityManager(null);
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("When no SecurityManager is present the method must return the thread's context class loader",
                expected, actual);
    }

    @Test
    public void getContextClassLoader_withSecurityManager_returnsThreadCL() {
        System.setSecurityManager(new PermissiveSecurityManager());
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame(expected, actual);
    }

    @Test
    public void getContextClassLoader_securityException_isLoggedAndReturnsNull() {
        System.setSecurityManager(new DenyGetClassLoaderSecurityManager());
        ConfigLogging logger = (ConfigLogging) getStaticLogger();

        ClassLoader result = SecuritySupport.getContextClassLoader();

        assertNull("When getContextClassLoader throws a SecurityException the method must return null", result);
        verify(logger, times(1)).failedToRetrieveClassloader(any(SecurityException.class));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for setAccessible(AccessibleObject, boolean)                   */
    /* --------------------------------------------------------------------- */

    private static class Dummy {
        private String secret;
    }

    @Test
    public void setAccessible_withoutSecurityManager_changesAccessibility() throws Exception {
        System.setSecurityManager(null);
        Field field = Dummy.class.getDeclaredField("secret");
        // make sure we start with a known state
        field.setAccessible(false);
        assertFalse(field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("setAccessible should have changed the accessibility flag", field.isAccessible());
    }

    @Test
    public void setAccessible_withSecurityManager_andSecurityException_isLogged() throws Exception {
        System.setSecurityManager(new DenyReflectPermissionSecurityManager());
        ConfigLogging logger = (ConfigLogging) getStaticLogger();

        Field field = Dummy.class.getDeclaredField("secret");
        field.setAccessible(false);
        assertFalse(field.isAccessible());

        // The call must not propagate the exception
        SecuritySupport.setAccessible(field, true);

        // Because the operation was denied, the flag stays false
        assertFalse("Accessibility must stay false because the underlying setAccessible threw", field.isAccessible());

        verify(logger, times(1))
                .failedToSetAccessible(any(SecurityException.class), eq(field.toString()));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for getDeclaredConstructor(Class<T>, Class<?>...)               */
    /* --------------------------------------------------------------------- */

    private static class WithPrivateCtor {
        private WithPrivateCtor() {}
        private WithPrivateCtor(String s) {}
    }

    @Test
    public void getDeclaredConstructor_withoutSecurityManager_returnsConstructor() throws Exception {
        System.setSecurityManager(null);
        Constructor<? extends WithPrivateCtor> ctor =
                SecuritySupport.getDeclaredConstructor(WithPrivateCtor.class, String.class);
        assertNotNull(ctor);
        assertArrayEquals(new Class<?>[]{String.class}, ctor.getParameterTypes());
    }

    @Test
    public void getDeclaredConstructor_withSecurityManager_successful() throws Exception {
        System.setSecurityManager(new PermissiveSecurityManager());
        Constructor<? extends WithPrivateCtor> ctor =
                SecuritySupport.getDeclaredConstructor(WithPrivateCtor.class);
        assertNotNull(ctor);
        assertEquals(0, ctor.getParameterTypes().length);
    }

    @Test
    public void getDeclaredConstructor_withSecurityManager_securityException_isLoggedAndReturnsNull()
            throws Exception {
        System.setSecurityManager(new DenyReflectPermissionSecurityManager());
        ConfigLogging logger = (ConfigLogging) getStaticLogger();

        Constructor<? extends WithPrivateCtor> ctor =
                SecuritySupport.getDeclaredConstructor(WithPrivateCtor.class, String.class);
        assertNull("When a SecurityException occurs the method must return null", ctor);
        verify(logger, times(1))
                .failedToRetrieveDeclaredConstructor(any(SecurityException.class),
                        eq(WithPrivateCtor.class.toString()),
                        eq("[java.lang.String]"));
    }

    @Test(expected = NoSuchMethodException.class)
    public void getDeclaredConstructor_noSuchMethod_throwsException() throws Exception {
        System.setSecurityManager(null);
        // No constructor with (int) exists
        SecuritySupport.getDeclaredConstructor(WithPrivateCtor.class, int.class);
    }

    /* --------------------------------------------------------------------- */
    /* Utility to obtain the mocked static logger instance                   */
    /* --------------------------------------------------------------------- */

    private static Object getStaticLogger() throws Exception {
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        return logField.get(null);
    }
}
