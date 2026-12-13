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

public class DotEnvConfigSourceProvider_dotEnvSources_4_SBTest {

    @Test
    public void testDotEnvSources() throws IOException {
        // 1. Create a temporary directory that will act as the class‑path root.
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // 2. Write a simple .env file into that directory.
            Path envFile = tempDir.resolve(".env");
            try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(envFile))) {
                writer.println("TEST_KEY=hello");
                writer.println("ANOTHER=world");
            }

            // 3. Build a URLClassLoader that loads resources from the temporary directory.
            //    Use the system class loader as parent so that the URLClassLoader behaves like a normal
            //    application class loader (the provider expects a non‑null parent for resource lookup).
            URL[] urls = new URL[]{tempDir.toUri().toURL()};
            try (URLClassLoader cl = new URLClassLoader(urls, ClassLoader.getSystemClassLoader())) {
                // 4. Invoke the method under test.
                List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(cl);

                // 5. Verify that at least one ConfigSource was returned.
                assertNotNull("Returned list must not be null", sources);
                assertFalse("Returned list must contain at least one ConfigSource", sources.isEmpty());

                // 6. Find the ConfigSource that originates from the .env file.
                ConfigSource envSource = null;
                for (ConfigSource cs : sources) {
                    if (cs.getName().contains(".env")) {
                        envSource = cs;
                        break;
                    }
                }
                assertNotNull("A ConfigSource whose name contains \".env\" must be present", envSource);

                // 7. Verify that the properties defined in the .env file are visible.
                assertEquals("hello", envSource.getValue("TEST_KEY"));
                assertEquals("world", envSource.getValue("ANOTHER"));
            }
        } finally {
            // Clean up the temporary directory recursively.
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
