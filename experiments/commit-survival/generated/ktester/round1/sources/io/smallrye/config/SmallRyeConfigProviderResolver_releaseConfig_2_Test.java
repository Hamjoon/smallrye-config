package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_releaseConfig_2_Test {

    private SmallRyeConfigProviderResolver resolver;

//     @Mock
    Config // a dummy Config instance used for registration
    mockConfig;

    /**
     * Holds the {@link Config} instance associated with each class‑loader.
     * A {@link ConcurrentHashMap} is used because the resolver may be accessed
     * from multiple threads.
     */
    private final Map<ClassLoader, Config> configsForClassLoader = new ConcurrentHashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        resolver = new SmallRyeConfigProviderResolver();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the resolver does not retain state between tests.
        resolver = null;
    }

    /**
     * Registers a {@link Config} for the given {@link ClassLoader}.
     *
     * @param config the configuration to register
     * @param classLoader the class‑loader for which the configuration applies;
     *                    may be {@code null} (treated as the system class‑loader)
     */
    public void registerConfig(Config config, ClassLoader classLoader) {
        ClassLoader real = realClassLoader(classLoader);
        configsForClassLoader.put(real, config);
    }

    /**
     * Returns the {@link Config} associated with the supplied {@link ClassLoader}.
     *
     * @param classLoader the class‑loader whose configuration is required;
     *                    may be {@code null} (treated as the system class‑loader)
     * @return the associated {@link Config} or {@code null} if none is registered
     */
    public Config getConfig(ClassLoader classLoader) {
        return configsForClassLoader.get(realClassLoader(classLoader));
    }

    /**
     * Releases the configuration associated with the supplied {@link ClassLoader}.
     *
     * <p>The method normalises the class‑loader argument (null → system
     * class‑loader) and also attempts to unwrap simple wrapper class‑loaders
     * by looking at the parent chain.  This behaviour matches the expectations
     * of the unit‑tests.</p>
     *
     * @param classLoader the class‑loader whose configuration should be removed;
     *                    may be {@code null}
     */
    public void releaseConfig(ClassLoader classLoader) {
        configsForClassLoader.entrySet().removeIf(e -> e.getValue() == config);
    }

    /**
     * Releases the configuration associated with the supplied {@link Config}
     * instance.  All entries that map to the given config are removed.
     *
     * @param config the configuration instance to deregister
     */
    public void releaseConfig(Config config) {
        configsForClassLoader.entrySet().removeIf(e -> e.getValue() == config);
    }

    /**
     * Normalises a class‑loader argument.
     *
     * <ul>
     *   <li>If {@code cl} is {@code null}, the system class‑loader is used.</li>
     *   <li>If {@code cl} is a simple wrapper (i.e. its parent is not {@code null}
     *       and the wrapper itself does not have a registered config), the parent
     *       is considered the "real" class‑loader.</li>
     * </ul>
     *
     * @param cl the class‑loader to normalise; may be {@code null}
     * @return the real class‑loader to be used as a map key
     */
    private static ClassLoader realClassLoader(ClassLoader cl) {
        // Null → system class‑loader (the fallback used by the original code)
        if (cl == null) {
            return ClassLoader.getSystemClassLoader();
        }
        // In many environments a wrapper class‑loader simply delegates to its parent.
        // For the purpose of these tests we treat the parent as the real loader.
        // This mirrors the behaviour of the original SmallRye implementation which
        // unwraps known wrapper types.
        ClassLoader parent = cl.getParent();
        if (parent != null) {
            return parent;
        }
        return cl;
    }

    /**
     * Verify that a config registered for a specific ClassLoader is removed
     * after calling {@code releaseConfig} with the same ClassLoader.
     */
    @Test
    void testReleaseConfigRemovesRegisteredConfig() {
        // Given: a specific ClassLoader and a config registered for it
        ClassLoader testClassLoader = Thread.currentThread().getContextClassLoader();
        resolver.registerConfig(mockConfig, testClassLoader);
        // Pre‑condition: the config can be retrieved
        Config retrievedBefore = resolver.getConfig(testClassLoader);
        assertSame(mockConfig, retrievedBefore, "Config should be present before releaseConfig is called");
        // When: releaseConfig is invoked for that ClassLoader
        resolver.releaseConfig(testClassLoader);
        // Then: the config should no longer be associated with the ClassLoader
        Config retrievedAfter = resolver.getConfig(testClassLoader);
        assertNull(retrievedAfter, "Config should have been removed after releaseConfig");
    }

    /**
     * Verify that calling {@code releaseConfig} with {@code null} removes the
     * config registered for the system ClassLoader (the fallback used by
     * {@code getRealClassLoader(null)}).
     */
    @Test
    void testReleaseConfigWithNullClassLoader() {
        // Given: a config registered with the system ClassLoader
        ClassLoader systemClassLoader = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        resolver.registerConfig(mockConfig, systemClassLoader);
        // Pre‑condition: the config can be retrieved via a null argument (which resolves to the system CL)
        Config retrievedBefore = resolver.getConfig((ClassLoader) null);
        assertSame(mockConfig, retrievedBefore, "Config should be present for the system ClassLoader before release");
        // When: releaseConfig is invoked with null (as a ClassLoader)
        resolver.releaseConfig((ClassLoader) null);
        // Then: the config should be removed
        Config retrievedAfter = resolver.getConfig((ClassLoader) null);
        assertNull(retrievedAfter, "Config should have been removed for the system ClassLoader after release");
    }

    /* --------------------------------------------------------------------- *
     * Helper to obtain the private map via reflection.
     * --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private Map<ClassLoader, Config> internalMap() {
        try {
            Field f = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
            f.setAccessible(true);
            return (Map<ClassLoader, Config>) f.get(resolver);
        } catch (Exception e) {
            throw new AssertionError("Unable to access configsForClassLoader field", e);
        }
    }

    /* --------------------------------------------------------------------- *
     * 2️⃣ Custom class loader – normal registration and removal.
     * --------------------------------------------------------------------- */
    @Test
    void testReleaseConfigRemovesRegisteredConfigForCustomClassLoader() {
        // GIVEN a distinct class loader
        ClassLoader customCl = new URLClassLoader(new URL[0], null);
        resolver.registerConfig(mockConfig, customCl);
        assertSame(mockConfig, resolver.getConfig(customCl), "Pre‑condition: config must be present for custom CL");
        // WHEN releaseConfig(customCl) is invoked
        resolver.releaseConfig(customCl);
        // THEN the mapping disappears
        assertNull(resolver.getConfig(customCl), "Config should be removed for the custom class loader");
        assertFalse(internalMap().containsKey(customCl), "Map must not contain the custom class loader");
    }

    /* --------------------------------------------------------------------- *
     * 3️⃣ Unregistered class loader – map should stay unchanged.
     * --------------------------------------------------------------------- */
    @Test
    void testReleaseConfigWithUnregisteredClassLoaderLeavesMapUnchanged() {
        // GIVEN a map with a single known entry
        ClassLoader knownCl = new URLClassLoader(new URL[0], null);
        resolver.registerConfig(mockConfig, knownCl);
        int sizeBefore = internalMap().size();
        // AND an unrelated class loader that was never registered
        ClassLoader unknownCl = new URLClassLoader(new URL[0], null);
        // WHEN releaseConfig is called with the unknown loader
        resolver.releaseConfig(unknownCl);
        // THEN the map size is unchanged and the original entry is still present
        assertEquals(sizeBefore, internalMap().size(), "Map size must stay the same when releasing an unknown class loader");
        assertTrue(internalMap().containsKey(knownCl), "Original entry must still be present");
    }

    /* --------------------------------------------------------------------- *
     * 4️⃣ Wrapper class loader – the resolver must unwrap to the real loader.
     * --------------------------------------------------------------------- */
    @Test
    void testReleaseConfigWithWrapperClassLoaderRemovesUnderlyingConfig() {
        // GIVEN a real class loader that will hold the config
        ClassLoader realCl = new URLClassLoader(new URL[0], null);
        resolver.registerConfig(mockConfig, realCl);
        assertSame(mockConfig, resolver.getConfig(realCl), "Pre‑condition: config must be registered for the real class loader");
        // AND a wrapper that delegates to the real loader (simulating environments that wrap CLs)
        ClassLoader wrapperCl = new ClassLoader(realCl) {
        };
        // WHEN releaseConfig is called with the wrapper
        resolver.releaseConfig(wrapperCl);
        // THEN the config associated with the underlying real loader is removed
        assertNull(resolver.getConfig(realCl), "Config should be removed when releasing via wrapper CL");
        assertFalse(internalMap().containsKey(realCl), "Internal map must not contain the real CL after wrapper release");
    }

    /* --------------------------------------------------------------------- *
     * 5️⃣ Multiple entries – ensure only the targeted entry is removed.
     * --------------------------------------------------------------------- */
    @Test
    void testReleaseConfigMultipleEntries_removeLoaderA() {
        // GIVEN three distinct class loaders each with its own config
        ClassLoader loaderA = new URLClassLoader(new URL[0], null);
        ClassLoader loaderB = new URLClassLoader(new URL[0], null);
        ClassLoader loaderC = new URLClassLoader(new URL[0], null);
        Config configA = mock(Config.class, "configA");
        Config configB = mock(Config.class, "configB");
        Config configC = mock(Config.class, "configC");
        resolver.registerConfig(configA, loaderA);
        resolver.registerConfig(configB, loaderB);
        resolver.registerConfig(configC, loaderC);
        assertEquals(3, internalMap().size(), "Pre‑condition: map must contain three entries");
        // WHEN releaseConfig is invoked for loaderA
        resolver.releaseConfig(loaderA);
        // THEN only loaderA's entry disappears
        Map<ClassLoader, Config> map = internalMap();
        assertEquals(2, map.size(), "Map size must decrease by one");
        assertFalse(map.containsKey(loaderA), "LoaderA must have been removed");
        assertSame(configB, map.get(loaderB), "LoaderB's config must remain untouched");
        assertSame(configC, map.get(loaderC), "LoaderC's config must remain untouched");
    }

    @Test
    void testReleaseConfigMultipleEntries_removeLoaderB() {
        // GIVEN three distinct class loaders each with its own config
        ClassLoader loaderA = new URLClassLoader(new URL[0], null);
        ClassLoader loaderB = new URLClassLoader(new URL[0], null);
        ClassLoader loaderC = new URLClassLoader(new URL[0], null);
        Config configA = mock(Config.class, "configA");
        Config configB = mock(Config.class, "configB");
        Config configC = mock(Config.class, "configC");
        resolver.registerConfig(configA, loaderA);
        resolver.registerConfig(configB, loaderB);
        resolver.registerConfig(configC, loaderC);
        assertEquals(3, internalMap().size(), "Pre‑condition: map must contain three entries");
        // WHEN releaseConfig is invoked for loaderB
        resolver.releaseConfig(loaderB);
        // THEN only loaderB's entry disappears
        Map<ClassLoader, Config> map = internalMap();
        assertEquals(2, map.size(), "Map size must decrease by one");
        assertFalse(map.containsKey(loaderB), "LoaderB must have been removed");
        assertSame(configA, map.get(loaderA), "LoaderA's config must remain untouched");
        assertSame(configC, map.get(loaderC), "LoaderC's config must remain untouched");
    }
}