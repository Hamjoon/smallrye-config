package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.ReflectPermission;
import java.security.Permission;

import static org.junit.Assert.*;

public class SecuritySupport_setAccessible_2_SBTest {

    @Test
    public void testSetAccessible() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify the normal (no‑SecurityManager) path – the flag is set.
        // -----------------------------------------------------------------
        class Dummy {
            private String secret;
        }

        Field field = Dummy.class.getDeclaredField("secret");

        // ensure the field starts non‑accessible
        field.setAccessible(false);
        assertFalse("pre‑condition: field must not be accessible", field.isAccessible());

        // call the method under test – normal path
        SecuritySupport.setAccessible(field, true);
        assertTrue("field should be accessible after setAccessible(true) with no SecurityManager",
                field.isAccessible());

        // reset for the next part of the test
        SecuritySupport.setAccessible(field, false);
        assertFalse("field must be non‑accessible after reset", field.isAccessible());

        // -----------------------------------------------------------------
        // 2. Verify the privileged branch when a SecurityManager blocks the
        //    operation. The method must swallow the SecurityException and
        //    leave the flag unchanged.
        // -----------------------------------------------------------------
        SecurityManager original = System.getSecurityManager();
        try {
            // Install a SecurityManager that denies suppressAccessChecks
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(Permission perm) {
                    if (perm instanceof ReflectPermission
                            && "suppressAccessChecks".equals(perm.getName())) {
                        throw new SecurityException(
                                "ReflectPermission denied by test SecurityManager");
                    }
                }
            });

            // The SecurityManager is now active; invoke the method.
            SecuritySupport.setAccessible(field, true);

            // Because the SecurityManager denied the operation, the flag must stay false.
            assertFalse(
                    "field must remain non‑accessible when SecurityManager blocks setAccessible",
                    field.isAccessible());

        } finally {
            // Restore the original SecurityManager to avoid side effects for other tests.
            System.setSecurityManager(original);
        }
    }
}
