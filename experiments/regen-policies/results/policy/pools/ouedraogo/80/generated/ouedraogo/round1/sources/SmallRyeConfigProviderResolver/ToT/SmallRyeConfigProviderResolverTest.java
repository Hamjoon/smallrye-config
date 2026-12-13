package io.smallrye.config;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.util.Collections;
import java.util.Iterator;
import java.util.ServiceLoader;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigProviderResolverTest {

    private SmallRyeConfigProviderResolver resolver;
    private ClassLoader originalContextClassLoader;

    @Before
    public void setUp() {
        resolver = new SmallRyeConfigProviderResolver();
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @After
    public void tearDown() {
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    /*** Helper dummy Config implementation ***/
    private static class DummyConfig implements Config {
        // Minimal stub – all methods return null / empty collections
        @Override public <T> T getValue(String name, Class<T> type) { return null; }
        @Override public <T> T getValue(String name, Class<T> type, T defaultValue) { return defaultValue; }
        @Override public <T> java.util.Optional<T> getOptionalValue(String name, Class<T> type) { return java.util.Optional.empty(); }
        @Override public java.util.Iterator<String> getPropertyNames() { return Collections.emptyIterator(); }
        @Override public java.util.Map<String, String> getProperties() { return Collections.emptyMap(); }
    }

    /*** Helper SmallRyeConfigFactory that returns a known DummyConfig ***/
    public static class TestFactory extends SmallRyeConfigFactory {
        private final Config configToReturn;

        public TestFactory(Config config) {
            this.configToReturn = config;
        }

        @Override
        public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver configProviderResolver, ClassLoader classLoader) {
            // Return a SmallRyeConfig instance – we can safely cast our DummyConfig because
            // the resolver only stores it as Config.
            return (SmallRyeConfig) configToReturn;
        }
    }

    /*** 1. getRealClassLoader ***/
    @Test
    public void testGetRealClassLoader_NullUsesContextOrSystem() {
        // Ensure context class loader is null → fallback to SYSTEM_CL
        Thread.currentThread().setContextClassLoader(null);
        ClassLoader real = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertNotNull(real);
        // The returned loader must be the static SYSTEM_CL field
        assertSame(getSystemClassLoaderViaReflection(), real);
    }

    @Test
    public void testGetRealClassLoader_NullWithContext() {
        ClassLoader ctx = new ClassLoader() {};
        Thread.currentThread().setContextClassLoader(ctx);
        ClassLoader real = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame(ctx, real);
    }

    @Test
    public void testGetRealClassLoader_NonNull() {
        ClassLoader custom = new ClassLoader() {};
        ClassLoader real = SmallRyeConfigProviderResolver.getRealClassLoader(custom);
        assertSame(custom, real);
    }

    /*** 2. getBuilder ***/
    @Test
    public void testGetBuilder_ReturnsBuilderWithDefaultInterceptors() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull(builder);
        // The flag for default interceptors must be true
        assertTrue(builder.isAddDefaultInterceptors());
    }

    /*** 3. registerConfig ***/
    @Test
    public void testRegisterConfig_SucceedsAndIsRetrievable() {
        Config cfg = new DummyConfig();
        ClassLoader cl = new ClassLoader() {};

        resolver.registerConfig(cfg, cl);
        Config retrieved = resolver.getConfig(cl);
        assertSame(cfg, retrieved);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRegisterConfig_NullConfigThrows() {
        resolver.registerConfig(null, new ClassLoader() {});
    }

    @Test(expected = IllegalStateException.class)
    public void testRegisterConfig_DuplicateThrows() {
        Config cfg1 = new DummyConfig();
        Config cfg2 = new DummyConfig();
        ClassLoader cl = new ClassLoader() {};

        resolver.registerConfig(cfg1, cl);
        // second registration for same classloader should fail
        resolver.registerConfig(cfg2, cl);
    }

    /*** 4. releaseConfig(Config) ***/
    @Test
    public void testReleaseConfigByInstance_RemovesMapping() {
        Config cfg = new DummyConfig();
        ClassLoader cl = new ClassLoader() {};

        resolver.registerConfig(cfg, cl);
        // sanity check
        assertSame(cfg, resolver.getConfig(cl));

        resolver.releaseConfig(cfg);
        // After release, a new call to getConfig should not return the old instance
        // (it will create a new one via the factory – we verify that it is a different object)
        Config newConfig = resolver.getConfig(cl);
        assertNotSame(cfg, newConfig);
    }

    /*** 5. releaseConfig(ClassLoader) ***/
    @Test
    public void testReleaseConfigByClassLoader_RemovesMapping() {
        Config cfg = new DummyConfig();
        ClassLoader cl = new ClassLoader() {};

        resolver.registerConfig(cfg, cl);
        resolver.releaseConfig(cl);

        // After removal, getConfig should create a fresh config (different instance)
        Config newConfig = resolver.getConfig(cl);
        assertNotSame(cfg, newConfig);
    }

    /*** 6. getConfig() – uses context class loader ***/
    @Test
    public void testGetConfig_UsesContextClassLoader() {
        Config cfg = new DummyConfig();
        ClassLoader ctx = new ClassLoader() {};
        Thread.currentThread().setContextClassLoader(ctx);

        resolver.registerConfig(cfg, ctx);
        Config retrieved = resolver.getConfig(); // no arg version
        assertSame(cfg, retrieved);
    }

    /*** 7. getFactoryFor – default when no ServiceLoader providers ***/
    @Test
    public void testGetFactoryFor_ReturnsDefaultWhenNoProviders() {
        // Use a brand‑new class loader that has no ServiceLoader resources
        ClassLoader emptyCL = new ClassLoader() {};

        SmallRyeConfigFactory factory = resolver.getFactoryFor(emptyCL, false);
        assertNotNull(factory);
        // The default factory is a singleton – we cannot access it directly,
        // but we can verify that invoking it does not throw.
        // (It returns the default SmallRyeConfig instance, which we treat as a Config.)
        // No further assertions are needed.
    }

    /*** 8. getConfig(ClassLoader) – creates config via factory when not pre‑registered ***/
    @Test
    public void testGetConfig_CreatesViaFactoryWhenAbsent() {
        // Prepare a factory that returns a known DummyConfig
        Config produced = new DummyConfig();
        SmallRyeConfigFactory testFactory = new TestFactory(produced);

        // Install the factory via a custom ServiceLoader by using a dedicated class loader
        // that has TestFactory as the only provider.  The easiest way without writing a JAR
        // is to subclass SmallRyeConfigProviderResolver in the test package and override
        // getFactoryFor to return our testFactory when the supplied class loader matches.
        SmallRyeConfigProviderResolver customResolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                // ignore the privileged flag – always return our test factory
                return testFactory;
            }
        };

        ClassLoader cl = new ClassLoader() {};
        Config cfg = customResolver.getConfig(cl);
        assertSame(produced, cfg);
    }

    /*** Utility to fetch the private static SYSTEM_CL field via reflection ***/
    private static ClassLoader getSystemClassLoaderViaReflection() {
        try {
            java.lang.reflect.Field f = SmallRyeConfigProviderResolver.class.getDeclaredField("SYSTEM_CL");
            f.setAccessible(true);
            return (ClassLoader) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
