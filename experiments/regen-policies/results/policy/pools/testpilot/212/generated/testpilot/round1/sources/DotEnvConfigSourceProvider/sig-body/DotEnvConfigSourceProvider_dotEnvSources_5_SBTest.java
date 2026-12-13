package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_dotEnvSources_5_SBTest {

    @Test
    public void testDotEnvSources() throws IOException {
        // 1. Create a temporary directory that will act as a class‑path root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // 2. Write a simple .env file into that directory
            Path envFile = tempDir.resolve("my.env");
            try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(envFile))) {
                writer.println("FOO=bar");
                writer.println("BAZ=qux");
            }

            // 3. Build a ClassLoader that can load resources from the temporary directory
            URL[] urls = new URL[]{tempDir.toUri().toURL()};
            try (URLClassLoader loader = new URLClassLoader(urls, null)) {
                // 4. Invoke the method under test
                List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources("my.env", loader);

                // 5. Verify that a ConfigSource was produced
                assertNotNull("Returned list must not be null", sources);
                assertFalse("Returned list must contain at least one ConfigSource", sources.isEmpty());

                // 6. The first (and only) ConfigSource should contain the properties from the file
                ConfigSource cs = sources.get(0);
                assertEquals("bar", cs.getValue("FOO"));
                assertEquals("qux", cs.getValue("BAZ"));
            }
        } finally {
            // Clean up the temporary files
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        }
    }
}
