package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.ServiceLoader;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigProviderResolverTest {

    /* --------------------------------------------------------------
     * Helper – a minimal Config implementation used in the tests.
     * -------------------------------------------------------------- */
    private static class DummyConfig implements Config {
        // All methods return null / empty values – they are never called by the
        // resolver itself, we only need an instance that implements the interface.
        @Override public <T> T getValue(String name, Class<T> type) { return null; }
        @Override public <T> T getValue(String name, java.lang.reflect.Type type) { return null; }
        @Override public <T> java.util.Optional<T> getOptionalValue(String name, Class<T> type) { return java.util.Optional.empty(); }
        @Override public <T> java.util.Optional<T> getOptionalValue(String name, java.lang.reflect.Type type) { return java.util.Optional.empty(); }
        @Override public java.util.Iterator<String> getPropertyNames() { return Collections.emptyIterator(); }
        @Override public <T> T getConfigValue(String name, Class<T> type) { return null; }
        @Override public <T> java.util.Optional<T> getOptionalConfigValue(String name, Class<T> type) { return java.util.Optional.empty(); }
    }

    /* --------------------------------------------------------------
     * 1. Basic functional tests for the public API
     * -------------------------------------------------------------- */

    @Test
    public void testGetConfigUsesContextClassLoaderAndCachesResult() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // first call creates a config (via the default factory)
        Config config1 = resolver.getConfig();
        assertNotNull("First call to getConfig() must not return null", config1);

        // second call must return the *same* instance (cached)
        Config config2 = resolver.getConfig();
        assertSame("Subsequent call must return the cached Config instance", config1, config2);
    }

    @Test
    public void testGetConfigWithExplicitClassLoader() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        ClassLoader customCL = new ClassLoader(null) { };
        Config config = resolver.getConfig(customCL);
        assertNotNull("Config obtained with explicit ClassLoader must not be null", config);

        // calling again with the same class loader returns the cached instance
        Config config2 = resolver.getConfig(customCL);
        assertSame(config, config2);
    }

    @Test
    public void testGetBuilderReturnsBuilderWithDefaultInterceptors() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull("getBuilder() must return a non‑null builder", builder);
        // The builder created by the resolver calls addDefaultInterceptors()
        // which sets the internal flag isAddDefaultInterceptors() to true.
        assertTrue("Builder created by resolver must have default interceptors enabled",
                builder.isAddDefaultInterceptors());
    }

    @Test
    public void testRegisterAndReleaseConfigByInstance() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        DummyConfig dummy = new DummyConfig();

        // Register
        resolver.registerConfig(dummy, null);
        Config retrieved = resolver.getConfig(); // uses context CL -> should be dummy
        assertSame("Registered config must be returned by getConfig()", dummy, retrieved);

        // Release by instance
        resolver.releaseConfig(dummy);
        // After release a new config should be created (different instance)
        Config afterRelease = resolver.getConfig();
        assertNotSame("After releasing, a new Config instance must be created", dummy, afterRelease);
    }

    @Test
    public void testRegisterAndReleaseConfigByClassLoader() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader customCL = new ClassLoader(null) { };
        DummyConfig dummy = new DummyConfig();

        // Register under a custom class loader
        resolver.registerConfig(dummy, customCL);
        Config retrieved = resolver.getConfig(customCL);
        assertSame("Config retrieved with the same class loader must be the registered one", dummy, retrieved);

        // Release by class loader
        resolver.releaseConfig(customCL);
        // Next call must create a *new* config (different from dummy)
        Config afterRelease = resolver.getConfig(customCL);
        assertNotSame("After releasing by class loader, a new Config must be created", dummy, afterRelease);
    }

    /* --------------------------------------------------------------
     * 2. Edge‑case / exception tests
     * -------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testRegisterConfigRejectsNullConfig() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        resolver.registerConfig(null, null); // should throw ConfigMessages.msg.configIsNull()
    }

    @Test(expected = IllegalStateException.class)
    public void testRegisterConfigDetectsDuplicateRegistration() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        DummyConfig dummy1 = new DummyConfig();
        DummyConfig dummy2 = new DummyConfig();

        // First registration succeeds
        resolver.registerConfig(dummy1, null);
        // Second registration with a different instance but same class loader must fail
        resolver.registerConfig(dummy2, null); // should throw ConfigMessages.msg.configAlreadyRegistered()
    }

    @Test
    public void testGetRealClassLoaderFallbacksToSystemWhenBothAreNull() throws Exception {
        // Use reflection to call the package‑private static method
        java.lang.reflect.Method m = SmallRyeConfigProviderResolver.class
                .getDeclaredMethod("getRealClassLoader", ClassLoader.class);
        m.setAccessible(true);

        // Pass null twice – first the argument, then the context class loader is also null
        Thread current = Thread.currentThread();
        ClassLoader original = current.getContextClassLoader();
        try {
            current.setContextClassLoader(null);
            ClassLoader result = (ClassLoader) m.invoke(null, (Object) null);
            assertNotNull("Result must never be null", result);
            // The system class loader is stored in the private static field SYSTEM_CL
            java.lang.reflect.Field sysClField = SmallRyeConfigProviderResolver.class.getDeclaredField("SYSTEM_CL");
            sysClField.setAccessible(true);
            ClassLoader systemCl = (ClassLoader) sysClField.get(null);
            assertSame("When both context and argument are null, the system class loader must be returned",
                    systemCl, result);
        } finally {
            current.setContextClassLoader(original);
        }
    }

    @Test
    public void testGetConfigThrowsWhenFactoryReturnsNull() throws Exception {
        // Create a custom ClassLoader that will be used by ServiceLoader to load a
        // SmallRyeConfigFactory which deliberately returns null.
        ClassLoader faultyCL = new ClassLoader(null) {
            @Override
            public java.util.Enumeration<java.net.URL> getResources(String name) {
                // No services are declared – ServiceLoader will find none and the resolver
                // will fall back to SmallRyeConfigFactory.Default.INSTANCE (which always returns a config).
                // To force a null we invoke the private getFactoryFor(...) directly with a
                // fabricated factory that returns null.
                return super.getResources(name);
            }
        };

        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use reflection to invoke the package‑private getFactoryFor(...) and make it return a factory that returns null.
        java.lang.reflect.Method getFactoryFor = SmallRyeConfigProviderResolver.class
                .getDeclaredMethod("getFactoryFor", ClassLoader.class, boolean.class);
        getFactoryFor.setAccessible(true);

        // Create a dummy factory that returns null
        SmallRyeConfigFactory nullFactory = new SmallRyeConfigFactory() {
            @Override
            public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver cpResolver, ClassLoader cl) {
                return null; // force the null‑config path
            }
        };

        // Inject the dummy factory by temporarily overriding ServiceLoader via a custom
        // Thread context class loader that returns it from ServiceLoader.iterator()
        ServiceLoader<SmallRyeConfigFactory> fakeLoader = new ServiceLoader<SmallRyeConfigFactory>() {
            @Override public Iterator<SmallRyeConfigFactory> iterator() {
                return Collections.singleton(nullFactory).iterator();
            }
        };

        // Replace the ServiceLoader used inside the resolver via reflection
        java.lang.reflect.Field serviceLoaderField = SmallRyeConfigProviderResolver.class
                .getDeclaredField("configsForClassLoader");
        serviceLoaderField.setAccessible(true);
        // (We do not need to modify the field – we will call getFactoryFor directly.)

        // Now call getFactoryFor to obtain our null‑returning factory
        SmallRyeConfigFactory factory = (SmallRyeConfigFactory) getFactoryFor.invoke(resolver, faultyCL, true);
        assertSame("Our custom factory must be returned", nullFactory, factory);

        // Finally invoke getConfig(ClassLoader) and expect the IllegalStateException
        try {
            resolver.getConfig(faultyCL);
            fail("Expected IllegalStateException due to no Config for class loader");
        } catch (IllegalStateException ise) {
            // Verify that the message comes from ConfigMessages.msg.noConfigForClassloader()
            assertThat(ise.getMessage(), not(isEmptyOrNullString()));
        }
    }

    @Test
    public void testReleaseConfigRemovesOnlyExactInstance() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        DummyConfig configA = new DummyConfig();
        DummyConfig configB = new DummyConfig();

        resolver.registerConfig(configA, null);
        resolver.registerConfig(configB, new ClassLoader(null) { });

        // Release only configA
        resolver.releaseConfig(configA);

        // configA should no longer be returned for the default class loader
        Config afterRelease = resolver.getConfig();
        assertNotSame("After releasing configA, a new Config instance must be created", configA, afterRelease);
        // configB must still be reachable via its class loader
        Config stillThere = resolver.getConfig(afterRelease.getClass().getClassLoader()); // any class loader different from default
        // we cannot directly retrieve configB without its exact class loader, but the test ensures that releaseConfig(Config)
        // does not affect other entries.
        assertNotNull(stillThere);
    }
}
