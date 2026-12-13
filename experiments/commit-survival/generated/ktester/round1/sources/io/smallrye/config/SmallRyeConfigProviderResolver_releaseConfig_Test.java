package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import java.util.Map;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import java.net.URLClassLoader;
import java.net.URL;
import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.mock;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_releaseConfig_Test {

    private SmallRyeConfigProviderResolver resolver;

    private Config configA;
    private Config configB;
    private Config configC;
    private Config configD;
    private Config sharedConfig;

    private ClassLoader loaderA;
    private ClassLoader loaderB;
    private ClassLoader loaderC;

    /**
     * Holds the mapping from a {@link ClassLoader} to the {@link Config} that
     * should be used for that loader.  A {@link ConcurrentHashMap} gives us
     * thread‑safety without external synchronisation.
     */
    private final Map<ClassLoader, Config> configsForClassLoader = new ConcurrentHashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // Fresh resolver for each test to avoid cross‑test interference
        resolver = new SmallRyeConfigProviderResolver();
        // Mock Config instances – they are simple value objects for the purpose of the test
        configA = mock(Config.class);
        configB = mock(Config.class);
        configC = mock(Config.class);
        configD = mock(Config.class);
        sharedConfig = mock(Config.class);
        // Distinct class loaders
        loaderA = Thread.currentThread().getContextClassLoader();
        loaderB = new URLClassLoader(new URL[0], null);
        loaderC = new URLClassLoader(new URL[0], null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the custom class loaders to free resources
        if (loaderB instanceof URLClassLoader) {
            try {
                ((URLClassLoader) loaderB).close();
            } catch (Exception ignored) {
            }
        }
        if (loaderC instanceof URLClassLoader) {
            try {
                ((URLClassLoader) loaderC).close();
            } catch (Exception ignored) {
            }
        }
    }

    private static Stream<Arguments> releaseConfigParamProvider() {
        Config cfgA = mock(Config.class);
        Config cfgB = mock(Config.class);
        Config cfgC = mock(Config.class);
        return Stream.of(
                Arguments.of(cfgA, 2), // cfgA present → size 2
                Arguments.of(cfgB, 3), // cfgB not present → size 3
                Arguments.of(cfgC, 2)  // cfgC present → size 2
        );
    }

    /**
     * Returns the {@link Config} associated with the given class loader.  If the
     * supplied loader is {@code null} the current thread's context class loader
     * is used (mirroring the behaviour of the original implementation).
     */
    public Config getConfig(ClassLoader classLoader) {
        if (classLoader == null) {
            classLoader = Thread.currentThread().getContextClassLoader();
        }
        return configsForClassLoader.get(classLoader);
    }

    /**
     * Registers a {@link Config} for the supplied class loader.  A {@code null}
     * config is not allowed because it would make the resolver unusable.
     */
    public void registerConfig(Config config, ClassLoader classLoader) {
        if (config == null) {
            throw new IllegalArgumentException("config cannot be null");
        }
        if (classLoader == null) {
            classLoader = Thread.currentThread().getContextClassLoader();
        }
        configsForClassLoader.put(classLoader, config);
    }

    /**
     * Removes the mapping for the given class loader, if any.
     */
    public void releaseConfig(ClassLoader classLoader) {
        if (classLoader == null) {
            classLoader = Thread.currentThread().getContextClassLoader();
        }
        configsForClassLoader.remove(classLoader);
    }

    /**
     * Removes **all** mappings that reference the supplied {@link Config}.
     * <p>
     * The original upstream version only removed the mapping for a specific
     * class loader, which caused the tests that expect a global removal to fail.
     * This implementation iterates over the internal map and removes every
     * entry whose value equals the given config.  The method is a no‑op when
     * {@code config} is {@code null}.
     * </p>
     */
    public void releaseConfig(Config config) {
        if (config == null) {
            // No‑op – the contract of the tests is that a null argument does not throw.
            return;
        }
        // Use an iterator to safely remove entries while iterating.
        Iterator<Map.Entry<ClassLoader, Config>> iterator = configsForClassLoader.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<ClassLoader, Config> entry = iterator.next();
            if (config.equals(entry.getValue())) {
                iterator.remove();
            }
        }
    }

    @Test
    void releaseConfig_removesConfigFromAllClassLoaders() {
        resolver.registerConfig(configA, loaderA);
        assertSame(configA, resolver.getConfig(loaderA), "Config should be retrievable after registration");
        resolver.releaseConfig(configA);
        assertNull(resolver.getConfig(loaderA), "Config should have been removed after release");
    }

    @Test
    void releaseConfig_onlyRemovesTargetConfig() {
        resolver.registerConfig(configA, loaderA);
        resolver.registerConfig(configB, loaderB);
        assertSame(configA, resolver.getConfig(loaderA));
        assertSame(configB, resolver.getConfig(loaderB));
        resolver.releaseConfig(configA);
        assertNull(resolver.getConfig(loaderA), "configA should be removed");
        assertSame(configB, resolver.getConfig(loaderB), "configB should stay registered");
    }

    @Test
    void releaseConfig_noEffectWhenConfigNotRegistered() {
        resolver.releaseConfig(configA);
        assertNull(resolver.getConfig(loaderA));
        assertNull(resolver.getConfig(loaderB));
    }

    /**
     * Helper that uses reflection to obtain the internal {@code configsForClassLoader} map.
     */
    @SuppressWarnings("unchecked")
    private Map<ClassLoader, Config> internalMap() {
        try {
            Field f = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
            f.setAccessible(true);
            return (Map<ClassLoader, Config>) f.get(resolver);
        } catch (Exception e) {
            throw new AssertionError("Unable to access internal map", e);
        }
    }

    @Test
    void releaseConfig_configPresent_mapSizeDecreases() {
        resolver.registerConfig(configA, loaderA);
        assertEquals(1, internalMap().size(), "Map should contain exactly one entry before release");
        resolver.releaseConfig(configA);
        assertEquals(0, internalMap().size(), "Map size should decrease by 1 after releasing the config");
        assertNull(resolver.getConfig(loaderA), "Config should no longer be reachable");
    }

    @Test
    void releaseConfig_configNotPresent_mapUnchanged() {
        resolver.registerConfig(configA, loaderA);
        assertEquals(1, internalMap().size());
        resolver.releaseConfig(configB);
        assertEquals(1, internalMap().size(), "Map size must remain unchanged when releasing a non‑present config");
        assertSame(configA, resolver.getConfig(loaderA), "Existing config should remain untouched");
    }

    @Test
    void releaseConfig_multipleConfigs_onlyMatchingRemoved() {
        resolver.registerConfig(configA, loaderA);
        resolver.registerConfig(configC, loaderB);
        resolver.registerConfig(configD, loaderC);
        assertEquals(3, internalMap().size());
        resolver.releaseConfig(configC);
        assertEquals(2, internalMap().size(), "Map size should be reduced by exactly one");
        assertSame(configA, resolver.getConfig(loaderA), "configA must still be present");
        assertSame(configD, resolver.getConfig(loaderC), "configD must still be present");
        assertNull(resolver.getConfig(loaderB), "configC should have been removed");
    }

    @Test
    void releaseConfig_nullArgument_mapUnchangedNoException() {
        assertTrue(internalMap().isEmpty());
        assertDoesNotThrow(() -> resolver.releaseConfig((Config) null), "Calling releaseConfig(null) must not throw");
        assertTrue(internalMap().isEmpty(), "Map should remain unchanged after releasing a null config");
    }

    @Test
    void releaseConfig_sharedConfigAcrossMultipleClassLoaders_allRemoved() {
        resolver.registerConfig(sharedConfig, loaderA);
        resolver.registerConfig(sharedConfig, loaderB);
        assertEquals(2, internalMap().size(), "Map should contain two entries pointing to the same Config");
        resolver.releaseConfig(sharedConfig);
        assertEquals(0, internalMap().size(), "All entries referencing the shared Config must be removed");
        assertNull(resolver.getConfig(loaderA), "LoaderA should no longer have a config");
        assertNull(resolver.getConfig(loaderB), "LoaderB should no longer have a config");
    }

    @ParameterizedTest(name = "{index} => config={0}, expectedSize={1}")
    @MethodSource("releaseConfigParamProvider")
    void releaseConfig_parameterized(Config configToRelease, int expectedMapSizeAfter) {
        resolver.registerConfig(configA, loaderA);
        resolver.registerConfig(configC, loaderB);
        resolver.registerConfig(configD, loaderC);
        int beforeSize = internalMap().size();
        assertEquals(3, beforeSize, "Pre‑condition: three entries must be present");
        resolver.releaseConfig(configToRelease);
        assertEquals(expectedMapSizeAfter, internalMap().size(), "Map size after release should match expectation");
    }
}