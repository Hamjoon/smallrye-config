package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigMappingLoader#configMappingObject(Class, ConfigMappingContext)}.
 */
public class ConfigMappingLoader_configMappingObject_6_SBTest {

    // -----------------------------------------------------------------------
    // Dummy types used by the test
    // -----------------------------------------------------------------------
    /** Simple config‑mapping interface used for the test. */
    public interface DummyConfigMapping {
        ConfigMappingContext capturedContext();
    }

    /**
     * Dummy implementation that the loader will instantiate.
     * It stores the {@link ConfigMappingContext} passed to the constructor
     * and returns it via {@link DummyConfigMapping#capturedContext()}.
     */
    public static class DummyConfigMappingImpl implements ConfigMappingObject, DummyConfigMapping {
        private final ConfigMappingContext ctx;

        public DummyConfigMappingImpl(ConfigMappingContext ctx) {
            this.ctx = ctx;
        }

        @Override
        public ConfigMappingContext capturedContext() {
            return ctx;
        }
    }

    @Test
    public void testConfigMappingObject() throws Exception {
        // -------------------------------------------------------------------
        // Arrange – create a mock ConfigMappingContext and inject a cache entry
        // -------------------------------------------------------------------
        ConfigMappingContext mockContext = Mockito.mock(ConfigMappingContext.class);

        // Access the private static CACHE field of ConfigMappingLoader
        Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> cache = (Map<Class<?>, Object>) cacheField.get(null);

        // Preserve original cache content to restore after the test
        Map<Class<?>, Object> originalCache = new HashMap<>(cache);

        try {
            // ----------------------------------------------------------------
            // Build an instance of the private CacheEntry class used by the loader
            // ----------------------------------------------------------------
            Class<?> cacheEntryClass = Class.forName(
                    "io.smallrye.config.ConfigMappingLoader$CacheEntry");

            // Find a constructor that can accept the implementation class.
            // Most versions have a single‑arg constructor (Class) or a two‑arg
            // constructor (Class, ConfigMappingObjectFactory). We handle both.
            Constructor<?> ctor = null;
            for (Constructor<?> c : cacheEntryClass.getDeclaredConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if (p.length == 1 && Class.class.isAssignableFrom(p[0])) {
                    ctor = c;
                    break;
                }
                if (p.length >= 1 && Class.class.isAssignableFrom(p[0])) {
                    ctor = c; // fallback to the first constructor that starts with Class
                    break;
                }
            }
            if (ctor == null) {
                throw new IllegalStateException("Unable to locate suitable CacheEntry constructor");
            }
            ctor.setAccessible(true);

            Object cacheEntry;
            if (ctor.getParameterCount() == 1) {
                cacheEntry = ctor.newInstance(DummyConfigMappingImpl.class);
            } else {
                // Fill remaining parameters with null (they are not used by the method under test)
                Object[] args = new Object[ctor.getParameterCount()];
                args[0] = DummyConfigMappingImpl.class;
                for (int i = 1; i < args.length; i++) {
                    args[i] = null;
                }
                cacheEntry = ctor.newInstance(args);
            }

            // Insert our dummy entry: interface -> cache entry containing the impl class
            cache.put(DummyConfigMapping.class, cacheEntry);

            // ---------------------------------------------------------------
            // Act – invoke the method under test
            // ---------------------------------------------------------------
            DummyConfigMapping result = ConfigMappingLoader.configMappingObject(DummyConfigMapping.class, mockContext);

            // ---------------------------------------------------------------
            // Assert – verify the returned object is the expected implementation
            // ---------------------------------------------------------------
            assertNotNull("Result must not be null", result);
            assertTrue("Result must be an instance of the implementation class",
                    result instanceof DummyConfigMappingImpl);
            assertSame("The ConfigMappingContext passed to the constructor must be returned",
                    mockContext, result.capturedContext());

            // Additionally verify that the returned object can be cast to the interface type
            assertThat(result, Matchers.instanceOf(DummyConfigMapping.class));
        } finally {
            // -------------------------------------------------------------------
            // Clean‑up – restore the original cache state to avoid side effects
            // -------------------------------------------------------------------
            cache.clear();
            cache.putAll(originalCache);
        }
    }
}
