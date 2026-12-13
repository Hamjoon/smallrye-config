package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ConfigMappingLoader_configMappingObject_4_SBTest {

    // Dummy mapping interface – success case
    public interface SuccessConfig {
        ConfigMappingContext getContext();
    }

    // Implementation that stores the passed ConfigMappingContext
    public static class SuccessConfigImpl implements SuccessConfig {
        private final ConfigMappingContext ctx;

        public SuccessConfigImpl(ConfigMappingContext ctx) {
            this.ctx = ctx;
        }

        @Override
        public ConfigMappingContext getContext() {
            return ctx;
        }
    }

    // Dummy mapping interface – failure case
    public interface FailureConfig {
    }

    // Implementation whose constructor throws a RuntimeException
    public static class FailureConfigImpl implements FailureConfig {
        public FailureConfigImpl(ConfigMappingContext ctx) {
            throw new RuntimeException("constructor failure");
        }
    }

    @Test
    public void testConfigMappingObject() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a mock ConfigMappingContext (used for both cases)
        // -----------------------------------------------------------------
        ConfigMappingContext mockContext = Mockito.mock(ConfigMappingContext.class);

        // -----------------------------------------------------------------
        // Inject entries into ConfigMappingLoader.CACHE so that the loader
        // knows which implementation class to use for each interface.
        // The cache is a private static field; we reach it via reflection.
        // It may be a plain Map or a Supplier<Map<...>> (as in recent versions).
        // -----------------------------------------------------------------
        Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        Object cacheObj = cacheField.get(null);

        // Resolve the actual Map instance
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> cache;
        if (cacheObj instanceof Map) {
            cache = (Map<Class<?>, Object>) cacheObj;
        } else if (cacheObj instanceof Supplier) {
            // The supplier should return the map we need to mutate
            Object supplied = ((Supplier<?>) cacheObj).get();
            if (!(supplied instanceof Map)) {
                throw new IllegalStateException("CACHE supplier did not return a Map");
            }
            cache = (Map<Class<?>, Object>) supplied;
        } else {
            throw new IllegalStateException("Unexpected type for ConfigMappingLoader.CACHE: " + cacheObj.getClass());
        }

        // Helper: a simple holder object exposing getImplementationClass()
        class ImplHolder {
            private final Class<?> implClass;

            ImplHolder(Class<?> implClass) {
                this.implClass = implClass;
            }

            public Class<?> getImplementationClass() {
                return implClass;
            }
        }

        // Register the success mapping
        cache.put(SuccessConfig.class, new ImplHolder(SuccessConfigImpl.class));
        // Register the failure mapping
        cache.put(FailureConfig.class, new ImplHolder(FailureConfigImpl.class));

        // -----------------------------------------------------------------
        // 1) SUCCESS CASE – the object should be created and the context
        //    should be correctly injected.
        // -----------------------------------------------------------------
        SuccessConfig success = ConfigMappingLoader.configMappingObject(SuccessConfig.class, mockContext);
        assertNotNull("Returned object must not be null", success);
        assertTrue("Returned object must be an instance of SuccessConfigImpl",
                success instanceof SuccessConfigImpl);
        assertSame("The injected ConfigMappingContext must be the mock we passed",
                mockContext, success.getContext());

        // -----------------------------------------------------------------
        // 2) FAILURE CASE – the constructor throws a RuntimeException,
        //    which must be propagated unchanged.
        // -----------------------------------------------------------------
        try {
            ConfigMappingLoader.configMappingObject(FailureConfig.class, mockContext);
            fail("Expected RuntimeException to be thrown from the constructor");
        } catch (RuntimeException e) {
            assertEquals("constructor failure", e.getMessage());
        }
    }
}
