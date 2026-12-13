package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_2_SUTest {

    @Test
    public void testGetConfig() {
        // Create a fresh resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Use a distinct ClassLoader that hides the problematic service file
        ClassLoader customClassLoader = new ClassLoader(
                SmallRyeConfigProviderResolver_getConfig_2_SUTest.class.getClassLoader()) {

            // Prevent ServiceLoader from finding the missing ConfigSourceInterceptor implementation
            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                if ("META-INF/services/io.smallrye.config.ConfigSourceInterceptor".equals(name)) {
                    return Collections.emptyEnumeration();
                }
                return super.getResources(name);
            }
        };

        // First call – should create a Config instance
        Config firstConfig = resolver.getConfig(customClassLoader);
        assertNotNull("Config returned for a non‑null ClassLoader must not be null", firstConfig);

        // Second call with the same ClassLoader – should return the cached instance
        Config secondConfig = resolver.getConfig(customClassLoader);
        assertSame("Config should be cached per ClassLoader and the same instance returned",
                firstConfig, secondConfig);
    }
}
