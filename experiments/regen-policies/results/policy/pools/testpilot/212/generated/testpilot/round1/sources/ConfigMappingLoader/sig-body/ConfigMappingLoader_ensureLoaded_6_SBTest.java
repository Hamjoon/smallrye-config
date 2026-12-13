package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingImplementation;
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
        Map<Class<?>, ConfigMappingImplementation> cache =
                (Map<Class<?>, ConfigMappingImplementation>) cacheField.get(null);

        // Ensure a clean state before the test
        cache.clear();

        // -----------------------------------------------------------------
        // 1) When the type is present in the cache, ensureLoaded must return it
        // -----------------------------------------------------------------
        ConfigMappingImplementation mockImpl = Mockito.mock(ConfigMappingImplementation.class);
        cache.put(DummyConfig.class, mockImpl);

        ConfigMappingImplementation result = ConfigMappingLoader.ensureLoaded(DummyConfig.class);
        assertSame("ensureLoaded should return the cached implementation", mockImpl, result);

        // -----------------------------------------------------------------
        // 2) When the type is NOT present in the cache, ensureLoaded must return null
        // -----------------------------------------------------------------
        cache.remove(DummyConfig.class); // remove the entry we just added
        ConfigMappingImplementation missing = ConfigMappingLoader.ensureLoaded(DummyConfig.class);
        assertNull("ensureLoaded should return null for a type that is not cached", missing);
    }
}
