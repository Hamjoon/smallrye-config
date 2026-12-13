package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.ConfigProviderResolverFactory;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getConfig(ClassLoader)}.
 */
public class SmallRyeConfigProviderResolver_getConfig_2_SBUTest {

    @Test
    public void testGetConfig() {
        // -----------------------------------------------------------------
        // Scenario 1 – a Config is supplied by the factory and then cached
        // -----------------------------------------------------------------
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // mock the Config that the factory will return
        Config mockConfig = Mockito.mock(Config.class);

        // mock the factory that creates the Config
        ConfigProviderResolverFactory factoryMock = Mockito.mock(ConfigProviderResolverFactory.class);
        Mockito.when(factoryMock.getConfigFor(Mockito.any(SmallRyeConfigProviderResolver.class), Mockito.eq(cl)))
               .thenReturn(mockConfig);

        // spy the resolver so we can stub its private helper methods
        SmallRyeConfigProviderResolver resolver = Mockito.spy(new SmallRyeConfigProviderResolver());

        // make getRealClassLoader return the supplied class‑loader unchanged
        Mockito.doReturn(cl).when(resolver).getRealClassLoader(Mockito.any());

        // make getFactoryFor return our mocked factory
        Mockito.doReturn(factoryMock).when(resolver).getFactoryFor(Mockito.any(), Mockito.anyBoolean());

        // first call – should invoke the factory
        Config first = resolver.getConfig(cl);
        assertSame("First call should return the Config supplied by the factory", mockConfig, first);

        // second call – should be cached, factory must not be called again
        Config second = resolver.getConfig(cl);
        assertSame("Second call should return the cached Config", mockConfig, second);
        Mockito.verify(factoryMock, Mockito.times(1))
               .getConfigFor(Mockito.any(SmallRyeConfigProviderResolver.class), Mockito.eq(cl));

        // -----------------------------------------------------------------
        // Scenario 2 – the factory returns null, which must trigger an exception
        // -----------------------------------------------------------------
        ConfigProviderResolverFactory nullFactory = Mockito.mock(ConfigProviderResolverFactory.class);
        Mockito.when(nullFactory.getConfigFor(Mockito.any(), Mockito.any())).thenReturn(null);

        SmallRyeConfigProviderResolver resolverWithNull = Mockito.spy(new SmallRyeConfigProviderResolver());
        Mockito.doReturn(cl).when(resolverWithNull).getRealClassLoader(Mockito.any());
        Mockito.doReturn(nullFactory).when(resolverWithNull).getFactoryFor(Mockito.any(), Mockito.anyBoolean());

        try {
            resolverWithNull.getConfig(cl);
            fail("Expected a ConfigException when the factory returns null");
        } catch (Exception e) {
            // SmallRye uses javax.config.spi.ConfigException for this situation
            assertThat(e, Matchers.instanceOf(javax.config.spi.ConfigException.class));
        }
    }
}
