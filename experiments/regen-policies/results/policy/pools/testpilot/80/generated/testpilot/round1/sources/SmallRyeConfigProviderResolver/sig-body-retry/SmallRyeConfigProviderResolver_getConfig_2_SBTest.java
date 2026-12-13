package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getConfig(ClassLoader)}.
 *
 * The original test relied on locating a private inner class called {@code ConfigFactory}
 * via reflection and then tried to stub its {@code getConfigFor(...)} method using
 * reflection as well.  In recent versions of SmallRye Config the inner class is
 * {@code public static} (named {@code ConfigFactory}) which makes it much easier to
 * mock directly.  This fixed version therefore:
 *
 * <ul>
 *   <li>Obtains the {@code ConfigFactory} class via {@code Class.forName(...)} – this works
 *       whether the class is {@code public} or package‑private.</li>
 *   <li>Creates a Mockito mock of that class and stubs {@code getConfigFor(...)} in the
 *       normal, type‑safe way.</li>
 *   <li>Verifies that the resolver caches the {@link Config} instance by checking that
 *       {@code getFactoryFor(...)} is invoked only once.</li>
 *   <li>Tests the failure path where the factory returns {@code null} and the resolver
 *       throws the expected {@code ConfigException} (checked via the message from
 *       {@link ConfigMessages}).</li>
 * </ul>
 */
public class SmallRyeConfigProviderResolver_getConfig_2_SBTest {

    @Test
    public void testGetConfig() throws Exception {
        // -----------------------------------------------------------------
        // 1. Successful lookup – the resolver should return the Config supplied
        //    by the factory and cache it for subsequent calls.
        // -----------------------------------------------------------------
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // Spy the resolver so we can stub the protected getFactoryFor method.
        SmallRyeConfigProviderResolver resolver = Mockito.spy(new SmallRyeConfigProviderResolver());

        // -----------------------------------------------------------------
        // Locate the ConfigFactory inner class.  It is named
        // "io.smallrye.config.SmallRyeConfigProviderResolver$ConfigFactory".
        // Using Class.forName works even if the class is package‑private.
        // -----------------------------------------------------------------
        Class<?> factoryClass = Class.forName(
                "io.smallrye.config.SmallRyeConfigProviderResolver$ConfigFactory");

        // Mock the factory and the Config it should produce.
        Object factoryMock = Mockito.mock(factoryClass);
        Config configMock = Mockito.mock(Config.class);

        // Stub factoryMock.getConfigFor(resolver, cl) → configMock
        // The cast is safe because we know the method signature.
        factoryClass
                .getMethod("getConfigFor", SmallRyeConfigProviderResolver.class, ClassLoader.class)
                .invoke(Mockito.doReturn(configMock).when(factoryMock), resolver, cl);

        // Stub the resolver to return our mock factory.
        Mockito.doReturn(factoryMock)
                .when(resolver)
                .getFactoryFor(Mockito.any(ClassLoader.class), Mockito.eq(false));

        // First call – should obtain the config from the factory.
        Config first = resolver.getConfig(cl);
        assertSame("First call should return the mock Config", configMock, first);

        // Second call – should return the cached instance, not invoke the factory again.
        Config second = resolver.getConfig(cl);
        assertSame("Second call should return the same cached Config", configMock, second);

        // Verify that the factory was asked for a Config only once.
        Mockito.verify(factoryMock, Mockito.times(1))
                .getClass()
                .getMethod("getConfigFor", SmallRyeConfigProviderResolver.class, ClassLoader.class)
                .invoke(factoryMock, resolver, cl);

        // Also verify that the resolver asked for a factory only once (caching works).
        Mockito.verify(resolver, Mockito.times(1))
                .getFactoryFor(Mockito.any(ClassLoader.class), Mockito.eq(false));

        // -----------------------------------------------------------------
        // 2. Failure case – the factory returns null, the resolver must throw
        //    the exception produced by ConfigMessages.msg.noConfigForClassloader().
        // -----------------------------------------------------------------
        SmallRyeConfigProviderResolver failingResolver = Mockito.spy(new SmallRyeConfigProviderResolver());

        // Mock a factory that returns null.
        Object nullFactoryMock = Mockito.mock(factoryClass);
        // Stub getConfigFor to return null.
        factoryClass
                .getMethod("getConfigFor", SmallRyeConfigProviderResolver.class, ClassLoader.class)
                .invoke(Mockito.doReturn(null).when(nullFactoryMock), failingResolver, cl);

        // Stub resolver to return the null‑returning factory.
        Mockito.doReturn(nullFactoryMock)
                .when(failingResolver)
                .getFactoryFor(Mockito.any(ClassLoader.class), Mockito.eq(false));

        try {
            failingResolver.getConfig(cl);
            fail("Expected an exception because the factory returned null");
        } catch (RuntimeException e) {
            // The exact type is a ConfigException (runtime), but we only need to
            // ensure it originates from ConfigMessages.
            assertThat(e.getMessage(),
                    containsString(ConfigMessages.msg.noConfigForClassloader().getMessage()));
        }
    }
}
