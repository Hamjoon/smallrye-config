package io.smallrye.config;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link SmallRyeConfigProviderResolver}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods and their normal behaviour</li>
 *   <li>Edge‑cases such as null arguments, duplicate registration, and missing configuration</li>
 *   <li>Correct handling of class‑loader resolution (including fallback to the system class‑loader)</li>
 *   <li>Caching semantics of {@code getConfig}</li>
 * </ul>
 *
 * No external mocking frameworks are used – real objects from the SmallRye Config API are constructed.
 */
public class SmallRyeConfigProviderResolverTest {

    private SmallRyeConfigProviderResolver resolver;
    private ClassLoader originalContextCl;

    @Before
    public void setUp() {
        resolver = new SmallRyeConfigProviderResolver();
        originalContextCl = Thread.currentThread().getContextClassLoader();
    }

    @After
    public void tearDown() {
        // restore original context class‑loader to avoid side effects on other tests
        Thread.currentThread().setContextClassLoader(originalContextCl);
    }

    /**
     * Helper that builds a {@link SmallRyeConfig} using the public builder API.
     */
    private SmallRyeConfig buildSimpleConfig() {
        return (SmallRyeConfig) new SmallRyeConfigBuilder().build();
    }

    /* -------------------------------------------------------------
     *  Tests for getConfig() / getConfig(ClassLoader)
     * ------------------------------------------------------------- */

    @Test
    public void getConfig_shouldCreateAndCacheConfig() {
        // First call creates a config via the default factory
        Config first = resolver.getConfig();
        assertNotNull("First config must not be null", first);

        // Second call must return the *same* instance (cached)
        Config second = resolver.getConfig();
        assertSame("Config should be cached and returned unchanged", first, second);
    }

    @Test
    public void getConfig_withExplicitClassLoader_returnsSameInstanceAsDefault() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Config viaDefault = resolver.getConfig();
        Config viaExplicit = resolver.getConfig(cl);
        assertSame("Explicit class‑loader should resolve to the same cached config", viaDefault, viaExplicit);
    }

    @Test
    public void getConfig_whenFactoryReturnsNull_throwsNoConfigForClassloader() {
        // Resolver that deliberately returns a factory producing null
        SmallRyeConfigProviderResolver nullFactoryResolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                return new SmallRyeConfigFactory() {
                    @Override
                    public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver,
                                                      ClassLoader cl) {
                        return null; // simulate missing configuration
                    }
                };
            }
        };

        try {
            nullFactoryResolver.getConfig(Thread.currentThread().getContextClassLoader());
            fail("Expected IllegalStateException because factory returned null");
        } catch (IllegalStateException e) {
            // The exception message is supplied by ConfigMessages.msg.noConfigForClassloader()
            assertThat(e.getMessage(), not(isEmptyOrNullString()));
        }
    }

    /* -------------------------------------------------------------
     *  Tests for getBuilder()
     * ------------------------------------------------------------- */

    @Test
    public void getBuilder_returnsBuilderWithDefaultInterceptorsEnabled() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull("Builder must not be null", builder);
        assertTrue("Default interceptors should be added", builder.isAddDefaultInterceptors());
    }

    /* -------------------------------------------------------------
     *  Tests for registerConfig(Config, ClassLoader)
     * ------------------------------------------------------------- */

    @Test
    public void registerConfig_thenGetConfig_returnsRegisteredInstance() {
        SmallRyeConfig config = buildSimpleConfig();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(config, cl);
        Config fetched = resolver.getConfig(cl);
        assertSame("Fetched config must be the one that was registered", config, fetched);
    }

    @Test(expected = IllegalArgumentException.class)
    public void registerConfig_nullConfig_throwsConfigIsNull() {
        resolver.registerConfig(null, Thread.currentThread().getContextClassLoader());
    }

    @Test
    public void registerConfig_duplicateRegistration_throwsConfigAlreadyRegistered() {
        SmallRyeConfig config1 = buildSimpleConfig();
        SmallRyeConfig config2 = buildSimpleConfig();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(config1, cl);
        try {
            resolver.registerConfig(config2, cl);
            fail("Expected IllegalStateException because a config is already registered for this ClassLoader");
        } catch (IllegalStateException e) {
            // Verify that the exception originates from ConfigMessages.msg.configAlreadyRegistered()
            assertThat(e.getMessage(), not(isEmptyOrNullString()));
        }
    }

    /* -------------------------------------------------------------
     *  Tests for releaseConfig(Config)
     * ------------------------------------------------------------- */

    @Test
    public void releaseConfig_byInstance_removesMapping() {
        SmallRyeConfig config = buildSimpleConfig();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(config, cl);
        // Ensure it is registered
        assertSame(config, resolver.getConfig(cl));

        // Release by instance
        resolver.releaseConfig(config);

        // After release, a new call should create a *different* config instance
        Config newConfig = resolver.getConfig(cl);
        assertNotSame("Config should have been released and a new one created", config, newConfig);
    }

    /* -------------------------------------------------------------
     *  Tests for releaseConfig(ClassLoader)
     * ------------------------------------------------------------- */

    @Test
    public void releaseConfig_byClassLoader_removesMapping() {
        SmallRyeConfig config = buildSimpleConfig();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(config, cl);
        assertSame(config, resolver.getConfig(cl));

        resolver.releaseConfig(cl);

        // After release, resolver must fall back to the default factory (producing a new instance)
        Config newConfig = resolver.getConfig(cl);
        assertNotSame("Config should have been released via ClassLoader and a new one created", config, newConfig);
    }

    /* -------------------------------------------------------------
     *  Tests for static getRealClassLoader(ClassLoader)
     * ------------------------------------------------------------- */

    @Test
    public void getRealClassLoader_nullUsesContextClassLoader() {
        ClassLoader dummy = new ClassLoader() { };
        Thread.currentThread().setContextClassLoader(dummy);
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame("When argument is null, the thread context ClassLoader must be used", dummy, result);
    }

    @Test
    public void getRealClassLoader_nullContextFallsBackToSystemClassLoader() throws Exception {
        // Remove any context ClassLoader
        Thread.currentThread().setContextClassLoader(null);
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);

        // Access the private static SYSTEM_CL field via reflection
        java.lang.reflect.Field sysClField = SmallRyeConfigProviderResolver.class.getDeclaredField("SYSTEM_CL");
        sysClField.setAccessible(true);
        ClassLoader systemCl = (ClassLoader) sysClField.get(null);

        assertSame("When both argument and context ClassLoader are null, SYSTEM_CL must be returned", systemCl, result);
    }

    @Test
    public void getRealClassLoader_nonNullArgumentIsReturnedUnchanged() {
        ClassLoader custom = new ClassLoader() { };
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(custom);
        assertSame("Non‑null argument must be returned as‑is", custom, result);
    }

    /* -------------------------------------------------------------
     *  Internal sanity check – ensure the resolver's internal map is a
     *  ConcurrentHashMap (required for thread‑safety) – not part of the
     *  public contract but useful for coverage.
     * ------------------------------------------------------------- */
    @Test
    public void internalMap_isConcurrentHashMap() throws Exception {
        java.lang.reflect.Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        mapField.setAccessible(true);
        Map<?, ?> map = (Map<?, ?>) mapField.get(resolver);
        assertTrue("Internal map should be a ConcurrentHashMap", map instanceof ConcurrentHashMap);
    }
}
