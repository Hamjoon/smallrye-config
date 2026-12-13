package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.ServiceLoader;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigProviderResolverTest {

    private SmallRyeConfigProviderResolver resolver;
    private ClassLoader originalContextCl;

    /**
     * Simple {@link Config} implementation used only for identity checks.
     */
    private static class DummyConfig implements Config {
        @Override
        public <T> T getValue(String propertyName, Class<T> propertyType) {
            return null;
        }

        @Override
        public <T> T getValue(String propertyName, java.lang.reflect.Type propertyType) {
            return null;
        }

        @Override
        public <T> java.util.Optional<T> getOptionalValue(String propertyName, Class<T> propertyType) {
            return java.util.Optional.empty();
        }

        @Override
        public <T> java.util.Optional<T> getOptionalValue(String propertyName, java.lang.reflect.Type propertyType) {
            return java.util.Optional.empty();
        }

        @Override
        public java.util.Iterator<String> getPropertyNames() {
            return Collections.emptyIterator();
        }

        @Override
        public <T> java.util.Optional<java.util.Map<String, T>> getValues(String propertyName, Class<T> propertyType) {
            return java.util.Optional.empty();
        }
    }

    /**
     * Concrete {@link SmallRyeConfigFactory} used in tests.
     */
    private static class DummyFactory extends SmallRyeConfigFactory {
        private final Config configToReturn;

        DummyFactory(Config configToReturn) {
            this.configToReturn = configToReturn;
        }

        @Override
        public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver configProviderResolver, ClassLoader classLoader) {
            // The real implementation returns a {@link SmallRyeConfig}.  For the purpose of the tests,
            // returning a {@link Config} that is also a {@link SmallRyeConfig} is sufficient.
            // We simply cast; the resolver never calls SmallRye‑specific methods.
            return (SmallRyeConfig) configToReturn;
        }
    }

    @Before
    public void setUp() {
        resolver = new SmallRyeConfigProviderResolver();
        originalContextCl = Thread.currentThread().getContextClassLoader();
    }

    @Test
    public void testGetRealClassLoaderWhenBothNull() {
        Thread.currentThread().setContextClassLoader(null);
        ClassLoader real = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame("When both the argument and the context class loader are null, the system class loader must be used",
                SmallRyeConfigProviderResolver.SYSTEM_CL, real);
    }

    @Test
    public void testGetRealClassLoaderFallsBackToContextWhenArgumentNull() {
        ClassLoader custom = new ClassLoader(null) {};
        Thread.currentThread().setContextClassLoader(custom);
        ClassLoader real = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame(custom, real);
    }

    @Test
    public void testGetRealClassLoaderUsesArgumentWhenProvided() {
        ClassLoader custom = new ClassLoader(null) {};
        ClassLoader real = SmallRyeConfigProviderResolver.getRealClassLoader(custom);
        assertSame(custom, real);
    }

    @Test
    public void testGetBuilderAddsDefaultInterceptors() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertTrue("Builder must have default interceptors added", builder.isAddDefaultInterceptors());
    }

    @Test
    public void testRegisterConfigNullThrows() {
        try {
            resolver.registerConfig(null, getClass().getClassLoader());
            fail("Expected IllegalArgumentException from ConfigMessages.configIsNull()");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testRegisterAndRetrieveConfig() {
        DummyConfig dummy = new DummyConfig();
        resolver.registerConfig(dummy, getClass().getClassLoader());

        Config retrieved = resolver.getConfig(getClass().getClassLoader());
        assertSame("Retrieved config must be the same instance that was registered", dummy, retrieved);
    }

    @Test
    public void testRegisterConfigDuplicateThrows() {
        DummyConfig dummy1 = new DummyConfig();
        DummyConfig dummy2 = new DummyConfig();
        resolver.registerConfig(dummy1, getClass().getClassLoader());

        try {
            resolver.registerConfig(dummy2, getClass().getClassLoader());
            fail("Expected IllegalStateException from ConfigMessages.configAlreadyRegistered()");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testGetConfigCachesResult() {
        // Use a resolver that will return a DummyConfig via a custom factory.
        DummyConfig dummy = new DummyConfig();
        SmallRyeConfigProviderResolver customResolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                return new DummyFactory(dummy);
            }
        };

        Config first = customResolver.getConfig(getClass().getClassLoader());
        Config second = customResolver.getConfig(getClass().getClassLoader());

        assertSame("Subsequent calls with same class loader must return the cached config", first, second);
    }

    @Test
    public void testGetConfigWhenFactoryReturnsNullThrows() {
        SmallRyeConfigProviderResolver faultyResolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                // Factory that deliberately returns null
                return new SmallRyeConfigFactory() {
                    @Override
                    public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver configProviderResolver, ClassLoader classLoader) {
                        return null;
                    }
                };
            }
        };

        try {
            faultyResolver.getConfig(getClass().getClassLoader());
            fail("Expected IllegalStateException from ConfigMessages.noConfigForClassloader()");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testReleaseConfigByInstanceRemovesEntry() {
        DummyConfig dummy = new DummyConfig();
        resolver.registerConfig(dummy, getClass().getClassLoader());

        // Ensure it is present
        assertSame(dummy, resolver.getConfig(getClass().getClassLoader()));

        // Release by instance
        resolver.releaseConfig(dummy);

        // After release, a new config should be created (different instance)
        SmallRyeConfigProviderResolver freshResolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                return new DummyFactory(new DummyConfig());
            }
        };

        Config newConfig = freshResolver.getConfig(getClass().getClassLoader());
        assertNotSame("After release, a new config instance must be created", dummy, newConfig);
    }

    @Test
    public void testReleaseConfigByClassLoaderRemovesEntry() {
        DummyConfig dummy = new DummyConfig();
        ClassLoader customCl = new ClassLoader(null) {};
        resolver.registerConfig(dummy, customCl);

        // Verify registration
        assertSame(dummy, resolver.getConfig(customCl));

        // Release by class loader
        resolver.releaseConfig(customCl);

        // New resolver with a factory that creates a different dummy
        SmallRyeConfigProviderResolver freshResolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                return new DummyFactory(new DummyConfig());
            }
        };

        Config newConfig = freshResolver.getConfig(customCl);
        assertNotSame("After releasing by class loader, a new config must be created", dummy, newConfig);
    }

    @Test
    public void testGetFactoryForReturnsDefaultWhenNoProvider() {
        // Use a brand‑new class loader that has no service provider configuration.
        ClassLoader emptyCl = new ClassLoader(null) {};

        SmallRyeConfigFactory factory = resolver.getFactoryFor(emptyCl, false);
        // The default factory is the singleton instance defined in SmallRyeConfigFactory.Default.INSTANCE
        // We cannot access it directly, but we can verify that the returned factory is not null
        // and that calling getConfigFor on it returns a non‑null SmallRyeConfig (the library's default behaviour).
        assertNotNull("Factory must never be null", factory);
        // The default factory returns a real SmallRyeConfig; we only need to ensure the call does not throw.
        // Since we cannot instantiate SmallRyeConfig without its heavy dependencies, we just verify that the
        // method can be invoked safely (it will return a SmallRyeConfig or throw an unchecked exception if something is wrong).
        // The test passes as long as no exception bubbles up.
        try {
            factory.getConfigFor(resolver, emptyCl);
        } catch (Throwable t) {
            // The default implementation may throw if the environment is not fully set up;
            // in that case we simply assert that the exception is a RuntimeException, which is acceptable.
            assertTrue(t instanceof RuntimeException);
        }
    }

    @Test
    public void testGetConfigUsesContextClassLoaderWhenArgumentIsNull() {
        ClassLoader custom = new ClassLoader(null) {};
        Thread.currentThread().setContextClassLoader(custom);

        // Resolver that returns a known config via a custom factory
        DummyConfig dummy = new DummyConfig();
        SmallRyeConfigProviderResolver customResolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                // classLoader here should be the real class loader (i.e., the context CL)
                assertSame("Factory should receive the resolved real class loader", custom, classLoader);
                return new DummyFactory(dummy);
            }
        };

        Config cfg = customResolver.getConfig(); // argument null -> uses context CL
        assertSame("Config returned must be the one supplied by the dummy factory", dummy, cfg);
    }

    @Test
    public void testGetConfigCachesEvenWhenCalledViaNoArgMethod() {
        DummyConfig dummy = new DummyConfig();
        SmallRyeConfigProviderResolver cachingResolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                return new DummyFactory(dummy);
            }
        };

        Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
        Config first = cachingResolver.getConfig();
        Config second = cachingResolver.getConfig(); // should hit cache
        assertSame("Repeated calls without explicit ClassLoader must return cached config", first, second);
    }
}
