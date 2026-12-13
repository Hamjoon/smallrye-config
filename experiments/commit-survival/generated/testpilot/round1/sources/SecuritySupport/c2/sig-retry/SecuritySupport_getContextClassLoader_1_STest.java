package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class SecuritySupport_getContextClassLoader_1_STest {

    @Test
    public void testGetContextClassLoader() {
        // Preserve the original context class loader so we can restore it after the test
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            // -----------------------------------------------------------------
            // 1. When a non‑null context class loader is set, the method should
            //    return exactly that loader.
            // -----------------------------------------------------------------
            ClassLoader dummyLoader = new ClassLoader() {
                // no additional behaviour needed
            };
            Thread.currentThread().setContextClassLoader(dummyLoader);

            ClassLoader result = SecuritySupport.getContextClassLoader();
            assertSame("Should return the thread's context class loader when it is non‑null",
                       dummyLoader, result);

            // -----------------------------------------------------------------
            // 2. When the thread's context class loader is null, the method should
            //    return null (it does not fall back to SecuritySupport's own loader).
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);

            ClassLoader fallbackResult = SecuritySupport.getContextClassLoader();
            assertNull("When the thread's context class loader is null, the method should return null",
                       fallbackResult);
        } finally {
            // Restore the original context class loader to avoid side effects for other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
