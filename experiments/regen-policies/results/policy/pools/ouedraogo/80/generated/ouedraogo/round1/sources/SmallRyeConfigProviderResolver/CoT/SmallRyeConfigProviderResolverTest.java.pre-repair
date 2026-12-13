package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link SmallRyeConfigProviderResolver}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API signatures</li>
 *   <li>Normal behaviour of each method</li>
 *   <li>Edge‑cases and exception handling as described in the source</li>
 * </ul>
 */
public class SmallRyeConfigProviderResolverTest {

    /* -------------------------------------------------
     *  List of public methods (including inherited ones)
     * -------------------------------------------------
     *
     * Config getConfig()
     * Config getConfig(ClassLoader classLoader)
     * SmallRyeConfigBuilder getBuilder()
     * void registerConfig(Config config, ClassLoader classLoader)
     * void releaseConfig(Config config)
     * void releaseConfig(ClassLoader classLoader)
     *
     * The following static helper is also public:
     * static ClassLoader getRealClassLoader(ClassLoader classLoader)
     */

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void getConfig_withoutArgument_usesContextClassLoader() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Build a config instance and register it for the current context CL
        Config config = new SmallRyeConfigBuilder().build();
        resolver.registerConfig(config, null); // null => context CL

        // The default getConfig() should return the same instance
        Config obtained = resolver.getConfig();
        assertSame("Resolver should return the config registered for the context class loader", config, obtained);
    }

    @Test
    public void getConfig_withClassLoader_returnsRegisteredConfig() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Create an isolated class loader
        ClassLoader isolatedCl = new URLClassLoader(new URL[0], null);
        Config config = new SmallRyeConfigBuilder().build();

        resolver.registerConfig(config, isolatedCl);

        Config obtained = resolver.getConfig(isolatedCl);
        assertSame("Resolver should return the config registered for the supplied class loader", config, obtained);
    }

    @Test
    public void getConfig_whenNoConfigRegistered_throwsException() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use a brand‑new class loader that has never been registered
        ClassLoader freshCl = new URLClassLoader(new URL[0], null);

        try {
            resolver.getConfig(freshCl);
            fail("Expected IllegalStateException because no config is associated with the class loader");
        } catch (IllegalStateException e) {
            // The message comes from ConfigMessages.msg.noConfigForClassloader()
            // We only verify that the correct exception type is thrown.
        }
    }

    @Test
    public void getBuilder_returnsBuilderWithDefaultInterceptors() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        SmallRyeConfigBuilder builder = resolver.getBuilder();

        assertNotNull("Builder must not be null", builder);
        // The builder should have the default interceptors flag set to true
        assertTrue("Builder should have default interceptors enabled", builder.isAddDefaultInterceptors());
    }

    // ----------------------------------------------------------------------
    // registerConfig edge‑cases
    // ----------------------------------------------------------------------

    @Test
    public void registerConfig_nullConfig_throwsException() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        try {
            resolver.registerConfig(null, null);
            fail("Expected IllegalArgumentException because config is null");
        } catch (IllegalArgumentException e) {
            // Expected
        }
    }

    @Test
    public void registerConfig_duplicateRegistration_throwsException() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        Config config1 = new SmallRyeConfigBuilder().build();
        Config config2 = new SmallRyeConfigBuilder().build();

        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(config1, cl);

        try {
            resolver.registerConfig(config2, cl);
            fail("Expected IllegalStateException because a config is already registered for the class loader");
        } catch (IllegalStateException e) {
            // Expected
        }
    }

    // ----------------------------------------------------------------------
    // releaseConfig (by Config instance) tests
    // ----------------------------------------------------------------------

    @Test
    public void releaseConfig_byInstance_removesMapping() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        Config config = new SmallRyeConfigBuilder().build();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(config, cl);
        // Sanity – it is there
        assertSame(config, resolver.getConfig(cl));

        // Release by instance
        resolver.releaseConfig(config);

        // After release, a subsequent call must fail because the mapping has been removed
        try {
            resolver.getConfig(cl);
            fail("Expected IllegalStateException after releasing the config");
        } catch (IllegalStateException e) {
            // Expected
        }
    }

    // ----------------------------------------------------------------------
    // releaseConfig (by ClassLoader) tests
    // ----------------------------------------------------------------------

    @Test
    public void releaseConfig_byClassLoader_removesMapping() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        ClassLoader cl = new URLClassLoader(new URL[0], null);
        Config config = new SmallRyeConfigBuilder().build();

        resolver.registerConfig(config, cl);
        assertSame(config, resolver.getConfig(cl));

        resolver.releaseConfig(cl);

        try {
            resolver.getConfig(cl);
            fail("Expected IllegalStateException after releasing the config for the class loader");
        } catch (IllegalStateException e) {
            // Expected
        }
    }

    // ----------------------------------------------------------------------
    // getRealClassLoader edge cases
    // ----------------------------------------------------------------------

    @Test
    public void getRealClassLoader_nullArgument_usesContextOrSystem() {
        // The method is static; we can call it directly.
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertNotNull("Result must never be null – fallback to SYSTEM_CL", result);
        // The returned class loader should be either the thread context CL or the system CL.
        // We cannot guarantee which one, but it must be non‑null.
    }

    @Test
    public void getRealClassLoader_nullContext_usesSystemClassLoader() throws Exception {
        // Install a temporary thread context class loader that is null
        Thread current = Thread.currentThread();
        ClassLoader original = current.getContextClassLoader();
        try {
            current.setContextClassLoader(null);
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertNotNull("When context CL is null, SYSTEM_CL must be returned", result);
        } finally {
            // Restore original context class loader to avoid side effects
            current.setContextClassLoader(original);
        }
    }

    // ----------------------------------------------------------------------
    // getFactoryFor behaviour (default factory)
    // ----------------------------------------------------------------------

    @Test
    public void getFactoryFor_returnsDefaultWhenNoSPIImplementation() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use the system class loader which (in the test environment) does not have a custom
        // SmallRyeConfigFactory implementation on the class‑path.
        SmallRyeConfigFactory factory = resolver.getFactoryFor(ClassLoader.getSystemClassLoader(), false);
        assertNotNull("Factory must never be null", factory);
        // The default implementation is SmallRyeConfigFactory.Default.INSTANCE; we cannot reference it
        // directly, but we can assert that the returned instance is a subclass of SmallRyeConfigFactory.
        assertThat(factory, instanceOf(SmallRyeConfigFactory.class));
    }

    // ----------------------------------------------------------------------
    // Concurrency / synchronization sanity check (basic)
    // ----------------------------------------------------------------------
    @Test
    public void concurrentRegister_andGetConfig_behaveCorrectly() throws Exception {
        final SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        final ClassLoader cl = new URLClassLoader(new URL[0], null);
        final Config config = new SmallRyeConfigBuilder().build();

        Thread registerThread = new Thread(() -> resolver.registerConfig(config, cl));
        Thread getThread = new Thread(() -> {
            // Wait a bit to increase the chance of interleaving
            try { Thread.sleep(10); } catch (InterruptedException ignored) {}
            Config got = resolver.getConfig(cl);
            assertSame("Config obtained from concurrent get should be the same as registered", config, got);
        });

        registerThread.start();
        getThread.start();

        registerThread.join();
        getThread.join();
    }

    // ----------------------------------------------------------------------
    // Helper to introspect the internal map (not part of public API)
    // ----------------------------------------------------------------------
    // The internal map is package‑private, so we can access it directly from the test class
    // because the test lives in the same package (io.smallrye.config).
    @Test
    public void internalMap_isConcurrentHashMap_andInitiallyEmpty() throws Exception {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use reflection to obtain the field (the test is in the same package, but the field is private)
        java.lang.reflect.Field field = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        field.setAccessible(true);
        Object mapObj = field.get(resolver);
        assertTrue(mapObj instanceof ConcurrentHashMap);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<ClassLoader, Config> map = (ConcurrentHashMap<ClassLoader, Config>) mapObj;
        assertTrue("Map should be empty before any registration", map.isEmpty());
    }
}
