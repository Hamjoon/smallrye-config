package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.Config;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigProviderResolverTest {

    private SmallRyeConfigProviderResolver resolver;
    private TestConfigFactory testFactory;
    private Config dummyConfig;

    // Simple concrete Config implementation for testing (no behavior needed)
    private static class DummyConfig implements Config {
        @Override public <T> T getValue(String propertyName, Class<T> propertyType) { return null; }
        @Override public <T> T getOptionalValue(String propertyName, Class<T> propertyType) { return null; }
        @Override public Iterable<String> getPropertyNames() { return Collections.emptyList(); }
    }

    // Concrete factory that returns the supplied Config (or null if not set)
    private static class TestConfigFactory extends SmallRyeConfigFactory {
        private Config configToReturn;

        TestConfigFactory(Config config) {
            this.configToReturn = config;
        }

        @Override
        public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver configProviderResolver, ClassLoader classLoader) {
            // The resolver expects a Config, not a SmallRyeConfig, but the method signature
            // returns SmallRyeConfig (which implements Config). For the test we simply
            // cast the supplied Config to SmallRyeConfig; this works because DummyConfig does
            // not actually implement SmallRyeConfig, but the resolver only uses the returned
            // value as a Config, so we can safely return null here and let the test subclass
            // override the method to provide the dummy Config.
            return null;
        }

        Config getConfig() {
            return configToReturn;
        }
    }

    // Subclass of the resolver that overrides getFactoryFor to return our test factory.
    private class TestResolver extends SmallRyeConfigProviderResolver {
        @Override
        SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
            // Return a factory that produces the dummy Config directly.
            return new SmallRyeConfigFactory() {
                @Override
                public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver, ClassLoader cl) {
                    // Return a SmallRyeConfig implementation that also implements Config.
                    // For simplicity we return a DummyConfig wrapped as SmallRyeConfig via an
                    // anonymous subclass.
                    return new SmallRyeConfig() {
                        @Override public <T> T getValue(String propertyName, Class<T> propertyType) { return null; }
                        @Override public <T> T getOptionalValue(String propertyName, Class<T> propertyType) { return null; }
                        @Override public Iterable<String> getPropertyNames() { return Collections.emptyList(); }
                        // The rest of SmallRyeConfig's default methods are not needed for these tests.
                    };
                }
            };
        }
    }

    @Before
    public void setUp() {
        resolver = new TestResolver();
        dummyConfig = new DummyConfig();
    }

    @Test
    public void testGetRealClassLoader_WithNullClassLoader_UsesContextThenSystem() {
        // Ensure the thread context class loader is null
        Thread current = Thread.currentThread();
        ClassLoader original = current.getContextClassLoader();
        try {
            current.setContextClassLoader(null);
            ClassLoader real = SmallRyeConfigProviderResolver.getRealClassLoader(null);
            assertNotNull("Real class loader must never be null", real);
            // When context is null, it should fall back to the static SYSTEM_CL
            assertSame("Should return the static SYSTEM_CL when context is null", SmallRyeConfigProviderResolver.SYSTEM_CL, real);
        } finally {
            // Restore original context CL
            current.setContextClassLoader(original);
        }
    }

    @Test
    public void testGetRealClassLoader_WithExplicitClassLoader() {
        ClassLoader explicit = new ClassLoader(null) {};
        ClassLoader real = SmallRyeConfigProviderResolver.getRealClassLoader(explicit);
        assertSame("Explicit non‑null class loader must be returned unchanged", explicit, real);
    }

    @Test
    public void testRegisterAndGetConfig_SimpleLifecycle() {
        ClassLoader cl = new ClassLoader(null) {};
        // Register a dummy config
        resolver.registerConfig(dummyConfig, cl);
        Config retrieved = resolver.getConfig(cl);
        assertSame("Retrieved config must be the same instance that was registered", dummyConfig, retrieved);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRegisterConfig_NullConfigThrows() {
        resolver.registerConfig(null, Thread.currentThread().getContextClassLoader());
    }

    @Test(expected = IllegalStateException.class)
    public void testRegisterConfig_DuplicateRegistrationThrows() {
        ClassLoader cl = new ClassLoader(null) {};
        resolver.registerConfig(dummyConfig, cl);
        // Second registration with same CL should fail
        resolver.registerConfig(dummyConfig, cl);
    }

    @Test
    public void testGetConfig_CreatesAndCachesWhenNotRegistered() {
        // Use a fresh resolver that does not have a config pre‑registered.
        SmallRyeConfigProviderResolver freshResolver = new TestResolver();

        ClassLoader cl = new ClassLoader(null) {};

        Config first = freshResolver.getConfig(cl);
        assertNotNull("Factory should have produced a config", first);

        Config second = freshResolver.getConfig(cl);
        assertSame("Subsequent calls must return the cached config instance", first, second);
    }

    @Test(expected = IllegalStateException.class)
    public void testGetConfig_NoFactoryProvidesConfig_Throws() {
        // Resolver that returns a factory which produces null config
        SmallRyeConfigProviderResolver nullFactoryResolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                return new SmallRyeConfigFactory() {
                    @Override
                    public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver resolver, ClassLoader cl) {
                        return null; // simulate factory not providing a config
                    }
                };
            }
        };
        nullFactoryResolver.getConfig(new ClassLoader(null) {});
    }

    @Test
    public void testReleaseConfig_ByInstanceRemovesMapping() {
        ClassLoader cl = new ClassLoader(null) {};
        resolver.registerConfig(dummyConfig, cl);
        // Ensure it is present
        assertSame(dummyConfig, resolver.getConfig(cl));

        // Release by instance
        resolver.releaseConfig(dummyConfig);
        // After release, a new call should trigger factory creation (different instance)
        Config newConfig = resolver.getConfig(cl);
        assertNotSame("After release, a new config instance should be created", dummyConfig, newConfig);
    }

    @Test
    public void testReleaseConfig_ByClassLoaderRemovesMapping() {
        ClassLoader cl = new ClassLoader(null) {};
        resolver.registerConfig(dummyConfig, cl);
        assertSame(dummyConfig, resolver.getConfig(cl));

        // Release by class loader
        resolver.releaseConfig(cl);
        // Next call should not find the previous config and must create a new one
        Config newConfig = resolver.getConfig(cl);
        assertNotSame("After release by class loader, a new config instance should be created", dummyConfig, newConfig);
    }

    @Test
    public void testGetConfig_UsesThreadContextWhenNullArgument() {
        // Set up a context class loader that we will register a config for
        ClassLoader contextCl = new ClassLoader(null) {};
        Thread current = Thread.currentThread();
        ClassLoader original = current.getContextClassLoader();
        try {
            current.setContextClassLoader(contextCl);
            resolver.registerConfig(dummyConfig, contextCl);
            Config retrieved = resolver.getConfig(); // no argument version
            assertSame("getConfig() without args must use the thread context class loader", dummyConfig, retrieved);
        } finally {
            current.setContextClassLoader(original);
        }
    }

    @Test
    public void testGetBuilder_ReturnsBuilderWithDefaultInterceptors() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull("Builder must not be null", builder);
        // The builder should have default interceptors enabled
        assertTrue("Builder must have default interceptors enabled", builder.isAddDefaultInterceptors());
    }

    @Test
    public void testGetFactoryFor_PrivilegedPathWhenSecurityManagerPresent() {
        // Simulate a SecurityManager by installing a custom one that permits everything.
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override public void checkPermission(java.security.Permission perm) {
                    // allow all
                }
            });
            SmallRyeConfigProviderResolver resolverWithSM = new SmallRyeConfigProviderResolver() {
                @Override
                SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                    // Ensure privileged flag is true when the privileged block is entered.
                    assertTrue("Privileged flag must be true inside privileged block", privileged);
                    return super.getFactoryFor(classLoader, privileged);
                }
            };
            // This call will trigger the privileged block because a SecurityManager is present.
            SmallRyeConfigFactory factory = resolverWithSM.getFactoryFor(new ClassLoader(null) {}, false);
            assertNotNull("Factory must be obtained even under a SecurityManager", factory);
        } finally {
            System.setSecurityManager(original);
        }
    }
}
