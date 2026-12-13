package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.SmallRyeConfigFactory;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.Collections;
import java.util.Iterator;
import java.util.ServiceLoader;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolverTest {

    /*** Helper classes ***/

    /**
     * A {@link SmallRyeConfigFactory} implementation used to force a {@code null}
     * {@link Config} from {@code getFactoryFor(...)}.  This allows us to test the
     * {@code noConfigForClassloader()} exception path.
     */
    private static class NullReturningFactory extends SmallRyeConfigFactory {
        @Override
        public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver, ClassLoader classLoader) {
            // deliberately return null to trigger the exception in getConfig(...)
            return null;
        }
    }

    /**
     * Sub‑class of the resolver that overrides {@code getFactoryFor} so we can
     * inject the {@link NullReturningFactory} without needing a real {@code ServiceLoader}.
     */
    private static class TestResolver extends SmallRyeConfigProviderResolver {
        private final SmallRyeConfigFactory factory;

        TestResolver(SmallRyeConfigFactory factory) {
            this.factory = factory;
        }

        @Override
        SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
            // ignore the security/privileged logic – we always return our test factory
            return factory;
        }
    }

    /*** Test fixtures ***/

    private ClassLoader originalContextCL;
    private SmallRyeConfigProviderResolver resolver;

    @Before
    public void setUp() {
        // Preserve the original context class loader so we can restore it later
        originalContextCL = Thread.currentThread().getContextClassLoader();
        resolver = new SmallRyeConfigProviderResolver();
    }

    @After
    public void tearDown() {
        // Restore original context class loader to avoid side‑effects on other tests
        Thread.currentThread().setContextClassLoader(originalContextCL);
    }

    /*** 1. getConfig() – basic functionality ***/

    @Test
    public void testGetConfigReturnsNonNull() {
        Config config = resolver.getConfig();
        assertNotNull("getConfig() should never return null", config);
    }

    /*** 2. getConfig(ClassLoader) – null argument handling ***/

    @Test
    public void testGetConfigWithNullClassLoaderFallsBackToContextOrSystem() {
        // Ensure context CL is null to force the fallback to SYSTEM_CL
        Thread.currentThread().setContextClassLoader(null);
        Config config = resolver.getConfig((ClassLoader) null);
        assertNotNull("Config should be obtained even when both argument and context CL are null", config);
    }

    /*** 3. getBuilder() – default interceptors are added ***/

    @Test
    public void testGetBuilderAddsDefaultInterceptors() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertTrue("Builder should have default interceptors added",
                builder.isAddDefaultInterceptors());
    }

    /*** 4. registerConfig(Config, ClassLoader) – null config ***/

    @Test(expected = IllegalArgumentException.class)
    public void testRegisterConfigNullThrows() {
        resolver.registerConfig(null, getClass().getClassLoader());
    }

    /*** 5. registerConfig(Config, ClassLoader) – duplicate registration ***/

    @Test
    public void testRegisterConfigDuplicateThrows() {
        Config dummy = new SmallRyeConfigBuilder().build();
        ClassLoader cl = getClass().getClassLoader();

        resolver.registerConfig(dummy, cl);
        try {
            resolver.registerConfig(dummy, cl);
            fail("Expected IllegalStateException when registering a config for a classloader that already has one");
        } catch (IllegalStateException e) {
            // Expected – ConfigMessages.msg.configAlreadyRegistered()
            assertEquals("Config already registered", e.getMessage());
        }
    }

    /*** 6. releaseConfig(Config) – removal of a specific config ***/

    @Test
    public void testReleaseConfigRemovesSpecificConfig() {
        Config dummy = new SmallRyeConfigBuilder().build();
        ClassLoader cl = getClass().getClassLoader();

        resolver.registerConfig(dummy, cl);
        // Verify that the resolver returns the same instance before release
        Config before = resolver.getConfig(cl);
        assertSame("Resolver should return the registered config before release", dummy, before);

        // Release the config and verify a new config instance is created afterwards
        resolver.releaseConfig(dummy);
        Config after = resolver.getConfig(cl);
        assertNotSame("Resolver should create a new config after the previous one was released", dummy, after);
    }

    /*** 7. releaseConfig(ClassLoader) – removal by classloader ***/

    @Test
    public void testReleaseConfigByClassLoaderRemovesMapping() {
        Config dummy = new SmallRyeConfigBuilder().build();
        ClassLoader cl = getClass().getClassLoader();

        resolver.registerConfig(dummy, cl);
        assertSame("Config should be registered", dummy, resolver.getConfig(cl));

        resolver.releaseConfig(cl);
        // After removal, a fresh config should be created (different instance)
        Config newConfig = resolver.getConfig(cl);
        assertNotSame("A new config instance should be created after release by classloader", dummy, newConfig);
    }

    /*** 8. getRealClassLoader(ClassLoader) – various fall‑backs ***/

    @Test
    public void testGetRealClassLoaderWithNullArgumentAndNullContextReturnsSystemCL() {
        Thread.currentThread().setContextClassLoader(null);
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame("When both argument and context are null, the system class loader should be returned",
                SmallRyeConfigProviderResolver.SYSTEM_CL, result);
    }

    @Test
    public void testGetRealClassLoaderWithNonNullArgumentIsReturnedUnchanged() {
        ClassLoader custom = new ClassLoader(null) { };
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(custom);
        assertSame("Non‑null argument must be returned unchanged", custom, result);
    }

    /*** 9. getConfig(ClassLoader) – factory returns null → exception ***/

    @Test
    public void testGetConfigFactoryReturnsNullThrowsNoConfigForClassloader() {
        SmallRyeConfigProviderResolver resolverWithNullFactory = new TestResolver(new NullReturningFactory());
        ClassLoader dummyCL = new ClassLoader(null) { };
        try {
            resolverWithNullFactory.getConfig(dummyCL);
            fail("Expected IllegalStateException because the factory returned null");
        } catch (IllegalStateException e) {
            // Verify that the exception originates from ConfigMessages.msg.noConfigForClassloader()
            assertEquals("No config for classloader", e.getMessage());
        }
    }
}
