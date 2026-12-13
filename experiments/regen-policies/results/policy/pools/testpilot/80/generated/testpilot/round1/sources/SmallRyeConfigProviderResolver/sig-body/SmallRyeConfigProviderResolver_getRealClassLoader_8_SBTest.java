package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getRealClassLoader_8_SBTest {

    @Test
    public void testGetRealClassLoader() throws Exception {
        // Preserve the original context class loader so we can restore it after the test
        ClassLoader originalContextCl = Thread.currentThread().getContextClassLoader();

        // Helper class loader instances
        ClassLoader dummyCl = new URLClassLoader(new URL[0]);
        ClassLoader dummyCl2 = new URLClassLoader(new URL[0]);

        try {
            // -----------------------------------------------------------------
            // 1. When a non‑null class loader is supplied, it should be returned unchanged.
            // -----------------------------------------------------------------
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(dummyCl);
            assertSame("The supplied non‑null class loader must be returned as‑is", dummyCl, result);

            // -----------------------------------------------------------------
            // 2. When null is supplied but the thread context class loader is non‑null,
            //    the context class loader should be returned.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(dummyCl2);
            result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertSame("When the argument is null, the thread context class loader must be used", dummyCl2, result);

            // -----------------------------------------------------------------
            // 3. When both the argument and the thread context class loader are null,
            //    the resolver must fall back to its internal SYSTEM_CL field.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);
            result = SmallRyeConfigProviderResolver.getRealClassLoader(null);

            // Access the private static SYSTEM_CL field via reflection
            Field systemClField = SmallRyeConfigProviderResolver.class.getDeclaredField("SYSTEM_CL");
            systemClField.setAccessible(true);
            ClassLoader systemCl = (ClassLoader) systemClField.get(null);

            assertSame("When both argument and context class loader are null, SYSTEM_CL must be returned", systemCl, result);
        } finally {
            // Restore the original context class loader regardless of test outcome
            Thread.currentThread().setContextClassLoader(originalContextCl);
        }
    }
}
