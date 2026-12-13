package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecuritySupport_getContextClassLoader_1_SBTest {

    /**
     * Verifies that {@link SecuritySupport#getContextClassLoader()} returns the thread's context
     * class loader both when no {@link java.lang.SecurityManager} is installed and when a
     * permissive security manager is present.
     */
    @Test
    public void testGetContextClassLoader() {
        // Preserve the original security manager so we can restore it after the test
        SecurityManager original = System.getSecurityManager();

        try {
            // -----------------------------------------------------------------
            // 1) No security manager installed – the method should simply return
            //    Thread.currentThread().getContextClassLoader()
            // -----------------------------------------------------------------
            System.setSecurityManager(null);
            ClassLoader withoutSM = SecuritySupport.getContextClassLoader();
            assertSame("ClassLoader should be the thread's context class loader when no SecurityManager is present",
                    Thread.currentThread().getContextClassLoader(), withoutSM);

            // -----------------------------------------------------------------
            // 2) Install a permissive security manager – the method should still
            //    return the same class loader, exercising the privileged branch.
            // -----------------------------------------------------------------
            System.setSecurityManager(new AllowAllSecurityManager());
            ClassLoader withSM = SecuritySupport.getContextClassLoader();
            assertSame("ClassLoader should be the thread's context class loader even with a SecurityManager",
                    Thread.currentThread().getContextClassLoader(), withSM);
        } finally {
            // Restore the original security manager to avoid side‑effects for other tests
            System.setSecurityManager(original);
        }
    }

    /**
     * A minimal {@link SecurityManager} that permits all actions.  By overriding
     * {@code checkPermission} with a no‑op implementation we avoid any {@link SecurityException}
     * that could otherwise be thrown when the test accesses the thread context class loader.
     */
    private static class AllowAllSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(java.security.Permission perm) {
            // allow everything
        }

        @Override
        public void checkPermission(java.security.Permission perm, Object context) {
            // allow everything
        }
    }
}
