package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_2_SBTest {

    @Test
    public void testGetConfig() throws Exception {
        // Arrange – create a resolver and a mock Config instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        Config mockConfig = org.mockito.Mockito.mock(Config.class);
        ClassLoader testClassLoader = Thread.currentThread().getContextClassLoader();

        // Use reflection to inject a pre‑populated cache (configsForClassLoader)
        Field cacheField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, Config> cache = (Map<ClassLoader, Config>) cacheField.get(resolver);
        if (cache == null) {
            // If the field is null (unlikely), initialise it ourselves
            cache = new HashMap<>();
            cacheField.set(resolver, cache);
        }
        cache.put(testClassLoader, mockConfig);

        // Act – retrieve the config for the same class loader
        Config result = resolver.getConfig(testClassLoader);

        // Assert – the resolver returns the cached Config instance
        assertSame("Resolver should return the cached Config instance", mockConfig, result);
    }
}
