package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class SecuritySupport_getContextClassLoader_1_SBTest {

    @Test
    public void testGetContextClassLoader() {
        // Preserve original state so the test does not affect other tests / the JVM
        ClassLoader originalCl = Thread.currentThread().getContextClassLoader();
        SecurityManager originalSm = System.getSecurityManager();

        try {
            // -----------------------------------------------------------------
            // 1. No SecurityManager – the method should simply return the TCCL
            // -----------------------------------------------------------------
            ClassLoader testCl = new URLClassLoader(new URL[0]);
            Thread.currentThread().setContextClassLoader(testCl);

            assertSame(
                    "When no SecurityManager is present, getContextClassLoader() must return the thread's context class loader",
                    testCl,
                    SecuritySupport.getContextClassLoader()
            );

            // ---------------------------------------------------------------
            // 2. With a SecurityManager that blocks getClassLoader permission
            // ---------------------------------------------------------------
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // Block only the RuntimePermission "getClassLoader"
                    if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                        throw new SecurityException("blocked getClassLoader");
                    }
                }
            });

            // The SecuritySupport implementation uses a privileged block, so the
            // permission check is bypassed and the context class loader is still returned.
            assertSame(
                    "When a SecurityManager blocks access to the context class loader, the privileged implementation still returns the thread's context class loader",
                    testCl,
                    SecuritySupport.getContextClassLoader()
            );

        } finally {
            // Restore the original environment
            Thread.currentThread().setContextClassLoader(originalCl);
            System.setSecurityManager(originalSm);
        }
    }
}
