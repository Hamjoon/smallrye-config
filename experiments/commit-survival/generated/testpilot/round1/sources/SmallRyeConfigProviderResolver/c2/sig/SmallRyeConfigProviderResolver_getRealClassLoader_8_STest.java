package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getRealClassLoader_8_STest {

    @Test
    public void testGetRealClassLoader() {
        // Preserve the original context class loader so we can restore it after the test
        ClassLoader originalContextCl = Thread.currentThread().getContextClassLoader();

        // Create a distinct class loader for testing
        URL[] emptyUrls = new URL[0];
        ClassLoader customCl = new URLClassLoader(emptyUrls, null);

        try {
            // -----------------------------------------------------------------
            // 1. When a non‑null class loader is supplied, the method must return it unchanged.
            // -----------------------------------------------------------------
            ClassLoader resultWhenSupplied = SmallRyeConfigProviderResolver.getRealClassLoader(customCl);
            assertSame("The method should return the supplied class loader unchanged", customCl, resultWhenSupplied);

            // -----------------------------------------------------------------
            // 2. When a null class loader is supplied, the method must fall back to the
            //    thread‑context class loader.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(customCl);
            ClassLoader resultWhenNull = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertSame("When null is passed the method should return the thread‑context class loader",
                    customCl, resultWhenNull);
        } finally {
            // Restore the original context class loader to avoid side effects for other tests
            Thread.currentThread().setContextClassLoader(originalContextCl);
        }
    }
}
