package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.assertSame;

public class SmallRyeConfigBuilder_forClassLoader_19_SUTest {

    @Test
    public void testForClassLoader() throws Exception {
        // Create a distinct ClassLoader instance
        ClassLoader customClassLoader = new URLClassLoader(new URL[0], null);

        // Build a SmallRyeConfig using the custom ClassLoader
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .forClassLoader(customClassLoader)
                .addDefaultSources()
                .addDefaultInterceptors()
                .build();

        // SmallRyeConfig does not expose the class loader via a public API.
        // Use reflection to obtain the internal classLoader field and verify it.
        Field classLoaderField = SmallRyeConfig.class.getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        ClassLoader actualClassLoader = (ClassLoader) classLoaderField.get(config);

        // Verify that the config was built with the supplied ClassLoader
        assertSame("The config should use the ClassLoader supplied via forClassLoader",
                customClassLoader, actualClassLoader);
    }
}
