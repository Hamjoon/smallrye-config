package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_forClassLoader_16_STest {

    @Test
    public void testForClassLoader() throws Exception {
        // Create a distinct ClassLoader instance that we can later compare against.
        ClassLoader customClassLoader = new URLClassLoader(new URL[0], null);

        // Build a configuration using the custom ClassLoader.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .forClassLoader(customClassLoader)
                .build();

        // SmallRyeConfig does not expose a public getClassLoader() method.
        // Retrieve the class loader via reflection on the private field.
        Field classLoaderField = SmallRyeConfig.class.getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        ClassLoader configClassLoader = (ClassLoader) classLoaderField.get(config);

        assertNotNull("Config class loader must not be null", configClassLoader);
        assertSame("Config should use the ClassLoader supplied via forClassLoader()", customClassLoader,
                configClassLoader);
    }
}
