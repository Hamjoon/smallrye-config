package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.security.Permission;

/**
 * Tests for {@link SecuritySupport#getDeclaredConstructor(Class, Class[])}.
 */
public class SecuritySupport_getDeclaredConstructor_3_SBTest {

    // Simple class with a private constructor used for the test
    static class TestClass {
        private TestClass(int value) { }
    }

    /**
     * Verifies that {@code SecuritySupport.getDeclaredConstructor} returns the expected constructor
     * when no {@link SecurityManager} is installed and returns {@code null} when a {@link SecurityManager}
     * blocks reflective access.
     *
     * @throws Exception if the test fails unexpectedly
     */
    @Test
    public void testGetDeclaredConstructor() throws Exception {
        // -----------------------------------------------------------------
        // 1. No SecurityManager – the method should behave like Class#getDeclaredConstructor
        // -----------------------------------------------------------------
        Constructor<?> ctor = SecuritySupport.getDeclaredConstructor(TestClass.class, int.class);
        assertNotNull("Constructor should be found when no SecurityManager is present", ctor);
        assertEquals("Constructor should have a single int parameter",
                int.class, ctor.getParameterTypes()[0]);

        // -----------------------------------------------------------------
        // 2. Install a SecurityManager that blocks reflective access to TestClass
        // -----------------------------------------------------------------
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new BlockingSecurityManager());

            // The privileged block inside getDeclaredConstructor will catch the SecurityException
            // and return null (instead of propagating the exception).
            Constructor<?> blockedCtor = SecuritySupport.getDeclaredConstructor(TestClass.class, int.class);
            assertNull("Constructor should be null when access is blocked by a SecurityManager", blockedCtor);
        } finally {
            // Restore the original SecurityManager to avoid side‑effects for other tests
            System.setSecurityManager(original);
        }
    }

    /**
     * A SecurityManager that throws {@link SecurityException} when reflective access
     * to {@link TestClass} is attempted via {@code checkMemberAccess}.
     */
    private static class BlockingSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // Allow everything else
        }

        // The @Override annotation is omitted for compatibility with newer JDK versions
        public void checkMemberAccess(Class<?> clazz, int which) {
            if (clazz == TestClass.class) {
                throw new SecurityException("Reflective access to TestClass is blocked for testing purposes");
            }
        }
    }
}
