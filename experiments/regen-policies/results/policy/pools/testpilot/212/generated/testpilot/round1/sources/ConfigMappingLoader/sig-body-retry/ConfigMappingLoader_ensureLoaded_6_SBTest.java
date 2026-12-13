package io.smallrye.config;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingLoader_ensureLoaded_6_SBTest {

    // a dummy configuration interface used only for the test
    interface DummyConfig {}

    @Test
    public void testEnsureLoaded() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static CACHE field from ConfigMappingLoader
        // -----------------------------------------------------------------
        Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> cache = (Map<Class<?>, Object>) cacheField.get(null);

        // Ensure a clean state before the test
        cache.clear();

        // -----------------------------------------------------------------
        // 1) When the type is present in the cache, ensureLoaded must return it
        // -----------------------------------------------------------------
        Object mockImpl = Mockito.mock(Object.class);
        cache.put(DummyConfig.class, mockImpl);

        Object result = ConfigMappingLoader.ensureLoaded(DummyConfig.class);
        assertSame("ensureLoaded should return the cached implementation", mockImpl, result);

        // -----------------------------------------------------------------
        // 2) When the type is NOT present in the cache, ensureLoaded must return null
        // -----------------------------------------------------------------
        cache.remove(DummyConfig.class); // remove the entry we just added
        Object missing = ConfigMappingLoader.ensureLoaded(DummyConfig.class);
        assertNull("ensureLoaded should return null for a type that is not cached", missing);
    }
}
