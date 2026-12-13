package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.security.Permission;
import java.lang.SecurityManager;   // corrected import

public class SecuritySupport_getDeclaredConstructor_3_SBTest {

    // Simple class with a private constructor to be used in the tests
    static class Sample {
        private Sample(String s) {
        }
    }

    @Test
    public void testGetDeclaredConstructor() throws Exception {
        // --------------------------------------------------------------------
        // 1. When no SecurityManager is installed the method should delegate
        //    directly to Class#getDeclaredConstructor and return the constructor.
        // --------------------------------------------------------------------
        Constructor<Sample> ctorNoSM = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
        assertNotNull("Constructor should be found when no SecurityManager is present", ctorNoSM);
        assertEquals("Returned constructor should match the expected parameter types",
                String.class, ctorNoSM.getParameterTypes()[0]);

        // --------------------------------------------------------------------
        // 2. Install a permissive SecurityManager and verify that the privileged
        //    path is exercised but the result is identical.
        // --------------------------------------------------------------------
        SecurityManager originalSM = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(Permission perm) {
                    // allow everything
                }
            });

            Constructor<Sample> ctorWithSM = SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
            assertNotNull("Constructor should be found when a SecurityManager is present", ctorWithSM);
            assertEquals("Constructor obtained under SecurityManager should be the same as without",
                    ctorNoSM, ctorWithSM);
        } finally {
            // Restore the original SecurityManager to avoid side‑effects for other tests
            System.setSecurityManager(originalSM);
        }

        // --------------------------------------------------------------------
        // 3. Verify that a missing constructor results in NoSuchMethodException.
        // --------------------------------------------------------------------
        try {
            SecuritySupport.getDeclaredConstructor(Sample.class, Integer.class);
            fail("Expected NoSuchMethodException for a non‑existent constructor");
        } catch (NoSuchMethodException expected) {
            // expected path
        }
    }
}
