package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getClassLoader_50_STest {

    @Test
    public void testGetClassLoader() {
        // Create a new builder and verify the default class loader is null
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertNull("Default class loader should be null", builder.getClassLoader());

        // Use the current thread's context class loader as a test instance
        ClassLoader testClassLoader = Thread.currentThread().getContextClassLoader();

        // Set the class loader on the builder (the API uses withClassLoader in this version)
        builder.withClassLoader(testClassLoader);

        // Verify that getClassLoader returns the same instance that was set
        assertSame("getClassLoader should return the class loader that was set",
                testClassLoader, builder.getClassLoader());
    }
}
