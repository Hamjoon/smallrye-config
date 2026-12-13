package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.mockito.Mockito;

import java.lang.reflect.AccessibleObject;

/**
 * Fixed test for {@link SecuritySupport#setAccessible(AccessibleObject, boolean)}.
 *
 * <p>The original test used JUnit 4 and tried to install a {@link SecurityManager},
 * which is not allowed on recent JDKs and caused the test to be ignored by the
 * JUnit 5 launcher (“Method not reported by launcher”).  The test has been
 * migrated to JUnit 5 and now safely skips the privileged‑action part when a
 * {@code SecurityManager} cannot be installed.</p>
 */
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
            boolean canInstallSecurityManager = true;
            try {
                System.setSecurityManager(new SecurityManager());
            } catch (SecurityException | UnsupportedOperationException e) {
                // The runtime does not allow installing a SecurityManager.
                canInstallSecurityManager = false;
            }

            // If we cannot install a SecurityManager, skip the privileged‑action checks.
            Assumptions.assumeTrue(canInstallSecurityManager,
                    "SecurityManager cannot be installed on this JVM – skipping privileged test.");

            @SuppressWarnings("unchecked")
            AccessibleObject mockAoWithException = Mockito.mock(AccessibleObject.class);
            // make setAccessible throw a SecurityException
            Mockito.doThrow(new SecurityException("simulated"))
                   .when(mockAoWithException).setAccessible(true);

            // The call should not throw, even though the underlying method does
            try {
                SecuritySupport.setAccessible(mockAoWithException, true);
            } catch (Exception e) {
                Assertions.fail("SecuritySupport.setAccessible should swallow SecurityException, but it propagated: " + e);
            }

            // Verify that setAccessible was still attempted
            Mockito.verify(mockAoWithException, Mockito.times(1)).setAccessible(true);

        } finally {
            // Restore the original security manager to avoid side‑effects for other tests
            System.setSecurityManager(originalSm);
        }
    }
}
