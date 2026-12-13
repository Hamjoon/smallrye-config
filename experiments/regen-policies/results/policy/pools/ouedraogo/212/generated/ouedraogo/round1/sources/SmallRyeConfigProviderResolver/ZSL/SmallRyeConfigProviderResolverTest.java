package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.eclipse.microprofile.config.Config;
import org.junit.Test;

/**
 * Unit tests for {@link SmallRyeConfigProviderResolver}.
 *
 * <p>The tests focus on the public contract of the class and verify the
 * internal bookkeeping (the {@code configsForClassLoader} map) via reflection.
 * No external services or configuration sources are required.</p>
 */
public class SmallRyeConfigProviderResolverTest {

    /**
     * A minimal {@link Config} implementation used only for identity checks.
     * All methods throw {@link UnsupportedOperationException} because the
     * tests never invoke any Config API – they merely store and retrieve the
     * instance.
     */
    private static final class DummyConfig implements Config {
        @Override public <T> T getValue(String name, Class<T> type) { throw new UnsupportedOperationException(); }
        @Override public <T> T getOptionalValue(String name, Class<T> type) { throw new UnsupportedOperationException(); }
        @Override public <T> java.util.Optional<T> getOptionalValue(String name, java.lang.Class<T> type) { throw new UnsupportedOperationException(); }
        @Override public <T> java.util.Optional<T> getOptionalValue(String name, java.lang.reflect.Type type) { throw new UnsupportedOperationException(); }
        @Override public <T> T getValue(String name, java.lang.reflect.Type type) { throw new UnsupportedOperationException(); }
        @Override public java.util.Set<String> getPropertyNames() { throw new UnsupportedOperationException(); }
    }

    /**
     * Helper to obtain the internal {@code configsForClassLoader} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<ClassLoader, Config> getInternalMap(SmallRyeConfigProviderResolver resolver) throws Exception {
        Field f = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        f.setAccessible(true);
        return (Map<ClassLoader, Config>) f.get(resolver);
    }

    @Test
    public void testGetRealClassLoader_nullContextAndNullSystem() throws Exception {
        // Save original context class loader and restore it afterwards
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            // Force a null context class loader
            Thread.currentThread().setContextClassLoader(null);
            // The method should fall back to SYSTEM_CL
            ClassLoader real = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertNotNull("Real class loader must never be null", real);
            assertSame("When both context and system are null we must receive the cached SYSTEM_CL",
                    SmallRyeConfigProviderResolver.SYSTEM_CL, real);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    @Test
    public void testRegisterAndGetConfig_usingDefaultClassLoader() throws Exception {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        DummyConfig config = new DummyConfig();

        // Register the config for the current thread context class loader (null argument)
        resolver.registerConfig(config, null);

        // getConfig() should return the same instance
        Config retrieved = resolver.getConfig();
        assertSame("The retrieved config must be the one that was registered", config, retrieved);

        // Verify internal map contains exactly one entry
        Map<ClassLoader, Config> map = getInternalMap(resolver);
        assertThat(map, aMapWithSize(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRegisterConfig_nullConfigThrows() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        resolver.registerConfig(null, null); // should throw ConfigMessages.msg.configIsNull()
    }

    @Test(expected = IllegalStateException.class)
    public void testRegisterConfig_alreadyRegisteredThrows() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        DummyConfig first = new DummyConfig();
        DummyConfig second = new DummyConfig();

        resolver.registerConfig(first, null);
        // Attempt to register a second config for the same (real) class loader
        resolver.registerConfig(second, null);
    }

    @Test
    public void testReleaseConfig_byInstanceRemovesEntry() throws Exception {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        DummyConfig config = new DummyConfig();

        // Register under the default class loader
        resolver.registerConfig(config, null);
        Map<ClassLoader, Config> map = getInternalMap(resolver);
        assertThat(map, aMapWithSize(1));

        // Release by instance
        resolver.releaseConfig(config);
        assertThat("Map must be empty after releasing the config instance", map, aMapWithSize(0));
    }

    @Test
    public void testReleaseConfig_byClassLoaderRemovesEntry() throws Exception {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        DummyConfig config = new DummyConfig();

        // Use a dedicated class loader to avoid interference with other tests
        ClassLoader customCL = new ClassLoader(null) { };
        resolver.registerConfig(config, customCL);

        Map<ClassLoader, Config> map = getInternalMap(resolver);
        assertThat(map, aMapWithSize(1));
        assertTrue("Map must contain the custom class loader", map.containsKey(customCL));

        // Release using the class loader
        resolver.releaseConfig(customCL);
        assertThat(map, aMapWithSize(0));
    }

    @Test
    public void testGetBuilderReturnsBuilderWithDefaultInterceptors() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull("Builder must not be null", builder);
        // The builder must have default interceptors enabled
        assertTrue("Default interceptors should be added", builder.isAddDefaultInterceptors());
    }

    @Test
    public void testGetFactoryForReturnsDefaultWhenNoServiceProvider() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use a brand‑new class loader that cannot see any SmallRyeConfigFactory providers
        ClassLoader emptyCL = new ClassLoader(null) { };
        SmallRyeConfigFactory factory = resolver.getFactoryFor(emptyCL, false);

        assertNotNull("Factory must never be null", factory);
        // The default implementation is a singleton named Default.INSTANCE.
        // We cannot reference it directly, but we can verify it is the class
        // that lives inside SmallRyeConfigFactory and its simple name contains "Default".
        String className = factory.getClass().getSimpleName();
        assertTrue("Factory should be the default implementation", className.contains("Default"));
    }

    @Test
    public void testGetConfigFallsBackToFactoryWhenNotRegistered() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Ensure no config is registered for the current class loader
        Map<ClassLoader, Config> map = new ConcurrentHashMap<>();
        // (reflectively replace the internal map with an empty one)
        try {
            Field f = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
            f.setAccessible(true);
            f.set(resolver, map);
        } catch (Exception e) {
            fail("Reflection setup failed: " + e);
        }

        // The default factory returns a SmallRyeConfig instance (or null). The
        // contract of SmallRyeConfigProviderResolver is to throw if the factory
        // returns null. The actual SmallRyeConfigFactory.Default implementation
        // returns a non‑null SmallRyeConfig, so we can safely assert that the call
        // does not throw and returns a Config instance.
        Config cfg = resolver.getConfig();
        assertNotNull("When no config is registered, the resolver must obtain one from the factory", cfg);
    }
}
