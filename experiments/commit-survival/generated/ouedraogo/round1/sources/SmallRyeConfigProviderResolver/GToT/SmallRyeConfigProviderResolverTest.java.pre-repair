package io.smallrye.config;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolverTest {

    private SmallRyeConfigProviderResolver resolver;
    private ClassLoader originalContextClassLoader;

    /** Simple {@link Config} implementation used only for registration / lookup tests. */
    private static final class DummyConfig implements Config {
        @Override
        public <T> T getValue(String propertyName, Class<T> propertyType) {
            return null;
        }

        @Override
        public <T> Optional<T> getOptionalValue(String propertyName, Class<T> propertyType) {
            return Optional.empty();
        }

        @Override
        public ConfigValue getConfigValue(String propertyName) {
            return null;
        }

        @Override
        public Iterable<String> getPropertyNames() {
            return Collections.emptyList();
        }
    }

    @Before
    public void setUp() {
        resolver = new SmallRyeConfigProviderResolver();
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @After
    public void tearDown() throws Exception {
        // restore original context class loader for other tests
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    /**
     * Verify that {@code getConfig()} returns the {@link Config} instance that was
     * previously registered for the current thread context class loader.
     */
    @Test
    public void testGetConfigReturnsRegisteredConfig() {
        DummyConfig config = new DummyConfig();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        resolver.registerConfig(config, cl);

        Config retrieved = resolver.getConfig();
        assertSame("getConfig() should return the config that was registered", config, retrieved);
    }

    /**
     * {@code registerConfig(null, …)} must throw {@link IllegalArgumentException}
     * as defined by {@code ConfigMessages.msg.configIsNull()}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testRegisterConfigNullThrows() {
        resolver.registerConfig(null, Thread.currentThread().getContextClassLoader());
    }

    /**
     * Registering a second config for the same {@link ClassLoader} must fail
     * with {@link IllegalStateException} (config already registered).
     */
    @Test(expected = IllegalStateException.class)
    public void testRegisterConfigDuplicateThrows() {
        DummyConfig first = new DummyConfig();
        DummyConfig second = new DummyConfig();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(first, cl);
        // second registration for the same class loader should raise an exception
        resolver.registerConfig(second, cl);
    }

    /**
     * After {@code releaseConfig(Config)} the config must no longer be reachable
     * via {@code getConfig(ClassLoader)}.
     */
    @Test(expected = IllegalStateException.class)
    public void testReleaseConfigByInstanceRemovesMapping() {
        DummyConfig config = new DummyConfig();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(config, cl);
        resolver.releaseConfig(config);

        // At this point no config is associated with the class loader → exception
        resolver.getConfig(cl);
    }

    /**
     * After {@code releaseConfig(ClassLoader)} the config must be removed.
     */
    @Test(expected = IllegalStateException.class)
    public void testReleaseConfigByClassLoaderRemovesMapping() {
        DummyConfig config = new DummyConfig();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(config, cl);
        resolver.releaseConfig(cl);

        // No config should be found any more
        resolver.getConfig(cl);
    }

    /**
     * Verify that {@code getRealClassLoader(null)} falls back to the context
     * class loader and, when that is also {@code null}, to {@code SYSTEM_CL}.
     */
    @Test
    public void testGetRealClassLoaderFallbacksToSystemWhenContextIsNull() throws Exception {
        // Force the thread context class loader to null
        Thread.currentThread().setContextClassLoader(null);

        // Use reflection to obtain the package‑private SYSTEM_CL field
        Field systemClField = SmallRyeConfigProviderResolver.class.getDeclaredField("SYSTEM_CL");
        systemClField.setAccessible(true);
        ClassLoader expectedSystemCl = (ClassLoader) systemClField.get(null);

        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame("When both argument and context class loader are null, SYSTEM_CL must be returned",
                expectedSystemCl, result);
    }

    /**
     * The builder returned by {@code getBuilder()} must be a {@link SmallRyeConfigBuilder}
     * with default interceptors enabled.
     */
    @Test
    public void testGetBuilderReturnsBuilderWithDefaultInterceptors() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull("Builder must not be null", builder);
        assertTrue("Default interceptors must be added", builder.isAddDefaultInterceptors());
    }

    /**
     * {@code getFactoryFor(ClassLoader, false)} must never return {@code null}.
     * When no {@link SmallRyeConfigFactory} implementations are found via
     * {@link ServiceLoader}, the default singleton is returned.
     */
    @Test
    public void testGetFactoryForReturnsNonNullFactory() {
        ClassLoader dummyCl = new ClassLoader(null) { };
        SmallRyeConfigFactory factory = resolver.getFactoryFor(dummyCl, false);
        assertNotNull("Factory must never be null", factory);
    }

    /**
     * {@code getConfig(ClassLoader)} must throw {@link IllegalStateException}
     * when the underlying factory returns {@code null}. This situation is
     * exercised by using a freshly created resolver without any config registered.
     */
    @Test(expected = IllegalStateException.class)
    public void testGetConfigThrowsWhenFactoryReturnsNull() {
        // Use a brand‑new resolver – no config is registered for this class loader.
        // The default factory returns {@code null} for getConfigFor, causing the
        // resolver to throw the expected exception.
        resolver.getConfig(Thread.currentThread().getContextClassLoader());
    }
}
