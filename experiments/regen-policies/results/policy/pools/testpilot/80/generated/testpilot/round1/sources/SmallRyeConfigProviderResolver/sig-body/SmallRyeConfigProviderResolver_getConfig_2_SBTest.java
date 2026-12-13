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

        // Locate the (probably private) ConfigFactory inner class.
        Class<?> factoryClass = null;
        for (Class<?> inner : SmallRyeConfigProviderResolver.class.getDeclaredClasses()) {
            if ("ConfigFactory".equals(inner.getSimpleName())) {
                factoryClass = inner;
                break;
            }
        }
        assertNotNull("Could not locate ConfigFactory inner class", factoryClass);

        // Mock the factory and the Config it should produce.
        Object factoryMock = Mockito.mock(factoryClass);
        Config configMock = Mockito.mock(Config.class);

        // Stub factory.getConfigFor(...) → configMock
        Mockito.when(factoryClass
                .getMethod("getConfigFor", SmallRyeConfigProviderResolver.class, ClassLoader.class)
                .invoke(factoryMock, resolver, cl))
                .thenReturn(configMock);

        // Because the method is invoked via reflection inside the resolver,
        // we need to make the factory mock return the config when the
        // resolver calls it. The easiest way is to stub the whole
        // getFactoryFor(...) call to return our mock factory.
        Mockito.doReturn(factoryMock)
                .when(resolver)
                .getFactoryFor(Mockito.any(ClassLoader.class), Mockito.eq(false));

        // First call – should obtain the config from the factory.
        Config first = resolver.getConfig(cl);
        assertSame("First call should return the mock Config", configMock, first);

        // Second call – should return the cached instance, not invoke the factory again.
        Config second = resolver.getConfig(cl);
        assertSame("Second call should return the same cached Config", configMock, second);

        // Verify that the factory's getConfigFor was called exactly once.
        Mockito.verify(factoryMock, Mockito.times(1))
                .getClass()
                .getMethod("getConfigFor", SmallRyeConfigProviderResolver.class, ClassLoader.class)
                .invoke(factoryMock, resolver, cl);

        // -----------------------------------------------------------------
        // 2. Failure case – the factory returns null, the resolver must throw
        //    the exception produced by ConfigMessages.msg.noConfigForClassloader().
        // -----------------------------------------------------------------
        // Create a fresh resolver spy for the failure scenario.
        SmallRyeConfigProviderResolver failingResolver = Mockito.spy(new SmallRyeConfigProviderResolver());

        // Mock a factory that returns null.
        Object nullFactoryMock = Mockito.mock(factoryClass);
        Mockito.when(factoryClass
                .getMethod("getConfigFor", SmallRyeConfigProviderResolver.class, ClassLoader.class)
                .invoke(nullFactoryMock, failingResolver, cl))
                .thenReturn(null);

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
