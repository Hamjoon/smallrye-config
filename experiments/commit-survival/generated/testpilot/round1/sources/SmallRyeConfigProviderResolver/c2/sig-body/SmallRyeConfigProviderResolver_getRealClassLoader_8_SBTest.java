package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getRealClassLoader(ClassLoader)}.
 */
public class SmallRyeConfigProviderResolver_getRealClassLoader_8_SBTest {

    @Test
    public void testGetRealClassLoader() {
        // Save the original context class loader so we can restore it later
        ClassLoader originalContextCl = Thread.currentThread().getContextClassLoader();

        // 1. When the argument is null and a context class loader is set, it should be returned
        URLClassLoader customCl = new URLClassLoader(new URL[0], originalContextCl);
        Thread.currentThread().setContextClassLoader(customCl);
        try {
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertSame("Should return the thread context class loader when argument is null", customCl, result);
        } finally {
            // Restore the original context class loader before the next scenario
            Thread.currentThread().setContextClassLoader(originalContextCl);
        }

        // 2. When the argument is null and the context class loader is null, it should fall back to the system class loader
        Thread.currentThread().setContextClassLoader(null);
        try {
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            ClassLoader systemCl = ClassLoader.getSystemClassLoader();
            assertSame("Should fall back to the system class loader when both argument and context are null", systemCl, result);
        } finally {
            // Restore the original context class loader for cleanliness
            Thread.currentThread().setContextClassLoader(originalContextCl);
        }

        // 3. When a non‑null class loader is supplied, it should be returned unchanged
        ClassLoader suppliedCl = this.getClass().getClassLoader();
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(suppliedCl);
        assertSame("Should return the supplied class loader unchanged", suppliedCl, result);
    }
}
