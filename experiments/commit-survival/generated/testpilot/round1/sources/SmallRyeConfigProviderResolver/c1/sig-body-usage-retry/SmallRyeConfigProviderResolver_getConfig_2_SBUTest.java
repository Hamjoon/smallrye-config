package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigException;               // <-- fixed import
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getConfig(ClassLoader)}.
 */
public class SmallRyeConfigProviderResolver_getConfig_2_SBUTest {

    @Test
    public void testGetConfig() {
        // ------------------------------------------------------------
        // Scenario 1 – a non‑null Config is returned and cached
        // ------------------------------------------------------------
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // Mock objects
        Config mockConfig = Mockito.mock(Config.class);
        ConfigFactory mockFactory = Mockito.mock(ConfigFactory.class);
        Mockito.when(mockFactory.getConfigFor(Mockito.any(SmallRyeConfigProviderResolver.class), Mockito.eq(cl)))
               .thenReturn(mockConfig);

        // Resolver that delegates to our mock factory and does not alter the class loader
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver() {
            @Override
            ConfigFactory getFactoryFor(ClassLoader classLoader, boolean isReload) {
                return mockFactory;
            }

            @Override
            ClassLoader getRealClassLoader(ClassLoader classLoader) {
                return classLoader;
            }
        };

        // First call should obtain the config from the factory
        Config first = resolver.getConfig(cl);
        assertSame("First call should return the config produced by the factory", mockConfig, first);

        // Second call should return the cached instance – the factory must not be invoked again
        Config second = resolver.getConfig(cl);
        assertSame("Second call should return the same cached config instance", mockConfig, second);
        Mockito.verify(mockFactory, Mockito.times(1))
               .getConfigFor(Mockito.any(SmallRyeConfigProviderResolver.class), Mockito.eq(cl));

        // ------------------------------------------------------------
        // Scenario 2 – the factory returns null → an exception is thrown
        // ------------------------------------------------------------
        ConfigFactory nullFactory = Mockito.mock(ConfigFactory.class);
        Mockito.when(nullFactory.getConfigFor(Mockito.any(SmallRyeConfigProviderResolver.class), Mockito.eq(cl)))
               .thenReturn(null);

        SmallRyeConfigProviderResolver resolverWithNull = new SmallRyeConfigProviderResolver() {
            @Override
            ConfigFactory getFactoryFor(ClassLoader classLoader, boolean isReload) {
                return nullFactory;
            }

            @Override
            ClassLoader getRealClassLoader(ClassLoader classLoader) {
                return classLoader;
            }
        };

        try {
            resolverWithNull.getConfig(cl);
            fail("Expected a ConfigException when no Config is produced for the classloader");
        } catch (ConfigException e) {
            // The message comes from ConfigMessages.msg.noConfigForClassloader()
            assertThat(e.getMessage(), Matchers.containsString("No config for classloader"));
        }
    }
}
