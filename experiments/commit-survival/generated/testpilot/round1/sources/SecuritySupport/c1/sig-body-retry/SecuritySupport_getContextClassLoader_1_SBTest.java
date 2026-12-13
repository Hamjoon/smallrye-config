package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecuritySupport_getContextClassLoader_1_SBTest {

    @Test
    public void testGetContextClassLoader() {
        // Preserve the original SecurityManager so we can restore it after the test
        SecurityManager original = System.getSecurityManager();

        // -------------------------------------------------
        // 1. No SecurityManager – should return the thread's context ClassLoader
        // -------------------------------------------------
        try {
            System.setSecurityManager(null);
            ClassLoader expected = Thread.currentThread().getContextClassLoader();
            ClassLoader actual = SecuritySupport.getContextClassLoader();

            assertNotNull("Context ClassLoader should not be null when no SecurityManager is present", actual);
            assertSame("Returned ClassLoader must be the thread's context ClassLoader", expected, actual);
        } finally {
            // Restore the original SecurityManager before the next scenario
            System.setSecurityManager(original);
        }

        // -------------------------------------------------
        // 2. SecurityManager that denies getClassLoader – should still return the thread's context ClassLoader
        // -------------------------------------------------
        SecurityManager denyingSecurityManager = new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // Deny the RuntimePermission "getClassLoader"
                if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Access to context ClassLoader denied by test SecurityManager");
                }
                // Allow all other permissions
            }
        };

        try {
            System.setSecurityManager(denyingSecurityManager);
            ClassLoader expected = Thread.currentThread().getContextClassLoader();
            ClassLoader result = SecuritySupport.getContextClassLoader();

            // The SmallRye implementation falls back to the thread's context ClassLoader even when the
            // SecurityManager throws a SecurityException, so we verify that behaviour here.
            assertNotNull("When the SecurityManager denies access, getContextClassLoader() should still return a ClassLoader", result);
            assertSame("Returned ClassLoader must be the thread's context ClassLoader even when access is denied", expected, result);
        } finally {
            // Ensure we always restore the original SecurityManager
            System.setSecurityManager(original);
        }
    }
}
