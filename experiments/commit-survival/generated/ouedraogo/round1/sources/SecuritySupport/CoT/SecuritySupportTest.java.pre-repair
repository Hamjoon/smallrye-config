package io.smallrye.config;

import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.security.Security;
import java.util.Objects;

import static org.junit.Assert.*;

public class SecuritySupportTest {

    // ----------------------------------------------------------------------
    // Helper classes used in the tests
    // ----------------------------------------------------------------------
    /**
     * Simple class with a private constructor used to test {@code getDeclaredConstructor}.
     */
    private static class Sample {
        private final int value;

        private Sample(int value) {
            this.value = value;
        }

        int getValue() {
            return value;
        }
    }

    /**
     * A dummy {@code AccessibleObject} implementation that simply forwards to a real
     * {@code Field}.  This allows us to test {@code setAccessible} without using a mock
     * framework.
     */
    private static class TestAccessibleObject extends AccessibleObject {
        private final Field field;

        TestAccessibleObject(Field field) {
            this.field = Objects.requireNonNull(field);
        }

        @Override
        public void setAccessible(boolean flag) {
            field.setAccessible(flag);
        }

        @Override
        public boolean isAccessible() {
            return field.isAccessible();
        }
    }

    // ----------------------------------------------------------------------
    // Preserve original SecurityManager so we can restore it after the tests
    // ----------------------------------------------------------------------
    private SecurityManager originalSecurityManager;

    @Before
    public void setUp() {
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void tearDown() {
        System.setSecurityManager(originalSecurityManager);
    }

    // ----------------------------------------------------------------------
    // 1. Tests for getContextClassLoader()
    // ----------------------------------------------------------------------
    @Test
    public void testGetContextClassLoader_NoSecurityManager() {
        // Ensure we are in the "no security manager" branch
        System.setSecurityManager(null);
        ClassLoader cl = SecuritySupport.getContextClassLoader();
        assertNotNull("ContextClassLoader should never be null", cl);
        // The returned classloader should be the same as the thread's TCCL
        assertSame(Thread.currentThread().getContextClassLoader(), cl);
    }

    @Test
    public void testGetContextClassLoader_WithSecurityManager() {
        // Install a permissive SecurityManager to trigger the privileged branch
        System.setSecurityManager(new SecurityManager());

        ClassLoader cl = SecuritySupport.getContextClassLoader();
        assertNotNull("ContextClassLoader should never be null even with a SecurityManager", cl);
        assertSame(Thread.currentThread().getContextClassLoader(), cl);
    }

    // ----------------------------------------------------------------------
    // 2. Tests for setAccessible(AccessibleObject, boolean)
    // ----------------------------------------------------------------------
    @Test
    public void testSetAccessible_NoSecurityManager() throws Exception {
        System.setSecurityManager(null);
        Field field = Sample.class.getDeclaredField("value");
        TestAccessibleObject ao = new TestAccessibleObject(field);

        // initially not accessible
        assertFalse("Field should start as non‑accessible", ao.isAccessible());

        // make it accessible
        SecuritySupport.setAccessible(ao, true);
        assertTrue("Field should be accessible after setAccessible(true)", ao.isAccessible());

        // make it non‑accessible again
        SecuritySupport.setAccessible(ao, false);
        assertFalse("Field should be non‑accessible after setAccessible(false)", ao.isAccessible());
    }

    @Test
    public void testSetAccessible_WithSecurityManager() throws Exception {
        System.setSecurityManager(new SecurityManager());
        Field field = Sample.class.getDeclaredField("value");
        TestAccessibleObject ao = new TestAccessibleObject(field);

        // make it accessible using the privileged path
        SecuritySupport.setAccessible(ao, true);
        assertTrue("Field should be accessible after privileged setAccessible(true)", ao.isAccessible());

        // revert
        SecuritySupport.setAccessible(ao, false);
        assertFalse("Field should be non‑accessible after privileged setAccessible(false)", ao.isAccessible());
    }

    // ----------------------------------------------------------------------
    // 3. Tests for getDeclaredConstructor(Class<T>, Class<?>...)
    // ----------------------------------------------------------------------
    @Test
    public void testGetDeclaredConstructor_ExistingConstructor() throws Exception {
        // Retrieve the private constructor Sample(int)
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, int.class);
        assertNotNull("Constructor should be returned", ctor);
        assertEquals("Constructor should have a single int parameter", 1, ctor.getParameterCount());
        assertEquals("Parameter type should be int", int.class, ctor.getParameterTypes()[0]);

        // Ensure we can instantiate the object via reflection
        ctor.setAccessible(true);
        Sample instance = ctor.newInstance(42);
        assertEquals("Instance should hold the value passed to constructor", 42, instance.getValue());
    }

    @Test
    public void testGetDeclaredConstructor_NoSuchMethod() {
        System.setSecurityManager(null); // branch does not matter for this test
        try {
            SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
            fail("Expected NoSuchMethodException to be thrown");
        } catch (NoSuchMethodException e) {
            // expected path
            assertTrue(e.getMessage().contains("Sample"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_Existing() throws Exception {
        System.setSecurityManager(new SecurityManager());

        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(Sample.class, int.class);
        assertNotNull("Constructor should be returned even with a SecurityManager", ctor);
        ctor.setAccessible(true);
        Sample instance = ctor.newInstance(7);
        assertEquals(7, instance.getValue());
    }

    @Test
    public void testGetDeclaredConstructor_WithSecurityManager_NoSuchMethod() {
        System.setSecurityManager(new SecurityManager());
        try {
            SecuritySupport.getDeclaredConstructor(Sample.class, double.class);
            fail("Expected NoSuchMethodException when constructor does not exist");
        } catch (NoSuchMethodException e) {
            // Expected – the privileged block should propagate the exception unchanged
            assertTrue(e.getMessage().contains("Sample"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    // ----------------------------------------------------------------------
    // 4. Verify that the private constructor of SecuritySupport is not accessible
    //    (this is a sanity check – we are not allowed to instantiate the class)
    // ----------------------------------------------------------------------
    @Test
    public void testSecuritySupportPrivateConstructor() throws Exception {
        Constructor<SecuritySupport> ctor = SecuritySupport.class.getDeclaredConstructor();
        assertFalse("Constructor should be private", ctor.isAccessible());
        // Ensure that trying to instantiate throws an IllegalAccessException
        try {
            ctor.newInstance();
            fail("Expected IllegalAccessException because constructor is private");
        } catch (IllegalAccessException expected) {
            // expected outcome
        }
    }
}
