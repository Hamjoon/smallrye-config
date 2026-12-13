package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class DotEnvConfigSourceProvider_dotEnvSources_4_STest {

    @Test
    public void testDotEnvSources() throws Exception {
        // Create a temporary directory that will act as a custom class‑loader root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        URLClassLoader classLoader = null;
        try {
            // Write a simple .env file into that directory
            Path envFile = tempDir.resolve(".env");
            Files.write(envFile, ("FOO=bar\nBAZ=qux").getBytes(StandardCharsets.UTF_8));

            // Build a class loader that sees the temporary directory *and* has the normal
            // application class‑loader as its parent.  The parent is required because the
            // provider internally loads other classes (e.g., ConfigSource implementations)
            // via the supplied loader.
            classLoader = new URLClassLoader(
                    new URL[]{tempDir.toUri().toURL()},
                    Thread.currentThread().getContextClassLoader()
            );

            // Invoke the method under test
            List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(classLoader);

            // Basic sanity checks
            assertNotNull("Returned list must not be null", sources);
            assertFalse("Returned list must contain at least one ConfigSource", sources.isEmpty());

            // The provider creates a ConfigSource per .env file; we expect the first one to represent our file
            ConfigSource cs = sources.get(0);
            assertEquals("bar", cs.getValue("FOO"));
            assertEquals("qux", cs.getValue("BAZ"));
            assertThat(cs.getName(), Matchers.containsString(".env"));
        } finally {
            // Close the custom class loader (Java 7+)
            if (classLoader != null) {
                try {
                    classLoader.close();
                } catch (IOException ignored) {
                }
            }
            // Clean up the temporary files
            try {
                Files.deleteIfExists(tempDir.resolve(".env"));
                Files.deleteIfExists(tempDir);
            } catch (IOException ignored) {
                // best‑effort cleanup; test failure will still be reported
            }
        }
    }
}
