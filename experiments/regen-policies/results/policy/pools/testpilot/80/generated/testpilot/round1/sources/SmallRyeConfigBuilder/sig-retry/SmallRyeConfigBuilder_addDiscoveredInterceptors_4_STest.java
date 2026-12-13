package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.HashMap;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredInterceptors()}.
 */
public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_STest {

    /**
     * A simple {@link ConfigSourceInterceptorFactory} that appends "-intercepted"
     * to the value of the property {@code my.key}.
     */
    public static class TestInterceptorFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new ConfigSourceInterceptor() {
                @Override
                public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                    ConfigValue original = ctx.proceed(name);
                    if (original != null && "my.key".equals(name)) {
                        return ConfigValue.builder()
                                .withName(name)
                                .withValue(original.getValue() + "-intercepted")
                                .withConfigSourceName("test-interceptor")
                                .build();
                    }
                    return original;
                }

                @Override
                public Iterator<String> iterateNames(ConfigSourceInterceptorContext ctx) {
                    return ctx.iterateNames();
                }
            };
        }
    }

    @Test
    public void testAddDiscoveredInterceptors() throws Exception {
        // Preserve original state
        ClassLoader originalCl = Thread.currentThread().getContextClassLoader();
        String originalProp = System.getProperty("my.key");
        System.setProperty("my.key", "original");

        // Create a temporary class‑loader that contains a service definition for our factory
        Path tempDir = Files.createTempDirectory("smallrye-config-test");
        try {
            // META-INF/services/io.smallrye.config.ConfigSourceInterceptorFactory
            Path metaInf = Files.createDirectories(tempDir.resolve("META-INF/services"));
            Path serviceFile = metaInf.resolve("io.smallrye.config.ConfigSourceInterceptorFactory");
            Files.write(serviceFile,
                    Collections.singletonList(TestInterceptorFactory.class.getName()));

            URLClassLoader testCl = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, originalCl);
            Thread.currentThread().setContextClassLoader(testCl);

            // Build the config – the discovered interceptor should be loaded automatically
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()               // picks up the system property we set
                    .addDiscoveredInterceptors()       // should discover TestInterceptorFactory
                    .build();

            // Verify that the interceptor has modified the value
            String value = config.getValue("my.key", String.class);
            assertEquals("original-intercepted", value);
        } finally {
            // Clean up
            Thread.currentThread().setContextClassLoader(originalCl);
            if (originalProp != null) {
                System.setProperty("my.key", originalProp);
            } else {
                System.clearProperty("my.key");
            }
            // Delete temporary files (best‑effort)
            try {
                Files.walk(tempDir)
                        .sorted((a, b) -> b.compareTo(a))
                        .forEach(p -> {
                            try { Files.deleteIfExists(p); } catch (Exception ignored) {}
                        });
            } catch (Exception ignored) {}
        }
    }
}

/**
 * Dummy implementation required because the SmallRyeConfig JAR contains a service file
 * {@code META-INF/services/io.smallrye.config.ConfigSourceInterceptor}
 * that references {@code io.smallrye.config.ServiceLoaderConfigSourceInterceptor}.
 * Providing this class prevents {@link ServiceConfigurationError} during the test.
 */
class ServiceLoaderConfigSourceInterceptor implements ConfigSourceInterceptor {
    @Override
    public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
        // No modification – simply delegate to the next interceptor / source
        return ctx.proceed(name);
    }

    @Override
    public Iterator<String> iterateNames(ConfigSourceInterceptorContext ctx) {
        // Delegate name iteration unchanged
        return ctx.iterateNames();
    }
}
