package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Comprehensive unit tests for {@link SmallRyeConfigProviderResolver}.
 */
public class SmallRyeConfigProviderResolverTest {

    private ClassLoader originalContextClassLoader;

    @Before
    public void setUp() {
        // Preserve the original context class loader so we can restore it after each test.
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @After
    public void tearDown() {
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    /**
     * Verify that {@code getRealClassLoader(null)} falls back to the current thread's context
     * class loader when it is set.
     */
    @Test
    public void testGetRealClassLoader_usesContextClassLoader() {
        ClassLoader custom = new ClassLoader(null) { };
        Thread.currentThread().setContextClassLoader(custom);
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame("Should return the thread context class loader", custom, result);
    }

    /**
     * Verify that {@code getRealClassLoader(null)} returns {@code SYSTEM_CL}
     * when the thread context class loader is {@code null}.
     */
    @Test
    public void testGetRealClassLoader_fallbackToSystemClassLoader() {
        Thread.currentThread().setContextClassLoader(null);
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame("Should fall back to SYSTEM_CL when no context class loader is present",
                SmallRyeConfigProviderResolver.SYSTEM_CL, result);
    }

    /**
     * Verify that {@code getRealClassLoader(non‑null)} simply returns the supplied
     * class loader.
     */
    @Test
    public void testGetRealClassLoader_givenNonNull() {
        ClassLoader supplied = new ClassLoader(null) { };
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(supplied);
        assertSame("Should return the supplied class loader unchanged", supplied, result);
    }

    /**
     * The default builder must have default interceptors enabled.
     */
    @Test
    public void testGetBuilder_hasDefaultInterceptors() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertTrue("Builder should have default interceptors added", builder.isAddDefaultInterceptors());
    }

    /**
     * Register a config for a specific class loader and ensure that {@code getConfig}
     * returns the same instance.
     */
    @Test
    public void testRegisterAndGetConfig_successful() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = new ClassLoader(null) { };
        SmallRyeConfig config = resolver.getBuilder().build();

        resolver.registerConfig(config, cl);
        Config retrieved = resolver.getConfig(cl);
        assertSame("The retrieved config must be the one that was registered", config, retrieved);
    }

    /**
     * Registering a {@code null} config must throw {@code IllegalArgumentException}
     * as defined by {@link ConfigMessages#configIsNull()}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testRegisterConfig_nullConfig() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        resolver.registerConfig(null, Thread.currentThread().getContextClassLoader());
    }

    /**
     * Registering a second config for the same class loader must fail with
     * {@code IllegalStateException} as defined by {@link ConfigMessages#configAlreadyRegistered()}.
     */
    @Test
    public void testRegisterConfig_duplicateFails() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = new ClassLoader(null) { };
        SmallRyeConfig first = resolver.getBuilder().build();
        SmallRyeConfig second = resolver.getBuilder().build();

        resolver.registerConfig(first, cl);
        try {
            resolver.registerConfig(second, cl);
            fail("Expected an IllegalStateException because a config is already registered for this class loader");
        } catch (IllegalStateException e) {
            // Verify that the exception comes from the expected message bundle.
            assertThat(e.getMessage(), not(isEmptyOrNullString()));
        }
    }

    /**
     * After releasing a config by instance, a subsequent {@code getConfig}
     * call must produce a *new* config (i.e. not the released one).
     */
    @Test
    public void testReleaseConfig_byInstance() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = new ClassLoader(null) { };
        SmallRyeConfig config = resolver.getBuilder().build();

        resolver.registerConfig(config, cl);
        resolver.releaseConfig(config);

        Config newConfig = resolver.getConfig(cl);
        assertNotSame("A new config instance should be created after release by instance", config, newConfig);
    }

    /**
     * After releasing a config by class loader, a subsequent {@code getConfig}
     * call must produce a *new* config.
     */
    @Test
    public void testReleaseConfig_byClassLoader() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = new ClassLoader(null) { };
        SmallRyeConfig config = resolver.getBuilder().build();

        resolver.registerConfig(config, cl);
        resolver.releaseConfig(cl);

        Config newConfig = resolver.getConfig(cl);
        assertNotSame("A new config instance should be created after release by class loader", config, newConfig);
    }

    /**
     * The default {@code getFactoryFor} should never return {@code null}
     * and its {@code getConfigFor} must produce a usable {@link Config}
     * instance.
     */
    @Test
    public void testGetFactoryFor_defaultFactoryProducesConfig() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        SmallRyeConfigFactory factory = resolver.getFactoryFor(cl, false);
        assertNotNull("Factory must not be null", factory);

        Config cfg = factory.getConfigFor(resolver, cl);
        assertNotNull("Factory should produce a non‑null Config", cfg);
        assertTrue("Produced Config should be an instance of SmallRyeConfig", cfg instanceof SmallRyeConfig);
    }

    /**
     * When a {@link SmallRyeConfigFactory} returns {@code null} from
     * {@code getConfigFor}, the resolver must throw the exception defined
     * by {@link ConfigMessages#noConfigForClassloader()}.
     */
    @Test
    public void testGetConfig_factoryReturnsNull_throwsException() {
        // Subclass the resolver to inject a factory that deliberately returns null.
        class NullReturningResolver extends SmallRyeConfigProviderResolver {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                return new SmallRyeConfigFactory() {
                    @Override
                    public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver,
                                                      ClassLoader loader) {
                        return null; // Force the null‑config path
                    }
                };
            }
        }

        SmallRyeConfigProviderResolver resolver = new NullReturningResolver();
        ClassLoader cl = new ClassLoader(null) { };
        try {
            resolver.getConfig(cl);
            fail("Expected IllegalStateException because the factory returned null");
        } catch (IllegalStateException e) {
            // Verify that the exception originates from the expected message bundle.
            IllegalStateException expected = ConfigMessages.msg.noConfigForClassloader();
            assertEquals(expected.getMessage(), e.getMessage());
        }
    }

    /**
     * Verify that {@code getConfig()} without arguments delegates to the
     * context class loader variant.
     */
    @Test
    public void testGetConfig_noArgumentDelegatesToContextClassLoader() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        // Ensure a known context class loader is set.
        ClassLoader cl = new ClassLoader(null) { };
        Thread.currentThread().setContextClassLoader(cl);

        Config viaNoArg = resolver.getConfig();
        Config viaClsArg = resolver.getConfig(cl);

        assertSame("Both calls must return the same Config instance", viaClsArg, viaNoArg);
    }
}
