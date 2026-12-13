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
        try {
            // Write a simple .env file into that directory
            Path envFile = tempDir.resolve(".env");
            Files.write(envFile, ("FOO=bar\nBAZ=qux").getBytes(StandardCharsets.UTF_8));

            // Build a class loader that only sees the temporary directory
            URLClassLoader classLoader = new URLClassLoader(
                    new URL[]{tempDir.toUri().toURL()},
                    null // no parent – we want isolation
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
