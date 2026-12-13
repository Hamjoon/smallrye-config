package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_2_SBTest {

    @Test
    public void testGetConfig() throws Exception {
        // Create a fresh resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Replace the internal cache with a fresh, mutable map we can control
        Field cacheField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, Config> freshCache = new ConcurrentHashMap<>();
        cacheField.set(resolver, freshCache);

        // Prepare a mock Config instance that we expect to be returned
        Config expectedConfig = Mockito.mock(Config.class);

        // Determine the real class loader that the resolver will use for a null argument
        // (the implementation falls back to the thread‑context class loader)
        ClassLoader realClassLoader = Thread.currentThread().getContextClassLoader();

        // Pre‑populate the cache so that getConfig can find the config without invoking the factory
        freshCache.put(realClassLoader, expectedConfig);

        // Invoke the method under test
        Config actualConfig = resolver.getConfig(null);

        // Verify that the returned Config is exactly the one we put into the cache
        assertSame("Resolver should return the Config instance stored in its cache",
                expectedConfig, actualConfig);

        // The cache must still contain exactly one entry for the class loader we used
        assertEquals("Cache should contain a single entry for the real class loader",
                1, freshCache.size());
        assertTrue("Cache must contain the expected class loader key",
                freshCache.containsKey(realClassLoader));
        assertSame("Cache entry must be the same Config instance we inserted",
                expectedConfig, freshCache.get(realClassLoader));
    }
}
