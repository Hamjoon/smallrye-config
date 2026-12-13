package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredCustomizers()}.
 */
public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_SUTest {

    /**
     * A simple {@link ConfigSourceInterceptorFactory} that creates an interceptor
     * which always returns the value {@code "customValue"} for the property
     * {@code "custom.key"}.
     */
    public static class TestInterceptorFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor create(final ConfigSourceInterceptorContext context) {
            return new ConfigSourceInterceptor() {
                @Override
                public String getValue(final String name, final ConfigSourceInterceptorContext ctx) {
                    if ("custom.key".equals(name)) {
                        return "customValue";
                    }
                    return ctx.proceed(name);
                }

                @Override
                public Iterable<ConfigSource> getConfigSources() {
                    return Collections.emptyList();
                }
            };
        }
    }

    @Test
    public void testAddDiscoveredCustomizers() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary class‑loader that contains a service file for
        //    ConfigSourceInterceptorFactory pointing to our TestInterceptorFactory.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("src-test");
        Path metaInf = Files.createDirectories(tempDir.resolve("META-INF/services"));
        Path serviceFile = metaInf.resolve(ConfigSourceInterceptorFactory.class.getName());
        Files.write(serviceFile,
                (TestInterceptorFactory.class.getName() + System.lineSeparator()).getBytes(),
                java.nio.file.StandardOpenOption.CREATE);

        URLClassLoader testCl = new URLClassLoader(new URL[] { tempDir.toUri().toURL() },
                Thread.currentThread().getContextClassLoader());

        // Remember the original context class‑loader so we can restore it later.
        ClassLoader originalCl = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(testCl);

        try {
            // -----------------------------------------------------------------
            // 2. Build a configuration using the builder with discovered customizers.
            // -----------------------------------------------------------------
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                    .addDiscoveredCustomizers()          // <-- method under test
                    .addDefaultSources()                  // add at least one source (system props)
                    .addDefaultInterceptors();           // add the built‑in interceptors

            SmallRyeConfig config = builder.build();

            // -----------------------------------------------------------------
            // 3. Verify that the interceptor contributed by our discovered
            //    customizer is active – the property "custom.key" must be
            //    resolved to "customValue".
            // -----------------------------------------------------------------
            String value = config.getValue("custom.key", String.class);
            assertEquals("customValue", value);

            // -----------------------------------------------------------------
            // 4. Verify that the factory was indeed added to the
            //    builder's internal list of interceptor factories via reflection.
            // -----------------------------------------------------------------
            Field factoriesField = SmallRyeConfigBuilder.class
                    .getDeclaredField("configSourceInterceptorFactories");
            factoriesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<ConfigSourceInterceptorFactory> factories =
                    (List<ConfigSourceInterceptorFactory>) factoriesField.get(builder);
            boolean found = factories.stream()
                    .anyMatch(f -> f.getClass().getName()
                            .equals(TestInterceptorFactory.class.getName()));
            assertTrue("Discovered customizer should be present in the builder", found);
        } finally {
            // -----------------------------------------------------------------
            // 5. Clean‑up: restore the original context class‑loader and delete temp files.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(originalCl);
            try {
                Files.walk(tempDir)
                        .sorted(Comparator.reverseOrder())
                        .forEach(p -> {
                            try {
                                Files.deleteIfExists(p);
                            } catch (IOException ignored) {
                            }
                        });
            } catch (IOException ignored) {
            }
        }
    }
}
