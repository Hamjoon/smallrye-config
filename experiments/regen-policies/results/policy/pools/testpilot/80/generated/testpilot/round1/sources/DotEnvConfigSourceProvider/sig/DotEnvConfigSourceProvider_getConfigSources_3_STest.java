package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_STest {

    @Test
    public void testGetConfigSources() throws Exception {
        // Create a temporary directory that will act as a class‑path root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // Write a simple .env file into that directory
            Path envFile = tempDir.resolve(".env");
            Files.write(envFile,
                    ("FOO=bar\n" +
                     "BAZ=qux\n").getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            // Build a ClassLoader that loads resources from the temporary directory
            try (URLClassLoader loader = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, null)) {
                DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

                // Invoke the method under test
                List<ConfigSource> sources = provider.getConfigSources(loader);

                // Basic sanity checks
                assertNotNull("Returned list must not be null", sources);
                assertFalse("Returned list must contain at least one ConfigSource", sources.isEmpty());

                // Find the ConfigSource that originates from the .env file we created
                Optional<ConfigSource> dotEnvSource = sources.stream()
                        .filter(cs -> cs.getName() != null && cs.getName().contains(".env"))
                        .findFirst();

                assertTrue("A ConfigSource for the .env file should be present", dotEnvSource.isPresent());

                // Verify that the properties from the .env file are correctly loaded
                Map<String, String> props = dotEnvSource.get().getProperties();
                assertEquals("bar", props.get("FOO"));
                assertEquals("qux", props.get("BAZ"));
            }
        } finally {
            // Clean up the temporary files
            try {
                Files.deleteIfExists(tempDir.resolve(".env"));
                Files.deleteIfExists(tempDir);
            } catch (IOException ignored) {
                // best‑effort cleanup
            }
        }
    }
}
