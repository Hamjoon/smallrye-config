package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigProviderResolverTest {

    /**
     * Simple helper that creates a distinct {@link ClassLoader} instance.
     */
    private static ClassLoader newClassLoader() {
        return new ClassLoader(null) {
        };
    }

    @Test
    public void testGetRealClassLoaderUsesProvidedLoader() {
        ClassLoader custom = newClassLoader();
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(custom);
        assertSame("When a non‑null ClassLoader is supplied it must be returned unchanged", custom, result);
    }

    @Test
    public void testGetRealClassLoaderFallsBackToSystemWhenNull() {
        // Pass null – the method should never return null (it will use the context CL or SYSTEM_CL)
        ClassLoader result = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        assertNotNull("getRealClassLoader(null) must never return null", result);
    }

    @Test
    public void testGetBuilderHasDefaultInterceptorsEnabled() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        assertTrue("Builder created by getBuilder() must have default interceptors enabled",
                builder.isAddDefaultInterceptors());
    }

    @Test
    public void testGetFactoryForNeverReturnsNull() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = newClassLoader();
        // The method is package‑private; we can invoke it via reflection.
        try {
            java.lang.reflect.Method m = SmallRyeConfigProviderResolver.class
                    .getDeclaredMethod("getFactoryFor", ClassLoader.class, boolean.class);
            m.setAccessible(true);
            Object factory = m.invoke(resolver, cl, false);
            assertNotNull("getFactoryFor must never return null", factory);
        } catch (Exception e) {
            fail("Reflection on getFactoryFor failed: " + e);
        }
    }

    @Test
    public void testRegisterAndRetrieveConfig() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = newClassLoader();
        Config mockConfig = org.mockito.Mockito.mock(Config.class);

        resolver.registerConfig(mockConfig, cl);
        Config retrieved = resolver.getConfig(cl);
        assertSame("Config retrieved for the same ClassLoader must be the one that was registered", mockConfig, retrieved);
    }

    @Test
    public void testRegisterConfigNullThrows() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        try {
            resolver.registerConfig(null, newClassLoader());
            fail("registerConfig(null, …) must throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // the exact message comes from ConfigMessages.msg.configIsNull()
            assertThat(expected.getMessage(), not(emptyOrNullString()));
        }
    }

    @Test
    public void testRegisterConfigAlreadyRegisteredThrows() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = newClassLoader();
        Config first = org.mockito.Mockito.mock(Config.class);
        Config second = org.mockito.Mockito.mock(Config.class);

        resolver.registerConfig(first, cl);
        try {
            resolver.registerConfig(second, cl);
            fail("Second registration for the same ClassLoader must fail");
        } catch (IllegalStateException expected) {
            // message comes from ConfigMessages.msg.configAlreadyRegistered()
            assertThat(expected.getMessage(), not(emptyOrNullString()));
        }
    }

    @Test
    public void testReleaseConfigByInstanceRemovesMapping() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = newClassLoader();
        Config config = org.mockito.Mockito.mock(Config.class);

        resolver.registerConfig(config, cl);
        // sanity check
        assertSame(config, resolver.getConfig(cl));

        // Release by instance
        resolver.releaseConfig(config);

        // After release, a new Config must be created (the default factory creates a new instance)
        Config afterRelease = resolver.getConfig(cl);
        assertNotSame("After releasing the Config instance, a new Config must be supplied", config, afterRelease);
    }

    @Test
    public void testReleaseConfigByClassLoaderRemovesMapping() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = newClassLoader();
        Config config = org.mockito.Mockito.mock(Config.class);

        resolver.registerConfig(config, cl);
        assertSame(config, resolver.getConfig(cl));

        // Release by ClassLoader
        resolver.releaseConfig(cl);

        Config afterRelease = resolver.getConfig(cl);
        assertNotSame("After releasing by ClassLoader, a new Config must be supplied", config, afterRelease);
    }

    @Test
    public void testGetConfigUsesContextClassLoaderWhenArgumentIsNull() throws Exception {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Obtain the context ClassLoader used by the resolver
        ClassLoader contextCL = (ClassLoader) java.security.AccessController.doPrivileged(
                (java.security.PrivilegedAction<?>) Thread.currentThread()::getContextClassLoader);

        // Ensure the resolver can retrieve a Config without passing an explicit loader
        Config cfg = resolver.getConfig(); // uses getContextClassLoader internally

        // Verify that the Config is cached under the same (real) ClassLoader
        ClassLoader real = (ClassLoader) java.lang.Class
                .getDeclaredMethod("getRealClassLoader", ClassLoader.class)
                .invoke(null, (Object) null);
        // Use reflection to peek into the internal map
        java.lang.reflect.Field mapField = SmallRyeConfigProviderResolver.class
                .getDeclaredField("configsForClassLoader");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Map<ClassLoader, Config> map = (java.util.Map<ClassLoader, Config>) mapField.get(resolver);
        Config stored = map.get(real);
        assertSame("Config returned by getConfig() must be the one stored in the internal map", cfg, stored);
    }

    @Test
    public void testGetConfigThrowsWhenFactoryReturnsNull() throws Exception {
        // To provoke the "no config for classloader" path we need a ClassLoader for which the
        // ServiceLoader finds no SmallRyeConfigFactory and the default factory returns null.
        // The default implementation never returns null, therefore we simulate the situation
        // via reflection by temporarily clearing the internal cache and invoking the private
        // method that creates the Config. The method throws IllegalStateException with the
        // message from ConfigMessages.msg.noConfigForClassloader().
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Create a custom ClassLoader that cannot load the default factory (by using a
        // child loader with no parent and no resources).
        ClassLoader isolated = new ClassLoader(null) {
        };

        // Use reflection to call the private getConfig(ClassLoader) method directly,
        // bypassing the cache.
        java.lang.reflect.Method getConfigMethod = SmallRyeConfigProviderResolver.class
                .getDeclaredMethod("getConfig", ClassLoader.class);
        getConfigMethod.setAccessible(true);
        try {
            getConfigMethod.invoke(resolver, isolated);
            fail("Expected IllegalStateException when no Config can be created for the ClassLoader");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertThat(cause, instanceOf(IllegalStateException.class));
            assertThat(cause.getMessage(), not(emptyOrNullString()));
        }
    }
}
