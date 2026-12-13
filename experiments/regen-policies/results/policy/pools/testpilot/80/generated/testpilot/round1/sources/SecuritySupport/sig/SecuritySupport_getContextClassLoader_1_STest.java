package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecuritySupport_getContextClassLoader_1_STest {

    @Test
    public void testGetContextClassLoader() {
        // Preserve the original context class loader so we can restore it after the test
        ClassLoader original = Thread.currentThread().getContextClassLoader();

        // Create a distinct class loader to set as the thread's context class loader
        ClassLoader testLoader = new ClassLoader(original) {
            // No additional behaviour needed; the identity is sufficient for the test
        };
        Thread.currentThread().setContextClassLoader(testLoader);

        try {
            // Invoke the method under test
            ClassLoader result = SecuritySupport.getContextClassLoader();

            // Verify that the returned loader is exactly the one we set
            assertSame("SecuritySupport should return the thread's context class loader",
                       testLoader, result);
            // Additional sanity check – the result must not be null
            assertNotNull("Returned class loader must not be null", result);
        } finally {
            // Restore the original context class loader to avoid side‑effects on other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
