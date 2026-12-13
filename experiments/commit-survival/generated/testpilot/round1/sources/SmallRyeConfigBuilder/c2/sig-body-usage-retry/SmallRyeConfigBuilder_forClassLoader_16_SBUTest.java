package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_forClassLoader_16_SBUTest {

    @Test
    public void testForClassLoader() {
        // Create a distinct class loader to be used for the test
        ClassLoader customClassLoader = new URLClassLoader(new URL[0],
                Thread.currentThread().getContextClassLoader());

        // Build the configuration using the custom class loader
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.forClassLoader(customClassLoader);

        // Verify the fluent API returns the same builder instance
        assertSame("forClassLoader should return the same builder instance", builder, returned);

        // Add the minimal required defaults so that build() succeeds
        Config config = builder
                .addDefaultSources()
                .addDefaultInterceptors()
                .build();

        // The resulting Config must expose the class loader we supplied
        assertSame("Config should use the class loader supplied to the builder",
                customClassLoader, config.getClassLoader());
    }
}
