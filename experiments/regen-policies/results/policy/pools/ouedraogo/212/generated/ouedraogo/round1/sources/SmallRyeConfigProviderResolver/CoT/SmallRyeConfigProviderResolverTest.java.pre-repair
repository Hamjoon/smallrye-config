package io.smallrye.config;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.concurrent.ConcurrentHashMap;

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
        // restore original context classloader to avoid side‑effects for other tests
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    /** --------------------------------------------------------------------
     *  Public method list (extracted from SmallRyeConfigProviderResolver)
     *  --------------------------------------------------------------------
     *  Config getConfig()
     *  Config getConfig(ClassLoader classLoader)
     *  SmallRyeConfigBuilder getBuilder()
     *  void registerConfig(Config config, ClassLoader classLoader)
     *  void releaseConfig(Config config)
     *  void releaseConfig(ClassLoader classLoader)
     *  static ClassLoader getRealClassLoader(ClassLoader classLoader)
     *  --------------------------------------------------------------------
     */

    /* --------------------------------------------------------------------
     *  Basic functionality tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testGetConfigWithoutRegistrationUsesFactory() {
        // No config registered yet – the resolver must obtain one from the factory
        Config config = resolver.getConfig();
        assertNotNull("Config returned by getConfig() should not be null", config);
    }

    @Test
    public void testGetConfigWithExplicitClassLoaderReturnsSameAsDefaultWhenContextIsSame() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Config config1 = resolver.getConfig();
        Config config2 = resolver.getConfig(cl);
        assertSame("Config obtained with explicit class loader should be same as default one", config1, config2);
    }

    @Test
    public void testGetBuilderReturnsBuilderWithDefaultInterceptors() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull("Builder should not be null", builder);
        // The builder created by getBuilder() must have default interceptors enabled
        assertTrue("Builder should have default interceptors enabled",
                builder.isAddDefaultInterceptors());
    }

    @Test
    public void testRegisterAndRetrieveConfig() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Config myConfig = builder.build();

        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        resolver.registerConfig(myConfig, cl);

        Config retrieved = resolver.getConfig(cl);
        assertSame("Retrieved config must be the same instance that was registered", myConfig, retrieved);
    }

    @Test
    public void testReleaseConfigByInstanceRemovesIt() {
        Config config = new SmallRyeConfigBuilder().build();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        resolver.registerConfig(config, cl);

        // Ensure it is present
        assertSame(config, resolver.getConfig(cl));

        // Release by instance
        resolver.releaseConfig(config);

        // After release a new config should be created (different instance)
        Config newConfig = resolver.getConfig(cl);
        assertNotSame("After releasing, a new config instance should be created", config, newConfig);
    }

    @Test
    public void testReleaseConfigByClassLoaderRemovesIt() {
        Config config = new SmallRyeConfigBuilder().build();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        resolver.registerConfig(config, cl);

        // Ensure it is present
        assertSame(config, resolver.getConfig(cl));

        // Release by class loader
        resolver.releaseConfig(cl);

        // After release a new config should be created (different instance)
        Config newConfig = resolver.getConfig(cl);
        assertNotSame("After releasing by class loader, a new config instance should be created", config, newConfig);
    }

    /* --------------------------------------------------------------------
     *  Edge case and exception handling tests
     *  --------------------------------------------------------------------
     */

    @Test(expected = IllegalArgumentException.class)
    public void testRegisterConfigNullThrowsException() {
        resolver.registerConfig(null, Thread.currentThread().getContextClassLoader());
    }

    @Test(expected = IllegalStateException.class)
    public void testRegisterConfigDuplicateThrowsException() {
        Config config1 = new SmallRyeConfigBuilder().build();
        Config config2 = new SmallRyeConfigBuilder().build();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        resolver.registerConfig(config1, cl);
        // Second registration for the same class loader must fail
        resolver.registerConfig(config2, cl);
    }

    @Test
    public void testGetConfigWithNullClassLoaderFallsBackToContextThenSystem() {
        // Save current context CL and set it to null to force fallback to SYSTEM_CL
        Thread.currentThread().setContextClassLoader(null);
        try {
            Config config = resolver.getConfig((ClassLoader) null);
            assertNotNull("Config should be obtained even when both supplied and context CL are null", config);
        } finally {
            // restore original context CL
            Thread.currentThread().setContextClassLoader(originalContextClassLoader);
        }
    }

    @Test
    public void testGetRealClassLoaderHandlesAllCases() {
        // 1. supplied CL not null
        ClassLoader supplied = new URLClassLoader(new URL[0], null);
        assertSame("When supplied CL is non‑null it should be returned unchanged",
                supplied, SmallRyeConfigProviderResolver.getRealClassLoader(supplied));

        // 2. supplied CL null, context CL non‑null
        Thread.currentThread().setContextClassLoader(supplied);
        assertSame("When supplied CL is null but context CL is set, it should be returned",
                supplied, SmallRyeConfigProviderResolver.getRealClassLoader(null));

        // 3. both null → SYSTEM_CL
        Thread.currentThread().setContextClassLoader(null);
        ClassLoader systemCl = SmallRyeConfigProviderResolver.SYSTEM_CL;
        assertSame("When both supplied and context CL are null, SYSTEM_CL should be returned",
                systemCl, SmallRyeConfigProviderResolver.getRealClassLoader(null));
    }

    @Test
    public void testGetFactoryForReturnsDefaultWhenNoServiceProvider() {
        // Use a brand‑new class loader that has no META‑INF/services entry
        ClassLoader emptyCl = new URLClassLoader(new URL[0], null);
        SmallRyeConfigFactory factory = resolver.getFactoryFor(emptyCl, false);
        assertNotNull("Factory should never be null", factory);
        // The default implementation is the inner class SmallRyeConfigFactory.Default
        assertThat(factory.getClass().getName(), endsWith("SmallRyeConfigFactory$Default"));
    }

    // The privileged branch of getFactoryFor is exercised automatically when a SecurityManager
    // is present.  Most JVMs run without one; testing the privileged path would require installing
    // a custom SecurityManager which is beyond the scope of these unit tests.

    /* --------------------------------------------------------------------
     *  Additional sanity checks
     *  --------------------------------------------------------------------
     */

    @Test
    public void testConcurrentAccessDoesNotCorruptInternalMap() throws Exception {
        // Simulate concurrent registration and retrieval
        final Config config = new SmallRyeConfigBuilder().build();
        final ClassLoader cl = Thread.currentThread().getContextClassLoader();

        Thread t1 = new Thread(() -> resolver.registerConfig(config, cl));
        Thread t2 = new Thread(() -> {
            // May trigger lazy creation via factory
            resolver.getConfig(cl);
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // After both threads complete, the stored config must be the one we registered
        Config stored = resolver.getConfig(cl);
        assertSame("Stored config after concurrent activity must be the registered one", config, stored);
    }

    @Test
    public void testSystemClassLoaderIsNeverNull() {
        // The static initializer guarantees SYSTEM_CL is non‑null
        assertNotNull("SYSTEM_CL must be non‑null after class initialization", SmallRyeConfigProviderResolver.SYSTEM_CL);
    }
}
