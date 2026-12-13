package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Tests for {@link ConfigMappingLoader#configMappingObject(Class, ConfigMappingContext)}.
 */
public class ConfigMappingLoader_configMappingObject_5_SBTest {

    // Simple configuration interface used for the test
    public interface MyConfig {
        String getValue();
    }

    // Implementation that will be instantiated via a MethodHandle
    public static class MyConfigImpl implements MyConfig {
        private final ConfigMappingContext ctx;

        public MyConfigImpl(ConfigMappingContext ctx) {
            this.ctx = ctx;
        }

        @Override
        public String getValue() {
            return "test";
        }

        public ConfigMappingContext getContext() {
            return ctx;
        }
    }

    // Wrapper class that mimics the cached entry expected by ConfigMappingLoader
    public static class DummyCacheEntry {
        private final MethodHandle ctor;

        public DummyCacheEntry(MethodHandle ctor) {
            this.ctor = ctor;
        }

        public MethodHandle constructor() {
            return ctor;
        }
    }

    @Test
    public void testConfigMappingObject() throws Exception {
        // Prepare a mock ConfigMappingContext
        ConfigMappingContext mockContext = Mockito.mock(ConfigMappingContext.class);

        // Build a MethodHandle that calls the MyConfigImpl constructor
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle ctorHandle = lookup.findConstructor(
                MyConfigImpl.class,
                MethodType.methodType(void.class, ConfigMappingContext.class));

        // Insert the dummy entry into ConfigMappingLoader's private CACHE field.
        // The CACHE field in recent SmallRye Config versions is a Supplier<Map<...>>.
        Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        Object cacheObj = cacheField.get(null);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> cacheMap;

        if (cacheObj instanceof Supplier) {
            // The field holds a Supplier that lazily creates the map.
            Supplier<?> supplier = (Supplier<?>) cacheObj;
            Object supplied = supplier.get();
            if (supplied instanceof Map) {
                cacheMap = (Map<Class<?>, Object>) supplied;
            } else {
                // Unexpected type – replace with a fresh map.
                cacheMap = new ConcurrentHashMap<>();
                cacheField.set(null, cacheMap);
            }
        } else if (cacheObj instanceof Map) {
            // Older versions expose the map directly.
            cacheMap = (Map<Class<?>, Object>) cacheObj;
        } else {
            // Fallback – create a new map and set it.
            cacheMap = new ConcurrentHashMap<>();
            cacheField.set(null, cacheMap);
        }

        // Put our dummy cache entry for the MyConfig interface.
        cacheMap.put(MyConfig.class, new DummyCacheEntry(ctorHandle));

        // Invoke the method under test
        MyConfig result = ConfigMappingLoader.configMappingObject(MyConfig.class, mockContext);

        // Verify the result
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of MyConfigImpl", result instanceof MyConfigImpl);
        assertEquals("Returned value should match implementation", "test", result.getValue());

        // Additionally verify that the context passed to the constructor is the mock we supplied
        ConfigMappingContext passedCtx = ((MyConfigImpl) result).getContext();
        assertSame("ConfigMappingContext should be the mock instance", mockContext, passedCtx);
    }
}
