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
import java.lang.reflect.Proxy;
import java.security.Permission;
import java.security.PrivilegedActionException;
import java.util.concurrent.Callable;

import static org.junit.Assert.*;

public class SecuritySupportTest {

    /* -------------------------------------------------------------
     *  Helper: install a no‑op ConfigLogging implementation.
     *  ConfigLogging.log is a static final field; we replace it via
     *  reflection so that calls inside SecuritySupport do not NPE.
     * ------------------------------------------------------------- */
    @BeforeClass
    public static void installDummyLogging() throws Exception {
        ConfigLogging dummy = (ConfigLogging) Proxy.newProxyInstance(
                ConfigLogging.class.getClassLoader(),
                new Class[]{ConfigLogging.class},
                (proxy, method, args) -> null); // all methods are no‑ops

        // break the `final` modifier and set the field
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);

        // Java 12+ hides the "modifiers" field; use reflection on the field itself
        try {
            Field modifiers = Field.class.getDeclaredField("modifiers");
            modifiers.setAccessible(true);
            modifiers.setInt(logField, logField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        } catch (NoSuchFieldException ignored) {
            // on newer JDKs the modifiers field may not exist – setAccessible works anyway
        }
        logField.set(null, dummy);
    }

    @AfterClass
    public static void clearSecurityManager() {
        System.setSecurityManager(null);
    }

    @After
    public void resetSecurityManager() {
        System.setSecurityManager(null);
    }

    /* -------------------------------------------------------------
     *  1. getContextClassLoader()
     * ------------------------------------------------------------- */

    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Should return the thread's context class loader when no security manager is present",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManagerAndAccessDenied() {
        System.setSecurityManager(new DenyGetClassLoaderSecurityManager());

        // When the security manager blocks the operation the privileged block returns null
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertNull("When access to the context class loader is denied, method should return null",
                actual);
    }

    /* -------------------------------------------------------------
     *  2. setAccessible(AccessibleObject, boolean)
     * ------------------------------------------------------------- */

    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        Field field = DummyClass.class.getDeclaredField("privateField");
        assertFalse("Initially the field must not be accessible", field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be made accessible when no security manager is present", field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithSecurityManagerAndAccessDenied() throws Exception {
        System.setSecurityManager(new DenyReflectPermissionSecurityManager());

        Field field = DummyClass.class.getDeclaredField("privateField");
        assertFalse("Initially the field must not be accessible", field.isAccessible());

        // The method catches the SecurityException and simply returns;
        // the accessible flag must stay unchanged.
        SecuritySupport.setAccessible(field, true);
        assertFalse("Field should remain non‑accessible when access is denied", field.isAccessible());
    }

    /* -------------------------------------------------------------
     *  3. getDeclaredConstructor(Class<T>, Class<?>...)
     * ------------------------------------------------------------- */

    @Test
    public void testGetDeclaredConstructor_NoSecurityManager() throws Exception {
        Constructor<DummyClass> ctor = SecuritySupport.getDeclaredConstructor(DummyClass.class, String.class);
        assertNotNull("Constructor should be found", ctor);
        assertEquals("Parameter type should match", String.class, ctor.getParameterTypes()[0]);
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSuchMethod() throws Exception {
        // DummyClass has no constructor that takes an int
        SecuritySupport.getDeclaredConstructor(DummyClass.class, int.class);
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManagerAndAccessDenied() throws Exception {
        System.setSecurityManager(new DenyReflectPermissionSecurityManager());

        // The security manager will cause a SecurityException inside the privileged block.
        // SecuritySupport swallows the exception and returns null.
        Constructor<DummyClass> ctor = SecuritySupport.getDeclaredConstructor(DummyClass.class, String.class);
        assertNull("When access to the constructor is denied, the method should return null", ctor);
    }

    /* -------------------------------------------------------------
     *  Helper classes / security managers
     * ------------------------------------------------------------- */

    /** Dummy class used for reflection tests. */
    private static class DummyClass {
        private String privateField = "secret";

        private DummyClass() {
        }

        public DummyClass(String s) {
        }
    }

    /** SecurityManager that denies getClassLoader permission. */
    private static class DenyGetClassLoaderSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                throw new SecurityException("Denied getClassLoader");
            }
        }
    }

    /** SecurityManager that denies reflective access (suppressAccessChecks). */
    private static class DenyReflectPermissionSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof java.lang.reflect.ReflectPermission &&
                    "suppressAccessChecks".equals(perm.getName())) {
                throw new SecurityException("Denied suppressAccessChecks");
            }
        }
    }
}
