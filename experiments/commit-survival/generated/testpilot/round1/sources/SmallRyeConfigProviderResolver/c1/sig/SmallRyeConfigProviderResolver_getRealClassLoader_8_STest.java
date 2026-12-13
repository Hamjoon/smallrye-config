package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getRealClassLoader(ClassLoader)}.
 */
public class SmallRyeConfigProviderResolver_getRealClassLoader_8_STest {

    @Test
    public void testGetRealClassLoader() {
        // Preserve the original context class loader so we can restore it after the test
        ClassLoader originalContextClassLoader = Thread.currentThread().getContextClassLoader();

        try {
            // -----------------------------------------------------------------
            // 1. When a non‑null ClassLoader is supplied, the method must return it unchanged.
            // -----------------------------------------------------------------
            ClassLoader customLoader = new URLClassLoader(new URL[0], null);
            assertSame("The method should return the supplied non‑null ClassLoader",
                    customLoader,
                    SmallRyeConfigProviderResolver.getRealClassLoader(customLoader));

            // -----------------------------------------------------------------
            // 2. When null is supplied but the thread context ClassLoader is set,
            //    the method must return the thread context ClassLoader.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(customLoader);
            assertSame("The method should fall back to the thread context ClassLoader when argument is null",
                    customLoader,
                    SmallRyeConfigProviderResolver.getRealClassLoader(null));

            // -----------------------------------------------------------------
            // 3. When null is supplied and the thread context ClassLoader is also null,
            //    the method must fall back to the ClassLoader that loaded SmallRyeConfigProviderResolver.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader fallbackLoader = SmallRyeConfigProviderResolver.class.getClassLoader();
            assertSame("The method should fall back to its own ClassLoader when both argument and thread context are null",
                    fallbackLoader,
                    SmallRyeConfigProviderResolver.getRealClassLoader(null));
        } finally {
            // Restore the original context ClassLoader to avoid side‑effects for other tests
            Thread.currentThread().setContextClassLoader(originalContextClassLoader);
        }
    }
}
