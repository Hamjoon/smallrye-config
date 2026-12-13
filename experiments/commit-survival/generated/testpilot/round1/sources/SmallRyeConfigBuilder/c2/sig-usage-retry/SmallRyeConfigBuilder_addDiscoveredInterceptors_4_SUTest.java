package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.List;
import java.util.OptionalInt;
import org.eclipse.microprofile.config.ConfigValue;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredInterceptors()}.
 */
public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SUTest {

    /**
     * A very small {@link ConfigSourceInterceptor} implementation used only for testing.
     */
    public static class TestInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // For the purpose of this test we do not need a real value.
            return null;
        }

        @Override
        public Iterable<String> getPropertyNames(ConfigSourceInterceptorContext context) {
            // Not needed for the test.
            return null;
        }
    }

    /**
     * A {@link ConfigSourceInterceptorFactory} that creates {@link TestInterceptor} instances.
     */
    public static class TestInterceptorFactory implements ConfigSourceInterceptorFactory {
        @Override
        public OptionalInt getPriority() {
            // The priority is required to be an {@link OptionalInt}.
            return OptionalInt.of(100);
        }

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new TestInterceptor();
        }
    }

    @Test
    public void testAddDiscoveredInterceptors() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary class‑loader that contains a service file
        //    declaring our TestInterceptorFactory as a discovered factory.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("srye-test");
        try {
            // META‑INF/services/io.smallrye.config.ConfigSourceInterceptorFactory
            Path servicesDir = tempDir.resolve("META-INF/services");
            Files.createDirectories(servicesDir);
            Path serviceFile = servicesDir.resolve(
                    "io.smallrye.config.ConfigSourceInterceptorFactory");
            String factoryClassName = TestInterceptorFactory.class.getName();
            Files.write(serviceFile, factoryClassName.getBytes());

            // Build a URLClassLoader that points to the temporary directory.
            URLClassLoader testClassLoader = new URLClassLoader(
                    new URL[] { tempDir.toUri().toURL() },
                    SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SUTest.class.getClassLoader());

            // -----------------------------------------------------------------
            // 2. Build the configuration using the custom class‑loader and invoke
            //    addDiscoveredInterceptors().
            // -----------------------------------------------------------------
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                    .forClassLoader(testClassLoader)
                    .addDiscoveredInterceptors();

            // -----------------------------------------------------------------
            // 3. Use reflection to obtain the private List<ConfigSourceInterceptor>
            //    that the builder maintains.
            // -----------------------------------------------------------------
            Field interceptorsField = SmallRyeConfigBuilder.class.getDeclaredField("interceptors");
            interceptorsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<ConfigSourceInterceptor> interceptors =
                    (List<ConfigSourceInterceptor>) interceptorsField.get(builder);

            // -----------------------------------------------------------------
            // 4. Verify that our TestInterceptor has been added.
            // -----------------------------------------------------------------
            boolean found = interceptors.stream()
                    .anyMatch(i -> i.getClass().equals(TestInterceptor.class));
            assertTrue("Discovered TestInterceptor should be present in the builder", found);
        } finally {
            // Clean up the temporary directory.
            deleteRecursively(tempDir);
        }
    }

    // -------------------------------------------------------------------------
    // Helper to delete a directory tree.
    // -------------------------------------------------------------------------
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path)
                .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
    }
}
