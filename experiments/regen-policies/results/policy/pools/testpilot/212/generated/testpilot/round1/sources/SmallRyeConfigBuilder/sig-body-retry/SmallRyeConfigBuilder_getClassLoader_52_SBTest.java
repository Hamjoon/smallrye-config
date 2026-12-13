package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigBuilder;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getClassLoader_52_SBTest {

    @Test
    public void testGetClassLoader() {
        // Create a fresh builder – by default the class loader should be null
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertNull("Default class loader should be null", builder.getClassLoader());

        // Prepare a custom class loader
        ClassLoader customLoader = new URLClassLoader(new URL[0], null);

        // Set the custom class loader on the builder via the ConfigBuilder API
        ((ConfigBuilder) builder).withClassLoader(customLoader);

        // Verify that getClassLoader returns the exact instance we set
        assertSame("Builder should return the class loader that was set", customLoader, builder.getClassLoader());
    }
}
