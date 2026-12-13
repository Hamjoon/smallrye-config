package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
            //    fall back to the class loader that loaded SecuritySupport.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);

            ClassLoader fallbackResult = SecuritySupport.getContextClassLoader();
            ClassLoader expectedFallback = SecuritySupport.class.getClassLoader();
            assertSame("Should fall back to SecuritySupport's own class loader when the thread's context loader is null",
                       expectedFallback, fallbackResult);
        } finally {
            // Restore the original context class loader to avoid side effects for other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
