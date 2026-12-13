package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverConverters_8_SBTest {

    /**
     * A simple test converter that will be discovered via {@link ServiceLoader}.
     */
    public static class TestConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    @Test
    public void testDiscoverConverters() throws IOException {
        // -----------------------------------------------------------------
        // 1. Create a temporary directory that will act as a custom classpath.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("converter-spi");
        // Ensure the META-INF/services directory exists
        Path servicesDir = tempDir.resolve("META-INF/services");
        Files.createDirectories(servicesDir);
        // Write the service provider configuration file
        Path serviceFile = servicesDir.resolve(Converter.class.getName());
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(serviceFile))) {
            // Fully‑qualified name of the test converter (inner class syntax)
            writer.println(SmallRyeConfigBuilder_discoverConverters_8_SBTest.TestConverter.class.getName());
        }

        // ---------------------------------------------------------------
        // 2. Build a URLClassLoader that loads from the temporary directory.
        // ---------------------------------------------------------------
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        try (URLClassLoader customCl = new URLClassLoader(urls, null)) {
            // -----------------------------------------------------------
            // 3. Create the builder and inject the custom class loader.
            // -----------------------------------------------------------
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                    .withClassLoader(customCl);

            // -----------------------------------------------------------
            // 4. Invoke the method under test.
            // -----------------------------------------------------------
            List<Converter<?>> converters = builder.discoverConverters();

            // -----------------------------------------------------------
            // 5. Verify that our TestConverter was discovered.
            // -----------------------------------------------------------
            assertNotNull("discoverConverters() must not return null", converters);
            assertEquals("Exactly one converter should be discovered", 1, converters.size());
            assertTrue("Discovered converter should be an instance of TestConverter",
                    converters.get(0) instanceof TestConverter);
        } finally {
            // Clean up the temporary directory recursively
            deleteRecursively(tempDir);
        }
    }

    // -----------------------------------------------------------------
    // Helper to delete a directory tree (Java 8 compatible)
    // -----------------------------------------------------------------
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
