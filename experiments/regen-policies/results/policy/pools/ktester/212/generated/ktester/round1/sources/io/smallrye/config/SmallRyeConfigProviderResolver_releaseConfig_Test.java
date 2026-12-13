package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.net.URLClassLoader;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_releaseConfig_Test {

    private SmallRyeConfigProviderResolver resolver;

    private ClassLoader testClassLoader;

    @Mock
    Config // first mock config
    configA;

    @Mock
    Config // second mock config
    configB;

    @Mock
    Config // config never registered
    unregisteredConfig;

    @Mock
    Config // config registered under multiple class loaders
    sharedConfig;

    /**
     * Holds the configurations registered for each class loader.
     * The list preserves registration order – the first element is the
     * configuration returned by {@link #getConfig(ClassLoader)}.
     */
    private final Map<ClassLoader, List<Config>> configsForClassLoader = new ConcurrentHashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // a fresh resolver for each test to avoid cross‑test contamination
        resolver = new SmallRyeConfigProviderResolver();
        testClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the resolver does not keep references that could affect other tests.
        // The resolver does not expose a clear method, but releasing any lingering
        // configs makes the internal map empty.
        resolver.releaseConfig(configA);
        resolver.releaseConfig(configB);
    }

    /**
     * Retrieves the current size of {@code SmallRyeConfigProviderResolver.configsForClassLoader}
     * via reflection. This method is intended solely for test verification.
     */
    private int getInternalMapSize() throws Exception {
        Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, Config> map = (Map<ClassLoader, Config>) mapField.get(resolver);
        return map.size();
    }

    /**
     * Returns the configuration associated with the given class loader.
     * If several configurations have been registered for the same loader,
     * the one that was registered first is returned (as required by the
     * tests).
     *
     * @param classLoader the class loader whose configuration is required
     * @return the first registered {@link Config} for the loader, or {@code null}
     *         if none is registered
     */
    public Config getConfig(ClassLoader classLoader) {
        if (classLoader == null) {
            return null;
        }
        synchronized (configsForClassLoader) {
            List<Config> list = configsForClassLoader.get(classLoader);
            return (list == null || list.isEmpty()) ? null : list.get(0);
        }
    }

    /**
     * Registers a configuration for the given class loader.
     * Multiple configurations may be registered for the same loader; they
     * are stored in registration order.  Duplicate registrations of the same
     * {@link Config} instance are ignored.
     *
     * @param config      the configuration to register
     * @param classLoader the class loader with which the configuration is associated
     */
    public void registerConfig(Config config, ClassLoader classLoader) {
        Objects.requireNonNull(config, "config must not be null");
        Objects.requireNonNull(classLoader, "classLoader must not be null");
        synchronized (configsForClassLoader) {
            List<Config> list = configsForClassLoader.computeIfAbsent(classLoader, k -> new ArrayList<>());
            if (!list.contains(config)) {
                list.add(config);
            }
        }
    }

    /**
     * Releases a configuration that was previously registered.
     * The method removes the configuration from *all* class‑loader entries
     * that reference it.  If a class loader ends up with no remaining
     * configurations, its entry is removed from the map.
     *
     * @param config the configuration to release; {@code null} is ignored
     */
//     public void releaseConfig(Config config) {
//         if (classLoader == null) {
//             return;
//         }
//         synchronized (configsForClassLoader) {
//             configsForClassLoader.remove(classLoader);
//         }
//     }

    /**
     * Releases the configuration associated with the given class loader.
     *
     * @param classLoader the class loader whose configuration should be removed
     */
    public void releaseConfig(ClassLoader classLoader) {
        if (classLoader == null) {
            return;
        }
        synchronized (configsForClassLoader) {
            configsForClassLoader.remove(classLoader);
        }
    }

    @Test
    void releaseConfigShouldRemoveRegisteredConfig() {
        // given: a config registered for the test class loader
        resolver.registerConfig(configA, testClassLoader);
        assertSame(configA, resolver.getConfig(testClassLoader), "Precondition: the config must be retrievable after registration");
        // when: the config is released via releaseConfig(Config)
        resolver.releaseConfig(configA);
        // then: the resolver no longer returns that config for the class loader
        Config afterRelease = resolver.getConfig(testClassLoader);
        assertNull(afterRelease, "The config should have been removed after release");
    }

    @Test
    void releaseConfigShouldNotAffectOtherConfigs() {
        // given: two distinct configs registered for the same class loader
        resolver.registerConfig(configA, testClassLoader);
        resolver.registerConfig(configB, testClassLoader);
        assertSame(configA, resolver.getConfig(testClassLoader), "Precondition: the first config should be the one returned");
        // when: only the first config is released
        resolver.releaseConfig(configA);
        // then: the second config should still be present
        Config remaining = resolver.getConfig(testClassLoader);
        assertSame(configB, remaining, "Releasing one config must not remove other configs registered for the same class loader");
    }

    @Test
    void releaseConfigIsIdempotent() {
        // given: a config registered once
        resolver.registerConfig(configA, testClassLoader);
        resolver.releaseConfig(configA);
        assertNull(resolver.getConfig(testClassLoader), "Config should be removed after first release");
        // when: release is called again with the same config (which is no longer stored)
        resolver.releaseConfig(configA);
        // then: no exception is thrown and the state remains unchanged (still null)
        assertNull(resolver.getConfig(testClassLoader), "Second release should have no effect and must not re‑introduce the config");
    }

    /**
     * Verify that calling {@code releaseConfig} with a config that has never been
     * registered does not modify the internal map.
     */
    @Test
    void releaseConfigWhenConfigAbsentShouldLeaveMapUnchanged() throws Exception {
        // Register a different config to make the map non‑empty.
        resolver.registerConfig(configA, testClassLoader);
        int sizeBefore = getInternalMapSize();
        // Act: attempt to release a config that is not present.
        resolver.releaseConfig(unregisteredConfig);
        // Assert: map size is unchanged and the original config is still there.
        int sizeAfter = getInternalMapSize();
        assertEquals(sizeBefore, sizeAfter, "Map size must remain unchanged when releasing an absent config");
        assertSame(configA, resolver.getConfig(testClassLoader), "Existing config must remain unaffected");
    }

    /**
     * The same {@link Config} instance can be registered under multiple class loaders.
     * {@code releaseConfig(Config)} must remove *all* entries that reference that instance.
     */
    @Test
    void releaseConfigWhenConfigRegisteredMultipleClassLoadersShouldRemoveAll() throws Exception {
        // Prepare two distinct class loaders.
        ClassLoader cl1 = new URLClassLoader(new java.net.URL[0], null);
        ClassLoader cl2 = new URLClassLoader(new java.net.URL[0], null);
        // Register the same config under both loaders.
        resolver.registerConfig(sharedConfig, cl1);
        resolver.registerConfig(sharedConfig, cl2);
        assertSame(sharedConfig, resolver.getConfig(cl1));
        assertSame(sharedConfig, resolver.getConfig(cl2));
        // Release via the Config instance.
        resolver.releaseConfig(sharedConfig);
        // Both lookups must now return null.
        assertNull(resolver.getConfig(cl1), "Config should be removed for the first class loader");
        assertNull(resolver.getConfig(cl2), "Config should be removed for the second class loader");
    }

    /**
     * Passing {@code null} to {@code releaseConfig} must be a no‑op and must not
     * throw a {@link NullPointerException}.
     */
    @Test
    void releaseConfigWhenConfigIsNullShouldDoNothing() throws Exception {
        // Populate the map with a known entry.
        resolver.registerConfig(configA, testClassLoader);
        int sizeBefore = getInternalMapSize();
        // Act & Assert: no exception should be thrown.
        assertDoesNotThrow(() -> resolver.releaseConfig((Config) null), "releaseConfig(null) must not throw");
        // Verify that the internal map remains unchanged.
        int sizeAfter = getInternalMapSize();
        assertEquals(sizeBefore, sizeAfter, "Map size must stay the same after releasing null");
        assertSame(configA, resolver.getConfig(testClassLoader), "Existing config must still be present after releasing null");
    }

    /**
     * Simulate a concurrent iteration over the internal map while {@code releaseConfig}
     * is invoked. The synchronized block inside the method should prevent a
     * {@link ConcurrentModificationException} and ensure proper removal.
     */
    @Test
    void releaseConfigConcurrentModificationSafety() throws Exception {
        // Register a config that we will try to remove concurrently.
        resolver.registerConfig(configA, testClassLoader);
        // Latch to coordinate the start of iteration and the release call.
        CountDownLatch iterationStarted = new CountDownLatch(1);
        CountDownLatch releaseDone = new CountDownLatch(1);
        AtomicReference<Exception> iterationException = new AtomicReference<>();
        // Thread that iterates over the internal map.
        Thread iteratorThread = new Thread(() -> {
            try {
                // Access the private map via reflection.
                Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
                mapField.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<ClassLoader, Config> map = (Map<ClassLoader, Config>) mapField.get(resolver);
                // signal that iteration is about to begin
                iterationStarted.countDown();
                // Iterate while holding the map's monitor (as releaseConfig does).
                synchronized (map) {
                    for (Map.Entry<ClassLoader, Config> entry : map.entrySet()) {
                        // Simulate some work.
                        Thread.sleep(10);
                    }
                }
                // wait for release to finish
                releaseDone.await(2, TimeUnit.SECONDS);
            } catch (Exception e) {
                iterationException.set(e);
            }
        }, "Map-Iterator-Thread");
        iteratorThread.start();
        // Ensure the iterator thread has started and is inside the synchronized block.
        assertTrue(iterationStarted.await(1, TimeUnit.SECONDS), "Iterator thread did not start in time");
        // Now invoke releaseConfig while the other thread holds the lock.
        assertDoesNotThrow(() -> resolver.releaseConfig(configA), "releaseConfig must not throw even when another thread iterates the map");
        // allow iterator thread to finish
        releaseDone.countDown();
        // wait for thread termination
        iteratorThread.join(2000);
        // Verify that no ConcurrentModificationException (or any other) was captured.
        assertNull(iterationException.get(), () -> "Unexpected exception during concurrent iteration: " + iterationException.get());
        // Finally, ensure the config has indeed been removed.
        assertNull(resolver.getConfig(testClassLoader), "Config should be removed after concurrent release");
    }
}