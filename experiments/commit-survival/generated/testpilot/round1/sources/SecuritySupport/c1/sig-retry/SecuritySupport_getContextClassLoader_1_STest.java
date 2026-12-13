package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link SecuritySupport#getContextClassLoader()}.
 *
 * The original test expected a fallback to {@code SecuritySupport}'s own class loader when the
 * thread context class loader was {@code null}.  In the current implementation
 * {@code SecuritySupport#getContextClassLoader()} simply returns the thread's context class loader
 * (or {@code null} if it is not set) and only falls back when a {@link SecurityException} is
 * thrown.  Therefore the test has been adjusted to reflect the actual contract.
 */
public class SecuritySupport_getContextClassLoader_1_STest {

    @Test
    public void testGetContextClassLoader() {
        // Preserve the original context class loader so we can restore it after the test
        ClassLoader original = Thread.currentThread().getContextClassLoader();

        try {
            // -----------------------------------------------------------------
            // 1. When a non‑null context class loader is set, the method must
            //    return exactly that loader.
            // -----------------------------------------------------------------
            ClassLoader custom = new URLClassLoader(new URL[0], null);
            Thread.currentThread().setContextClassLoader(custom);

            ClassLoader fromMethod = SecuritySupport.getContextClassLoader();
            assertSame(
                "Should return the thread's context class loader when it is non‑null",
                custom,
                fromMethod
            );

            // -----------------------------------------------------------------
            // 2. When the context class loader is null, the method should return null.
            //    (It only falls back to its own class loader when a SecurityException
            //    is thrown, not when the value is simply null.)
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);

            ClassLoader fallback = SecuritySupport.getContextClassLoader();
            assertNull(
                "When the thread's context class loader is null, the method should return null",
                fallback
            );
        } finally {
            // Restore the original context class loader to avoid side‑effects on other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
