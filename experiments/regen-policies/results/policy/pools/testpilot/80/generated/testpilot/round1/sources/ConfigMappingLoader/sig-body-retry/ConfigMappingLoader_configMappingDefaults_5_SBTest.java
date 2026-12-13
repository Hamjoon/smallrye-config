package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingLoader_configMappingDefaults_5_SBTest {

    // -----------------------------------------------------------------------
    // Dummy config mapping interfaces and their generated implementation classes
    // -----------------------------------------------------------------------
    interface SuccessConfig {
    }

    public static class SuccessConfigImpl {
        // The method that ConfigMappingLoader expects to call via reflection
        public static Map<String, String> getDefaults() {
            Map<String, String> map = new HashMap<>();
            map.put("my.key", "myValue");
            return Collections.unmodifiableMap(map);
        }
    }

    interface FailureConfig {
    }

    public static class FailureConfigImpl {
        // This method deliberately throws a RuntimeException to test exception handling
        public static Map<String, String> getDefaults() {
            throw new IllegalStateException("boom");
        }
    }

    /**
     * Helper that creates a {@link ConfigMappingLoader} instance and injects the
     * supplied implementation class into its private {@code implementationClass}
     * field.
     */
    private static Object createLoaderFor(Class<?> implClass) throws Exception {
        Class<?> loaderClass = ConfigMappingLoader.class;

        // Find a no‑arg constructor (the current version of ConfigMappingLoader provides one)
        Constructor<?> ctor = null;
        for (Constructor<?> c : loaderClass.getDeclaredConstructors()) {
            if (c.getParameterCount() == 0) {
                ctor = c;
                break;
            }
        }
        if (ctor == null) {
            throw new IllegalStateException("No suitable ConfigMappingLoader constructor found");
        }
        ctor.setAccessible(true);
        Object loaderInstance = ctor.newInstance();

        // The implementation class is stored in a private field named "implementationClass".
        Field implField = loaderClass.getDeclaredField("implementationClass");
        implField.setAccessible(true);
        implField.set(loaderInstance, implClass);
        return loaderInstance;
    }

    @Test
    public void testConfigMappingDefaults() throws Exception {
        // -------------------------------------------------------------------
        // Prepare the internal CACHE of ConfigMappingLoader so that it returns
        // our handcrafted implementation classes.
        // -------------------------------------------------------------------
        Class<?> loaderClass = ConfigMappingLoader.class;

        // The CACHE field is private static; make it accessible.
        Field cacheField = loaderClass.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> cache = (Map<Class<?>, Object>) cacheField.get(null);
        cache.clear();

        // -------------------------------------------------------------------
        // 1) Successful retrieval of defaults
        // -------------------------------------------------------------------
        cache.put(SuccessConfig.class, createLoaderFor(SuccessConfigImpl.class));

        Map<String, String> successResult = ConfigMappingLoader.configMappingDefaults(SuccessConfig.class);
        assertNotNull("Result map must not be null", successResult);
        assertEquals("Map must contain exactly one entry", 1, successResult.size());
        assertEquals("myValue", successResult.get("my.key"));

        // -------------------------------------------------------------------
        // 2) Propagation of a RuntimeException thrown by the getDefaults method
        // -------------------------------------------------------------------
        cache.put(FailureConfig.class, createLoaderFor(FailureConfigImpl.class));

        try {
            ConfigMappingLoader.configMappingDefaults(FailureConfig.class);
            fail("Expected IllegalStateException to be propagated");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
