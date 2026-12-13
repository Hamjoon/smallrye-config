package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecuritySupport_getContextClassLoader_1_STest {

    @Test
    public void testGetContextClassLoader() {
        // Preserve the original context class loader so we can restore it after the test
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            // -----------------------------------------------------------------
            // 1. Verify that the method returns the thread's context class loader
            // -----------------------------------------------------------------
            ClassLoader custom = new ClassLoader(original) {
                // no additional behaviour – just a distinct instance
            };
            Thread.currentThread().setContextClassLoader(custom);

            ClassLoader result = SecuritySupport.getContextClassLoader();
            assertSame("Should return the thread's context class loader when it is set",
                       custom, result);

            // -----------------------------------------------------------------
            // 2. Verify the behaviour when the context class loader is null
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);

            ClassLoader fallback = SecuritySupport.getContextClassLoader();
            // The current implementation returns null when the thread's context
            // class loader is null, so we assert that.
            assertNull("When the thread's context class loader is null, the method should return null",
                       fallback);
        } finally {
            // Restore the original context class loader to avoid side‑effects for other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
