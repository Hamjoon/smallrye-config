package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.assertSame;

public class SmallRyeConfigBuilder_forClassLoader_19_SUTest {

    @Test
    public void testForClassLoader() {
        // Create a distinct ClassLoader instance
        ClassLoader customClassLoader = new URLClassLoader(new URL[0], null);

        // Build a SmallRyeConfig using the custom ClassLoader
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .forClassLoader(customClassLoader)
                .addDefaultSources()
                .addDefaultInterceptors()
                .build();

        // Verify that the config was built with the supplied ClassLoader
        assertSame("The config should use the ClassLoader supplied via forClassLoader",
                customClassLoader, config.getClassLoader());
    }
}
