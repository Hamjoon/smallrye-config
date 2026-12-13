package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertTrue;

public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_SUTest {

    /**
     * A simple customizer that flips a static flag when its {@code configBuilder} method is invoked.
     */
    public static class TestCustomizer implements SmallRyeConfigBuilderCustomizer {
        static volatile boolean called = false;

        @Override
        public void configBuilder(SmallRyeConfigBuilder builder) {
            called = true;
        }
    }

    @Test
    public void testAddDiscoveredCustomizers() throws Exception {
        // Save the original context class loader so we can restore it later
        ClassLoader originalCl = Thread.currentThread().getContextClassLoader();

        // Create a temporary directory that will act as a class‑path entry
        Path tempDir = Files.createTempDirectory("srye-test-");
        try {
            // Write the service provider configuration file:
            // META-INF/services/io.smallrye.config.SmallRyeConfigBuilderCustomizer
            Path metaInf = Files.createDirectories(tempDir.resolve("META-INF/services"));
            Path serviceFile = metaInf.resolve("io.smallrye.config.SmallRyeConfigBuilderCustomizer");
            try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(serviceFile))) {
                pw.println(TestCustomizer.class.getName());
            }

            // Build a URLClassLoader that points to the temporary directory.
            // Use the original class loader as parent so that the TestCustomizer class can be found.
            URL[] urls = new URL[]{tempDir.toUri().toURL()};
            try (URLClassLoader testCl = new URLClassLoader(urls, originalCl)) {
                // Switch the thread context class loader to our test loader
                Thread.currentThread().setContextClassLoader(testCl);

                // Reset the flag before the test
                TestCustomizer.called = false;

                // Create a fresh builder and invoke the method under test
                SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
                builder.addDiscoveredCustomizers();

                // The customizer should have been discovered and invoked
                assertTrue("Discovered customizer should have been called", TestCustomizer.called);
            }
        } finally {
            // Restore the original class loader
            Thread.currentThread().setContextClassLoader(originalCl);
            // Clean up the temporary directory
            deleteRecursively(tempDir);
        }
    }

    // Helper to delete a directory tree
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
