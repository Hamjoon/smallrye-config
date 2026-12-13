package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Permission;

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
            assertSame("When no SecurityManager is present the method must return the thread's context class loader",
                    originalTccl, resultNoSm);

            // -------------------------------------------------
            // 2. With a SecurityManager that denies getClassLoader – should return null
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
            assertNull("When the SecurityManager throws a SecurityException the method should return null",
                    resultWithSm);
        } finally {
            // Restore original environment
            System.setSecurityManager(originalSm);
            Thread.currentThread().setContextClassLoader(originalTccl);
        }
    }
}
