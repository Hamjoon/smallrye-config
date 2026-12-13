package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getRealClassLoader_8_SBTest {

    @Test
    public void testGetRealClassLoader() {
        // 1. When a non‑null ClassLoader is supplied it must be returned unchanged.
        ClassLoader custom = new ClassLoader() {};
        assertSame("Should return the supplied ClassLoader unchanged",
                custom, SmallRyeConfigProviderResolver.getRealClassLoader(custom));

        // 2. When null is supplied the thread context ClassLoader should be used.
        ClassLoader originalContext = Thread.currentThread().getContextClassLoader();
        try {
            ClassLoader ctx = new ClassLoader() {};
            Thread.currentThread().setContextClassLoader(ctx);
            assertSame("Should fall back to the thread context ClassLoader",
                    ctx, SmallRyeConfigProviderResolver.getRealClassLoader(null));
        } finally {
            Thread.currentThread().setContextClassLoader(originalContext);
        }

        // 3. When both the argument and the thread context ClassLoader are null,
        //    the system ClassLoader must be returned.
        ClassLoader originalContext2 = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertSame("Should fall back to the system ClassLoader when no other loader is available",
                    ClassLoader.getSystemClassLoader(), result);
        } finally {
            Thread.currentThread().setContextClassLoader(originalContext2);
        }
    }
}
