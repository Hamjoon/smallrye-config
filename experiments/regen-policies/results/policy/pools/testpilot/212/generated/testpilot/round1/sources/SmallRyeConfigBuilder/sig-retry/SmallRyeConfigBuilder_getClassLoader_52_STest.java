package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link SmallRyeConfigBuilder#getClassLoader()}.
 */
public class SmallRyeConfigBuilder_getClassLoader_52_STest {

    @Test
    public void testGetClassLoader() {
        // Create a builder with no explicit class loader – it should fall back to the thread context class loader.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader expectedDefault = Thread.currentThread().getContextClassLoader();
        assertSame("Default class loader should be the thread context class loader", expectedDefault,
                builder.getClassLoader());

        // Now set a custom class loader and verify that the builder returns it.
        ClassLoader customClassLoader = new URLClassLoader(new URL[0], null);
        // SmallRyeConfigBuilder uses the fluent API method `withClassLoader` to set a custom loader.
        builder.withClassLoader(customClassLoader);
        assertSame("Custom class loader should be returned after being set", customClassLoader,
                builder.getClassLoader());
    }
}
