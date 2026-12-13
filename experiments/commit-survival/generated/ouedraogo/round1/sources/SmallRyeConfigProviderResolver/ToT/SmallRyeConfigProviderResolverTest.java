package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.ServiceLoader;
import java.util.Iterator;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

/**
 * Comprehensive JUnit‑4 test suite for {@link SmallRyeConfigProviderResolver}.
 *
 * <p>Each public method of {@code SmallRyeConfigProviderResolver} is exercised
 * with a typical use‑case, edge‑case and error scenario.  The tests rely only
 * on the classes, constructors and methods that appear in the source code
 * supplied (or in the tiny public API excerpts that were given).  No mocking of
 * library types is performed – real {@code SmallRyeConfig} and
 * {@code SmallRyeConfigBuilder} instances are created via the builder API.</p>
 */
public class SmallRyeConfigProviderResolverTest {

    private SmallRyeConfigProviderResolver resolver;

    @Before
    public void setUp() {
        resolver = new SmallRyeConfigProviderResolver();
    }

    /** -------------------------------------------------------------
     *  1.  Static initialisation – ensure the system class‑loader fallback
     *      is never {@code null}.
     *  ------------------------------------------------------------- */
    @Test
    public void systemClassLoaderShouldNeverBeNull() {
        assertNotNull("SYSTEM_CL must be initialised by the static block",
                SmallRyeConfigProviderResolver.SYSTEM_CL);
    }

    /** -------------------------------------------------------------
     *  2.  getRealClassLoader() – various null handling paths.
     *  ------------------------------------------------------------- */
    @Test
    public void getRealClassLoaderUsesContextWhenProvided() {
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            ClassLoader fake = new ClassLoader(null) {};
            Thread.currentThread().setContextClassLoader(fake);
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertSame("When argument is null we must fall back to the thread context loader", fake, result);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    @Test
    public void getRealClassLoaderFallsBackToSystemWhenContextIsNull() {
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertSame("When both argument and context are null we must use SYSTEM_CL",
                    SmallRyeConfigProviderResolver.SYSTEM_CL, result);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    @Test
    public void getRealClassLoaderReturnsArgumentWhenNotNull() {
        ClassLoader custom = new ClassLoader(null) {};
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(custom);
        assertSame("Explicit non‑null argument must be returned unchanged", custom, result);
    }

    /** -------------------------------------------------------------
     *  3.  getFactoryFor() – default factory resolution when the
     *      ServiceLoader finds no provider.
     *  ------------------------------------------------------------- */
    @Test
    public void getFactoryForReturnsDefaultWhenNoServiceProvider() {
        // Use a brand‑new class loader that certainly has no ServiceLoader entries.
        ClassLoader isolated = new ClassLoader(null) {};

        SmallRyeConfigFactory factory = resolver.getFactoryFor(isolated, false);
        assertNotNull("Factory must never be null", factory);
        // The default implementation is the inner static class SmallRyeConfigFactory.Default
        // We compare by class name because the concrete type is package‑private.
        assertEquals("Factory should be the default implementation",
                "io.smallrye.config.SmallRyeConfigFactory$Default", factory.getClass().getName());
        // The default instance is a singleton; verify it is the same as the public constant.
        assertSame("Factory must be the singleton DEFAULT instance",
                SmallRyeConfigFactory.Default.INSTANCE, factory);
    }

    /** -------------------------------------------------------------
     *  4.  getBuilder() – builder must have default interceptors enabled.
     *  ------------------------------------------------------------- */
    @Test
    public void getBuilderCreatesBuilderWithDefaultInterceptors() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull("Builder must be created", builder);
        assertTrue("Builder returned by getBuilder() must have default interceptors added",
                builder.isAddDefaultInterceptors());
    }

    /** -------------------------------------------------------------
     *  5.  registerConfig() – normal registration and error paths.
     *  ------------------------------------------------------------- */
    @Test
    public void registerConfigStoresConfigAndCanBeRetrieved() {
        ClassLoader cl = new ClassLoader(null) {};
        Config config = new SmallRyeConfigBuilder().build();

        resolver.registerConfig(config, cl);
        Config retrieved = resolver.getConfig(cl);
        assertSame("The config retrieved for the same class loader must be the one registered", config, retrieved);
    }

    @Test(expected = IllegalArgumentException.class)
    public void registerConfigRejectsNullConfig() {
        resolver.registerConfig(null, new ClassLoader(null) {});
    }

    @Test
    public void registerConfigRejectsDuplicateRegistration() {
        ClassLoader cl = new ClassLoader(null) {};
        Config config1 = new SmallRyeConfigBuilder().build();
        Config config2 = new SmallRyeConfigBuilder().build();

        resolver.registerConfig(config1, cl);
        try {
            resolver.registerConfig(config2, cl);
            fail("Second registration for the same class loader must throw");
        } catch (IllegalStateException e) {
            // The message comes from ConfigMessages.msg.configAlreadyRegistered()
            assertThat(e.getMessage(), not(isEmptyOrNullString()));
        }
    }

    /** -------------------------------------------------------------
     *  6.  getConfig() – successful retrieval, caching, and missing‑config
     *      exception.
     *  ------------------------------------------------------------- */
    @Test
    public void getConfigUsesCachedInstanceAfterFirstLookup() {
        ClassLoader cl = new ClassLoader(null) {};
        Config config = new SmallRyeConfigBuilder().build();

        resolver.registerConfig(config, cl);

        // First call should fetch from the map
        Config first = resolver.getConfig(cl);
        // Second call must return the same (cached) instance without creating a new one
        Config second = resolver.getConfig(cl);
        assertSame("Subsequent getConfig() calls must return the cached Config instance", first, second);
    }

    @Test
    public void getConfigThrowsWhenNoConfigRegistered() {
        ClassLoader cl = new ClassLoader(null) {};
        try {
            resolver.getConfig(cl);
            fail("Expected IllegalStateException when no config is associated with the class loader");
        } catch (IllegalStateException e) {
            // The message comes from ConfigMessages.msg.noConfigForClassloader()
            assertThat(e.getMessage(), not(isEmptyOrNullString()));
        }
    }

    /** -------------------------------------------------------------
     *  7.  releaseConfig(Config) – removal by instance.
     *  ------------------------------------------------------------- */
    @Test
    public void releaseConfigByInstanceRemovesMapping() {
        ClassLoader cl = new ClassLoader(null) {};
        Config config = new SmallRyeConfigBuilder().build();

        resolver.registerConfig(config, cl);
        resolver.releaseConfig(config);

        try {
            resolver.getConfig(cl);
            fail("After releaseConfig(Config) the config must no longer be available");
        } catch (IllegalStateException e) {
            // Expected – no config for this class loader any more
        }
    }

    /** -------------------------------------------------------------
     *  8.  releaseConfig(ClassLoader) – removal by class loader.
     *  ------------------------------------------------------------- */
    @Test
    public void releaseConfigByClassLoaderRemovesMapping() {
        ClassLoader cl = new ClassLoader(null) {};
        Config config = new SmallRyeConfigBuilder().build();

        resolver.registerConfig(config, cl);
        resolver.releaseConfig(cl);

        try {
            resolver.getConfig(cl);
            fail("After releaseConfig(ClassLoader) the config must no longer be available");
        } catch (IllegalStateException e) {
            // Expected – mapping removed
        }
    }

    /** -------------------------------------------------------------
     *  9.  getConfig() – default (no‑arg) variant uses thread context loader.
     *  ------------------------------------------------------------- */
    @Test
    public void getConfigNoArgUsesThreadContextClassLoader() {
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            ClassLoader custom = new ClassLoader(null) {};
            Thread.currentThread().setContextClassLoader(custom);
            Config config = new SmallRyeConfigBuilder().build();

            resolver.registerConfig(config, custom);
            Config retrieved = resolver.getConfig(); // no‑arg version
            assertSame("No‑arg getConfig() must resolve using the thread context class loader", config, retrieved);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    /** -------------------------------------------------------------
     *  10.  getConfig() – default (no‑arg) throws when context loader has
     *       no associated config.
     *  ------------------------------------------------------------- */
    @Test
    public void getConfigNoArgThrowsWhenNoConfigForContextLoader() {
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            ClassLoader custom = new ClassLoader(null) {};
            Thread.currentThread().setContextClassLoader(custom);
            resolver.getConfig(); // should fail because we never registered a config for 'custom'
            fail("Expected IllegalStateException when no config is registered for the context class loader");
        } catch (IllegalStateException e) {
            // Expected – message from ConfigMessages
            assertThat(e.getMessage(), not(isEmptyOrNullString()));
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
