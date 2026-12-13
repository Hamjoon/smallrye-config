package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.AccessibleObject;
import java.security.AccessController;
import java.security.PrivilegedAction;

public class SecuritySupport_setAccessible_2_SBTest {

    @Test
    public void testSetAccessible() {
        // Preserve the original security manager so we can restore it after the test
        SecurityManager originalSm = System.getSecurityManager();

        try {
            // -------------------------------------------------
            // 1. When no SecurityManager is installed, the method should
            //    directly invoke AccessibleObject#setAccessible(flag)
            // -------------------------------------------------
            System.setSecurityManager(null); // ensure branch where SM == null

            @SuppressWarnings("unchecked")
            AccessibleObject mockAo = Mockito.mock(AccessibleObject.class);
            SecuritySupport.setAccessible(mockAo, true);
            // verify that setAccessible(true) was called exactly once
            Mockito.verify(mockAo, Mockito.times(1)).setAccessible(true);

            // -------------------------------------------------
            // 2. When a SecurityManager is present, the call is wrapped in a
            //    privileged action. We also verify that a SecurityException
            //    thrown by setAccessible is caught and does not propagate.
            // -------------------------------------------------
            System.setSecurityManager(new SecurityManager() {
                // No special overrides – just a non‑null manager
            });

            @SuppressWarnings("unchecked")
            AccessibleObject mockAoWithException = Mockito.mock(AccessibleObject.class);
            // make setAccessible throw a SecurityException
            Mockito.doThrow(new SecurityException("simulated")).when(mockAoWithException).setAccessible(true);

            // The call should not throw, even though the underlying method does
            try {
                SecuritySupport.setAccessible(mockAoWithException, true);
            } catch (Exception e) {
                fail("SecuritySupport.setAccessible should swallow SecurityException, but it propagated: " + e);
            }

            // Verify that setAccessible was still attempted
            Mockito.verify(mockAoWithException, Mockito.times(1)).setAccessible(true);

        } finally {
            // Restore the original security manager to avoid side‑effects for other tests
            System.setSecurityManager(originalSm);
        }
    }
}
