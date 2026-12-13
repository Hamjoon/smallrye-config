package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingLoader_configMappingObject_4_SBTest {

    // -----------------------------------------------------------------
    // Dummy mapping interface
    // -----------------------------------------------------------------
    public interface MyConfig {
        String hello();
    }

    // -----------------------------------------------------------------
    // Dummy implementation that the loader will instantiate.
    // In the current SmallRye Config version ConfigMappingObject is an
    // interface, therefore we must *implement* it instead of extending it.
    // -----------------------------------------------------------------
    public static class MyConfigImpl implements ConfigMappingObject, MyConfig {
        private final ConfigMappingContext context;

        public MyConfigImpl(ConfigMappingContext context) {
            this.context = context; // the context is not used in the test
        }

        @Override
        public String hello() {
            return "world";
        }
    }

    @Test
    public void testConfigMappingObject() throws Exception {
        // -----------------------------------------------------------------
        // 1. Mock ConfigMappingContext – its behaviour is irrelevant for this test
        // -----------------------------------------------------------------
        ConfigMappingContext mockContext = Mockito.mock(ConfigMappingContext.class);

        // -----------------------------------------------------------------
        // 2. Create a real ConfigMappingInfo instance via reflection.
        //    The private static class ConfigMappingInfo lives inside
        //    ConfigMappingLoader.  It has a constructor that accepts the
        //    implementation class (the exact signature may vary between
        //    SmallRye Config versions, so we look for a constructor that
        //    takes a single Class argument; if none is found we fall back
        //    to the default constructor and set the field directly.
        // -----------------------------------------------------------------
        Class<?> infoClass = Class.forName("io.smallrye.config.ConfigMappingLoader$ConfigMappingInfo");
        Object infoInstance;

        // try to find a (Class<?>) constructor
        Constructor<?> ctor = null;
        for (Constructor<?> c : infoClass.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 1 && params[0] == Class.class) {
                ctor = c;
                break;
            }
        }

        if (ctor != null) {
            ctor.setAccessible(true);
            infoInstance = ctor.newInstance(MyConfigImpl.class);
        } else {
            // fallback: use default constructor and set the private field
            ctor = infoClass.getDeclaredConstructor();
            ctor.setAccessible(true);
            infoInstance = ctor.newInstance();

            // the private field that holds the implementation class is called
            // "implementationClass" in the current source – adjust if the name
            // changes in future versions.
            Field implField = infoClass.getDeclaredField("implementationClass");
            implField.setAccessible(true);
            implField.set(infoInstance, MyConfigImpl.class);
        }

        // -----------------------------------------------------------------
        // 3. Insert the info instance into ConfigMappingLoader's CACHE
        // -----------------------------------------------------------------
        Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> cache = (Map<Class<?>, Object>) cacheField.get(null);
        if (cache == null) {
            cache = new HashMap<>();
            cacheField.set(null, cache);
        }
        cache.put(MyConfig.class, infoInstance);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test
        // -----------------------------------------------------------------
        MyConfig result = ConfigMappingLoader.configMappingObject(MyConfig.class, mockContext);

        // -----------------------------------------------------------------
        // 5. Verify the result
        // -----------------------------------------------------------------
        assertNotNull("Result must not be null", result);
        assertTrue("Result must implement MyConfig", result instanceof MyConfig);
        assertEquals("world", result.hello());
    }
}
