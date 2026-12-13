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

        // Build a SmallRyeConfigBuilder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Find the appropriate method to set the ClassLoader (different versions use different names)
        java.lang.reflect.Method setClMethod;
        try {
            // Preferred name in newer releases
            setClMethod = builder.getClass().getMethod("withClassLoader", ClassLoader.class);
        } catch (NoSuchMethodException e1) {
            try {
                // Fallback name used in older releases
                setClMethod = builder.getClass().getMethod("setClassLoader", ClassLoader.class);
            } catch (NoSuchMethodException e2) {
                fail("Neither withClassLoader(ClassLoader) nor setClassLoader(ClassLoader) is available on SmallRyeConfigBuilder");
                return; // unreachable, but keeps the compiler happy
            }
        }

        // Invoke the discovered method
        setClMethod.invoke(builder, customClassLoader);

        // Verify that getClassLoader() returns the ClassLoader we set
        assertSame(
                "The ClassLoader returned by getClassLoader() should be the one that was set",
                customClassLoader,
                builder.getClassLoader()
        );
    }
}
