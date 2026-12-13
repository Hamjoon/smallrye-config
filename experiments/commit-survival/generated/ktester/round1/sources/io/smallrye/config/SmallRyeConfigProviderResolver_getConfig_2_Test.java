package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.ConcurrentHashMap;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getConfig_2_Test {

    /**
     * The resolver under test – spied so that we can stub {@code getFactoryFor}.
     */
    private SmallRyeConfigProviderResolver resolver;

    /**
     * Mocked factory that creates {@link Config} instances.
     */
    @Mock
    private SmallRyeConfigFactory mockFactory;

    /**
     * Mocked configuration returned by the factory.
     */
    @Mock
    private Config mockConfig;

    /**
     * A dummy class‑loader used for the tests.
     */
    private ClassLoader dummyClassLoader;

    /**
     * System class‑loader constant from the class under test.
     */
    private static final ClassLoader SYSTEM_CL = SmallRyeConfigProviderResolver.SYSTEM_CL;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test and spy it.
        resolver = Mockito.spy(new SmallRyeConfigProviderResolver());
        // Prepare a simple (non‑null) class‑loader instance.
        dummyClassLoader = new ClassLoader(this.getClass().getClassLoader()) {
        };
        // Stub the private helper that obtains the factory.
        // The real method is package‑private, so a spy can intercept it.
        doReturn(mockFactory).when(resolver).getFactoryFor(any(ClassLoader.class), eq(false));
        // Stub the factory to return our mock Config (SmallRyeConfig implements Config).
        when(mockFactory.getConfigFor(any(SmallRyeConfigProviderResolver.class), any(ClassLoader.class))).thenReturn(mockConfig);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the internal cache does not leak between tests.
        java.lang.reflect.Field field = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<ClassLoader, Config> map = (ConcurrentHashMap<ClassLoader, Config>) field.get(resolver);
        map.clear();
    }

    @Test
    void getConfig_whenNotCached_shouldCreateAndCacheConfig() {
        Config result = resolver.getConfig(dummyClassLoader);
        assertSame(mockConfig, result, "Resolver should return the Config produced by the factory");
        // Verify that the factory was consulted exactly once.
        verify(mockFactory, times(1)).getConfigFor(resolver, dummyClassLoader);
    }

    @Test
    void getConfig_whenCached_shouldReturnSameInstanceWithoutCallingFactoryAgain() {
        Config first = resolver.getConfig(dummyClassLoader);
        assertSame(mockConfig, first, "First call must return the mock Config");
        clearInvocations(mockFactory);
        Config second = resolver.getConfig(dummyClassLoader);
        assertSame(mockConfig, second, "Second call must return the same cached Config");
        verifyNoInteractions(mockFactory);
    }

    /**
     * Returns the internal cache map (used for assertions).
     */
    @SuppressWarnings("unchecked")
    private ConcurrentHashMap<ClassLoader, Config> internalCache() throws Exception {
        java.lang.reflect.Field f = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        f.setAccessible(true);
        return (ConcurrentHashMap<ClassLoader, Config>) f.get(resolver);
    }

    @Test
    @DisplayName("Existing Config Retrieval – returns pre‑registered Config without factory call")
    void existingConfigRetrieval() throws Exception {
        resolver.registerConfig(mockConfig, dummyClassLoader);
        Config result = resolver.getConfig(dummyClassLoader);
        assertSame(mockConfig, result, "Should return the Config that was pre‑registered");
        verifyNoInteractions(mockFactory);
    }

    @Test
    @DisplayName("Concurrent Insertion – another thread inserts Config during sync")
    void concurrentInsertionDuringSync() throws Exception {
        // Simulate another thread inserting a Config while we are inside the synchronized block.
        doAnswer(invocation -> {
            // Insert the Config into the internal map as if another thread did it.
            internalCache().put(dummyClassLoader, mockConfig);
            // Return the factory (its getConfigFor will never be called).
            return mockFactory;
        }).when(resolver).getFactoryFor(eq(dummyClassLoader), eq(false));
        assertTrue(internalCache().isEmpty());
        Config result = resolver.getConfig(dummyClassLoader);
        assertSame(mockConfig, result, "Should return the Config inserted by the concurrent thread");
        verify(mockFactory, never()).getConfigFor(any(), any());
    }

    @Test
    @DisplayName("Factory Provides Config – config is created and cached")
    void factoryProvidesConfig() {
        Config result = resolver.getConfig(dummyClassLoader);
        assertSame(mockConfig, result, "Resolver should return the Config produced by the factory");
        verify(mockFactory, times(1)).getConfigFor(resolver, dummyClassLoader);
        clearInvocations(mockFactory);
        Config second = resolver.getConfig(dummyClassLoader);
        assertSame(mockConfig, second, "Second call returns cached Config");
        verifyNoInteractions(mockFactory);
    }

    @Test
    @DisplayName("Factory Returns Null – throws ConfigException")
    void factoryReturnsNullThrowsException() {
        when(mockFactory.getConfigFor(any(), any())).thenReturn(null);
        ConfigException thrown = assertThrows(ConfigException.class, () -> resolver.getConfig(dummyClassLoader), "Expected ConfigException when factory returns null");
        // The exact message is not important for the test; we only verify the type.
        assertNotNull(thrown);
    }

    @Test
    @DisplayName("Null ClassLoader Parameter – falls back to system class loader")
    void nullClassLoaderFallsBackToSystem() throws Exception {
        try (MockedStatic<SmallRyeConfigProviderResolver> staticCls = Mockito.mockStatic(SmallRyeConfigProviderResolver.class)) {
            staticCls.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(isNull())).thenReturn(dummyClassLoader);
            Config result = resolver.getConfig(null);
            assertSame(mockConfig, result, "Resolver should resolve null CL to dummy CL and return factory Config");
            verify(mockFactory, times(1)).getConfigFor(resolver, null);
        }
    }

    @Test
    @DisplayName("Cache Hit After Initial Load – second call returns cached instance")
    void cacheHitAfterInitialLoad() {
        Config first = resolver.getConfig(dummyClassLoader);
        assertSame(mockConfig, first);
        clearInvocations(mockFactory);
        Config second = resolver.getConfig(dummyClassLoader);
        assertSame(mockConfig, second);
        verifyNoInteractions(mockFactory);
    }

    @Test
    @DisplayName("Different ClassLoader Instances Resolve to Same RealClassLoader")
    void differentLoadersSameRealClassLoader() throws Exception {
        ClassLoader loader1 = new ClassLoader(this.getClass().getClassLoader()) {
        };
        ClassLoader loader2 = new ClassLoader(this.getClass().getClassLoader()) {
        };
        ClassLoader sharedReal = new ClassLoader(this.getClass().getClassLoader()) {
        };
        try (MockedStatic<SmallRyeConfigProviderResolver> staticCls = Mockito.mockStatic(SmallRyeConfigProviderResolver.class)) {
            staticCls.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(eq(loader1))).thenReturn(sharedReal);
            staticCls.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(eq(loader2))).thenReturn(sharedReal);
            staticCls.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(isNull())).thenCallRealMethod();
            Config cfg1 = resolver.getConfig(loader1);
            assertSame(mockConfig, cfg1);
            verify(mockFactory, times(1)).getConfigFor(resolver, loader1);
            clearInvocations(mockFactory);
            Config cfg2 = resolver.getConfig(loader2);
            assertSame(mockConfig, cfg2);
            verifyNoInteractions(mockFactory);
        }
    }

    @Test
    @DisplayName("Factory Throws RuntimeException – exception propagates")
    void factoryThrowsRuntimeException() {
        RuntimeException runtime = new RuntimeException("boom");
        when(mockFactory.getConfigFor(any(), any())).thenThrow(runtime);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolver.getConfig(dummyClassLoader), "RuntimeException from factory must propagate");
        assertSame(runtime, thrown, "Propagated exception should be the same instance");
    }

    @Test
    @DisplayName("Null Config Not Cached – each call re‑invokes factory and throws")
    void nullConfigNotCachedRepeatedException() {
        when(mockFactory.getConfigFor(any(), any())).thenReturn(null);
        ConfigException first = assertThrows(ConfigException.class, () -> resolver.getConfig(dummyClassLoader));
        ConfigException second = assertThrows(ConfigException.class, () -> resolver.getConfig(dummyClassLoader));
        // Verify factory was called for each attempt.
        verify(mockFactory, times(2)).getConfigFor(resolver, dummyClassLoader);
        // Ensure the cache never stored a null entry.
        assertTrue(internalCache().isEmpty(), "Cache must remain empty after null Config attempts");
    }

    @Test
    @DisplayName("System ClassLoader Direct Access – behaves like any other loader")
    void systemClassLoaderDirectAccess() {
        Config result = resolver.getConfig(SYSTEM_CL);
        assertSame(mockConfig, result);
        verify(mockFactory, times(1)).getConfigFor(resolver, SYSTEM_CL);
    }

    @Test
    @DisplayName("SecurityException from getRealClassLoader – propagates")
    void securityExceptionFromGetRealClassLoader() {
        try (MockedStatic<SmallRyeConfigProviderResolver> staticCls = Mockito.mockStatic(SmallRyeConfigProviderResolver.class)) {
            SecurityException secEx = new SecurityException("access denied");
            staticCls.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(any())).thenThrow(secEx);
            SecurityException thrown = assertThrows(SecurityException.class, () -> resolver.getConfig(dummyClassLoader), "SecurityException from getRealClassLoader must propagate");
            assertSame(secEx, thrown);
        }
    }
}