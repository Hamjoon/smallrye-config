package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_dotEnvSources_4_STest {

    @Test
    public void testDotEnvSources() throws Exception {
        // Create a temporary directory that will act as the class‑path root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // Write a simple .env file into that directory
            Path envFile = tempDir.resolve(".env");
            Files.write(envFile, ("TEST_KEY=hello\nANOTHER=world\n").getBytes());

            // Build a ClassLoader that only sees the temporary directory
            try (URLClassLoader cl = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, null)) {
                // Invoke the method under test
                List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(cl);

                // Basic sanity checks
                assertNotNull("Returned list must not be null", sources);
                assertFalse("Returned list must contain at least one ConfigSource", sources.isEmpty());

                // Find the ConfigSource that contains the keys we wrote
                ConfigSource envSource = null;
                for (ConfigSource cs : sources) {
                    if (cs.getValue("TEST_KEY") != null) {
                        envSource = cs;
                        break;
                    }
                }
                assertNotNull("A ConfigSource containing TEST_KEY should be present", envSource);
                assertEquals("hello", envSource.getValue("TEST_KEY"));
                assertEquals("world", envSource.getValue("ANOTHER"));
            }
        } finally {
            // Clean up the temporary files
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (Exception ignored) {
                     }
                 });
        }
    }
}
