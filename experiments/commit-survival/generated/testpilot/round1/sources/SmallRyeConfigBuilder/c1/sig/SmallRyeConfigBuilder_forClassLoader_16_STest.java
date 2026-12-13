package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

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

        // The resulting SmallRyeConfig should expose the same ClassLoader that was supplied.
        // SmallRyeConfig provides a public getClassLoader() method.
        ClassLoader configClassLoader = config.getClassLoader();

        assertNotNull("Config class loader must not be null", configClassLoader);
        assertSame("Config should use the ClassLoader supplied via forClassLoader()", customClassLoader,
                configClassLoader);
    }
}
