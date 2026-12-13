package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.ConfigValidator.Empty;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ServiceLoader;

/**
 * Tests for {@link SmallRyeConfigBuilder#discoverValidator()}.
 */
public class SmallRyeConfigBuilder_discoverValidator_10_SBTest {

    /**
     * A dummy {@link ConfigValidator} implementation used for the ServiceLoader test.
     */
    public static class DummyValidator implements ConfigValidator {
        @Override
        public void validate(Config config) {
            // no‑op for test
        }
    }

    @Test
    public void testDiscoverValidator() throws Exception {
        // -------------------------------------------------
        // 1. When a ConfigValidator implementation is present
        // -------------------------------------------------
        // Create a temporary directory that will act as a class‑path root
        Path tempDir = Files.createTempDirectory("validator-test");
        try {
            // Write the service provider configuration file
            Path metaInf = Files.createDirectories(tempDir.resolve("META-INF/services"));
            Path serviceFile = metaInf.resolve(ConfigValidator.class.getName());
            Files.write(serviceFile, (DummyValidator.class.getName() + "\n").getBytes());

            // Build a URLClassLoader that loads from the temporary directory
            URLClassLoader urlClassLoader = new URLClassLoader(new URL[] { tempDir.toUri().toURL() },
                    SmallRyeConfigBuilder.class.getClassLoader());

            // Create a builder and inject the custom class loader via reflection
            SmallRyeConfigBuilder builderWithValidator = new SmallRyeConfigBuilder();
            Field clField = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
            clField.setAccessible(true);
            clField.set(builderWithValidator, urlClassLoader);

            // Discover the validator – it should be our DummyValidator
            ConfigValidator discovered = builderWithValidator.discoverValidator();
            assertNotNull("Validator should not be null", discovered);
            assertTrue("Discovered validator should be an instance of DummyValidator",
                    discovered instanceof DummyValidator);
        } finally {
            // Clean up the temporary directory
            deleteRecursively(tempDir);
        }

        // -------------------------------------------------
        // 2. When no ConfigValidator implementation is present
        // -------------------------------------------------
        SmallRyeConfigBuilder builderWithoutValidator = new SmallRyeConfigBuilder();
        // Use the default class loader (no service file on the classpath)
        ConfigValidator discoveredEmpty = builderWithoutValidator.discoverValidator();
        assertSame("When no validator is found, EMPTY should be returned",
                ConfigValidator.EMPTY, discoveredEmpty);
    }

    /**
     * Recursively delete a directory tree.
     */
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
