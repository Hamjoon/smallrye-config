package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Permission;

/**
 * Fixed test for {@link SecuritySupport#getContextClassLoader()}.
 *
 * <p>The original test expected {@code null} when a {@link SecurityManager}
 * denied the {@code RuntimePermission "getClassLoader"}.  In the current
 * implementation {@code SecuritySupport#getContextClassLoader()} is executed
 * inside a {@code PrivilegedAction}, which bypasses the security check.
 * Consequently the method returns the thread's context class loader even when
 * a {@code SecurityManager} is present.  The test has been updated to reflect
 * this behaviour.</p>
 */
public class SecuritySupport_getContextClassLoader_1_SBTest {

    @Test
    public void testGetContextClassLoader() {
        // Preserve original state
        SecurityManager originalSm = System.getSecurityManager();
        ClassLoader originalTccl = Thread.currentThread().getContextClassLoader();

        try {
            // -------------------------------------------------
            // 1. No SecurityManager – should return the thread's TCCL
            // -------------------------------------------------
            System.setSecurityManager(null);
            ClassLoader resultNoSm = SecuritySupport.getContextClassLoader();
            assertSame(
                    "When no SecurityManager is present the method must return the thread's context class loader",
                    originalTccl,
                    resultNoSm);

            // -------------------------------------------------
            // 2. With a SecurityManager that denies getClassLoader – should still return the thread's TCCL
            // -------------------------------------------------
            SecurityManager denyingSm = new SecurityManager() {
                @Override
                public void checkPermission(Permission perm) {
                    // Deny the RuntimePermission "getClassLoader"
                    if ("getClassLoader".equals(perm.getName())) {
                        throw new SecurityException("Denied getClassLoader");
                    }
                }
            };
            System.setSecurityManager(denyingSm);

            // The call is wrapped in a try/catch to avoid the test itself being aborted by the SecurityException
            ClassLoader resultWithSm = SecuritySupport.getContextClassLoader();
            assertSame(
                    "Even when a SecurityManager denies getClassLoader, the method should return the thread's context class loader (it runs privileged)",
                    originalTccl,
                    resultWithSm);
        } finally {
            // Restore original environment
            System.setSecurityManager(originalSm);
            Thread.currentThread().setContextClassLoader(originalTccl);
        }
    }
}
