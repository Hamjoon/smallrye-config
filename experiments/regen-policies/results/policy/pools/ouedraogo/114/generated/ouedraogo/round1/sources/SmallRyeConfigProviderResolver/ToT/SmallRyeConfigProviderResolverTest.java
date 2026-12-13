package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.Iterator;
import java.util.ServiceLoader;
import java.util.concurrent.ConcurrentHashMap;

import org.eclipse.microprofile.config.Config;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link SmallRyeConfigProviderResolver}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>normal operation of {@code getConfig()}, {@code getConfig(ClassLoader)}</li>
 *   <li>caching behaviour</li>
 *   <li>error paths (null config, duplicate registration, missing factory)</li>
 *   <li>factory lookup via {@code getFactoryFor}</li>
 *   <li>builder creation</li>
 *   <li>registration / release of configurations</li>
 *   <li>resolution of the real class loader</li>
 * </ul>
 *
 * <p>Only APIs that appear in the supplied source or the listed dependency signatures are used.
 * Real objects are constructed; Mockito is used only for the external {@link Config}
 * interface (which is **not** part of the library under test). No abstract class or interface
 * from the library itself is mocked or subclassed via a mock.
 */
public class SmallRyeConfigProviderResolverTest {

    private SmallRyeConfigProviderResolver resolver;
    private ClassLoader originalThreadContextCL;

    @Before
    public void setUp() {
        resolver = new SmallRyeConfigProviderResolver();
        // Preserve the original thread context class loader so we can restore it later.
        originalThreadContextCL = Thread.currentThread().getContextClassLoader();
    }

    @After
    public void tearDown() {
        // Restore the original thread context class loader to avoid side effects.
        Thread.currentThread().setContextClassLoader(originalThreadContextCL);
    }

    /* -------------------------------------------------------------
     * Helper concrete SmallRyeConfigFactory implementations
     * ------------------------------------------------------------- */

    /** Simple factory that always returns the supplied {@link Config} instance. */
    private static final class FixedConfigFactory extends SmallRyeConfigFactory {
        private final Config config;

        FixedConfigFactory(Config config) {
            this.config = config;
        }

        @Override
        public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver configProviderResolver,
                                          ClassLoader classLoader) {
            // The method contract returns a {@code SmallRyeConfig}, which implements {@link Config}.
            // Our mock Config also implements {@link SmallRyeConfig} via a cast – this is safe for the test.
            return (SmallRyeConfig) config;
        }
    }

    /** Factory that deliberately returns {@code null} to trigger the “no config” error path. */
    private static final class NullConfigFactory extends SmallRyeConfigFactory {
        @Override
        public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver configProviderResolver,
                                          ClassLoader classLoader) {
            return null; // provoke the IllegalStateException in SmallRyeConfigProviderResolver#getConfig
        }
    }

    /* -------------------------------------------------------------
     * Tests for getRealClassLoader(...)
     * ------------------------------------------------------------- */

    @Test
    public void getRealClassLoader_usesSuppliedWhenNonNull() {
        ClassLoader custom = new ClassLoader(null) { };
        assertSame(custom, SmallRyeConfigProviderResolver.getRealClassLoader(custom));
    }

    @Test
    public void getRealClassLoader_fallsBackToThreadContextWhenArgumentNull() {
        ClassLoader threadCL = new ClassLoader(null) { };
        Thread.currentThread().setContextClassLoader(threadCL);
        assertSame(threadCL, SmallRyeConfigProviderResolver.getRealClassLoader(null));
    }

    @Test
    public void getRealClassLoader_fallsBackToSystemWhenBothNull() {
        // Ensure thread context CL is null for this test.
        Thread.currentThread().setContextClassLoader(null);
        ClassLoader system = SmallRyeConfigProviderResolver.SYSTEM_CL;
        assertNotNull(system);
        assertSame(system, SmallRyeConfigProviderResolver.getRealClassLoader(null));
    }

    /* -------------------------------------------------------------
     * Tests for getFactoryFor(...)
     * ------------------------------------------------------------- */

    @Test
    public void getFactoryFor_returnsDefaultWhenNoServiceFound() {
        // Use a brand‑new, empty class loader – no META‑INF/services entry will be present.
        ClassLoader emptyCL = new ClassLoader(null) { };
        SmallRyeConfigFactory factory = resolver.getFactoryFor(emptyCL, false);
        // The default implementation is a singleton – we compare by class.
        assertEquals(SmallRyeConfigFactory.Default.INSTANCE.getClass(), factory.getClass());
    }

    /* -------------------------------------------------------------
     * Tests for getConfig() / getConfig(ClassLoader)
     * ------------------------------------------------------------- */

    @Test
    public void getConfig_returnsSameInstanceForSameClassLoader() {
        Config mockConfig = Mockito.mock(Config.class, Mockito.withSettings().extraInterfaces(SmallRyeConfig.class));
        ClassLoader customCL = new ClassLoader(null) { };
        // Install a factory that returns the mock config.
        resolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader cl, boolean privileged) {
                return new FixedConfigFactory(mockConfig);
            }
        };

        Config first = resolver.getConfig(customCL);
        Config second = resolver.getConfig(customCL);
        assertSame("Config should be cached per class loader", first, second);
    }

    @Test
    public void getConfig_usesThreadContextWhenArgumentNull() {
        Config mockConfig = Mockito.mock(Config.class, Mockito.withSettings().extraInterfaces(SmallRyeConfig.class));
        ClassLoader threadCL = new ClassLoader(null) { };
        Thread.currentThread().setContextClassLoader(threadCL);

        resolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader cl, boolean privileged) {
                // Verify that the resolver asks the factory for the *original* class loader (the thread CL)
                assertSame(threadCL, cl);
                return new FixedConfigFactory(mockConfig);
            }
        };

        Config cfg = resolver.getConfig(); // no argument -> uses thread context
        assertSame(mockConfig, cfg);
    }

    @Test(expected = IllegalStateException.class)
    public void getConfig_throwsWhenFactoryReturnsNull() {
        ClassLoader customCL = new ClassLoader(null) { };
        resolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader cl, boolean privileged) {
                return new NullConfigFactory();
            }
        };
        resolver.getConfig(customCL); // should throw ConfigMessages.msg.noConfigForClassloader()
    }

    /* -------------------------------------------------------------
     * Tests for registerConfig(...)
     * ------------------------------------------------------------- */

    @Test
    public void registerConfig_allowsFirstRegistration() {
        Config mockConfig = Mockito.mock(Config.class);
        ClassLoader customCL = new ClassLoader(null) { };
        resolver.registerConfig(mockConfig, customCL);
        // Retrieval should now return the same instance.
        Config retrieved = resolver.getConfig(customCL);
        assertSame(mockConfig, retrieved);
    }

    @Test(expected = IllegalArgumentException.class)
    public void registerConfig_rejectsNullConfig() {
        resolver.registerConfig(null, new ClassLoader(null) { });
    }

    @Test(expected = IllegalStateException.class)
    public void registerConfig_rejectsDuplicateRegistration() {
        Config first = Mockito.mock(Config.class);
        Config second = Mockito.mock(Config.class);
        ClassLoader cl = new ClassLoader(null) { };
        resolver.registerConfig(first, cl);
        // Second registration for the same class loader must fail.
        resolver.registerConfig(second, cl);
    }

    /* -------------------------------------------------------------
     * Tests for releaseConfig(Config) and releaseConfig(ClassLoader)
     * ------------------------------------------------------------- */

    @Test
    public void releaseConfig_byInstance_removesOnlyMatchingConfig() {
        Config cfgA = Mockito.mock(Config.class);
        Config cfgB = Mockito.mock(Config.class);
        ClassLoader clA = new ClassLoader(null) { };
        ClassLoader clB = new ClassLoader(null) { };

        resolver.registerConfig(cfgA, clA);
        resolver.registerConfig(cfgB, clB);

        // Release cfgA – cfgB must stay reachable.
        resolver.releaseConfig(cfgA);
        assertNull("Config A should have been removed", tryGetConfig(resolver, clA));
        assertSame("Config B must still be present", cfgB, resolver.getConfig(clB));
    }

    @Test
    public void releaseConfig_byClassLoader_removesEntry() {
        Config cfg = Mockito.mock(Config.class);
        ClassLoader cl = new ClassLoader(null) { };
        resolver.registerConfig(cfg, cl);
        resolver.releaseConfig(cl);
        assertNull("Config should have been removed after release by class loader",
                tryGetConfig(resolver, cl));
    }

    /** Helper that attempts to retrieve a config without throwing the
     *  “no config for classloader” exception. Returns {@code null} when the
     *  resolver does not contain a mapping for the supplied loader. */
    private Config tryGetConfig(SmallRyeConfigProviderResolver resolver, ClassLoader cl) {
        try {
            return resolver.getConfig(cl);
        } catch (IllegalStateException e) {
            // This is the expected exception when the resolver has no entry.
            return null;
        }
    }

    /* -------------------------------------------------------------
     * Test for getBuilder()
     * ------------------------------------------------------------- */

    @Test
    public void getBuilder_returnsBuilderWithDefaultInterceptorsEnabled() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull(builder);
        // The builder created by the resolver should have default interceptors enabled.
        assertTrue("Default interceptors must be enabled", builder.isAddDefaultInterceptors());
    }
}
