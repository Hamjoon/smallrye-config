package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingLoader_configMappingObject_4_SBTest {

    // Dummy mapping interface
    public interface MyConfig {
        String hello();
    }

    // Dummy implementation that the loader will instantiate
    public static class MyConfigImpl extends ConfigMappingObject implements MyConfig {
        public MyConfigImpl(ConfigMappingContext configMappingContext) {
            // super constructor may be empty – we just forward the argument
            super(configMappingContext);
        }

        @Override
        public String hello() {
            return "world";
        }
    }

    @Test
    public void testConfigMappingObject() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a mock ConfigMappingContext (its behaviour is irrelevant)
        // -----------------------------------------------------------------
        ConfigMappingContext mockContext = Mockito.mock(ConfigMappingContext.class);

        // -----------------------------------------------------------------
        // Prepare a mock ConfigMappingInfo that returns our implementation class
        // -----------------------------------------------------------------
        // The ConfigMappingInfo type is a private static class inside ConfigMappingLoader.
        // We obtain it via reflection.
        Class<?> infoClass = Class.forName("io.smallrye.config.ConfigMappingLoader$ConfigMappingInfo");
        Object mockInfo = Mockito.mock(infoClass);
        // When getImplementationClass() is called, return MyConfigImpl.class
        Mockito.when(infoClass.getMethod("getImplementationClass").invoke(mockInfo))
                .thenReturn(MyConfigImpl.class);

        // -----------------------------------------------------------------
        // Insert the mock info into ConfigMappingLoader's CACHE
        // -----------------------------------------------------------------
        Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> cache = (Map<Class<?>, Object>) cacheField.get(null);
        if (cache == null) {
            cache = new HashMap<>();
            cacheField.set(null, cache);
        }
        cache.put(MyConfig.class, mockInfo);

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        MyConfig result = ConfigMappingLoader.configMappingObject(MyConfig.class, mockContext);

        // -----------------------------------------------------------------
        // Verify the result
        // -----------------------------------------------------------------
        assertNotNull("Result must not be null", result);
        assertTrue("Result must implement MyConfig", result instanceof MyConfig);
        assertEquals("world", result.hello());
    }
}
