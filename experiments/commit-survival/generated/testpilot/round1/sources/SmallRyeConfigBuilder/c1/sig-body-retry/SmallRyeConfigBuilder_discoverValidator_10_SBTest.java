package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link SmallRyeConfigBuilder#discoverValidator()}.
 */
public class SmallRyeConfigBuilder_discoverValidator_10_SBTest {

    /**
     * A simple {@link ConfigValidator} implementation used for the service‑loader test.
     */
    public static class TestValidator implements ConfigValidator {
        @Override
        public void validate(SmallRyeConfig config) {
            // no‑op for testing
        }

        @Override
        public void validateMapping(Class<?> type, String name, Object value) {
            // no‑op for testing
        }
    }

    @Test
    public void testDiscoverValidator() throws Exception {
        // -------------------------------------------------
        // 1. Verify that a validator discovered via ServiceLoader is returned.
        // -------------------------------------------------
        // Create a temporary directory that will act as a custom class‑path.
        Path tempDir = Files.createTempDirectory("validator-test");
        try {
            // Write the service provider configuration file.
            Path metaInf = tempDir.resolve("META-INF/services");
            Files.createDirectories(metaInf);
            Path serviceFile = metaInf.resolve(ConfigValidator.class.getName());
            try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(serviceFile))) {
                out.println(TestValidator.class.getName());
            }

            // Build a URLClassLoader that includes the temporary directory.
            URL[] urls = new URL[] { tempDir.toUri().toURL() };
            try (URLClassLoader ucl = new URLClassLoader(urls, this.getClass().getClassLoader())) {

                SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

                // Inject the custom class loader into the builder (the field is package‑private).
                Field clField = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
                clField.setAccessible(true);
                clField.set(builder, ucl);

                ConfigValidator discovered = builder.discoverValidator();

                // The discovered validator must be an instance of our TestValidator.
                assertThat(discovered, Matchers.instanceOf(TestValidator.class));
            }

            // -------------------------------------------------
            // 2. Verify that when no service is present, EMPTY is returned.
            // -------------------------------------------------
            SmallRyeConfigBuilder defaultBuilder = new SmallRyeConfigBuilder();
            ConfigValidator defaultValidator = defaultBuilder.discoverValidator();

            assertSame("When no validator is provided the builder must return ConfigValidator.EMPTY",
                    ConfigValidator.EMPTY, defaultValidator);
        } finally {
            // Clean up the temporary directory.
            deleteRecursively(tempDir);
        }
    }

    // Helper to delete a directory tree.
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
