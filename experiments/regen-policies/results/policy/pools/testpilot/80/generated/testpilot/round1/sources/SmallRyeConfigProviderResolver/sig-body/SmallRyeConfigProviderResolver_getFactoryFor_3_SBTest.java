package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getFactoryFor_3_SBTest {

    @Test
    public void testGetFactoryFor() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Capture the original SecurityManager (if any) so we can restore it after the test.
        SecurityManager originalSm = System.getSecurityManager();
        try {
            // Ensure there is no SecurityManager – this forces the code path that does NOT
            // perform a privileged call.
            System.setSecurityManager(null);

            // When no ServiceLoader providers are present the resolver must fall back to the
            // default factory implementation.
            SmallRyeConfigFactory factoryPrivileged = resolver.getFactoryFor(null, true);
            SmallRyeConfigFactory factoryNonPrivileged = resolver.getFactoryFor(null, false);

            assertSame("Privileged call should return the default factory",
                    SmallRyeConfigFactory.Default.INSTANCE, factoryPrivileged);
            assertSame("Non‑privileged call (with no SecurityManager) should also return the default factory",
                    SmallRyeConfigFactory.Default.INSTANCE, factoryNonPrivileged);
        } finally {
            // Restore the original SecurityManager to avoid side‑effects for other tests.
            System.setSecurityManager(originalSm);
        }
    }
}
