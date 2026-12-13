package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link SmallRyeConfigBuilder#getClassLoader()}.
 */
public class SmallRyeConfigBuilder_getClassLoader_51_SBTest {

    @Test
    public void testGetClassLoader() {
        // Create a builder with the default configuration
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the builder should use the current thread's context class loader
        ClassLoader defaultCl = Thread.currentThread().getContextClassLoader();
        assertSame("Default class loader should be the thread context class loader",
                defaultCl, builder.getClassLoader());

        // Create a distinct class loader to set on the builder
        ClassLoader customCl = new URLClassLoader(new URL[0], null);

        // Set the custom class loader using the correct builder method
        builder.withClassLoader(customCl);

        // Verify that the builder now returns the custom class loader
        assertSame("After setting, getClassLoader() should return the custom class loader",
                customCl, builder.getClassLoader());
    }
}
