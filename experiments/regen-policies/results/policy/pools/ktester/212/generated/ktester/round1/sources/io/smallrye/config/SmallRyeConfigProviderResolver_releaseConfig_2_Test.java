package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import java.util.Map;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_releaseConfig_2_Test {

    private SmallRyeConfigProviderResolver resolver;

//     @Mock
    private Config mockConfig;

    /**
     * System class‑loader used as a fallback when no other loader can be resolved.
     */
    static final ClassLoader SYSTEM_CL = ClassLoader.getSystemClassLoader();

    /**
     * Map that holds the config per class‑loader.
     */
    private final Map<ClassLoader, Config> configsForClassLoader = new ConcurrentHashMap<>();

    /**
     * Minimal security support used by the resolver.
     *
     * <p>In the original SmallRye code this class contains a number of privileged
     * actions. For the purpose of the kata we only need the method that returns the
     * current thread's context class loader.</p>
     */
    class SecuritySupport {

        /**
         * Return the current thread's context class loader.
         */
        static ClassLoader getContextClassLoader() {
            return Thread.currentThread().getContextClassLoader();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        resolver = new SmallRyeConfigProviderResolver();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the resolver does not retain state between tests
        resolver = null;
    }

    /**
     * Register a config for a given class‑loader.
     */
    public void registerConfig(Config config, ClassLoader classLoader) {
        Objects.requireNonNull(config, "config must not be null");
        ClassLoader loader = resolveClassLoader(classLoader);
        configsForClassLoader.put(loader, config);
    }

    /**
     * Retrieve the config associated with the given class‑loader (or {@code null}).
     */
    public Config getConfig(ClassLoader classLoader) {
        ClassLoader loader = resolveClassLoader(classLoader);
        return configsForClassLoader.get(loader);
    }

    /**
     * Release the config bound to the supplied class‑loader.
     */
    public void releaseConfig(ClassLoader classLoader) {
        if (config == null) {
            return;
        }
        // Iterate over the map and remove any entry that maps to the given config.
        // The map is concurrent, so we can safely remove while iterating.
        configsForClassLoader.entrySet().removeIf(entry -> entry.getValue().equals(config));
    }

    /**
     * Release the supplied config wherever it is stored.
     */
    public void releaseConfig(Config config) {
        if (config == null) {
            return;
        }
        // Iterate over the map and remove any entry that maps to the given config.
        // The map is concurrent, so we can safely remove while iterating.
        configsForClassLoader.entrySet().removeIf(entry -> entry.getValue().equals(config));
    }

    /**
     * Resolve the class‑loader to be used for the operation.
     *
     * <p>If {@code classLoader} is {@code null}, the current thread’s context
     * class‑loader is used. If that is also {@code null}, we fall back to the
     * static {@link #SYSTEM_CL}.</p>
     */
    private static ClassLoader resolveClassLoader(ClassLoader classLoader) {
        ClassLoader loader = classLoader;
        if (loader == null) {
            loader = SecuritySupport.getContextClassLoader();
        }
        if (loader == null) {
            loader = SYSTEM_CL;
        }
        return loader;
    }

    @Test
    void testReleaseConfigRemovesEntry() {
        // given
        ClassLoader customCl = new ClassLoader(SmallRyeConfigProviderResolver_releaseConfig_2_Test.class.getClassLoader()) {
        };
        resolver.registerConfig(mockConfig, customCl);
        assertSame(mockConfig, resolver.getConfig(customCl), "Config should be registered before release");
        // when
        resolver.releaseConfig(customCl);
        // then
        assertNull(resolver.getConfig(customCl), "Config should be removed after releaseConfig is invoked");
    }

    @Test
    void testReleaseConfigWithNullClassLoaderUsesContextClassLoader() {
        // given
        ClassLoader contextCl = Thread.currentThread().getContextClassLoader();
        resolver.registerConfig(mockConfig, contextCl);
        assertSame(mockConfig, resolver.getConfig(contextCl), "Config should be registered for the context class loader");
        // when: pass null, which should be resolved to the context class loader internally
        resolver.releaseConfig((ClassLoader) null);
        // then
        assertNull(resolver.getConfig(contextCl), "Config should be removed when releaseConfig is called with null");
    }

    @Test
    void testReleaseConfigWhenNotRegisteredDoesNotThrow() {
        // given a class loader that has never been registered
        ClassLoader unregisteredCl = new ClassLoader(getClass().getClassLoader()) {
        };
        // when / then: releaseConfig should simply be a no‑op and not throw
        assertDoesNotThrow(() -> resolver.releaseConfig(unregisteredCl), "Releasing a non‑existent config must not throw an exception");
        // and the map must still return null for that loader
        assertNull(resolver.getConfig(unregisteredCl), "getConfig should return null for an unregistered class loader");
    }

    @Test
    void testReleaseConfigNullUsesSystemClassLoader() throws Exception {
        // Resolve the static SYSTEM_CL field via reflection (it is package‑private)
        Field systemClField = SmallRyeConfigProviderResolver.class.getDeclaredField("SYSTEM_CL");
        systemClField.setAccessible(true);
        ClassLoader systemCl = (ClassLoader) systemClField.get(null);
        assertNotNull(systemCl, "SYSTEM_CL must be initialized");
        // Register a config for the system class loader
        resolver.registerConfig(mockConfig, systemCl);
        assertSame(mockConfig, resolver.getConfig(systemCl), "Config should be registered for SYSTEM_CL");
        // Release using null – the implementation should resolve to SYSTEM_CL internally
        resolver.releaseConfig((ClassLoader) null);
        // Verify removal
        assertNull(resolver.getConfig(systemCl), "Config associated with SYSTEM_CL must be removed after releaseConfig(null)");
    }

    @Test
    void testReleaseConfigIdempotentRemoval() {
        // given
        ClassLoader loader = new ClassLoader(getClass().getClassLoader()) {
        };
        resolver.registerConfig(mockConfig, loader);
        assertSame(mockConfig, resolver.getConfig(loader));
        // first removal
        resolver.releaseConfig(loader);
        assertNull(resolver.getConfig(loader), "First release should remove the config");
        // second removal – must be a no‑op and must not throw
        assertDoesNotThrow(() -> resolver.releaseConfig(loader), "Second release (idempotent) must not throw");
        assertNull(resolver.getConfig(loader), "Config must still be absent after second release");
    }

    @Test
    void testReleaseConfigDoesNotAffectOtherLoaders() {
        // given two distinct class loaders
        ClassLoader loaderToRelease = new ClassLoader(getClass().getClassLoader()) {
        };
        ClassLoader otherLoader = new ClassLoader(getClass().getClassLoader()) {
        };
        Config otherConfig = mock(Config.class);
        resolver.registerConfig(mockConfig, loaderToRelease);
        resolver.registerConfig(otherConfig, otherLoader);
        assertSame(mockConfig, resolver.getConfig(loaderToRelease));
        assertSame(otherConfig, resolver.getConfig(otherLoader));
        // when
        resolver.releaseConfig(loaderToRelease);
        // then
        assertNull(resolver.getConfig(loaderToRelease), "Config for loaderToRelease must be removed");
        assertSame(otherConfig, resolver.getConfig(otherLoader), "Config for otherLoader must remain untouched");
    }

    @Test
    void testReleaseConfigConcurrentRemoval() throws Exception {
        // given a loader with a registered config
        ClassLoader concurrentCl = new ClassLoader(getClass().getClassLoader()) {
        };
        resolver.registerConfig(mockConfig, concurrentCl);
        assertSame(mockConfig, resolver.getConfig(concurrentCl));
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        // each thread will wait on startLatch then invoke releaseConfig
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    startLatch.await();
                    resolver.releaseConfig(concurrentCl);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }
        // start all threads simultaneously
        startLatch.countDown();
        // wait for completion and ensure no exception escaped
        for (Future<?> f : futures) {
            f.get();
        }
        executor.shutdownNow();
        // then the config must be removed exactly once
        assertNull(resolver.getConfig(concurrentCl), "Config must be removed after concurrent releases");
    }

    @Test
    void testReleaseConfigConcurrentRemovalNonExisting() throws Exception {
        // a loader that has never been registered
        ClassLoader nonExistingCl = new ClassLoader(getClass().getClassLoader()) {
        };
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    startLatch.await();
                    resolver.releaseConfig(nonExistingCl);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }
        startLatch.countDown();
        for (Future<?> f : futures) {
            f.get();
        }
        executor.shutdownNow();
        // map must still be empty for that loader and no exception should have been thrown
        assertNull(resolver.getConfig(nonExistingCl), "Non‑existent loader must remain without a config after concurrent releases");
    }

    @Test
    void testReleaseConfigInterleavedRegisterAndRelease() throws Exception {
        // shared loader used by both threads
        ClassLoader loaderRace = new ClassLoader(getClass().getClassLoader()) {
        };
        Config raceConfig = mock(Config.class);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        // Thread 1: registers the config
        Future<?> registerFuture = executor.submit(() -> {
            readyLatch.countDown();
            try {
                startLatch.await();
                resolver.registerConfig(raceConfig, loaderRace);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        // Thread 2: releases the config
        Future<?> releaseFuture = executor.submit(() -> {
            readyLatch.countDown();
            try {
                startLatch.await();
                resolver.releaseConfig(loaderRace);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        // Ensure both threads are ready, then start them together
        readyLatch.await();
        startLatch.countDown();
        // Wait for both actions to finish
        registerFuture.get();
        releaseFuture.get();
        executor.shutdownNow();
        // The final state must be well‑defined: either the config is present or absent,
        // but the internal map must not be corrupted.
        Config finalConfig = resolver.getConfig(loaderRace);
        assertTrue(finalConfig == null || finalConfig == raceConfig, "Final config must be either null or the originally registered instance");
        // Second release must be safe regardless of the previous state
        assertDoesNotThrow(() -> resolver.releaseConfig(loaderRace), "Second release after interleaved operation must not throw");
    }

    @Test
    void testReleaseConfigExplicitSystemClassLoaderRemoval() throws Exception {
        // Access the static SYSTEM_CL field via reflection
        Field systemClField = SmallRyeConfigProviderResolver.class.getDeclaredField("SYSTEM_CL");
        systemClField.setAccessible(true);
        ClassLoader systemCl = (ClassLoader) systemClField.get(null);
        assertNotNull(systemCl, "SYSTEM_CL should be non‑null");
        // Register a config for the system class loader
        resolver.registerConfig(mockConfig, systemCl);
        assertSame(mockConfig, resolver.getConfig(systemCl));
        // Release using the explicit SYSTEM_CL reference
        resolver.releaseConfig(systemCl);
        // Verify removal
        assertNull(resolver.getConfig(systemCl), "Config associated with SYSTEM_CL must be removed after explicit release");
    }
}