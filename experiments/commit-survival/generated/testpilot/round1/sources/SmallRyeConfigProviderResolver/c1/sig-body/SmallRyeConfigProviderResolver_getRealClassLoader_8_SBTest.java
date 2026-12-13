package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getRealClassLoader_8_SBTest {

    @Test
    public void testGetRealClassLoader() {
        // 1. When a non‑null ClassLoader is supplied it should be returned unchanged.
        ClassLoader supplied = new ClassLoader() {};
        assertSame("Should return the supplied ClassLoader unchanged",
                supplied, SmallRyeConfigProviderResolver.getRealClassLoader(supplied));

        // Preserve the original thread context ClassLoader so we can restore it later.
        ClassLoader originalContext = Thread.currentThread().getContextClassLoader();

        try {
            // 2. When null is supplied but the thread context ClassLoader is set,
            //    the method should return the context ClassLoader.
            ClassLoader context = new ClassLoader() {};
            Thread.currentThread().setContextClassLoader(context);
            assertSame("Should fall back to the thread context ClassLoader",
                    context, SmallRyeConfigProviderResolver.getRealClassLoader(null));

            // 3. When null is supplied and the thread context ClassLoader is also null,
            //    the method should fall back to the system ClassLoader.
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader system = ClassLoader.getSystemClassLoader();
            assertSame("Should fall back to the system ClassLoader when context is null",
                    system, SmallRyeConfigProviderResolver.getRealClassLoader(null));
        } finally {
            // Restore the original context ClassLoader to avoid side‑effects on other tests.
            Thread.currentThread().setContextClassLoader(originalContext);
        }
    }
}
