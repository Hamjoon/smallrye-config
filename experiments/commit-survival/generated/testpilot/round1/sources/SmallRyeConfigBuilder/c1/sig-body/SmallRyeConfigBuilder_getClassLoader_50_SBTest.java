package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getClassLoader_50_SBTest {

    @Test
    public void testGetClassLoader() throws Exception {
        // Create a distinct ClassLoader instance
        ClassLoader customClassLoader = new ClassLoader(
                SmallRyeConfigBuilder_getClassLoader_50_SBTest.class.getClassLoader()) {
        };

        // Build a SmallRyeConfigBuilder and set the custom ClassLoader via reflection
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The builder may expose either setClassLoader(...) or withClassLoader(...).
        // Try both reflectively so the test compiles against any version.
        try {
            builder.getClass()
                   .getMethod("setClassLoader", ClassLoader.class)
                   .invoke(builder, customClassLoader);
        } catch (NoSuchMethodException ignored) {
            // Fallback to the alternative method name used in some releases
            builder.getClass()
                   .getMethod("withClassLoader", ClassLoader.class)
                   .invoke(builder, customClassLoader);
        }

        // Verify that getClassLoader() returns the ClassLoader we set
        assertSame("The ClassLoader returned by getClassLoader() should be the one that was set",
                customClassLoader, builder.getClassLoader());
    }
}
