package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.net.URL;
import java.net.URLClassLoader;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getConfig_2_Test {

    /**
     * ClassLoader used for the tests – a simple isolated loader.
     */
    private static final ClassLoader TEST_CL = new URLClassLoader(new URL[0]);

    /**
     * The resolver under test – spied so that we can stub {@code getFactoryFor}.
     */
    private SmallRyeConfigProviderResolver resolverSpy;

    @Mock
    private SmallRyeConfigFactory factoryMock;

    @Mock
    private Config configMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test to avoid cross‑test state.
        resolverSpy = spy(new SmallRyeConfigProviderResolver());
    }

//     @Test
//     void getConfig_createsAndCachesConfig() {
//         // Mock the static method that determines the real ClassLoader.
//         try (MockedStatic<SmallRyeConfigProviderResolver> staticMock = mockStatic(SmallRyeConfigProviderResolver.class)) {
//             staticMock.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(any())).thenReturn(TEST_CL);
//             // Stub the instance method that supplies the factory.
//             when(resolverSpy.getFactoryFor(TEST_CL, false)).thenReturn(factoryMock);
//             // Stub the factory to return a concrete Config instance.
//             when(factoryMock.getConfigFor(resolverSpy, TEST_CL)).thenReturn(configMock);
//             // First call – should trigger factory creation and caching.
//             Config first = resolverSpy.getConfig(TEST_CL);
//             assertSame(configMock, first, "First call must return the Config produced by the factory");
//             // Second call – should retrieve the cached Config without invoking the factory again.
//             Config second = resolverSpy.getConfig(TEST_CL);
//             assertSame(configMock, second, "Second call must return the same cached Config instance");
//             // Verify interactions: factory should be consulted exactly once.
//             verify(factoryMock, times(1)).getConfigFor(resolverSpy, TEST_CL);
//         }
//     }

//     @Test
//     void getConfig_throwsWhenFactoryReturnsNull() {
//         // --------------------------------------------------------------
//         // Cache miss – factory returns null, leading to ConfigException.
//         // --------------------------------------------------------------
//         try (MockedStatic<SmallRyeConfigProviderResolver> staticMock = mockStatic(SmallRyeConfigProviderResolver.class)) {
//             staticMock.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(any())).thenReturn(TEST_CL);
//             when(resolverSpy.getFactoryFor(TEST_CL, false)).thenReturn(factoryMock);
//             when(factoryMock.getConfigFor(resolverSpy, TEST_CL)).thenReturn(null);
//             ConfigException thrown = assertThrows(ConfigException.class, () -> resolverSpy.getConfig(TEST_CL), "When the factory returns null, getConfig must throw ConfigException");
//             assertNotNull(thrown.getMessage(), "Exception message should not be null");
//         }
//     }

    /**
     * Inserts a {@link Config} instance directly into the private {@code configsForClassLoader}
     * map of the resolver. Used to simulate a cache‑hit scenario without invoking the factory.
     */
    @SuppressWarnings("unchecked")
    private void putConfigIntoCache(ClassLoader cl, Config cfg) throws Exception {
        Field f = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        f.setAccessible(true);
        Map<ClassLoader, Config> map = (Map<ClassLoader, Config>) f.get(resolverSpy);
        map.put(cl, cfg);
    }

    @Test
    void getConfig_cacheHitReturnsStoredConfigWithoutFactoryCall() throws Exception {
        // --------------------------------------------------------------
        // Cache hit – Config already stored for the real ClassLoader.
        // --------------------------------------------------------------
        ClassLoader mockCl = mock(ClassLoader.class);
        Config cachedConfig = mock(Config.class);
        // Directly inject the cached Config.
        putConfigIntoCache(mockCl, cachedConfig);
        try (MockedStatic<SmallRyeConfigProviderResolver> staticMock = mockStatic(SmallRyeConfigProviderResolver.class)) {
            staticMock.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(mockCl)).thenReturn(mockCl);
            // The factory must never be consulted.
            Config result = resolverSpy.getConfig(mockCl);
            assertSame(cachedConfig, result, "Cache‑hit should return the pre‑stored Config instance");
            verify(resolverSpy, never()).getFactoryFor(any(), anyBoolean());
        }
    }

//     @Test
//     void getConfig_nullArgumentFallsBackToSystemClassLoader() {
//         // --------------------------------------------------------------
//         // Null argument – fallback to SYSTEM_CL.
//         // --------------------------------------------------------------
//         // package‑private, accessible here.
//         ClassLoader systemCl = SmallRyeConfigProviderResolver.SYSTEM_CL;
//         try (MockedStatic<SmallRyeConfigProviderResolver> staticMock = mockStatic(SmallRyeConfigProviderResolver.class)) {
//             // Simulate getRealClassLoader(null) -> SYSTEM_CL
//             staticMock.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(null)).thenReturn(systemCl);
//             when(resolverSpy.getFactoryFor(systemCl, false)).thenReturn(factoryMock);
//             // note: second arg is the original CL (null)
//             when(factoryMock.getConfigFor(resolverSpy, null)).thenReturn(configMock);
//             Config result = resolverSpy.getConfig(null);
//             assertSame(configMock, result, "When classLoader is null, resolver should use SYSTEM_CL and return its Config");
//         }
//     }

    @Test
    void getConfig_factoryThrowsRuntimeException_propagates() {
        // --------------------------------------------------------------
        // Factory throws exception – propagation test.
        // --------------------------------------------------------------
        RuntimeException runtimeEx = new RuntimeException("Factory failure");
        try (MockedStatic<SmallRyeConfigProviderResolver> staticMock = mockStatic(SmallRyeConfigProviderResolver.class)) {
            staticMock.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(any())).thenReturn(TEST_CL);
            when(resolverSpy.getFactoryFor(TEST_CL, false)).thenReturn(factoryMock);
            when(factoryMock.getConfigFor(resolverSpy, TEST_CL)).thenThrow(runtimeEx);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolverSpy.getConfig(TEST_CL), "Exception from factory must propagate unchanged");
            assertSame(runtimeEx, thrown, "Propagated exception should be the original one");
        }
    }

    @Test
    void getConfig_realClassLoaderResolvesToNull_throwsNPE() {
        // --------------------------------------------------------------
        // Real ClassLoader resolves to null – ConcurrentHashMap rejects null key.
        // --------------------------------------------------------------
        try (MockedStatic<SmallRyeConfigProviderResolver> staticMock = mockStatic(SmallRyeConfigProviderResolver.class)) {
            staticMock.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(null)).thenReturn(null);
            // No need to stub factory; we expect failure before it is consulted.
            NullPointerException npe = assertThrows(NullPointerException.class, () -> resolverSpy.getConfig(null), "Null real ClassLoader should cause NullPointerException when used as map key");
            assertNotNull(npe.getMessage(), "NPE should contain a message");
        }
    }

//     @Test
//     void getConfig_doubleCheckedLocking_secondCallUsesCache() {
//         // --------------------------------------------------------------
//         // Concurrent double‑checked locking – second thread sees cached Config.
//         // --------------------------------------------------------------
//         // This test mirrors the caching behaviour verified in getConfig_createsAndCachesConfig,
//         // but emphasizes that the second call does not enter the synchronized block.
//         try (MockedStatic<SmallRyeConfigProviderResolver> staticMock = mockStatic(SmallRyeConfigProviderResolver.class)) {
//             staticMock.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(any())).thenReturn(TEST_CL);
//             when(resolverSpy.getFactoryFor(TEST_CL, false)).thenReturn(factoryMock);
//             when(factoryMock.getConfigFor(resolverSpy, TEST_CL)).thenReturn(configMock);
//             // First call – populates the cache.
//             Config first = resolverSpy.getConfig(TEST_CL);
//             assertSame(configMock, first);
//             // Reset interactions to verify only the second call behaviour.
//             clearInvocations(factoryMock);
//             // Second call – should retrieve from cache without invoking the factory.
//             Config second = resolverSpy.getConfig(TEST_CL);
//             assertSame(configMock, second);
//             verify(factoryMock, never()).getConfigFor(any(), any());
//         }
//     }
}