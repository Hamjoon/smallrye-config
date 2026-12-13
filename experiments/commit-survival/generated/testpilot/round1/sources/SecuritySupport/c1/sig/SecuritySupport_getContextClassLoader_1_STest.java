package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link SecuritySupport#getContextClassLoader()}.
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
            assertSame("Should return the thread's context class loader when it is non‑null",
                       custom, fromMethod);

            // -----------------------------------------------------------------
            // 2. When the context class loader is null, the method should fall back
            //    to the class loader that loaded SecuritySupport itself.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);

            ClassLoader fallback = SecuritySupport.getContextClassLoader();
            assertNotNull("Fallback class loader must not be null", fallback);
            assertSame("Should fall back to SecuritySupport's own class loader when context is null",
                       SecuritySupport.class.getClassLoader(), fallback);
        } finally {
            // Restore the original context class loader to avoid side‑effects on other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
