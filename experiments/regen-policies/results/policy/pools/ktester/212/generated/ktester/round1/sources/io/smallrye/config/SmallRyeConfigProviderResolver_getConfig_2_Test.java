package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getConfig_2_Test {

    /**
     * The resolver under test – a concrete subclass that returns a mock factory.
     */
    private SmallRyeConfigProviderResolver resolver;

    /**
     * Mocked factory that creates {@link Config} instances for the resolver.
     */
    @Mock
    private SmallRyeConfigFactory mockFactory;

    /**
     * Mocked Config instance that the factory will return.
     */
    @Mock
    private Config mockConfig;

    /**
     * A distinct ClassLoader used as the key in the resolver's cache.
     */
    private ClassLoader testClassLoader;

    /**
     * System class loader used in a few tests.
     */
    private static final ClassLoader SYSTEM_CL = SmallRyeConfigProviderResolver.SYSTEM_CL;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh ClassLoader instance for each test (can be any non‑null loader)
        testClassLoader = new ClassLoader(this.getClass().getClassLoader()) {
        };
        // Create a resolver that forwards the factory request to the mocked factory.
        resolver = new SmallRyeConfigProviderResolver() {

            @Override
            SmallRyeConfigFactory getFactoryFor(final ClassLoader classLoader, final boolean privileged) {
                // capture privileged flag for the "privileged flag verification" test
                assertEquals(testClassLoader, classLoader, "Resolver should request a factory for the provided ClassLoader");
                assertFalse(privileged, "privileged flag must be false");
                return mockFactory;
            }
        };
    }

//     @Test
//     void testGetConfigCreatesAndCachesConfig() {
//         // Arrange: factory returns a non‑null Config the first time it is called.
//         when(mockFactory.getConfigFor(anyBoolean(), any(ClassLoader.class))).thenReturn(mockConfig);
//         // Act: first call – should create and cache the Config.
//         Config first = resolver.getConfig(testClassLoader);
//         // Assert: the returned Config is the mock we prepared.
//         assertSame(mockConfig, first, "First call should return the Config produced by the factory");
//         // Verify factory was invoked exactly once.
//         verify(mockFactory, times(1)).getConfigFor(anyBoolean(), any(ClassLoader.class));
//         // Act: second call – should retrieve the cached Config without invoking the factory again.
//         Config second = resolver.getConfig(testClassLoader);
//         // Assert: same instance is returned and factory is not called a second time.
//         assertSame(mockConfig, second, "Second call should return the cached Config");
//         verifyNoMoreInteractions(mockFactory);
//     }

//     @Test
//     void testGetConfigThrowsWhenFactoryReturnsNull() {
//         // Arrange: factory returns null to simulate the “no config” situation.
//         when(mockFactory.getConfigFor(anyBoolean(), any(ClassLoader.class))).thenReturn(null);
//         // Act & Assert: the resolver must throw the exception produced by ConfigMessages.
//         // The exact type is not part of the public API, so we assert RuntimeException.
//         assertThrows(RuntimeException.class, () -> resolver.getConfig(testClassLoader), "When the factory returns null, getConfig must throw an exception");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void testCacheHitReturnsCachedConfig() throws Exception {
        // put a config into the private map using reflection
        Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, Config> map = (Map<ClassLoader, Config>) mapField.get(resolver);
        map.put(testClassLoader, mockConfig);
        // call getConfig – factory must NOT be invoked
        Config result = resolver.getConfig(testClassLoader);
        assertSame(mockConfig, result, "Cached config must be returned");
        verifyNoInteractions(mockFactory);
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testNullClassLoaderMapsToSystemClassLoader() {
//         try (MockedStatic<SmallRyeConfigProviderResolver> mockedStatic = Mockito.mockStatic(SmallRyeConfigProviderResolver.class)) {
//             // getRealClassLoader(null) → SYSTEM_CL
//             mockedStatic.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(null)).thenReturn(SYSTEM_CL);
//             when(mockFactory.getConfigFor(anyBoolean(), any(ClassLoader.class))).thenReturn(mockConfig);
//             Config result = resolver.getConfig(null);
//             assertSame(mockConfig, result, "Config created for system class loader must be returned");
//             // verify that the factory was asked for SYSTEM_CL (captured via overridden method)
//             verify(mockFactory, times(1)).getConfigFor(anyBoolean(), any(ClassLoader.class));
//             // second call – should be cached under SYSTEM_CL
//             Config second = resolver.getConfig(null);
//             assertSame(mockConfig, second, "Second call should return the cached system config");
//             verifyNoMoreInteractions(mockFactory);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testRealClassLoaderMappingUsesBaseClassLoaderAsKey() throws Exception {
//         ClassLoader base = new ClassLoader(this.getClass().getClassLoader()) {
//         };
//         ClassLoader wrapper = new ClassLoader(base) {
//         };
//         try (MockedStatic<SmallRyeConfigProviderResolver> mockedStatic = Mockito.mockStatic(SmallRyeConfigProviderResolver.class)) {
//             // wrapper → base
//             mockedStatic.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(wrapper)).thenReturn(base);
//             // also ensure null case works for later calls
//             mockedStatic.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(base)).thenReturn(base);
//             when(mockFactory.getConfigFor(anyBoolean(), any(ClassLoader.class))).thenReturn(mockConfig);
//             // first call with wrapper – should store under base
//             Config first = resolver.getConfig(wrapper);
//             assertSame(mockConfig, first, "Config created for wrapper should be returned");
//             // second call with base – should hit the cache
//             Config second = resolver.getConfig(base);
//             assertSame(mockConfig, second, "Config must be retrieved from cache using base CL");
//             verify(mockFactory, times(1)).getConfigFor(anyBoolean(), any(ClassLoader.class));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testPrivilegedFlagIsFalseWhenCallingFactory() {
//         // The overridden getFactoryFor already asserts privileged == false.
//         when(mockFactory.getConfigFor(anyBoolean(), any(ClassLoader.class))).thenReturn(mockConfig);
//         Config result = resolver.getConfig(testClassLoader);
//         assertSame(mockConfig, result);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testConcurrentCreationSingleFactoryInvocation() throws Exception {
//         // make factory block until both threads are ready
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch factoryCalledLatch = new CountDownLatch(1);
//         when(mockFactory.getConfigFor(anyBoolean(), any(ClassLoader.class))).thenAnswer(invocation -> {
//             // signal that factory was called
//             factoryCalledLatch.countDown();
//             // wait until both threads have called getConfig
//             startLatch.await();
//             return mockConfig;
//         });
//         ExecutorService exec = Executors.newFixedThreadPool(2);
//         Callable<Config> task = () -> resolver.getConfig(testClassLoader);
//         Future<Config> f1 = exec.submit(task);
//         Future<Config> f2 = exec.submit(task);
//         // wait until factory is actually invoked (first thread reaches the mock)
//         assertTrue(factoryCalledLatch.await(5, TimeUnit.SECONDS), "Factory should have been called");
//         // now let the factory proceed
//         startLatch.countDown();
//         Config c1 = f1.get(5, TimeUnit.SECONDS);
//         Config c2 = f2.get(5, TimeUnit.SECONDS);
//         exec.shutdownNow();
//         assertSame(mockConfig, c1, "Both threads must receive the config created by the factory");
//         assertSame(mockConfig, c2);
//         verify(mockFactory, times(1)).getConfigFor(anyBoolean(), any(ClassLoader.class));
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void testSecurityExceptionFromGetRealClassLoaderPropagates() {
        try (MockedStatic<SmallRyeConfigProviderResolver> mockedStatic = Mockito.mockStatic(SmallRyeConfigProviderResolver.class)) {
            mockedStatic.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(any())).thenThrow(new SecurityException("no permission"));
            assertThrows(SecurityException.class, () -> resolver.getConfig(testClassLoader), "SecurityException from getRealClassLoader must propagate");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetFactoryForReturnsNullLeadsToNPE() {
        resolver = new SmallRyeConfigProviderResolver() {

            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                // simulate failure
                return null;
            }
        };
        assertThrows(NullPointerException.class, () -> resolver.getConfig(testClassLoader), "Calling getConfig when getFactoryFor returns null must NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetFactoryForThrowsRuntimeException() {
        resolver = new SmallRyeConfigProviderResolver() {

            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                throw new IllegalStateException("factory acquisition failure");
            }
        };
        assertThrows(IllegalStateException.class, () -> resolver.getConfig(testClassLoader), "Exception from getFactoryFor must propagate unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testRealClassLoaderReturnsNullCausesNPE() {
        try (MockedStatic<SmallRyeConfigProviderResolver> mockedStatic = Mockito.mockStatic(SmallRyeConfigProviderResolver.class)) {
            mockedStatic.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(any())).thenReturn(null);
            // factory will not be reached because NPE occurs earlier
            assertThrows(NullPointerException.class, () -> resolver.getConfig(testClassLoader), "Null real class loader should cause NPE on map access");
        }
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testFactoryThrowsRuntimeExceptionDuringGetConfigFor() {
//         when(mockFactory.getConfigFor(anyBoolean(), any(ClassLoader.class))).thenThrow(new IllegalStateException("factory failure"));
//         assertThrows(IllegalStateException.class, () -> resolver.getConfig(testClassLoader), "Exception from factory.getConfigFor must propagate");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testFactoryReturnsNullThenNonNullOnSecondCall() {
//         // first call → null → exception
//         when(mockFactory.getConfigFor(anyBoolean(), any(ClassLoader.class))).thenReturn(// first invocation
//         null).thenReturn(// second invocation
//         mockConfig);
//         // first attempt – expect exception
//         assertThrows(RuntimeException.class, () -> resolver.getConfig(testClassLoader), "First call with null config must throw");
//         // second attempt – should succeed and cache the config
//         Config second = resolver.getConfig(testClassLoader);
//         assertSame(mockConfig, second, "Second call should obtain a non‑null config");
//         verify(mockFactory, times(2)).getConfigFor(anyBoolean(), any(ClassLoader.class));
//         // third call – should hit cache, no further factory interaction
//         Config third = resolver.getConfig(testClassLoader);
//         assertSame(mockConfig, third);
//         verifyNoMoreInteractions(mockFactory);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testNullClassLoaderFallbackToThreadContextThenSystem() {
//         // Simulate a thread‑context class loader that is non‑null
//         ClassLoader threadCtx = new ClassLoader(this.getClass().getClassLoader()) {
//         };
//         Thread current = Thread.currentThread();
//         ClassLoader original = current.getContextClassLoader();
//         current.setContextClassLoader(threadCtx);
//         try (MockedStatic<SmallRyeConfigProviderResolver> mockedStatic = Mockito.mockStatic(SmallRyeConfigProviderResolver.class)) {
//             // getRealClassLoader(null) should first try thread context then system
//             mockedStatic.when(() -> SmallRyeConfigProviderResolver.getRealClassLoader(null)).thenAnswer(invocation -> {
//                 // mimic the real implementation: use thread context if present
//                 ClassLoader ctx = Thread.currentThread().getContextClassLoader();
//                 return ctx != null ? ctx : SYSTEM_CL;
//             });
//             when(mockFactory.getConfigFor(anyBoolean(), any(ClassLoader.class))).thenReturn(mockConfig);
//             Config result = resolver.getConfig(null);
//             assertSame(mockConfig, result);
//             // verify that the factory was asked for the thread context class loader
//             verify(mockFactory, times(1)).getConfigFor(anyBoolean(), any(ClassLoader.class));
//             // second call – should be cached under threadCtx
//             Config second = resolver.getConfig(null);
//             assertSame(mockConfig, second);
//             verifyNoMoreInteractions(mockFactory);
//         } finally {
//             current.setContextClassLoader(original);
//         }
//     }
}