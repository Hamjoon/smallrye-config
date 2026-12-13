package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_2_SBUTest {

    @Test
    public void testGetConfigCaching() throws Exception {
        // Use the real resolver – we only need to verify the caching behaviour
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Ensure the internal cache map is empty and thread‑safe.
        // The field name in the source is `configsForClassLoader`.
        java.lang.reflect.Field cacheField = SmallRyeConfigProviderResolver.class
                .getDeclaredField("configsForClassLoader");
        cacheField.setAccessible(true);
        cacheField.set(resolver, new ConcurrentHashMap<>());

        // Use an isolated class loader to avoid interference with the default one
        ClassLoader isolatedCl = new URLClassLoader(new URL[0], null);

        // First call – should create a new Config instance and store it in the cache
        Config first = resolver.getConfig(isolatedCl);
        assertNotNull("First call should return a non‑null Config", first);

        // Verify that the cache now contains exactly one entry for our class loader
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<ClassLoader, Config> cache = (ConcurrentHashMap<ClassLoader, Config>) cacheField.get(resolver);
        assertEquals("Cache should contain one entry after first call", 1, cache.size());
        assertSame("Cache should contain the Config returned by the first call", first, cache.get(isolatedCl));

        // Second call – should return the cached Config instance
        Config second = resolver.getConfig(isolatedCl);
        assertSame("Second call should return the same cached Config instance", first, second);
    }
}
