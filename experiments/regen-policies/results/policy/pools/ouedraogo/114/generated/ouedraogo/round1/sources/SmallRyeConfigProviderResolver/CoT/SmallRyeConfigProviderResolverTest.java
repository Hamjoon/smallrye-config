package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.concurrent.ConcurrentHashMap;

/**
 * JUnit 4 test suite for {@link SmallRyeConfigProviderResolver}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public (and package‑private) methods.</li>
 *   <li>Normal behaviour.</li>
 *   <li>Edge cases such as null arguments and duplicate registrations.</li>
 *   <li>Exception handling paths.</li>
 * </ul>
 */
public class SmallRyeConfigProviderResolverTest {

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * A resolver that forces {@link #getFactoryFor(ClassLoader, boolean)} to
     * return a factory that yields {@code null}. Used to provoke the
     * {@code noConfigForClassloader()} exception.
     */
    static class NullReturningResolver extends SmallRyeConfigProviderResolver {
        @Override
        SmallRyeConfigFactory getFactoryFor(final ClassLoader classLoader, final boolean privileged) {
            return new SmallRyeConfigFactory() {
                @Override
                public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver, ClassLoader cl) {
                    return null; // deliberately return null
                }
            };
        }
    }

    // -------------------------------------------------------------------------
    // 1. getConfig() – default (uses context class loader)
    // -------------------------------------------------------------------------

    @Test
    public void testGetConfigUsesContextClassLoader() {
        // Arrange – set a known context class loader
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        URLClassLoader testCl = new URLClassLoader(new URL[0], null);
        Thread.currentThread().setContextClassLoader(testCl);

        try {
            SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

            // Act
            Config config = resolver.getConfig();

            // Assert
            assertNotNull("Config should not be null", config);
            // The resolver should have cached the config for the test class loader
            Config cached = resolver.getConfig(testCl);
            assertSame("Cached config must be the same instance", config, cached);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    // -------------------------------------------------------------------------
    // 2. getConfig(ClassLoader) – caching and normal behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testGetConfigCaching() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = new URLClassLoader(new URL[0], null);

        Config first = resolver.getConfig(cl);
        Config second = resolver.getConfig(cl);

        assertSame("Subsequent calls with the same ClassLoader must return the cached Config", first, second);
    }

    // -------------------------------------------------------------------------
    // 3. getConfig(ClassLoader) – when factory returns null -> exception
    // -------------------------------------------------------------------------

    @Test
    public void testGetConfigThrowsWhenFactoryReturnsNull() {
        NullReturningResolver resolver = new NullReturningResolver();
        ClassLoader cl = new URLClassLoader(new URL[0], null);

        try {
            resolver.getConfig(cl);
            fail("Expected IllegalStateException because factory returned null");
        } catch (IllegalStateException e) {
            // Expected – message comes from ConfigMessages.msg.noConfigForClassloader()
            assertThat(e.getMessage(), notNullValue());
        }
    }

    // -------------------------------------------------------------------------
    // 4. getFactoryFor(ClassLoader, boolean) – default path
    // -------------------------------------------------------------------------

    @Test
    public void testGetFactoryForReturnsNonNull() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        SmallRyeConfigFactory factory = resolver.getFactoryFor(cl, false);
        assertNotNull("Factory should never be null", factory);
    }

    // -------------------------------------------------------------------------
    // 5. getBuilder()
    // -------------------------------------------------------------------------

    @Test
    public void testGetBuilderAddsDefaultInterceptors() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull("Builder must not be null", builder);
        // The builder returned by getBuilder() calls addDefaultInterceptors()
        assertTrue("Default interceptors should be enabled", builder.isAddDefaultInterceptors());
    }

    // -------------------------------------------------------------------------
    // 6. registerConfig(Config, ClassLoader) – normal registration and null checks
    // -------------------------------------------------------------------------

    @Test
    public void testRegisterConfigAndRetrieve() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Build a simple config instance
        SmallRyeConfig config = resolver.getBuilder().build();

        // Register with null classloader (should resolve to context or system)
        resolver.registerConfig(config, null);

        // Retrieve through getConfig() – should be the same instance
        Config retrieved = resolver.getConfig();
        assertSame("Retrieved config must be the same as the registered one", config, retrieved);
    }

    @Test
    public void testRegisterConfigNullThrows() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        try {
            resolver.registerConfig(null, null);
            fail("Expected IllegalArgumentException when registering a null config");
        } catch (IllegalArgumentException e) {
            // Expected – coming from ConfigMessages.msg.configIsNull()
            assertThat(e.getMessage(), notNullValue());
        }
    }

    @Test
    public void testRegisterConfigAlreadyRegisteredThrows() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        SmallRyeConfig config1 = resolver.getBuilder().build();
        SmallRyeConfig config2 = resolver.getBuilder().build();

        ClassLoader cl = new URLClassLoader(new URL[0], null);

        resolver.registerConfig(config1, cl);

        try {
            resolver.registerConfig(config2, cl);
            fail("Expected IllegalStateException because a config is already registered for the class loader");
        } catch (IllegalStateException e) {
            // Expected – coming from ConfigMessages.msg.configAlreadyRegistered()
            assertThat(e.getMessage(), notNullValue());
        }
    }

    // -------------------------------------------------------------------------
    // 7. releaseConfig(Config) – removal by instance
    // -------------------------------------------------------------------------

    @Test
    public void testReleaseConfigByInstanceRemovesMapping() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        SmallRyeConfig config = resolver.getBuilder().build();
        resolver.registerConfig(config, null);

        // Ensure it is present
        assertSame(config, resolver.getConfig());

        // Release by instance
        resolver.releaseConfig(config);

        // After release a new config should be created (different instance)
        Config newConfig = resolver.getConfig();
        assertNotSame("A new Config instance must be created after release", config, newConfig);
    }

    // -------------------------------------------------------------------------
    // 8. releaseConfig(ClassLoader) – removal by class loader
    // -------------------------------------------------------------------------

    @Test
    public void testReleaseConfigByClassLoaderRemovesMapping() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        ClassLoader cl = new URLClassLoader(new URL[0], null);
        SmallRyeConfig config = resolver.getBuilder().build();

        resolver.registerConfig(config, cl);

        // Verify registration
        assertSame(config, resolver.getConfig(cl));

        // Release using the class loader
        resolver.releaseConfig(cl);

        // After release a new config should be created for the same class loader
        Config newConfig = resolver.getConfig(cl);
        assertNotSame("A new Config instance must be created after release by class loader", config, newConfig);
    }

    // -------------------------------------------------------------------------
    // 9. getRealClassLoader(ClassLoader) – handling of null arguments
    // -------------------------------------------------------------------------

    @Test
    public void testGetRealClassLoaderWhenBothArgsNullUsesSystemClassLoader() {
        // Save original context class loader and clear it
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(null);

        try {
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertNotNull("Result must never be null", result);
            assertSame("When both the supplied and context class loader are null, the system class loader must be used",
                    SmallRyeConfigProviderResolver.SYSTEM_CL, result);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    @Test
    public void testGetRealClassLoaderReturnsSuppliedWhenNotNull() {
        ClassLoader supplied = new URLClassLoader(new URL[0], null);
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(supplied);
        assertSame("If a non‑null ClassLoader is supplied it must be returned unchanged", supplied, result);
    }

    @Test
    public void testGetRealClassLoaderFallsBackToContextWhenSuppliedIsNull() {
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        ClassLoader contextCl = new URLClassLoader(new URL[0], null);
        Thread.currentThread().setContextClassLoader(contextCl);
        try {
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertSame("When supplied CL is null, the thread context CL must be used", contextCl, result);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    // -------------------------------------------------------------------------
    // 10. Constructor – trivial (covered implicitly)
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesEmptyCache() throws Exception {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // The internal map is package‑private; we can inspect it via reflection
        java.lang.reflect.Field field = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<ClassLoader, Config> map = (ConcurrentHashMap<ClassLoader, Config>) field.get(resolver);
        assertTrue("Cache must be empty after construction", map.isEmpty());
    }
}
