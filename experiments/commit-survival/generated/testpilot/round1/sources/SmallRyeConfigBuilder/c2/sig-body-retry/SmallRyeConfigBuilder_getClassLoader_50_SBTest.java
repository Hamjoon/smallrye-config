package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link SmallRyeConfigBuilder#getClassLoader()}.
 */
public class SmallRyeConfigBuilder_getClassLoader_50_SBTest {

    @Test
    public void testGetClassLoader() {
        // Create a distinct ClassLoader instance
        ClassLoader customClassLoader = new URLClassLoader(new URL[0], null);

        // Build a SmallRyeConfigBuilder with the custom ClassLoader
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder(customClassLoader);

        // Verify that getClassLoader returns the same instance that was set
        assertSame(
                "The ClassLoader returned by getClassLoader() should be the one that was set",
                customClassLoader,
                builder.getClassLoader()
        );
    }
}
