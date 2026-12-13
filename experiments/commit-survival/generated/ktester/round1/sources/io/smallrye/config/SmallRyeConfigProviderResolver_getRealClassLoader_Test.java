package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import static org.junit.jupiter.api.Assertions.*;

class SmallRyeConfigProviderResolver_getRealClassLoader_Test {

    /**
     * Holds the original thread context class loader so we can restore it after each test.
     */
    private static ClassLoader originalContextClassLoader;

    /**
     * The system class loader used by {@code SmallRyeConfigProviderResolver} when everything else is null.
     */
    private static ClassLoader systemClassLoader;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Preserve the original context class loader for later restoration.
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
        // Retrieve the package‑private static final field SYSTEM_CL via reflection.
        Field sysClField = SmallRyeConfigProviderResolver.class.getDeclaredField("SYSTEM_CL");
        sysClField.setAccessible(true);
        systemClassLoader = (ClassLoader) sysClField.get(null);
        assertNotNull(systemClassLoader, "SYSTEM_CL should have been initialised by the class");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure each test starts with a clean thread context class loader.
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original context class loader after a test finishes.
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    @Test
    void whenClassLoaderIsProvided_itIsReturnedUnchanged() {
        // GIVEN a custom non‑null ClassLoader
        ClassLoader supplied = new URLClassLoader(new URL[0]);
        // WHEN getRealClassLoader is invoked with that ClassLoader
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(supplied);
        // THEN the same instance is returned
        assertSame(supplied, result, "The supplied ClassLoader should be returned unchanged");
    }

    @Test
    void whenArgumentIsNull_andThreadContextIsSet_itReturnsThreadContextClassLoader() {
        // GIVEN a thread context ClassLoader
        ClassLoader threadCl = new URLClassLoader(new URL[0]);
        Thread.currentThread().setContextClassLoader(threadCl);
        // WHEN the argument is null
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        // THEN the thread context ClassLoader is used
        assertSame(threadCl, result, "When argument is null, the thread context ClassLoader should be used");
    }

    @Test
    void whenArgumentAndThreadContextAreNull_itFallsBackToSystemClassLoader() {
        // GIVEN no thread context ClassLoader
        Thread.currentThread().setContextClassLoader(null);
        // WHEN the argument is null
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        // THEN the static SYSTEM_CL is returned
        assertSame(systemClassLoader, result, "When both argument and thread context are null, the SYSTEM_CL should be returned");
    }

    @Test
    void whenSuppliedClassLoaderIsSystemCl_itReturnsSameInstance() {
        // GIVEN the static SYSTEM_CL as the supplied argument
        ClassLoader supplied = systemClassLoader;
        // WHEN getRealClassLoader is called
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(supplied);
        // THEN the exact SYSTEM_CL instance is returned (no fallback logic is triggered)
        assertSame(systemClassLoader, result, "When the supplied ClassLoader is SYSTEM_CL, it should be returned unchanged");
    }

    @Test
    void repeatedCallWithSameNonNullClassLoader_returnsSameInstanceEachTime() {
        // GIVEN a custom non‑null ClassLoader
        ClassLoader supplied = new URLClassLoader(new URL[0]);
        // WHEN the method is called twice with the same argument
        ClassLoader firstCall = SmallRyeConfigProviderResolver.getRealClassLoader(supplied);
        ClassLoader secondCall = SmallRyeConfigProviderResolver.getRealClassLoader(supplied);
        // THEN both calls return the exact same instance that was supplied
        assertSame(supplied, firstCall, "First call should return the supplied ClassLoader");
        assertSame(supplied, secondCall, "Second call should also return the supplied ClassLoader");
        assertSame(firstCall, secondCall, "Both calls should return the identical instance");
    }
}
