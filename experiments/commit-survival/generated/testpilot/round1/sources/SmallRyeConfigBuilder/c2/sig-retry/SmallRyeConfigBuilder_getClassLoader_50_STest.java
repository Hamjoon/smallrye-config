package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getClassLoader_50_STest {

    @Test
    public void testGetClassLoader() {
        // Default behavior: when no class loader is set, the builder should return the
        // current thread's context class loader.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader defaultLoader = Thread.currentThread().getContextClassLoader();
        assertSame("Expected default class loader to be the thread context class loader",
                defaultLoader, builder.getClassLoader());

        // Custom behavior: after setting a class loader explicitly, getClassLoader()
        // must return the same instance.
        ClassLoader customLoader = new ClassLoader() {
            // No additional behavior needed for the test
        };
        // Use the correct builder method to set the class loader
        builder.withClassLoader(customLoader);
        assertSame("Expected getClassLoader() to return the custom class loader that was set",
                customLoader, builder.getClassLoader());
    }
}
