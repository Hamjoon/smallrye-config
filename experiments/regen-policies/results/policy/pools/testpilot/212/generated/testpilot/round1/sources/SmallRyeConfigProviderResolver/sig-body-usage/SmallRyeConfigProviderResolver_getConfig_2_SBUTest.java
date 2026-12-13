package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigProviderResolver.ConfigFactory;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigProviderResolver_getConfig_2_SBUTest {

    @Test
    public void testGetConfig() {
        // Mock objects
        Config mockConfig = mock(Config.class);
        ConfigFactory mockFactory = mock(ConfigFactory.class);
        when(mockFactory.getConfigFor(any(SmallRyeConfigProviderResolver.class), any(ClassLoader.class)))
                .thenReturn(mockConfig);

        // Create a resolver that returns our mock factory
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver() {
            @Override
            protected ConfigFactory getFactoryFor(ClassLoader classLoader, boolean ignoreCache) {
                return mockFactory;
            }
        };

        // Ensure the internal cache map is empty and thread‑safe
        // (the field name in the source is `configsForClassLoader`)
        try {
            java.lang.reflect.Field field = SmallRyeConfigProviderResolver.class
                    .getDeclaredField("configsForClassLoader");
            field.setAccessible(true);
            field.set(resolver, new ConcurrentHashMap<>());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Use an isolated class loader to avoid interference with the default one
        ClassLoader isolatedCl = new URLClassLoader(new URL[0], null);

        // First call – should trigger factory lookup
        Config first = resolver.getConfig(isolatedCl);
        assertSame("First call should return the config supplied by the factory", mockConfig, first);
        verify(mockFactory, times(1)).getConfigFor(resolver, isolatedCl);

        // Second call – should return cached config and not invoke the factory again
        Config second = resolver.getConfig(isolatedCl);
        assertSame("Second call should return the same cached config instance", mockConfig, second);
        verifyNoMoreInteractions(mockFactory);
    }
}
