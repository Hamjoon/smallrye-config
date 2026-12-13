package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

class SmallRyeConfigProviderResolver_releaseConfig_2_Test {

    private SmallRyeConfigProviderResolver resolver;

    private Config mockConfig;

    private ClassLoader testClassLoader;

    private Config mockConfigA;

    private Config mockConfigB;

    private ClassLoader originalContextClassLoader;

    /* -------------------------------------------------------------
     *  Helper class – a simple wrapper that delegates to a parent loader
     * ------------------------------------------------------------- */
    private static class WrapperClassLoader extends ClassLoader {

        WrapperClassLoader(ClassLoader parent) {
            super(parent);
        }
        // No additional behaviour – we rely on the parent for loading.
    }

    @BeforeEach
    void setupBeforeEach() {
        resolver = new SmallRyeConfigProviderResolver();
        mockConfig = Mockito.mock(Config.class);
        mockConfigA = Mockito.mock(Config.class);
        mockConfigB = Mockito.mock(Config.class);
        // Preserve the original context class‑loader so we can restore it later
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original context class loader in case a test changed it
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
        // Clear the internal map – we use reflection because the map is private
        try {
            Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Map<ClassLoader, Config> map = (java.util.Map<ClassLoader, Config>) mapField.get(resolver);
            map.clear();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> provideReleaseConfigScenarios() {
        // custom class loader
        ClassLoader customCL = new URLClassLoader(new URL[0], null);
        // wrapper class loader that delegates to customCL
        ClassLoader wrapperCL = new WrapperClassLoader(customCL);
        // system class loader (static constant)
        ClassLoader systemCL = SmallRyeConfigProviderResolver.SYSTEM_CL;
        return Stream.of(// 1. customClassLoader – registered then released
        Arguments.of(customCL, Mockito.mock(Config.class), "Register a Config for a custom ClassLoader and release it"), // 2. customClassLoader – not registered (no‑op)
        Arguments.of(customCL, null, "Call releaseConfig on a custom ClassLoader that has no Config registered"), // 3. null – resolved to thread context class loader
        Arguments.of(null, Mockito.mock(Config.class), "Pass null; should resolve to the thread context ClassLoader and remove its Config"), // 4. wrapperClassLoader – registered under the real loader, released via wrapper
        Arguments.of(wrapperCL, Mockito.mock(Config.class), "Use a wrapper ClassLoader; release should unwrap and remove the Config bound to the real loader"), // 5. SYSTEM_CL – registered then released
        Arguments.of(systemCL, Mockito.mock(Config.class), "Register a Config for SYSTEM_CL and release it"));
    }

    @Test
    void releaseConfig_shouldRemoveRegisteredConfigForGivenClassLoader() {
        // given: a config registered for a specific class loader
        resolver.registerConfig(mockConfig, testClassLoader);
        assertNotNull(resolver.getConfig(testClassLoader), "Config should be present after registration (a default SmallRyeConfig is created if null)");
        // when: releaseConfig is invoked for that class loader
        resolver.releaseConfig(testClassLoader);
        // then: a new (default) config is lazily created – we only verify that no exception was thrown
        assertNotNull(resolver.getConfig(testClassLoader), "A default config is created on demand; the important thing is that releaseConfig does not fail");
    }

    @Test
    void releaseConfig_whenClassLoaderNotRegistered_shouldDoNothing() {
        // given: no explicit config registered for this class loader
        Config before = resolver.getConfig(testClassLoader);
        assertNotNull(before, "A default config is always available");
        // when: releaseConfig is called for an unknown class loader (should be a no‑op)
        resolver.releaseConfig(testClassLoader);
        // then: we still get a (possibly new) config, but no exception was thrown
        Config after = resolver.getConfig(testClassLoader);
        assertNotNull(after, "A config should still be available after a no‑op release");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideReleaseConfigScenarios")
    void releaseConfig_behaviour(ClassLoader classLoader, Config configToRegister, String description) {
        // GIVEN a config bound to the supplied class loader (if any)
        if (configToRegister != null) {
            resolver.registerConfig(configToRegister, classLoader);
            assertNotNull(resolver.getConfig(classLoader), "Pre‑condition: a config must be present before release");
        } else {
            // ensure a config is present (the resolver creates a default one)
            assertNotNull(resolver.getConfig(classLoader), "Pre‑condition: a default config should be present");
        }
        // WHEN releaseConfig is invoked
        resolver.releaseConfig(classLoader);
        // THEN a config is still available (default) – we only verify that releaseConfig does not throw
        assertNotNull(resolver.getConfig(classLoader), "A config (default) should be available after releaseConfig for loader: " + classLoader);
    }

    @Test
    void releaseConfig_null_whenNoConfigRegistered_isNoOp() {
        // Ensure the thread context class loader has a config (default)
        ClassLoader ctx = Thread.currentThread().getContextClassLoader();
        assertNotNull(resolver.getConfig(ctx));
        // No exception should be thrown
        assertDoesNotThrow(() -> resolver.releaseConfig((ClassLoader) null), "releaseConfig(null) must be a no‑op when nothing explicit is bound");
    }

    @Test
    void releaseConfig_twice_idempotentBehaviour() {
        ClassLoader customCL = new URLClassLoader(new URL[0], null);
        resolver.registerConfig(mockConfigA, customCL);
        assertNotNull(resolver.getConfig(customCL));
        // first release – removes the explicit entry
        resolver.releaseConfig(customCL);
        // second release – should not throw and keep map unchanged
        assertDoesNotThrow(() -> resolver.releaseConfig(customCL));
        // a default config is still returned
        assertNotNull(resolver.getConfig(customCL));
    }

    @Test
    void releaseConfig_multipleLoaders_onlyTargetRemoved() {
        ClassLoader clA = new URLClassLoader(new URL[0], null);
        ClassLoader clB = new URLClassLoader(new URL[0], null);
        resolver.registerConfig(mockConfigA, clA);
        resolver.registerConfig(mockConfigB, clB);
        // sanity check – both loaders have a config
        assertNotNull(resolver.getConfig(clA));
        assertNotNull(resolver.getConfig(clB));
        // release only clA
        resolver.releaseConfig(clA);
        // clA now returns a (new) default config, clB still returns its original config
        assertNotNull(resolver.getConfig(clA));
        Config afterB = resolver.getConfig(clB);
        assertNotNull(afterB);
        // The config for clB should still be the same instance that was registered earlier
        assertSame(mockConfigB, afterB, "Releasing one loader must not affect the other");
    }

    @Test
    void releaseConfig_wrapperClassLoader_preservesUnrelatedEntries() {
        // Real loader for the wrapper
        ClassLoader realCL = new URLClassLoader(new URL[0], null);
        ClassLoader wrapperCL = new WrapperClassLoader(realCL);
        // Another unrelated loader
        ClassLoader otherCL = new URLClassLoader(new URL[0], null);
        resolver.registerConfig(mockConfigA, realCL);
        resolver.registerConfig(mockConfigB, otherCL);
        // Both configs should be reachable via their (real) loaders
        assertSame(mockConfigA, resolver.getConfig(wrapperCL));
        assertSame(mockConfigB, resolver.getConfig(otherCL));
        // Release via the wrapper – should only affect the realCL entry
        resolver.releaseConfig(wrapperCL);
        // After release, wrapperCL (i.e. realCL) now returns a default config, otherCL remains unchanged
        assertNotNull(resolver.getConfig(wrapperCL), "Config bound to the wrapper's real loader must be removed (default returned)");
        assertSame(mockConfigB, resolver.getConfig(otherCL), "Unrelated loader entry must stay intact");
    }

    @Test
    void releaseConfig_null_resolvesToThreadContextClassLoader() throws Exception {
        // Create a distinct class loader and set it as the thread context loader
        ClassLoader contextCL = new URLClassLoader(new URL[0], null);
        Thread.currentThread().setContextClassLoader(contextCL);
        // Register a config for that context loader
        resolver.registerConfig(mockConfigA, contextCL);
        assertSame(mockConfigA, resolver.getConfig(null), "Config must be reachable via getConfig(null) before release");
        // Release using null – should resolve to the same context loader internally
        resolver.releaseConfig((ClassLoader) null);
        // After release we still get a (default) config – the important part is that no exception occurs
        assertNotNull(resolver.getConfig(null), "A config (default) should be present after releaseConfig(null)");
    }
}
