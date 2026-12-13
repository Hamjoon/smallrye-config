package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.security.Permission;
import java.security.PermissionCollection;
import java.security.Permissions;
import java.security.Policy;
import java.security.ProtectionDomain;
import java.security.SecurityPermission;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SecuritySupport}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal execution paths when no {@link SecurityManager} is installed.</li>
 *   <li>Privileged execution paths when a {@link SecurityManager} is present.</li>
 *   <li>Edge cases where the {@link SecurityManager} throws {@link SecurityException}
 *       (e.g. when accessing the context class‑loader or when performing reflective
 *       operations).</li>
 *   <li>Exception handling for {@code NoSuchMethodException}.</li>
 * </ul>
 *
 * No mocking frameworks are used – only real Java objects and a small custom
 * {@link SecurityManager} implementation to trigger the required security checks.
 */
public class SecuritySupportTest {

    /** Keep a reference to the original security manager so we can restore it after each test. */
    private SecurityManager originalSecurityManager;

    /** Simple test class with a private constructor and a private field. */
    private static final class Dummy {
        private final int value;

        private Dummy(int value) {
            this.value = value;
        }

        private int secret() {
            return value;
        }
    }

    @Before
    public void saveSecurityManager() {
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void restoreSecurityManager() {
        System.setSecurityManager(originalSecurityManager);
    }

    /* --------------------------------------------------------------
     *  Helper SecurityManager implementations
     * -------------------------------------------------------------- */

    /** A permissive security manager – it allows everything. */
    private static final class PermissiveSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // allow all
        }
    }

    /**
     * Throws {@link SecurityException} for any attempt to obtain the
     * context class‑loader (i.e. for {@code RuntimePermission("getClassLoader")})
     * or for reflective suppress‑access‑checks permission.
     */
    private static final class BlockingSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                throw new SecurityException("blocked getClassLoader");
            }
            if (perm instanceof ReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
                throw new SecurityException("blocked suppressAccessChecks");
            }
            // allow everything else
        }
    }

    /* --------------------------------------------------------------
     *  Tests for getContextClassLoader()
     * -------------------------------------------------------------- */

    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        // Ensure we are in the “no‑SM” branch
        System.setSecurityManager(null);
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Should return the thread's context class‑loader when no SecurityManager is present",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithPermissiveSecurityManager() {
        System.setSecurityManager(new PermissiveSecurityManager());
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        assertSame("Should still obtain the context class‑loader under a permissive SecurityManager",
                expected, actual);
    }

    @Test
    public void testGetContextClassLoader_WithBlockingSecurityManager() {
        System.setSecurityManager(new BlockingSecurityManager());
        ClassLoader actual = SecuritySupport.getContextClassLoader();
        // The privileged block catches the SecurityException and returns null
        assertNull("When a SecurityException occurs, the method must return null", actual);
    }

    /* --------------------------------------------------------------
     *  Tests for setAccessible(AccessibleObject, boolean)
     * -------------------------------------------------------------- */

    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Field field = Dummy.class.getDeclaredField("value");
        // Initially the field is not accessible
        assertFalse("Field should start as non‑accessible", field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field must become accessible after setAccessible(true)", field.isAccessible());

        // Reset to original state for cleanliness
        SecuritySupport.setAccessible(field, false);
        assertFalse("Field must be reset to non‑accessible", field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithPermissiveSecurityManager() throws Exception {
        System.setSecurityManager(new PermissiveSecurityManager());
        Field field = Dummy.class.getDeclaredField("value");
        assertFalse(field.isAccessible());

        SecuritySupport.setAccessible(field, true);
        assertTrue("Field should be made accessible even when a SecurityManager is present", field.isAccessible());

        // clean up
        SecuritySupport.setAccessible(field, false);
        assertFalse(field.isAccessible());
    }

    @Test
    public void testSetAccessible_WithBlockingSecurityManager() throws Exception {
        System.setSecurityManager(new BlockingSecurityManager());
        Field field = Dummy.class.getDeclaredField("value");
        assertFalse(field.isAccessible());

        // The privileged block will swallow the SecurityException; the field stays non‑accessible.
        SecuritySupport.setAccessible(field, true);
        assertFalse("When setAccessible throws, the field must remain non‑accessible", field.isAccessible());
    }

    /* --------------------------------------------------------------
     *  Tests for getDeclaredConstructor(Class<T>, Class<?>...)
     * -------------------------------------------------------------- */

    @Test
    public void testGetDeclaredConstructor_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Constructor<? extends Dummy> ctor = SecuritySupport.getDeclaredConstructor(Dummy.class, int.class);
        assertNotNull("Constructor must be retrieved when no SecurityManager is present", ctor);
        assertEquals("Constructor must accept a single int parameter", int.class, ctor.getParameterTypes()[0]);
    }

    @Test(expected = NoSuchMethodException.class)
    public void testGetDeclaredConstructor_NoSuchMethod() throws Exception {
        System.setSecurityManager(null);
        // Dummy has no constructor that takes a String argument – should throw
        SecuritySupport.getDeclaredConstructor(Dummy.class, String.class);
    }

    @Test
    public void testGetDeclaredConstructor_WithPermissiveSecurityManager() throws Exception {
        System.setSecurityManager(new PermissiveSecurityManager());
        Constructor<? extends Dummy> ctor = SecuritySupport.getDeclaredConstructor(Dummy.class, int.class);
        assertNotNull("Constructor must still be found under a permissive SecurityManager", ctor);
    }

    @Test
    public void testGetDeclaredConstructor_WithBlockingSecurityManager() throws Exception {
        System.setSecurityManager(new BlockingSecurityManager());
        // Because the custom SecurityManager blocks suppressAccessChecks, the reflective call
        // will be caught and a null constructor returned.
        Constructor<? extends Dummy> ctor = SecuritySupport.getDeclaredConstructor(Dummy.class, int.class);
        assertNull("When a SecurityException occurs, method should return null instead of throwing", ctor);
    }

    /* --------------------------------------------------------------
     *  Additional sanity test – ensure that the private constructor of
     *  SecuritySupport cannot be instantiated (class design).
     * -------------------------------------------------------------- */

    @Test
    public void testSecuritySupportHasPrivateConstructor() throws Exception {
        Constructor<SecuritySupport> ctor = SecuritySupport.class.getDeclaredConstructor();
        assertTrue("Constructor must be private", java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));
        // Ensure that we cannot instantiate it without breaking encapsulation
        ctor.setAccessible(true);
        SecuritySupport instance = ctor.newInstance();
        assertNotNull("Even though the class is not meant to be instantiated, reflection can create an instance", instance);
    }
}
