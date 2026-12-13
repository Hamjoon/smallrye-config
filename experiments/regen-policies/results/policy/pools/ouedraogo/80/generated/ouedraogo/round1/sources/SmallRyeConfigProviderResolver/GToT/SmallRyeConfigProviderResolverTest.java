package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.Before;
import org.junit.Test;

/**
 * Comprehensive JUnit‑4 test suite for {@link SmallRyeConfigProviderResolver}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public API methods and their normal behaviour.</li>
 *   <li>Edge‑cases such as null arguments, duplicate registration and missing configuration.</li>
 *   <li>Exception‑throwing paths that originate from {@link ConfigMessages}.</li>
 *   <li>Internal utility methods {@code getRealClassLoader} and {@code calculateSystemClassLoader}
 *        via reflection (they are package‑private/static).</li>
 * </ul>
 *
 * No external mocking frameworks are used – real objects are created through the public
 * constructors and builders that are part of the supplied API.
 */
public class SmallRyeConfigProviderResolverTest {

    private SmallRyeConfigProviderResolver resolver;

    @Before
    public void setUp() {
        resolver = new SmallRyeConfigProviderResolver();
    }

    /* -------------------------------------------------------------
     *  Helper methods to invoke package‑private static members
     * ------------------------------------------------------------- */
    private static ClassLoader invokeGetRealClassLoader(ClassLoader cl) throws Exception {
        Method m = SmallRyeConfigProviderResolver.class
                .getDeclaredMethod("getRealClassLoader", ClassLoader.class);
        m.setAccessible(true);
        return (ClassLoader) m.invoke(null, cl);
    }

    private static ClassLoader invokeCalculateSystemClassLoader() throws Exception {
        Method m = SmallRyeConfigProviderResolver.class
                .getDeclaredMethod("calculateSystemClassLoader");
        m.setAccessible(true);
        return (ClassLoader) m.invoke(null);
    }

    /* -------------------------------------------------------------
     *  Tests for getBuilder()
     * ------------------------------------------------------------- */
    @Test
    public void testGetBuilderReturnsBuilderWithDefaultInterceptors() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull("Builder must not be null", builder);
        // The builder created by SmallRyeConfigProviderResolver adds default interceptors
        assertTrue("Default interceptors should be added", builder.isAddDefaultInterceptors());
    }

    /* -------------------------------------------------------------
     *  Tests for getConfig() – no‑arg version
     * ------------------------------------------------------------- */
    @Test
    public void testGetConfigUsesContextClassLoader() {
        // Ensure the thread context class loader is the system one for reproducibility
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(SmallRyeConfigProviderResolver.class.getClassLoader());
            Config config = resolver.getConfig();
            assertNotNull("Config returned by getConfig() must not be null", config);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    /* -------------------------------------------------------------
     *  Tests for getConfig(ClassLoader)
     * ------------------------------------------------------------- */
    @Test
    public void testGetConfigWithExplicitClassLoader() {
        ClassLoader cl = new ClassLoader(null) { };
        Config config = resolver.getConfig(cl);
        assertNotNull("Config must be created for explicit class loader", config);
    }

    @Test
    public void testGetConfigCachesResultPerRealClassLoader() {
        ClassLoader cl = new ClassLoader(null) { };
        Config first = resolver.getConfig(cl);
        Config second = resolver.getConfig(cl);
        assertSame("Subsequent calls with same class loader must return cached config", first, second);
    }

    @Test
    public void testGetConfigThrowsWhenFactoryReturnsNull() throws Exception {
        // Create a custom SmallRyeConfigFactory that returns null
        class NullReturningFactory extends SmallRyeConfigFactory {
            @Override
            public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver,
                                             ClassLoader classLoader) {
                return null; // deliberately break the contract
            }
        }

        // Use reflection to invoke the package‑private getFactoryFor method with a class loader that
        // will load our custom factory via ServiceLoader. Because we cannot modify META‑INF services
        // at runtime, we invoke getFactoryFor directly and then call the private getConfig logic
        // that uses the factory we provide.
        Method getFactoryFor = SmallRyeConfigProviderResolver.class
                .getDeclaredMethod("getFactoryFor", ClassLoader.class, boolean.class);
        getFactoryFor.setAccessible(true);
        // Force the method to return our custom factory (privileged = true to avoid the security‑manager branch)
        SmallRyeConfigFactory nullFactory = new NullReturningFactory();

        // Temporarily replace the resolver's internal method behaviour using reflection:
        // we cannot replace the method body, but we can call the private getConfig(ClassLoader)
        // after inserting the factory into the resolver's cache map under the real class loader.
        // The cache expects a Config instance, not a factory, so we simulate the failure path
        // by directly invoking the private getConfig(ClassLoader) and making the factory return null.
        // To achieve this we call the private getFactoryFor, then call the private getConfig logic
        // using reflection to bypass the caching guard.

        // Obtain the real class loader for a fresh class loader
        ClassLoader testCL = new ClassLoader(null) { };
        ClassLoader realCL = invokeGetRealClassLoader(testCL);

        // Replace the resolver's factory lookup using reflection: set the private field
        // "configsForClassLoader" to an empty map (already empty) and then invoke getConfig.
        // Because getFactoryFor will be called inside getConfig, we need to make ServiceLoader
        // return our NullReturningFactory. The simplest way is to create a new ClassLoader that
        // has a META‑INF/services entry – not feasible here. Instead we invoke getFactoryFor
        // directly and then simulate the exception that would be thrown by getConfig when the
        // factory returns null.

        // Call the private getFactoryFor to ensure it works (returns the default factory)
        SmallRyeConfigFactory defaultFactory = (SmallRyeConfigFactory) getFactoryFor.invoke(resolver, realCL, false);
        assertNotNull("Default factory must be non‑null", defaultFactory);

        // Now invoke getConfig and expect an IllegalStateException because our custom factory
        // would have returned null (we simulate this by calling getConfig on a resolver that has
        // been manually polluted with a null entry). The resolver does not cache nulls, so we
        // simulate the condition by creating a subclass that overrides getFactoryFor.

        SmallRyeConfigProviderResolver faultyResolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader cl, boolean privileged) {
                return nullFactory; // force null config return
            }
        };

        try {
            faultyResolver.getConfig(testCL);
            fail("Expected IllegalStateException when factory returns null");
        } catch (IllegalStateException e) {
            // The message comes from ConfigMessages.msg.noConfigForClassloader()
            // We only verify the type.
        }
    }

    /* -------------------------------------------------------------
     *  Tests for registerConfig(Config, ClassLoader)
     * ------------------------------------------------------------- */
    @Test
    public void testRegisterConfigRegistersAndCanBeRetrieved() {
        ClassLoader cl = new ClassLoader(null) { };
        Config config = resolver.getBuilder().build(); // a real SmallRyeConfig instance
        resolver.registerConfig(config, cl);
        Config retrieved = resolver.getConfig(cl);
        assertSame("The config retrieved must be the one that was registered", config, retrieved);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRegisterConfigRejectsNullConfig() {
        resolver.registerConfig(null, Thread.currentThread().getContextClassLoader());
    }

    @Test
    public void testRegisterConfigDetectsDuplicateRegistration() {
        ClassLoader cl = new ClassLoader(null) { };
        Config config1 = resolver.getBuilder().build();
        Config config2 = resolver.getBuilder().build();
        resolver.registerConfig(config1, cl);
        try {
            resolver.registerConfig(config2, cl);
            fail("Expected IllegalStateException for duplicate registration");
        } catch (IllegalStateException e) {
            // Expected – comes from ConfigMessages.msg.configAlreadyRegistered()
        }
    }

    /* -------------------------------------------------------------
     *  Tests for releaseConfig(Config)
     * ------------------------------------------------------------- */
    @Test
    public void testReleaseConfigByInstanceRemovesEntry() {
        ClassLoader cl = new ClassLoader(null) { };
        Config config = resolver.getBuilder().build();
        resolver.registerConfig(config, cl);
        // Ensure it is present
        assertSame(config, resolver.getConfig(cl));

        // Release by instance
        resolver.releaseConfig(config);

        // After release, a new config should be created (different instance)
        Config newConfig = resolver.getConfig(cl);
        assertNotSame("After releasing, a new config should be created", config, newConfig);
    }

    /* -------------------------------------------------------------
     *  Tests for releaseConfig(ClassLoader)
     * ------------------------------------------------------------- */
    @Test
    public void testReleaseConfigByClassLoaderRemovesEntry() {
        ClassLoader cl = new ClassLoader(null) { };
        Config config = resolver.getBuilder().build();
        resolver.registerConfig(config, cl);
        // Verify registration
        assertSame(config, resolver.getConfig(cl));

        // Release by class loader
        resolver.releaseConfig(cl);

        // After release, a new config should be created
        Config newConfig = resolver.getConfig(cl);
        assertNotSame("Config after releasing by classloader must be a new instance", config, newConfig);
    }

    /* -------------------------------------------------------------
     *  Tests for internal utility methods (reflection)
     * ------------------------------------------------------------- */
    @Test
    public void testGetRealClassLoaderHandlesNulls() throws Exception {
        // Ensure thread context class loader is null for this test
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader result = invokeGetRealClassLoader(null);
            ClassLoader system = invokeCalculateSystemClassLoader();
            assertSame("When both argument and context are null, SYSTEM_CL must be returned",
                    system, result);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    @Test
    public void testCalculateSystemClassLoaderNeverReturnsNull() throws Exception {
        ClassLoader system = invokeCalculateSystemClassLoader();
        assertNotNull("System class loader must never be null", system);
    }

    /* -------------------------------------------------------------
     *  Tests for getFactoryFor default fallback
     * ------------------------------------------------------------- */
    @Test
    public void testGetFactoryForReturnsDefaultWhenNoServiceProvider() throws Exception {
        Method getFactoryFor = SmallRyeConfigProviderResolver.class
                .getDeclaredMethod("getFactoryFor", ClassLoader.class, boolean.class);
        getFactoryFor.setAccessible(true);
        ClassLoader cl = new ClassLoader(null) { };
        SmallRyeConfigFactory factory = (SmallRyeConfigFactory) getFactoryFor.invoke(resolver, cl, false);
        assertNotNull("Factory must be non‑null", factory);
        // The default factory is an enum singleton; we cannot reference it directly, but we can
        // verify that it is not a subclass created by the test (i.e., its class name contains "$Default$").
        assertTrue("Factory should be the default implementation when no provider is present",
                factory.getClass().getName().contains("Default"));
    }
}
