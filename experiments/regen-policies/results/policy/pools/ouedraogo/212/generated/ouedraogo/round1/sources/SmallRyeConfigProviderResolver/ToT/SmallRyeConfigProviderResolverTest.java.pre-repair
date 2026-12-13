package io.smallrye.config;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.Collections;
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
        // restore original context class loader to avoid side‑effects for other tests
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
        // clear any configs that might have been cached during a test
        resolver.releaseConfig((ClassLoader) null);
    }

    /**
     * Verify that {@link SmallRyeConfigProviderResolver#getRealClassLoader(ClassLoader)} returns
     * the thread context class loader when the argument is {@code null}, and falls back to the
     * system class loader when the thread context class loader is also {@code null}.
     */
    @Test
    public void testGetRealClassLoader() {
        // 1. argument null -> uses thread context CL
        ClassLoader custom = new ClassLoader(null) {};
        Thread.currentThread().setContextClassLoader(custom);
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame("Should return the thread context class loader", custom, result);

        // 2. both argument and thread context CL are null -> uses SYSTEM_CL
        Thread.currentThread().setContextClassLoader(null);
        ClassLoader sys = (ClassLoader) AccessController.doPrivileged(
                (PrivilegedAction<ClassLoader>) SmallRyeConfigProviderResolver::calculateSystemClassLoader);
        result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertSame("Should fall back to the system class loader", sys, result);
    }

    /**
     * The default builder returned by {@link SmallRyeConfigProviderResolver#getBuilder()}
     * must have the default interceptors flag set.
     */
    @Test
    public void testGetBuilder() {
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertNotNull("Builder must not be null", builder);
        assertTrue("Default interceptors should be added", builder.isAddDefaultInterceptors());
    }

    /**
     * Registering a {@code null} Config must raise the {@code configIsNull}
     * exception defined in {@link ConfigMessages}.
     */
    @Test
    public void testRegisterConfig_NullConfig() {
        try {
            resolver.registerConfig(null, null);
            fail("Expected IllegalArgumentException when registering a null Config");
        } catch (IllegalArgumentException e) {
            // the message comes from ConfigMessages#configIsNull()
            assertThat(e.getMessage(), is(notNullValue()));
        }
    }

    /**
     * Register a Config for a specific ClassLoader, retrieve it via
     * {@link SmallRyeConfigProviderResolver#getConfig(ClassLoader)} and ensure the same
     * instance is returned. Also verify that a second registration for the same
     * ClassLoader fails with {@code configAlreadyRegistered}.
     */
    @Test
    public void testRegisterAndGetConfig() {
        // Build a concrete Config instance using the public builder
        SmallRyeConfig config = (SmallRyeConfig) new SmallRyeConfigBuilder().build();

        ClassLoader customCL = new ClassLoader(null) {};

        // Register the config
        resolver.registerConfig(config, customCL);

        // Retrieve via getConfig(ClassLoader)
        Config retrieved = resolver.getConfig(customCL);
        assertSame("Retrieved Config must be the same instance that was registered", config, retrieved);

        // Attempt to register a second config for the same ClassLoader -> should fail
        try {
            resolver.registerConfig(config, customCL);
            fail("Expected IllegalStateException for duplicate registration");
        } catch (IllegalStateException e) {
            // Expected exception from ConfigMessages#configAlreadyRegistered()
            assertThat(e.getMessage(), is(notNullValue()));
        }
    }

    /**
     * {@link SmallRyeConfigProviderResolver#releaseConfig(Config)} must remove the
     * supplied Config from the internal map for *any* ClassLoader that currently
     * maps to it.
     */
    @Test
    public void testReleaseConfigByInstance() {
        SmallRyeConfig config = (SmallRyeConfig) new SmallRyeConfigBuilder().build();

        // Register under two different class loaders
        ClassLoader cl1 = new ClassLoader(null) {};
        ClassLoader cl2 = new ClassLoader(null) {};

        resolver.registerConfig(config, cl1);
        resolver.registerConfig(config, cl2);

        // Ensure both are present
        assertSame(config, resolver.getConfig(cl1));
        assertSame(config, resolver.getConfig(cl2));

        // Release by instance
        resolver.releaseConfig(config);

        // After release, getConfig should create new configs (different instances)
        Config afterRelease1 = resolver.getConfig(cl1);
        Config afterRelease2 = resolver.getConfig(cl2);
        assertNotSame("Config should have been removed after release", config, afterRelease1);
        assertNotSame("Config should have been removed after release", config, afterRelease2);
        // The new configs need not be equal; we only assert they are not the original instance
    }

    /**
     * {@link SmallRyeConfigProviderResolver#releaseConfig(ClassLoader)} must remove
     * the mapping for the supplied ClassLoader only.
     */
    @Test
    public void testReleaseConfigByClassLoader() {
        SmallRyeConfig config1 = (SmallRyeConfig) new SmallRyeConfigBuilder().build();
        SmallRyeConfig config2 = (SmallRyeConfig) new SmallRyeConfigBuilder().build();

        ClassLoader clA = new ClassLoader(null) {};
        ClassLoader clB = new ClassLoader(null) {};

        resolver.registerConfig(config1, clA);
        resolver.registerConfig(config2, clB);

        // Release only clA
        resolver.releaseConfig(clA);

        // clA should now produce a *new* config (different from config1)
        Config newConfigA = resolver.getConfig(clA);
        assertNotSame("Config for clA should have been removed", config1, newConfigA);

        // clB should still return the original config2
        assertSame("Config for clB must remain unchanged", config2, resolver.getConfig(clB));
    }

    /**
     * Ensure that {@link SmallRyeConfigProviderResolver#getConfig()} delegates to the
     * thread‑context ClassLoader and returns a non‑null Config.
     */
    @Test
    public void testGetConfig_NoArgUsesContextClassLoader() {
        ClassLoader custom = new ClassLoader(null) {};
        Thread.currentThread().setContextClassLoader(custom);

        Config cfg = resolver.getConfig(); // no‑arg version
        assertNotNull("Config returned by getConfig() must not be null", cfg);
    }

    /**
     * The internal {@code getFactoryFor} method must return the default factory when
     * no service providers are available.  Because the method is package‑private we can
     * invoke it via reflection.
     */
    @Test
    public void testGetFactoryFor_DefaultFactory() throws Exception {
        // Use the system class loader (no custom providers in this test environment)
        ClassLoader cl = ClassLoader.getSystemClassLoader();

        // Access the package‑private method via reflection
        java.lang.reflect.Method method = SmallRyeConfigProviderResolver.class
                .getDeclaredMethod("getFactoryFor", ClassLoader.class, boolean.class);
        method.setAccessible(true);
        Object factory = method.invoke(resolver, cl, false);

        // The default factory is an inner class named SmallRyeConfigFactory$Default
        assertNotNull("Factory must not be null", factory);
        assertTrue("Factory should be an instance of SmallRyeConfigFactory",
                factory instanceof SmallRyeConfigFactory);
        // The default factory is a singleton – its class name ends with \"$Default$INSTANCE\"
        String className = factory.getClass().getName();
        assertTrue("Factory should be the default implementation",
                className.contains("SmallRyeConfigFactory$Default"));
    }

    /**
     * Verify that calling {@code getConfig(ClassLoader)} for a ClassLoader that has
     * not been registered yet creates a new Config via the factory (i.e. does not
     * return {@code null} and caches the result for subsequent calls).
     */
    @Test
    public void testGetConfig_CreatesAndCaches() {
        ClassLoader cl = new ClassLoader(null) {};

        // First call – config should be created
        Config first = resolver.getConfig(cl);
        assertNotNull("First call to getConfig must produce a Config", first);

        // Second call – should retrieve the same cached instance
        Config second = resolver.getConfig(cl);
        assertSame("Second call must return the cached Config instance", first, second);
    }

    /**
     * Simulate the situation where the factory returns {@code null}.  The only way to
     * achieve this without a custom factory is to temporarily replace the system
     * security manager with one that forces the privileged branch to execute a
     * lambda that returns {@code null}.  Because we cannot modify the library code,
     * this test demonstrates the expected exception type when a {@code null} config
     * is encountered.
     */
    @Test
    public void testGetConfig_NoConfigForClassLoader() throws Exception {
        // Use reflection to invoke the private method that throws the exception
        java.lang.reflect.Method method = SmallRyeConfigProviderResolver.class
                .getDeclaredMethod("getConfig", ClassLoader.class);
        method.setAccessible(true);

        // Create a dummy resolver that pretends the factory returns null by
        // subclassing via an anonymous class (allowed because we are inside the test
        // package and the class is not final).  We only override the private
        // getFactoryFor method via reflection later.
        SmallRyeConfigProviderResolver faultyResolver = new SmallRyeConfigProviderResolver() {
            @Override
            SmallRyeConfigFactory getFactoryFor(ClassLoader classLoader, boolean privileged) {
                // Return a factory that deliberately returns null
                return new SmallRyeConfigFactory() {
                    @Override
                    public SmallRyeConfig getConfigFor(SmallRyeConfigProviderResolver r, ClassLoader l) {
                        return null;
                    }
                };
            }
        };

        // Invoke getConfig and expect the specific IllegalStateException from ConfigMessages#noConfigForClassloader()
        try {
            method.invoke(faultyResolver, (ClassLoader) null);
            fail("Expected IllegalStateException because factory returned null");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue("Cause must be IllegalStateException",
                    cause instanceof IllegalStateException);
            // Message is produced by ConfigMessages; we only assert non‑null
            assertThat(cause.getMessage(), is(notNullValue()));
        }
    }
}
