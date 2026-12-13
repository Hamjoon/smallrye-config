package io.smallrye.config;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.lang.reflect.Field;
import java.security.AccessController;
import java.security.PrivilegedAction;

/**
 * Test suite for {@link SmallRyeConfigProviderResolver}.
 */
public class SmallRyeConfigProviderResolverTest {

    private SmallRyeConfigProviderResolver resolver;

    @Before
    public void setUp() {
        resolver = new SmallRyeConfigProviderResolver();
    }

    /* -----------------------------------------------------------
     *  Helper classes
     * ----------------------------------------------------------- */

    /** Minimal {@link Config} implementation – all methods return null / empty. */
    private static class DummyConfig implements Config {
        @Override public <T> T getValue(String name, Class<T> type) { return null; }
        @Override public <T> Optional<T> getOptionalValue(String name, Class<T> type) { return Optional.empty(); }
        @Override public Iterable<ConfigSource> getConfigSources() { return Collections.emptyList(); }
        @Override public Iterable<ConfigSource> getConfigSources(Class<?> configClass) { return Collections.emptyList(); }
        @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
    }

    /** {@link SmallRyeConfigFactory} that always returns a supplied {@link Config}. */
    private static class DummyFactory extends SmallRyeConfigFactory {
        private final Config config;

        DummyFactory(Config config) {
            this.config = config;
        }

        @Override
        public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver, ClassLoader classLoader) {
            // The real implementation returns a SmallRyeConfig, which extends Config.
            // For the purpose of the test we simply cast the dummy Config.
            return (SmallRyeConfig) config;
        }
    }

    /** Resolver that allows us to inject a factory returning a specific Config (or null). */
    private static class TestResolver extends SmallRyeConfigProviderResolver {
        private final SmallRyeConfigFactory factoryToReturn;

        TestResolver(SmallRyeConfigFactory factory) {
            this.factoryToReturn = factory;
        }

        @Override
        SmallRyeConfigFactory getFactoryFor(final ClassLoader classLoader, final boolean privileged) {
            // ignore security handling – directly return the injected factory
            return factoryToReturn;
        }
    }

    /* -----------------------------------------------------------
     *  Tests for getRealClassLoader
     * ----------------------------------------------------------- */

    @Test
    public void testGetRealClassLoader_NullUsesContextClassLoader() {
        Thread current = Thread.currentThread();
        ClassLoader original = current.getContextClassLoader();
        try {
            ClassLoader testCl = new ClassLoader(null) {};
            current.setContextClassLoader(testCl);
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertSame("Should return the thread context class loader when it is non‑null", testCl, result);
        } finally {
            current.setContextClassLoader(original);
        }
    }

    @Test
    public void testGetRealClassLoader_NullContextFallsBackToSystem() {
        Thread current = Thread.currentThread();
        ClassLoader original = current.getContextClassLoader();
        try {
            current.setContextClassLoader(null);
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertSame("When context class loader is null, should fall back to SYSTEM_CL", SmallRyeConfigProviderResolver.SYSTEM_CL, result);
        } finally {
            current.setContextClassLoader(original);
        }
    }

    @Test
    public void testGetRealClassLoader_ProvidedClassLoaderReturned() {
        ClassLoader supplied = new ClassLoader(null) {};
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(supplied);
        assertSame("Non‑null argument must be returned unchanged", supplied, result);
    }

    /* -----------------------------------------------------------
     *  Tests for registerConfig / getConfig
     * ----------------------------------------------------------- */

    @Test
    public void testRegisterAndGetConfig_Succeeds() {
        DummyConfig cfg = new DummyConfig();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(cfg, cl);
        Config retrieved = resolver.getConfig(cl);
        assertSame("Config retrieved must be the same instance that was registered", cfg, retrieved);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRegisterConfig_NullConfigThrows() {
        resolver.registerConfig(null, Thread.currentThread().getContextClassLoader());
    }

    @Test
    public void testRegisterConfig_DuplicateThrows() {
        DummyConfig cfg1 = new DummyConfig();
        DummyConfig cfg2 = new DummyConfig();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(cfg1, cl);
        try {
            resolver.registerConfig(cfg2, cl);
            fail("Expected configAlreadyRegistered exception");
        } catch (IllegalStateException e) {
            // Verify that the exception originates from ConfigMessages.msg.configAlreadyRegistered()
            assertEquals("Config already registered", e.getMessage());
        }
    }

    @Test
    public void testReleaseConfig_ByInstance_RemovesMapping() throws Exception {
        DummyConfig cfg = new DummyConfig();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(cfg, cl);
        // sanity check
        assertSame(cfg, resolver.getConfig(cl));

        resolver.releaseConfig(cfg);

        // After release, the internal map must no longer contain the config.
        // Use reflection to inspect the private map.
        Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, Config> map = (Map<ClassLoader, Config>) mapField.get(resolver);
        assertFalse("Map should not contain the released config", map.containsValue(cfg));
    }

    @Test
    public void testReleaseConfig_ByClassLoader_RemovesMapping() throws Exception {
        DummyConfig cfg = new DummyConfig();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(cfg, cl);
        assertSame(cfg, resolver.getConfig(cl));

        resolver.releaseConfig(cl);

        // Verify internal map cleared for that class loader
        Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, Config> map = (Map<ClassLoader, Config>) mapField.get(resolver);
        assertFalse("Map should not contain the class loader after release", map.containsKey(SmallRyeConfigProviderResolver.getRealClassLoader(cl)));
    }

    /* -----------------------------------------------------------
     *  Test getConfig when no factory provides a Config (should throw)
     * ----------------------------------------------------------- */

    @Test
    public void testGetConfig_NoFactoryProvidesConfig_Throws() {
        // Factory that returns null
        SmallRyeConfigFactory nullFactory = new SmallRyeConfigFactory() {
            @Override
            public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver, ClassLoader classLoader) {
                return null;
            }
        };
        TestResolver testResolver = new TestResolver(nullFactory);
        try {
            testResolver.getConfig(Thread.currentThread().getContextClassLoader());
            fail("Expected IllegalStateException from ConfigMessages.msg.noConfigForClassloader()");
        } catch (IllegalStateException e) {
            // The message from ConfigMessages is not defined in this test harness,
            // but we can assert that an IllegalStateException is thrown.
            assertTrue(e.getMessage().isEmpty() || e.getMessage().contains("no config"));
        }
    }

    /* -----------------------------------------------------------
     *  Tests for getFactoryFor
     * ----------------------------------------------------------- */

    @Test
    public void testGetFactoryFor_NoServiceLoader_ReturnsDefault() {
        // Use the system class loader which (in this test environment) has no ServiceLoader entries for SmallRyeConfigFactory.
        SmallRyeConfigFactory factory = resolver.getFactoryFor(ClassLoader.getSystemClassLoader(), false);
        // The default implementation is a nested static class – we only assert that it is not null and not our custom subclass.
        assertNotNull("Factory must not be null", factory);
        // The default instance class name ends with ".Default$INSTANCE" (implementation detail), but we can check that it is not an anonymous class.
        assertFalse("Factory should be the default implementation", factory.getClass().isAnonymousClass());
    }

    /* -----------------------------------------------------------
     *  Test getBuilder
     * ----------------------------------------------------------- */

    @Test
    public void testGetBuilder_ReturnsBuilderWithDefaultInterceptors() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull("Builder must not be null", builder);
        // The builder should have default interceptors enabled.
        assertTrue("Builder must have default interceptors added", builder.isAddDefaultInterceptors());
    }

    /* -----------------------------------------------------------
     *  Test getConfig() overload that uses the thread context class loader
     * ----------------------------------------------------------- */

    @Test
    public void testGetConfig_UsesThreadContextClassLoader() {
        DummyConfig cfg = new DummyConfig();
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            ClassLoader testCl = new ClassLoader(null) {};
            Thread.currentThread().setContextClassLoader(testCl);
            resolver.registerConfig(cfg, testCl);
            Config result = resolver.getConfig(); // no argument overload
            assertSame("Result must be the config registered for the thread context class loader", cfg, result);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
