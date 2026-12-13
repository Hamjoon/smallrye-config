package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigFactory;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getFactoryFor(ClassLoader, boolean)}.
 */
public class SmallRyeConfigProviderResolver_getFactoryFor_3_STest {

    @Test
    public void testGetFactoryFor() {
        // Create a fresh resolver instance so we have a clean cache.
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // --------------------------------------------------------------------
        // 1. Verify that a non‑null ClassLoader yields a non‑null factory and that
        //    the same factory instance is returned on subsequent calls (caching).
        // --------------------------------------------------------------------
        ClassLoader customCl = new URLClassLoader(new URL[0], null);
        SmallRyeConfigFactory factory1 = resolver.getFactoryFor(customCl, false);
        assertNotNull("Factory should not be null for a valid ClassLoader", factory1);

        SmallRyeConfigFactory factory2 = resolver.getFactoryFor(customCl, false);
        assertSame("Factory should be cached per ClassLoader", factory1, factory2);

        // --------------------------------------------------------------------
        // 2. Verify that a null ClassLoader causes the resolver to fall back to the
        //    thread‑context ClassLoader and that the same factory instance is used.
        // --------------------------------------------------------------------
        Thread currentThread = Thread.currentThread();
        ClassLoader originalTccl = currentThread.getContextClassLoader();
        try {
            ClassLoader tccl = new URLClassLoader(new URL[0], null);
            currentThread.setContextClassLoader(tccl);

            SmallRyeConfigFactory factoryFromNull = resolver.getFactoryFor(null, false);
            assertNotNull("Factory should not be null when ClassLoader is null (TCCL fallback)", factoryFromNull);

            SmallRyeConfigFactory factoryFromTccl = resolver.getFactoryFor(tccl, false);
            assertSame("Factory obtained via null ClassLoader should be the same as the one obtained via the TCCL",
                    factoryFromTccl, factoryFromNull);
        } finally {
            // Restore original context ClassLoader to avoid side‑effects on other tests.
            currentThread.setContextClassLoader(originalTccl);
        }
    }
}
