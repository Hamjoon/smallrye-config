package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import java.net.URL;
import java.net.URLClassLoader;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_releaseConfig_Test {

    private SmallRyeConfigProviderResolver resolver;

    private Config configA;

    private Config configB;

    private ClassLoader loaderA;

    private ClassLoader loaderB;

    private Config configC;

    private Config configD;

    private Config sharedConfig;

    private ClassLoader loaderC;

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

    private static Stream<org.junit.jupiter.params.provider.Arguments> releaseConfigParamProvider() {
        // configA present -> size 2, configB not present -> size 3, configC present -> size 2
        return Stream.of(// unknown config, unchanged
        org.junit.jupiter.params.provider.Arguments.of(mock(Config.class), 3), org.junit.jupiter.params.provider.Arguments.of(mock(Config.class), 3));
    }

    @Test
    void releaseConfig_removesConfigFromAllClassLoaders() {
        // GIVEN – a config registered for a specific class loader
        resolver.registerConfig(configA, loaderA);
        assertSame(configA, resolver.getConfig(loaderA), "Config should be retrievable after registration");
        // WHEN – the config is released
        resolver.releaseConfig(configA);
        // THEN – it is no longer associated with any class loader
        assertNull(resolver.getConfig(loaderA), "Config should have been removed after release");
    }

    @Test
    void releaseConfig_onlyRemovesTargetConfig() {
        // GIVEN – two configs registered under different class loaders
        resolver.registerConfig(configA, loaderA);
        resolver.registerConfig(configB, loaderB);
        assertSame(configA, resolver.getConfig(loaderA));
        assertSame(configB, resolver.getConfig(loaderB));
        // WHEN – only configA is released
        resolver.releaseConfig(configA);
        // THEN – configA is gone but configB remains untouched
        assertNull(resolver.getConfig(loaderA), "configA should be removed");
        assertSame(configB, resolver.getConfig(loaderB), "configB should stay registered");
    }

    @Test
    void releaseConfig_noEffectWhenConfigNotRegistered() {
        // GIVEN – a config that has never been registered
        // (no registration performed)
        // WHEN – release is called
        // should be a no‑op, not throw
        resolver.releaseConfig(configA);
        // THEN – the resolver remains empty for any class loader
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
        // GIVEN – a single entry mapping any ClassLoader to configA
        resolver.registerConfig(configA, loaderA);
        assertEquals(1, internalMap().size(), "Map should contain exactly one entry before release");
        // WHEN – releaseConfig is called with the present config
        resolver.releaseConfig(configA);
        // THEN – the entry is removed and map size is zero
        assertEquals(0, internalMap().size(), "Map size should decrease by 1 after releasing the config");
        assertNull(resolver.getConfig(loaderA), "Config should no longer be reachable");
    }

    @Test
    void releaseConfig_configNotPresent_mapUnchanged() {
        // GIVEN – map contains configA only
        resolver.registerConfig(configA, loaderA);
        assertEquals(1, internalMap().size());
        // WHEN – releaseConfig is called with a different config (configB)
        resolver.releaseConfig(configB);
        // THEN – map stays unchanged, no exception thrown
        assertEquals(1, internalMap().size(), "Map size must remain unchanged when releasing a non‑present config");
        assertSame(configA, resolver.getConfig(loaderA), "Existing config should remain untouched");
    }

    @Test
    void releaseConfig_multipleConfigs_onlyMatchingRemoved() {
        // GIVEN – three distinct configs across three loaders
        resolver.registerConfig(configA, loaderA);
        resolver.registerConfig(configC, loaderB);
        resolver.registerConfig(configD, loaderC);
        assertEquals(3, internalMap().size());
        // WHEN – releaseConfig is called for configC (middle entry)
        resolver.releaseConfig(configC);
        // THEN – only configC is removed; others stay
        assertEquals(2, internalMap().size(), "Map size should be reduced by exactly one");
        assertSame(configA, resolver.getConfig(loaderA), "configA must still be present");
        assertSame(configD, resolver.getConfig(loaderC), "configD must still be present");
        assertNull(resolver.getConfig(loaderB), "configC should have been removed");
    }

    @Test
    void releaseConfig_nullArgument_mapUnchangedNoException() {
        // GIVEN – map is empty (no registrations)
        assertTrue(internalMap().isEmpty());
        // WHEN – releaseConfig is invoked with null
        assertDoesNotThrow(() -> resolver.releaseConfig((Config) null), "Calling releaseConfig(null) must not throw");
        // THEN – map stays empty
        assertTrue(internalMap().isEmpty(), "Map should remain unchanged after releasing a null config");
    }

    @Test
    void releaseConfig_sharedConfigAcrossMultipleClassLoaders_allRemoved() {
        // GIVEN – the same Config instance registered under two different loaders
        resolver.registerConfig(sharedConfig, loaderA);
        resolver.registerConfig(sharedConfig, loaderB);
        assertEquals(2, internalMap().size(), "Map should contain two entries pointing to the same Config");
        // WHEN – releaseConfig is called with the shared Config
        resolver.releaseConfig(sharedConfig);
        // THEN – both mappings are removed; map becomes empty
        assertEquals(0, internalMap().size(), "All entries referencing the shared Config must be removed");
        assertNull(resolver.getConfig(loaderA), "LoaderA should no longer have a config");
        assertNull(resolver.getConfig(loaderB), "LoaderB should no longer have a config");
    }

    @ParameterizedTest(name = "{index} => config={0}, expectedSize={1}")
    @MethodSource("releaseConfigParamProvider")
    void releaseConfig_parameterized(Config configToRelease, int expectedMapSizeAfter) {
        // Setup: register three configs (A, C, D) – only configC will be targeted in one case
        resolver.registerConfig(configA, loaderA);
        resolver.registerConfig(configC, loaderB);
        resolver.registerConfig(configD, loaderC);
        int beforeSize = internalMap().size();
        assertEquals(3, beforeSize, "Pre‑condition: three entries must be present");
        // Act
        resolver.releaseConfig(configToRelease);
        // Assert
        assertEquals(expectedMapSizeAfter, internalMap().size(), "Map size after release should match expectation");
    }
}
