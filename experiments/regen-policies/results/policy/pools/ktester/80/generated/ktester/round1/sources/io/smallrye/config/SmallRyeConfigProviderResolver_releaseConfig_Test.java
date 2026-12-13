package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.concurrent.*;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_releaseConfig_Test {

    private SmallRyeConfigProviderResolver resolver;

    private ClassLoader classLoader;

    @Mock
    private Config configA;

    @Mock
    private Config configB;

    /**
     * Simple {@link Config} implementation used for tests that need a concrete instance.
     */
//     private static class ConfigStub implements Config {

        private final String name;

        ConfigStub(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "ConfigStub{" + name + '}';
        }

        // ----------------------------------------------------------------------
        // Minimal required implementation of Config – the tests only need the
        // object identity, so all other methods can return defaults / null.
        // ----------------------------------------------------------------------
        @Override
        public <T> T getValue(String propertyName, Class<T> propertyType) {
            return null;
        }

        @Override
        public <T> Optional<T> getOptionalValue(String propertyName, Class<T> propertyType) {
            return Optional.empty();
        }

        @Override
        public <T> List<T> getValues(String propertyName, Class<T> propertyType) {
            return Collections.emptyList();
        }

        @Override
        public ConfigValue getConfigValue(String propertyName) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }

        @Override
        public <T> Optional<Converter<T>> getConverter(Class<T> forClass) {
            return Optional.empty();
        }

        @Override
        public <T> T unwrap(Class<T> type) {
            return null;
        }
    }

    /**
     * Config implementation where {@code equals()} is based on a logical value,
     * but the instance identity is different. Used to verify that {@code releaseConfig}
     * relies on reference equality.
     */
//     private static class ConfigEqualsStub implements Config {

        private final String value;

        ConfigEqualsStub(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ConfigEqualsStub))
                return false;
            ConfigEqualsStub that = (ConfigEqualsStub) o;
            return value.equals(that.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "ConfigEqualsStub{" + value + '}';
        }

        // Minimal Config implementation (same as ConfigStub)
        @Override
        public <T> T getValue(String propertyName, Class<T> propertyType) {
            return null;
        }

        @Override
        public <T> Optional<T> getOptionalValue(String propertyName, Class<T> propertyType) {
            return Optional.empty();
        }

        @Override
        public <T> List<T> getValues(String propertyName, Class<T> propertyType) {
            return Collections.emptyList();
        }

        @Override
        public ConfigValue getConfigValue(String propertyName) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }

        @Override
        public <T> Optional<Converter<T>> getConverter(Class<T> forClass) {
            return Optional.empty();
        }

        @Override
        public <T> T unwrap(Class<T> type) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        resolver = new SmallRyeConfigProviderResolver();
        classLoader = Thread.currentThread().getContextClassLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the resolver is cleared between tests
        // (release all configs that might have been registered)
        resolver.releaseConfig(classLoader);
    }

    @Test
    void releaseConfig_shouldRemoveRegisteredConfig() {
        // given: a config registered for the current class loader
        resolver.registerConfig(configA, classLoader);
        assertSame(configA, resolver.getConfig(classLoader), "Config should be retrievable after registration");
        // when: the config is released via releaseConfig(Config)
        resolver.releaseConfig(configA);
        // then: the config is no longer associated with the class loader
        assertNull(resolver.getConfig(classLoader), "Config should be removed after releaseConfig is called");
    }

    @Test
    void releaseConfig_shouldOnlyRemoveTargetConfig_andLeaveOthersIntact() {
        // given: two different configs registered for the same class loader
        resolver.registerConfig(configA, classLoader);
        resolver.registerConfig(configB, classLoader);
        assertSame(configB, resolver.getConfig(classLoader), "The most recently registered config should be returned");
        // when: only configA is released
        resolver.releaseConfig(configA);
        // then: configB should still be present
        assertSame(configB, resolver.getConfig(classLoader), "Releasing a different config must not affect the remaining config");
    }

    @Test
    void releaseConfig_whenConfigNotRegistered_shouldNotThrowOrAffectExisting() {
        // given: a config that has never been registered
        // (nothing to register)
        // when: releaseConfig is called with an unknown config
        assertDoesNotThrow(() -> resolver.releaseConfig(configA), "Calling releaseConfig with an unknown config should not throw");
        // then: the internal map should still be empty
        assertNull(resolver.getConfig(classLoader), "No config should be present for the class loader");
    }

    /**
     * Register the same Config instance under two different class loaders and verify that
     * {@code releaseConfig(Config)} removes it from *both* entries.
     */
    @Test
    void releaseConfig_shouldRemoveConfigFromAllClassLoaders() throws Exception {
        // System class loader (already available)
        ClassLoader systemCl = ClassLoader.getSystemClassLoader();
        // A custom class loader – using URLClassLoader with an empty URL array
        ClassLoader customCl = new URLClassLoader(new URL[0], null);
        // Register the same mock config under both class loaders
        resolver.registerConfig(configA, systemCl);
        resolver.registerConfig(configA, customCl);
        // sanity checks
        assertSame(configA, resolver.getConfig(systemCl));
        assertSame(configA, resolver.getConfig(customCl));
        // Release the config
        resolver.releaseConfig(configA);
        // Both lookups must now return null
        assertNull(resolver.getConfig(systemCl));
        assertNull(resolver.getConfig(customCl));
        // Verify the internal map is empty
        Map<?, ?> map = getInternalMap();
        assertTrue(map.isEmpty(), "Internal map should be empty after removal from all class loaders");
    }

    /**
     * Passing {@code null} must be a no‑op and must not throw an exception.
     */
    @Test
    void releaseConfig_withNullArgument_isNoOp() throws Exception {
        // Populate the map with a config to ensure the map is not empty
        resolver.registerConfig(configA, classLoader);
        Map<?, ?> mapBefore = getInternalMap();
        int sizeBefore = mapBefore.size();
        // Call releaseConfig with null – should not throw
        assertDoesNotThrow(() -> resolver.releaseConfig((Config) null));
        // The map must stay unchanged
        Map<?, ?> mapAfter = getInternalMap();
        assertEquals(sizeBefore, mapAfter.size(), "Map size must stay the same when releasing a null config");
        assertTrue(mapAfter.containsValue(configA), "Existing config must remain when null is released");
    }

    /**
     * Verify that only the entry whose value equals the supplied Config instance is removed.
     * Other entries with different Config objects must stay untouched.
     */
    @Test
    void releaseConfig_removesOnlyTargetEntry() throws Exception {
        // Three distinct class loaders
        ClassLoader cl1 = classLoader;
        ClassLoader cl2 = new URLClassLoader(new URL[0], null);
        ClassLoader cl3 = new URLClassLoader(new URL[0], null);
        // Three distinct config mocks
        Config config1 = configA;
        Config config2 = configB;
        Config config3 = new ConfigStub("C3");
        // Register each config under a different class loader
        resolver.registerConfig(config1, cl1);
        resolver.registerConfig(config2, cl2);
        resolver.registerConfig(config3, cl3);
        // Release config2 only
        resolver.releaseConfig(config2);
        // Verify remaining entries
        assertSame(config1, resolver.getConfig(cl1));
        assertSame(config3, resolver.getConfig(cl3));
        assertNull(resolver.getConfig(cl2), "Config2 should have been removed");
        // Internal map size must be 2
        Map<?, ?> map = getInternalMap();
        assertEquals(2, map.size(), "Map should contain exactly two remaining entries");
    }

    /**
     * The implementation uses reference equality (==). This test registers two distinct
     * Config instances that are {@code equals()} to each other and ensures that releasing
     * one does not affect the other.
     */
    @Test
    void releaseConfig_usesReferenceEquality_notEquals() throws Exception {
        // Two different Config objects that are equal by value
        Config equalA = new ConfigEqualsStub("same");
        Config equalB = new ConfigEqualsStub("same");
        // Register each under a different class loader
        ClassLoader clA = classLoader;
        ClassLoader clB = new URLClassLoader(new URL[0], null);
        resolver.registerConfig(equalA, clA);
        resolver.registerConfig(equalB, clB);
        // Release only equalA
        resolver.releaseConfig(equalA);
        // equalB must still be present
        assertSame(equalB, resolver.getConfig(clB), "Equal‑by‑value instance must stay because removal uses reference equality");
        assertNull(resolver.getConfig(clA), "Released instance should be gone");
        // Map size must be 1
        Map<?, ?> map = getInternalMap();
        assertEquals(1, map.size(), "Only one entry should remain");
    }

    /**
     * Releasing the same Config twice must be safe and idempotent.
     */
    @Test
    void releaseConfig_idempotentSecondCallIsNoOp() throws Exception {
        resolver.registerConfig(configA, classLoader);
        // first removal
        resolver.releaseConfig(configA);
        // second call – should not throw and map stays empty
        assertDoesNotThrow(() -> resolver.releaseConfig(configA));
        assertNull(resolver.getConfig(classLoader));
        Map<?, ?> map = getInternalMap();
        assertTrue(map.isEmpty(), "Map should remain empty after idempotent release");
    }

    /**
     * After a Config is released, the associated ClassLoader key must also disappear from the map.
     */
    @Test
    void releaseConfig_keyIsRemovedWhenValueIsReleased() throws Exception {
        // Custom class loader
        ClassLoader customCl = new URLClassLoader(new URL[0], null);
        resolver.registerConfig(configA, customCl);
        assertSame(configA, resolver.getConfig(customCl));
        // Release the config
        resolver.releaseConfig(configA);
        // Verify the key is gone
        Map<?, ?> map = getInternalMap();
        assertFalse(map.containsKey(customCl), "ClassLoader key should be removed after its Config is released");
    }

    /**
     * When the internal map is empty, calling {@code releaseConfig} must be a harmless no‑op.
     */
    @Test
    void releaseConfig_onEmptyMapDoesNothing() throws Exception {
        // Ensure map is empty
        Map<?, ?> mapBefore = getInternalMap();
        assertTrue(mapBefore.isEmpty(), "Pre‑condition: map must be empty");
        // Call releaseConfig with an arbitrary config
        assertDoesNotThrow(() -> resolver.releaseConfig(configA));
        // Map must still be empty
        Map<?, ?> mapAfter = getInternalMap();
        assertTrue(mapAfter.isEmpty(), "Map must stay empty after releaseConfig on empty map");
    }

    /**
     * Concurrent invocations of {@code releaseConfig} must not cause
     * {@link ConcurrentModificationException} or other race conditions.
     */
    @Test
    void releaseConfig_concurrentCallsAreThreadSafe() throws Exception {
        // Register once
        resolver.registerConfig(configA, classLoader);
        assertSame(configA, resolver.getConfig(classLoader));
        // Prepare two threads that both call releaseConfig
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        Callable<Void> task = () -> {
            startLatch.await();
            resolver.releaseConfig(configA);
            return null;
        };
        Future<Void> f1 = executor.submit(task);
        Future<Void> f2 = executor.submit(task);
        // Release both threads at the same time
        startLatch.countDown();
        // Wait for both to finish and ensure no exception propagated
        f1.get(5, TimeUnit.SECONDS);
        f2.get(5, TimeUnit.SECONDS);
        executor.shutdownNow();
        // After both calls the map must be empty and no exception should have been thrown
        assertNull(resolver.getConfig(classLoader), "Config must be removed after concurrent releases");
        Map<?, ?> map = getInternalMap();
        assertTrue(map.isEmpty(), "Internal map should be empty after concurrent releases");
    }

    /**
     * Retrieves the private {@code configsForClassLoader} map via reflection.
     *
     * @return the internal map (never {@code null})
     * @throws RuntimeException if reflection fails
     */
    @SuppressWarnings("unchecked")
    private Map<?, ?> getInternalMap() {
        try {
            Field field = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
            field.setAccessible(true);
            return (Map<?, ?>) field.get(resolver);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access internal map", e);
        }
    }
}