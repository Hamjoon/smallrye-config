package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getRealClassLoader_8_STest {

    @Test
    public void testGetRealClassLoader() {
        // Case 1: null argument should return the current thread's context class loader
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame("When passing null, the method should return the thread context ClassLoader", expected, actual);

        // Case 2: non‑null argument should be returned unchanged
        ClassLoader customLoader = new ClassLoader() {
            // no special behavior needed
        };
        ClassLoader returned = SmallRyeConfigProviderResolver.getRealClassLoader(customLoader);
        assertSame("When passing a non‑null ClassLoader, the same instance should be returned", customLoader, returned);
    }
}
